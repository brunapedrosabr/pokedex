/**
 * Comunicação com a API REST (Spring Boot). Em desenvolvimento, o Vite repassa /api para
 * http://localhost:8080 (ver vite.config.ts).
 */
import type { PokeType, Pokemon, Stats, Trainer } from "./pokedex";

/** Corpo enviado no POST/PUT de /api/pokemons. */
export type PokemonInput = {
  id?: number;
  name: string;
  types: string[];
  stats: Stats;
  imageUrl?: string;
};

/** Erro devolvido pela API: { status, message, fields? }. */
export class ApiError extends Error {
  status: number;
  fields: Record<string, string>;

  constructor(status: number, message: string, fields: Record<string, string> = {}) {
    super(message);
    this.status = status;
    this.fields = fields;
  }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  let res: Response;
  try {
    res = await fetch(`/api${path}`, {
      ...init,
      headers: init?.body ? { "Content-Type": "application/json" } : undefined,
    });
  } catch {
    throw new ApiError(0, "Não foi possível conectar à API. O backend está rodando em http://localhost:8080?");
  }

  if (res.status === 204) return undefined as T;

  const body = await res.json().catch(() => null);
  if (!res.ok) {
    // O proxy do Vite responde 500 sem corpo quando o backend está desligado.
    if (!body && res.status >= 500) {
      throw new ApiError(res.status, "A API não respondeu. O backend Spring Boot está rodando?");
    }
    throw new ApiError(res.status, body?.message ?? `Erro ${res.status} na API`, body?.fields ?? {});
  }
  return body as T;
}

export const api = {
  listPokemons: () => request<Pokemon[]>("/pokemons"),
  getPokemon: (id: number) => request<Pokemon>(`/pokemons/${id}`),
  createPokemon: (input: PokemonInput) =>
    request<Pokemon>("/pokemons", { method: "POST", body: JSON.stringify(input) }),
  updatePokemon: (id: number, input: PokemonInput) =>
    request<Pokemon>(`/pokemons/${id}`, { method: "PUT", body: JSON.stringify(input) }),
  deletePokemon: (id: number) => request<void>(`/pokemons/${id}`, { method: "DELETE" }),
  listTypes: () => request<PokeType[]>("/types"),
  listTrainers: () => request<Trainer[]>("/trainers"),
};
