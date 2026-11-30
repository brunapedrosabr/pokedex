package br.pucminas.pokedex.model;

import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Documento da coleção {@code pokemons}.
 *
 * <p>No SQL, os tipos ficavam numa tabela de relacionamento (Rel_Pokemon_Type). No MongoDB eles
 * ficam dentro do próprio documento, como uma lista de nomes, e os atributos ficam num
 * subdocumento {@code stats}. Assim uma única leitura traz tudo que a Pokédex precisa.
 *
 * <pre>
 * { "_id": 25, "name": "Pikachu",
 *   "stats": { "hp": 35, "attack": 55, "defense": 30, "specialAttack": 50, "specialDefense": 40, "speed": 90 },
 *   "types": ["Electric"],
 *   "imageUrl": "https://raw.githubusercontent.com/PokeAPI/sprites/.../25.png" }
 * </pre>
 */
@Document("pokemons")
public record Pokemon(@Id Integer id, String name, Stats stats, List<String> types, String imageUrl) {}
