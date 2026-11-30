package br.pucminas.pokedex.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

/**
 * Formato das respostas de erro da API.
 *
 * <pre>{ "status": 400, "message": "Dados inválidos", "fields": { "name": "Informe o nome" } }</pre>
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiError(int status, String message, Map<String, String> fields) {

    public ApiError(int status, String message) {
        this(status, message, Map.of());
    }
}
