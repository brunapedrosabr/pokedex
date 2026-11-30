package br.pucminas.pokedex.service;

import br.pucminas.pokedex.exception.ApiException;
import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.model.Trainer;
import br.pucminas.pokedex.repository.PokemonRepository;
import br.pucminas.pokedex.repository.TrainerRepository;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class TrainerService {

    private final TrainerRepository trainerRepository;
    private final PokemonRepository pokemonRepository;

    public TrainerService(TrainerRepository trainerRepository, PokemonRepository pokemonRepository) {
        this.trainerRepository = trainerRepository;
        this.pokemonRepository = pokemonRepository;
    }

    public List<Trainer> findAll() {
        return trainerRepository.findAll(Sort.by("id"));
    }

    public Trainer findById(int id) {
        return trainerRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Treinador " + id + " não encontrado"));
    }

    /** Os Pokémon do treinador, na ordem da lista (repetidos aparecem repetidos). */
    public List<Pokemon> findPokemons(int trainerId) {
        Trainer trainer = findById(trainerId);
        Map<Integer, Pokemon> byId = pokemonRepository.findAllById(trainer.pokemonIds()).stream()
                .collect(Collectors.toMap(Pokemon::id, Function.identity()));
        return trainer.pokemonIds().stream().map(byId::get).filter(Objects::nonNull).toList();
    }
}
