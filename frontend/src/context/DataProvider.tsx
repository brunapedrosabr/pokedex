import { useCallback, useEffect, useMemo, useState, type ReactNode } from "react";
import { usePokedex } from "../hooks/usePokedex";
import { ApiError, api, type PokemonInput } from "../lib/api";
import type { PokeType, Pokemon, Trainer } from "../lib/pokedex";
import { DataContext, type LoadStatus, type PokedexData } from "./data-context";

const byId = (a: Pokemon, b: Pokemon) => a.id - b.id;

/** Busca Pokémon, tipos e treinadores na API ao abrir a página e mantém a lista atualizada. */
export function DataProvider({ children }: { children: ReactNode }) {
  const { forget } = usePokedex();
  const [status, setStatus] = useState<LoadStatus>("loading");
  const [error, setError] = useState<string | null>(null);
  const [pokemons, setPokemons] = useState<Pokemon[]>([]);
  const [types, setTypes] = useState<PokeType[]>([]);
  const [trainers, setTrainers] = useState<Trainer[]>([]);
  const [attempt, setAttempt] = useState(0);

  useEffect(() => {
    let cancelled = false;
    Promise.all([api.listPokemons(), api.listTypes(), api.listTrainers()])
      .then(([p, t, tr]) => {
        if (cancelled) return;
        setPokemons(p);
        setTypes(t);
        setTrainers(tr);
        setStatus("ready");
      })
      .catch((e: unknown) => {
        if (cancelled) return;
        setError(e instanceof ApiError ? e.message : "Erro inesperado ao carregar a Pokédex.");
        setStatus("error");
      });
    return () => {
      cancelled = true;
    };
  }, [attempt]);

  const reload = useCallback(() => {
    setStatus("loading");
    setError(null);
    setAttempt((n) => n + 1);
  }, []);

  const value = useMemo<PokedexData>(() => {
    const getPokemon = (id: number) => pokemons.find((p) => p.id === id);

    return {
      status,
      error,
      pokemons,
      types,
      trainers,
      reload,
      getPokemon,
      async createPokemon(input: PokemonInput) {
        const created = await api.createPokemon(input);
        setPokemons((list) => [...list, created].sort(byId));
        return created;
      },
      async updatePokemon(id: number, input: PokemonInput) {
        const updated = await api.updatePokemon(id, input);
        setPokemons((list) => list.map((p) => (p.id === id ? updated : p)));
        return updated;
      },
      async deletePokemon(id: number) {
        await api.deletePokemon(id);
        setPokemons((list) => list.filter((p) => p.id !== id));
        // O backend também tira o Pokémon dos treinadores; aqui só espelhamos isso na tela.
        setTrainers((list) => list.map((t) => ({ ...t, pokemonIds: t.pokemonIds.filter((x) => x !== id) })));
        forget(id);
      },
    };
  }, [status, error, pokemons, types, trainers, reload, forget]);

  return <DataContext.Provider value={value}>{children}</DataContext.Provider>;
}
