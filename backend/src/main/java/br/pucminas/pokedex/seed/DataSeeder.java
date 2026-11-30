package br.pucminas.pokedex.seed;

import br.pucminas.pokedex.repository.PokemonRepository;
import br.pucminas.pokedex.repository.TrainerRepository;
import br.pucminas.pokedex.repository.TypeRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

/**
 * Popula o MongoDB a partir do Script_Pokedex.sql quando a aplicação sobe.
 *
 * <p>Só carrega se a coleção {@code pokemons} estiver vazia, para não apagar o que foi cadastrado
 * ou editado pela Pokédex. Para recarregar tudo do zero, rode com POKEDEX_SEED_RESET=true.
 */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    /** Onde procurar o script: dentro do .jar (copiado pelo pom.xml) ou na raiz do repositório. */
    private static final List<String> SCRIPT_LOCATIONS = List.of(
            "classpath:db/Script_Pokedex.sql",
            "file:../Script_Pokedex.sql",
            "file:Script_Pokedex.sql");

    private final PokemonRepository pokemonRepository;
    private final TypeRepository typeRepository;
    private final TrainerRepository trainerRepository;
    private final ResourceLoader resourceLoader;
    private final boolean reset;

    public DataSeeder(
            PokemonRepository pokemonRepository,
            TypeRepository typeRepository,
            TrainerRepository trainerRepository,
            ResourceLoader resourceLoader,
            @Value("${pokedex.seed.reset:false}") boolean reset) {
        this.pokemonRepository = pokemonRepository;
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
        this.resourceLoader = resourceLoader;
        this.reset = reset;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        long existing;
        try {
            existing = pokemonRepository.count();
        } catch (RuntimeException e) {
            throw new IllegalStateException("Não foi possível conectar ao MongoDB. Confira MONGODB_URI no arquivo "
                    + "backend/.env e, no Atlas, se o seu IP está liberado em Network Access.", e);
        }
        if (existing > 0 && !reset) {
            log.info("MongoDB já tem {} Pokémon. Carga inicial do Script_Pokedex.sql ignorada.", existing);
            return;
        }

        Resource script = findScript();
        SeedData data = SeedData.fromSql(script.getContentAsString(StandardCharsets.UTF_8));

        typeRepository.deleteAll();
        pokemonRepository.deleteAll();
        trainerRepository.deleteAll();
        typeRepository.saveAll(data.types());
        pokemonRepository.saveAll(data.pokemons());
        trainerRepository.saveAll(data.trainers());

        log.info("MongoDB populado a partir de {}: {} Pokémon, {} tipos e {} treinadores.",
                script.getDescription(), data.pokemons().size(), data.types().size(), data.trainers().size());
    }

    private Resource findScript() {
        for (String location : SCRIPT_LOCATIONS) {
            Resource resource = resourceLoader.getResource(location);
            if (resource.exists()) return resource;
        }
        throw new IllegalStateException("Script_Pokedex.sql não encontrado. Procurado em: " + SCRIPT_LOCATIONS);
    }
}
