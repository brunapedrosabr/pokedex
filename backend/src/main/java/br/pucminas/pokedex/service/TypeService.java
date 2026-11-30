package br.pucminas.pokedex.service;

import br.pucminas.pokedex.model.PokemonType;
import br.pucminas.pokedex.repository.TypeRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class TypeService {

    private final TypeRepository typeRepository;

    public TypeService(TypeRepository typeRepository) {
        this.typeRepository = typeRepository;
    }

    public List<PokemonType> findAll() {
        return typeRepository.findAll(Sort.by("id"));
    }
}
