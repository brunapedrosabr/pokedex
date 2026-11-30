package br.pucminas.pokedex.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Documento da coleção {@code types} (tabela Types do script). Ex.: { "_id": 2, "name": "Fire" }. */
@Document("types")
public record PokemonType(@Id Integer id, String name) {}
