import { createContext } from "react";
import type { PokemonInput } from "../lib/api";
import type { PokeType, Pokemon, Trainer } from "../lib/pokedex";

export type LoadStatus = "loading" | "error" | "ready";

/** Dados vindos da API e as operações de cadastro, edição e exclusão. */
export type PokedexData = {
  status: LoadStatus;
  error: string | null;
  pokemons: Pokemon[];
  types: PokeType[];
  trainers: Trainer[];
  reload: () => void;
  getPokemon: (id: number) => Pokemon | undefined;
  createPokemon: (input: PokemonInput) => Promise<Pokemon>;
  updatePokemon: (id: number, input: PokemonInput) => Promise<Pokemon>;
  deletePokemon: (id: number) => Promise<void>;
};

export const DataContext = createContext<PokedexData | null>(null);
