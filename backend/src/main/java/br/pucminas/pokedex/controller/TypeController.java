package br.pucminas.pokedex.controller;

import br.pucminas.pokedex.model.PokemonType;
import br.pucminas.pokedex.service.TypeService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** GET /api/types — tipos de Pokémon (para o filtro e o formulário). */
@RestController
@RequestMapping("/api/types")
public class TypeController {

    private final TypeService typeService;

    public TypeController(TypeService typeService) {
        this.typeService = typeService;
    }

    @GetMapping
    public List<PokemonType> list() {
        return typeService.findAll();
    }
}
