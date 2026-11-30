package br.pucminas.pokedex.model;

import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Documento da coleção {@code trainers}.
 *
 * <p>A relação treinador → Pokémon (tabela Rel_Trainer_Pokemon) vira uma lista de referências
 * ({@code pokemonIds}) para os documentos da coleção {@code pokemons}. Ids repetidos são
 * mantidos: o Koga, por exemplo, tem três Venonat.
 */
@Document("trainers")
public record Trainer(@Id Integer id, String name, int badges, List<Integer> pokemonIds) {}
