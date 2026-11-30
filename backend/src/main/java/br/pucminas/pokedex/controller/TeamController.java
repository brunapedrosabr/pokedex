package br.pucminas.pokedex.controller;

import br.pucminas.pokedex.dto.TeamRequest;
import br.pucminas.pokedex.dto.TeamResult;
import br.pucminas.pokedex.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** POST /api/equipe — recomendação de equipe pelo Gemini (página "Equipe IA"). */
@RestController
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @PostMapping("/api/equipe")
    public TeamResult recommend(@Valid @RequestBody TeamRequest request) {
        return teamService.recommend(request);
    }
}
