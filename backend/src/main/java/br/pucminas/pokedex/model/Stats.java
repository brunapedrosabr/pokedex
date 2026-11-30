package br.pucminas.pokedex.model;

/** Atributos de batalha. Fica embutido (subdocumento) dentro de cada documento de Pokémon. */
public record Stats(int hp, int attack, int defense, int specialAttack, int specialDefense, int speed) {

    public int total() {
        return hp + attack + defense + specialAttack + specialDefense + speed;
    }
}
