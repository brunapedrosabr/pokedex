package br.pucminas.pokedex.repository;

import br.pucminas.pokedex.model.PokemonType;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TypeRepository extends MongoRepository<PokemonType, Integer> {

    Optional<PokemonType> findByNameIgnoreCase(String name);
}
