package br.pucminas.pokedex.repository;

import br.pucminas.pokedex.model.Trainer;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

public interface TrainerRepository extends MongoRepository<Trainer, Integer> {

    /** Treinadores que têm o Pokémon na lista {@code pokemonIds}. */
    @Query("{ 'pokemonIds': ?0 }")
    List<Trainer> findByPokemonId(Integer pokemonId);
}
