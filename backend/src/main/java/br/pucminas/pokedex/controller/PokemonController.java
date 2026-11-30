package br.pucminas.pokedex.controller;

import br.pucminas.pokedex.dto.PokemonRequest;
import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.service.PokemonService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * CRUD de Pokémon.
 *
 * <pre>
 * GET    /api/pokemons              lista todos (filtros opcionais: ?name=pika&amp;type=Electric)
 * GET    /api/pokemons/{id}         busca pelo id
 * POST   /api/pokemons              cadastra
 * PUT    /api/pokemons/{id}         atualiza
 * DELETE /api/pokemons/{id}         remove
 * </pre>
 */
@RestController
@RequestMapping("/api/pokemons")
public class PokemonController {

    private final PokemonService pokemonService;

    public PokemonController(PokemonService pokemonService) {
        this.pokemonService = pokemonService;
    }

    @GetMapping
    public List<Pokemon> list(
            @RequestParam(name = "name", required = false) String name, @RequestParam(name = "type", required = false) String type) {
        return pokemonService.findAll(name, type);
    }

    @GetMapping("/{id}")
    public Pokemon get(@PathVariable("id") int id) {
        return pokemonService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Pokemon> create(@Valid @RequestBody PokemonRequest request) {
        Pokemon created = pokemonService.create(request);
        return ResponseEntity.created(URI.create("/api/pokemons/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public Pokemon update(@PathVariable("id") int id, @Valid @RequestBody PokemonRequest request) {
        return pokemonService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") int id) {
        pokemonService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
