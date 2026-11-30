package br.pucminas.pokedex.controller;

import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.model.Trainer;
import br.pucminas.pokedex.service.TrainerService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Treinadores salvos no MongoDB.
 *
 * <pre>
 * GET /api/trainers                  lista os treinadores
 * GET /api/trainers/{id}             busca um treinador
 * GET /api/trainers/{id}/pokemons    Pokémon do treinador (relação treinador → Pokémon)
 * </pre>
 */
@RestController
@RequestMapping("/api/trainers")
public class TrainerController {

    private final TrainerService trainerService;

    public TrainerController(TrainerService trainerService) {
        this.trainerService = trainerService;
    }

    @GetMapping
    public List<Trainer> list() {
        return trainerService.findAll();
    }

    @GetMapping("/{id}")
    public Trainer get(@PathVariable("id") int id) {
        return trainerService.findById(id);
    }

    @GetMapping("/{id}/pokemons")
    public List<Pokemon> pokemons(@PathVariable("id") int id) {
        return trainerService.findPokemons(id);
    }
}
