package br.pucminas.pokedex.seed;

import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.model.PokemonType;
import br.pucminas.pokedex.model.Stats;
import br.pucminas.pokedex.model.Trainer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Converte as tabelas do Script_Pokedex.sql (modelo relacional) nos documentos do MongoDB.
 *
 * <ul>
 *   <li>Types → coleção {@code types}</li>
 *   <li>Pokemon + Rel_Pokemon_Type + Types → coleção {@code pokemons} (tipos embutidos pelo nome)</li>
 *   <li>Trainers + Rel_Trainer_Pokemon → coleção {@code trainers} (lista de ids de Pokémon)</li>
 * </ul>
 */
public record SeedData(List<PokemonType> types, List<Pokemon> pokemons, List<Trainer> trainers) {

    public static SeedData fromSql(String sql) {
        Map<String, List<Map<String, String>>> tables = SqlScriptParser.parse(sql);

        // Tipos: ID_Type → nome
        Map<Integer, String> typeNames = new LinkedHashMap<>();
        List<PokemonType> types = new ArrayList<>();
        for (Map<String, String> row : table(tables, "Types")) {
            int id = SqlScriptParser.toInt(row, "ID_Type");
            String name = row.get("Type");
            typeNames.put(id, name);
            types.add(new PokemonType(id, name));
        }

        // Tipos de cada Pokémon, na ordem do script (ex.: Bulbasaur → Grass, Poison)
        Map<Integer, List<String>> typesByPokemon = new LinkedHashMap<>();
        for (Map<String, String> row : table(tables, "Rel_Pokemon_Type")) {
            int pokemonId = SqlScriptParser.toInt(row, "ID_Pokemon");
            int typeId = SqlScriptParser.toInt(row, "ID_Type");
            String typeName = typeNames.get(typeId);
            if (typeName == null) {
                throw new IllegalStateException("Tipo " + typeId + " não existe na tabela Types");
            }
            typesByPokemon.computeIfAbsent(pokemonId, id -> new ArrayList<>()).add(typeName);
        }

        List<Pokemon> pokemons = new ArrayList<>();
        for (Map<String, String> row : table(tables, "Pokemon")) {
            int id = SqlScriptParser.toInt(row, "ID_Pokemon");
            Stats stats = new Stats(
                    SqlScriptParser.toInt(row, "HP"),
                    SqlScriptParser.toInt(row, "Attack"),
                    SqlScriptParser.toInt(row, "Defense"),
                    SqlScriptParser.toInt(row, "Special_Attack"),
                    SqlScriptParser.toInt(row, "Special_Defense"),
                    SqlScriptParser.toInt(row, "Speed"));
            List<String> pokemonTypes = typesByPokemon.getOrDefault(id, List.of());
            pokemons.add(new Pokemon(id, row.get("Pokemon"), stats, List.copyOf(pokemonTypes), officialArtwork(id)));
        }

        // Pokémon de cada treinador (repetições são mantidas)
        Map<Integer, List<Integer>> pokemonsByTrainer = new LinkedHashMap<>();
        for (Map<String, String> row : table(tables, "Rel_Trainer_Pokemon")) {
            int trainerId = SqlScriptParser.toInt(row, "ID_Trainer");
            int pokemonId = SqlScriptParser.toInt(row, "ID_Pokemon");
            pokemonsByTrainer.computeIfAbsent(trainerId, id -> new ArrayList<>()).add(pokemonId);
        }

        List<Trainer> trainers = new ArrayList<>();
        for (Map<String, String> row : table(tables, "Trainers")) {
            int id = SqlScriptParser.toInt(row, "ID_Trainer");
            List<Integer> pokemonIds = pokemonsByTrainer.getOrDefault(id, List.of());
            trainers.add(new Trainer(id, row.get("Trainer"), SqlScriptParser.toInt(row, "Badges"), List.copyOf(pokemonIds)));
        }

        return new SeedData(List.copyOf(types), List.copyOf(pokemons), List.copyOf(trainers));
    }

    /** Arte oficial do Pokémon no repositório público PokeAPI/sprites. */
    public static String officialArtwork(int id) {
        return "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/"
                + id + ".png";
    }

    private static List<Map<String, String>> table(Map<String, List<Map<String, String>>> tables, String name) {
        for (Map.Entry<String, List<Map<String, String>>> entry : tables.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(name)) return entry.getValue();
        }
        throw new IllegalStateException("Tabela " + name + " não encontrada no Script_Pokedex.sql");
    }
}
