package br.pucminas.pokedex.seed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.model.Trainer;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Confere a conversão do Script_Pokedex.sql para os documentos do MongoDB (não precisa de banco). */
class SeedDataTest {

    private static SeedData data;

    @BeforeAll
    static void loadScript() throws IOException {
        try (InputStream in = SeedDataTest.class.getResourceAsStream("/db/Script_Pokedex.sql")) {
            assertNotNull(in, "Script_Pokedex.sql deveria estar no classpath (pasta db/)");
            data = SeedData.fromSql(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    @Test
    void carregaTodasAsTabelas() {
        assertEquals(151, data.pokemons().size());
        assertEquals(18, data.types().size());
        assertEquals(12, data.trainers().size());
    }

    @Test
    void montaPokemonComTiposEAtributos() {
        Pokemon bulbasaur = pokemon(1);
        assertEquals("Bulbasaur", bulbasaur.name());
        assertEquals(List.of("Grass", "Poison"), bulbasaur.types());
        assertEquals(45, bulbasaur.stats().hp());
        assertEquals(65, bulbasaur.stats().specialAttack());
        assertEquals(318, bulbasaur.stats().total());
    }

    @Test
    void leNomesComAspasEPontos() {
        assertEquals("Farfetch'd", pokemon(83).name());
        assertEquals("Mr. Mime", pokemon(122).name());
    }

    @Test
    void mantemPokemonRepetidoDoTreinador() {
        Trainer koga = data.trainers().stream().filter(t -> t.name().equals("Koga")).findFirst().orElseThrow();
        assertEquals(List.of(48, 48, 48, 49), koga.pokemonIds());
        assertEquals(5, koga.badges());
    }

    @Test
    void avisaQuandoLinhaTemColunasErradas() {
        assertThrows(IllegalStateException.class,
                () -> SqlScriptParser.parse("INSERT INTO T (`a`, `b`) VALUES (1);"));
    }

    @Test
    void entendeAspasDuplicadasENull() {
        Map<String, List<Map<String, String>>> tables =
                SqlScriptParser.parse("-- comentário\nINSERT INTO X (`n`) VALUES ('a''b'), (NULL);");
        assertEquals("a'b", tables.get("X").get(0).get("n"));
        assertEquals(null, tables.get("X").get(1).get("n"));
    }

    private static Pokemon pokemon(int id) {
        return data.pokemons().stream().filter(p -> p.id() == id).findFirst().orElseThrow();
    }
}
