package br.pucminas.pokedex.repository;

import br.pucminas.pokedex.model.Pokemon;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

public interface PokemonRepository extends MongoRepository<Pokemon, Integer> {

    /** Pokémon cujo nome contém o texto (sem diferenciar maiúsculas). Ex.: "bulba" → Bulbasaur. */
    List<Pokemon> findByNameContainingIgnoreCase(String name, Sort sort);

    /** Pokémon que têm o tipo na lista {@code types}. */
    @Query("{ 'types': ?0 }")
    List<Pokemon> findByType(String type, Sort sort);

    /** Combina as duas buscas acima. */
    @Query("{ 'types': ?1, 'name': { '$regex': ?0, '$options': 'i' } }")
    List<Pokemon> findByNameRegexAndType(String nameRegex, String type, Sort sort);

    /** Pokémon com o maior id, usado para gerar o id de um novo cadastro. */
    Optional<Pokemon> findTopByOrderByIdDesc();
}
