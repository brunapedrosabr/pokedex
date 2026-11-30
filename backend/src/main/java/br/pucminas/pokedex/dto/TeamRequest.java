package br.pucminas.pokedex.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Pedido da página "Equipe IA": adversário, Pokémon disponíveis e tamanho da equipe. */
public record TeamRequest(
        @NotBlank(message = "Descreva o adversário")
        @Size(min = 3, max = 1500, message = "Descreva o adversário com 3 a 1500 caracteres")
        String opponent,
        @NotEmpty(message = "Escolha pelo menos um Pokémon")
        @Size(max = 60, message = "Escolha no máximo 60 Pokémon")
        List<@NotNull Integer> pokemonIds,
        @NotNull(message = "Informe o tamanho da equipe")
        @Min(value = 1, message = "A equipe deve ter de 1 a 6 Pokémon")
        @Max(value = 6, message = "A equipe deve ter de 1 a 6 Pokémon")
        Integer teamSize) {}
