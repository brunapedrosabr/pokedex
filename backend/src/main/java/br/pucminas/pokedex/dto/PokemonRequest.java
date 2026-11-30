package br.pucminas.pokedex.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Corpo do POST e do PUT em /api/pokemons.
 *
 * <pre>
 * { "name": "Pikachu",
 *   "types": ["Electric"],
 *   "stats": { "hp": 35, "attack": 55, "defense": 30, "specialAttack": 50, "specialDefense": 40, "speed": 90 },
 *   "imageUrl": "https://..." }
 * </pre>
 *
 * <p>O {@code id} é opcional no cadastro: sem ele, a API usa o próximo número livre. No PUT ele é
 * ignorado (vale o id da URL). O {@code imageUrl} também é opcional.
 */
public record PokemonRequest(
        @Positive(message = "O id deve ser um número positivo") Integer id,
        @NotBlank(message = "Informe o nome") @Size(max = 30, message = "O nome pode ter até 30 caracteres") String name,
        @NotNull(message = "Informe os atributos") @Valid StatsRequest stats,
        @Size(max = 2, message = "Um Pokémon pode ter no máximo 2 tipos") List<@NotBlank(message = "Tipo vazio") String> types,
        @Size(max = 500, message = "A URL da imagem pode ter até 500 caracteres") String imageUrl) {}
