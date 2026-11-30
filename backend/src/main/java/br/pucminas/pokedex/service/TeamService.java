package br.pucminas.pokedex.service;

import br.pucminas.pokedex.dto.TeamRequest;
import br.pucminas.pokedex.dto.TeamResult;
import br.pucminas.pokedex.dto.TeamResult.Member;
import br.pucminas.pokedex.dto.TeamResult.Recommendation;
import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.model.Stats;
import br.pucminas.pokedex.repository.PokemonRepository;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/**
 * Página "Equipe IA": pede ao Google Gemini a melhor equipe contra um adversário.
 *
 * <p>A chave fica só aqui no backend (variável GEMINI_API_KEY), nunca no navegador. Se o modelo
 * principal estiver sobrecarregado ou indisponível, tenta os modelos reserva.
 */
@Service
public class TeamService {

    private static final Logger log = LoggerFactory.getLogger(TeamService.class);

    private static final List<String> FALLBACK_MODELS = List.of("gemini-3.6-flash", "gemini-3.5-flash-lite");
    /** 404 = modelo não existe para a chave, 429 = limite de uso, 500/503 = Gemini sobrecarregado. */
    private static final Set<Integer> TRY_NEXT_MODEL = Set.of(404, 429, 500, 503);

    private static final String INSTRUCTIONS =
            "Você é um especialista em batalhas Pokémon da primeira geração. Responda sempre em português do Brasil. "
                    + "Use SOMENTE os Pokémon da lista disponível (no campo id use o número; nos textos cite-os pelo nome, nunca por #número). "
                    + "Baseie-se nas vantagens de tipo e nos atributos fornecidos. "
                    + "Seja direto: cada motivo com no máximo 2 frases; estratégia com no máximo 4 frases; até 3 ameaças do adversário.";

    /** Formato (JSON Schema) que o Gemini deve seguir na resposta. */
    private static final Map<String, Object> TEAM_SCHEMA = Map.of(
            "type", "object",
            "properties", Map.of(
                    "strategy", Map.of("type", "string", "description", "Estratégia geral, no máximo 4 frases."),
                    "team", Map.of(
                            "type", "array",
                            "items", Map.of(
                                    "type", "object",
                                    "properties", Map.of(
                                            "id", Map.of("type", "integer", "description", "Número (ID) do Pokémon na lista disponível."),
                                            "role", Map.of("type", "string", "description", "Papel na equipe, ex.: atacante, defensor."),
                                            "reason", Map.of("type", "string", "description", "Motivo da escolha, no máximo 2 frases.")),
                                    "required", List.of("id", "role", "reason"))),
                    "threats", Map.of(
                            "type", "array",
                            "items", Map.of("type", "string"),
                            "description", "Até 3 ameaças do adversário.")),
            "required", List.of("strategy", "team", "threats"));

    private final PokemonRepository pokemonRepository;
    private final JsonMapper jsonMapper;
    private final RestClient restClient;
    private final String apiKey;
    private final List<String> models;

    public TeamService(
            PokemonRepository pokemonRepository,
            JsonMapper jsonMapper,
            RestClient.Builder restClientBuilder,
            @Value("${gemini.api-key:}") String apiKey,
            @Value("${gemini.model:gemini-3.5-flash-lite}") String model) {
        this.pokemonRepository = pokemonRepository;
        this.jsonMapper = jsonMapper;
        this.apiKey = apiKey == null ? "" : apiKey.trim();

        Set<String> allModels = new LinkedHashSet<>();
        allModels.add(model.trim());
        allModels.addAll(FALLBACK_MODELS);
        this.models = List.copyOf(allModels);

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build());
        requestFactory.setReadTimeout(Duration.ofSeconds(60));
        this.restClient = restClientBuilder
                .baseUrl("https://generativelanguage.googleapis.com/v1")
                .requestFactory(requestFactory)
                .build();

