package br.pucminas.pokedex.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/**
 * Resposta de POST /api/equipe.
 *
 * <pre>
 * { "ok": true, "data": { "strategy": "...", "team": [{ "id": 25, "role": "...", "reason": "..." }], "threats": ["..."] } }
 * { "ok": false, "error": "O Gemini está sobrecarregado agora..." }
 * </pre>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record TeamResult(boolean ok, Recommendation data, String error) {

    public static TeamResult success(Recommendation data) {
        return new TeamResult(true, data, null);
    }

    public static TeamResult failure(String error) {
        return new TeamResult(false, null, error);
    }

    /** Também é o formato que o Gemini devolve (definido pelo JSON Schema enviado a ele). */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Recommendation(String strategy, List<Member> team, List<String> threats) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Member(Integer id, String role, String reason) {}
}
