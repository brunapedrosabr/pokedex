package br.pucminas.pokedex.service;

import br.pucminas.pokedex.dto.PokemonRequest;
import br.pucminas.pokedex.exception.ApiException;
import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.model.PokemonType;
import br.pucminas.pokedex.model.Trainer;
import br.pucminas.pokedex.repository.PokemonRepository;
import br.pucminas.pokedex.repository.TrainerRepository;
import br.pucminas.pokedex.repository.TypeRepository;
import br.pucminas.pokedex.seed.SeedData;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

/** Regras de negócio dos Pokémon: busca, cadastro, edição e exclusão. */
@Service
public class PokemonService {

    private static final Sort BY_ID = Sort.by("id");
    /** Os 151 Pokémon originais têm arte oficial; os cadastrados depois podem informar uma URL. */
    private static final int LAST_ORIGINAL_ID = 151;

    private final PokemonRepository pokemonRepository;
    private final TypeRepository typeRepository;
    private final TrainerRepository trainerRepository;

    public PokemonService(
            PokemonRepository pokemonRepository, TypeRepository typeRepository, TrainerRepository trainerRepository) {
        this.pokemonRepository = pokemonRepository;
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
    }

    /** Lista todos, ou filtra por parte do nome e/ou por tipo (ex.: ?name=char&type=fire). */
    public List<Pokemon> findAll(String name, String type) {
        boolean hasName = name != null && !name.isBlank();
        boolean hasType = type != null && !type.isBlank();

        if (!hasName && !hasType) return pokemonRepository.findAll(BY_ID);

        if (!hasType) return pokemonRepository.findByNameContainingIgnoreCase(name.trim(), BY_ID);

        // Tipo desconhecido não é erro numa busca: só não encontra nada.
        Optional<PokemonType> found = typeRepository.findByNameIgnoreCase(type.trim());
        if (found.isEmpty()) return List.of();
        String typeName = found.get().name();

        if (!hasName) return pokemonRepository.findByType(typeName, BY_ID);
        return pokemonRepository.findByNameRegexAndType(Pattern.quote(name.trim()), typeName, BY_ID);
    }

    public Pokemon findById(int id) {
        return pokemonRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Pokémon " + id + " não encontrado"));
    }

    public Pokemon create(PokemonRequest request) {
        int id;
        if (request.id() != null) {
            id = request.id();
            if (pokemonRepository.existsById(id)) {
                throw ApiException.conflict("Já existe um Pokémon com o id " + id);
            }
        } else {
            id = pokemonRepository.findTopByOrderByIdDesc().map(p -> p.id() + 1).orElse(1);
        }
        return pokemonRepository.save(toPokemon(id, request));
    }

    public Pokemon update(int id, PokemonRequest request) {
        findById(id); // garante que existe (senão 404)
        return pokemonRepository.save(toPokemon(id, request));
    }

    /** Remove o Pokémon e também tira ele da lista dos treinadores que o tinham. */
    public void delete(int id) {
        findById(id);
        pokemonRepository.deleteById(id);

        for (Trainer trainer : trainerRepository.findByPokemonId(id)) {
            List<Integer> remaining = new ArrayList<>(trainer.pokemonIds());
            remaining.removeIf(pokemonId -> pokemonId == id);
            trainerRepository.save(new Trainer(trainer.id(), trainer.name(), trainer.badges(), remaining));
        }
    }

    private Pokemon toPokemon(int id, PokemonRequest request) {
        return new Pokemon(
                id,
                request.name().trim(),
                request.stats().toStats(),
                normalizeTypes(request.types()),
                imageUrl(id, request.imageUrl()));
    }

    /** Confere se os tipos existem na coleção types e usa o nome oficial (ex.: "fire" → "Fire"). */
    private List<String> normalizeTypes(List<String> types) {
        if (types == null) return List.of();
        Set<String> names = new LinkedHashSet<>();
        for (String type : types) {
            PokemonType found = typeRepository.findByNameIgnoreCase(type.trim())
                    .orElseThrow(() -> ApiException.badRequest("Tipo desconhecido: " + type));
            names.add(found.name());
        }
        return List.copyOf(names);
    }

    /** Usa a URL informada; sem ela, os originais (1 a 151) recebem a arte oficial. */
    private String imageUrl(int id, String informed) {
        if (informed != null && !informed.isBlank()) {
            String url = informed.trim();
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                throw ApiException.badRequest("A URL da imagem deve começar com http:// ou https://");
            }
            return url;
        }
        return id >= 1 && id <= LAST_ORIGINAL_ID ? SeedData.officialArtwork(id) : null;
    }
}