        log.info(this.apiKey.isEmpty()
                ? "Equipe IA desativada: defina GEMINI_API_KEY no backend/.env"
                : "Equipe IA ativa com os modelos " + String.join(" → ", this.models));
    }

    public TeamResult recommend(TeamRequest request) {
        if (apiKey.isEmpty()) {
            return TeamResult.failure(
                    "A IA não está configurada. Coloque GEMINI_API_KEY no arquivo backend/.env (veja o README) e reinicie o backend.");
        }

        List<Integer> ids = new ArrayList<>(new LinkedHashSet<>(request.pokemonIds()));
        Map<Integer, Pokemon> found = pokemonRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Pokemon::id, p -> p));
        if (found.size() != ids.size()) {
            return TeamResult.failure("Há Pokémon na lista que não existem mais na Pokédex.");
        }
        List<Pokemon> available = ids.stream().map(found::get).toList();
        int size = Math.min(request.teamSize(), available.size());

        String roster = available.stream().map(TeamService::describe).collect(Collectors.joining("\n"));
        String prompt = "Adversário descrito pelo treinador:\n" + request.opponent().trim()
                + "\n\nPokémon disponíveis:\n" + roster
                + "\n\nMonte a melhor equipe com exatamente " + size + " Pokémon diferentes da lista.";

        Map<String, Object> body = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", INSTRUCTIONS))),
                "contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "responseJsonSchema", TEAM_SCHEMA));

        Integer lastStatus = null;
        for (String model : models) {
            try {
                GeminiResponse response = restClient.post()
                        .uri("/models/{model}:generateContent", model)
                        .header("x-goog-api-key", apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(body)
                        .retrieve()
                        .body(GeminiResponse.class);

                Recommendation output = jsonMapper.readValue(textOf(response), Recommendation.class);
                log.info("Equipe gerada com {}", model);
                return TeamResult.success(clean(output, found.keySet(), size));
            } catch (RestClientResponseException e) {
                lastStatus = e.getStatusCode().value();
                log.warn("Gemini {} falhou ({}): {}", model, lastStatus, e.getResponseBodyAsString());
                if (!TRY_NEXT_MODEL.contains(lastStatus)) break;
            } catch (ResourceAccessException e) {
                log.warn("Sem conexão com o Gemini: {}", e.getMessage());
                return TeamResult.failure("Não foi possível conectar ao Gemini (sem internet ou tempo esgotado).");
            } catch (JacksonException | IllegalStateException e) {
                log.warn("Resposta do Gemini fora do formato: {}", e.getMessage());
                return TeamResult.failure("A IA não conseguiu montar a equipe. Tente de novo.");
            } catch (RestClientException e) {
                log.warn("Erro ao chamar o Gemini: {}", e.getMessage());
                return TeamResult.failure("Não foi possível falar com a IA agora. Veja o log do backend.");
            }
        }
        return TeamResult.failure(messageFor(lastStatus));
    }

    private static String describe(Pokemon p) {
        Stats s = p.stats();
        String types = p.types().isEmpty() ? "Typeless" : String.join("/", p.types());
        return "#" + p.id() + " " + p.name() + " | tipos: " + types
                + " | HP " + s.hp() + ", Atq " + s.attack() + ", Def " + s.defense()
                + ", AtqEsp " + s.specialAttack() + ", DefEsp " + s.specialDefense()
                + ", Vel " + s.speed() + ", Total " + s.total();
    }

    private static String textOf(GeminiResponse response) {
        if (response == null || response.candidates() == null || response.candidates().isEmpty()) {
            throw new IllegalStateException("Resposta sem candidatos");
        }
        Content content = response.candidates().get(0).content();
        if (content == null || content.parts() == null) {
            throw new IllegalStateException("Resposta sem conteúdo");
        }
        String text = content.parts().stream()
                .map(Part::text)
                .filter(Objects::nonNull)
                .collect(Collectors.joining());
        if (text.isBlank()) throw new IllegalStateException("Resposta vazia");
        return text;
    }

    /** Garante que a IA só usou Pokémon da lista, sem repetir, e no tamanho pedido. */
    private static Recommendation clean(Recommendation output, Set<Integer> allowed, int size) {
        Set<Integer> seen = new HashSet<>();
        List<Member> team = output.team() == null ? List.of() : output.team().stream()
                .filter(m -> m.id() != null && allowed.contains(m.id()) && seen.add(m.id()))
                .limit(size)
                .toList();
        List<String> threats = output.threats() == null ? List.of() : output.threats().stream().limit(3).toList();
        String strategy = output.strategy() == null ? "" : output.strategy();
        return new Recommendation(strategy, team, threats);
    }

    private static String messageFor(Integer status) {
        if (status == null) return "Não foi possível falar com a IA agora.";
        return switch (status) {
            case 500, 503 -> "O Gemini está sobrecarregado agora. Espere alguns minutos e tente de novo.";
            case 429 -> "Limite de uso do Gemini atingido. Aguarde um pouco e tente de novo.";
            case 401, 403 -> "A chave do Gemini foi recusada. Confira GEMINI_API_KEY no backend/.env.";
            case 400 -> "O Gemini recusou o pedido (chave inválida ou modelo sem suporte). Confira GEMINI_API_KEY e GEMINI_MODEL.";
            case 404 -> "Nenhum modelo do Gemini foi encontrado. Ajuste GEMINI_MODEL no backend/.env.";
            default -> "Não foi possível falar com a IA agora (erro " + status + ").";
        };
    }

    // Partes da resposta do Gemini que interessam: candidates[0].content.parts[].text
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GeminiResponse(List<Candidate> candidates) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Candidate(Content content) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Content(List<Part> parts) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Part(String text) {}
}
