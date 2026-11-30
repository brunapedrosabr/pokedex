package br.pucminas.pokedex.dto;

import br.pucminas.pokedex.model.Stats;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Atributos enviados no cadastro/edição. Cada um deve ficar entre 1 e 255. */
public record StatsRequest(
        @NotNull(message = "Informe o HP") @Min(value = 1, message = "Mínimo 1") @Max(value = 255, message = "Máximo 255") Integer hp,
        @NotNull(message = "Informe o ataque") @Min(value = 1, message = "Mínimo 1") @Max(value = 255, message = "Máximo 255") Integer attack,
        @NotNull(message = "Informe a defesa") @Min(value = 1, message = "Mínimo 1") @Max(value = 255, message = "Máximo 255") Integer defense,
        @NotNull(message = "Informe o ataque especial") @Min(value = 1, message = "Mínimo 1") @Max(value = 255, message = "Máximo 255") Integer specialAttack,
        @NotNull(message = "Informe a defesa especial") @Min(value = 1, message = "Mínimo 1") @Max(value = 255, message = "Máximo 255") Integer specialDefense,
        @NotNull(message = "Informe a velocidade") @Min(value = 1, message = "Mínimo 1") @Max(value = 255, message = "Máximo 255") Integer speed) {

    public Stats toStats() {
        return new Stats(hp, attack, defense, specialAttack, specialDefense, speed);
    }
}
