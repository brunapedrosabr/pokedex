import { vi } from "vitest";
import type { PokeType, Pokemon, Trainer } from "../lib/pokedex";

/** Alguns Pokémon de exemplo, no mesmo formato que a API devolve. */
export const fixturePokemons: Pokemon[] = [
  p(1, "Bulbasaur", [45, 49, 49, 65, 65, 45], ["Grass", "Poison"]),
  p(4, "Charmander", [39, 52, 43, 60, 50, 65], ["Fire"]),
  p(25, "Pikachu", [35, 55, 30, 50, 40, 90], ["Electric"]),
  p(63, "Abra", [25, 20, 15, 105, 55, 90], ["Psychic"]),
  p(113, "Chansey", [250, 5, 5, 35, 105, 50], ["Normal"]),
  p(147, "Dratini", [41, 64, 45, 50, 50, 50], ["Dragon"]),
  p(148, "Dragonair", [61, 84, 65, 70, 70, 70], ["Dragon"]),
  p(150, "Mewtwo", [106, 110, 90, 154, 90, 130], ["Psychic"]),
  p(151, "Mew", [100, 100, 100, 100, 100, 100], []),
];

export const fixtureTypes: PokeType[] = [
  "Typeless", "Normal", "Fire", "Water", "Grass", "Electric", "Ice", "Fighting", "Poison",
  "Ground", "Flying", "Psychic", "Bug", "Rock", "Ghost", "Dark", "Dragon", "Steel",
].map((name, id) => ({ id, name }));

export const fixtureTrainers: Trainer[] = [
  { id: 1, name: "Ash", badges: 9, pokemonIds: [25, 4] },
  { id: 12, name: "Lance", badges: 9, pokemonIds: [147, 148] },
];

function p(id: number, name: string, s: number[], types: string[]): Pokemon {
  const [hp, attack, defense, specialAttack, specialDefense, speed] = s;
  return { id, name, types, stats: { hp, attack, defense, specialAttack, specialDefense, speed }, imageUrl: null };
}

const json = (body: unknown, status = 200) =>
  new Response(JSON.stringify(body), { status, headers: { "Content-Type": "application/json" } });

/**
 * Substitui o fetch por uma API falsa em memória (mesmos endpoints do Spring Boot).
 * A PokéAPI responde com erro, para os testes não dependerem da internet.
 */
export function mockApi({ offline = false } = {}) {
  let pokemons = structuredClone(fixturePokemons);
  let trainers = structuredClone(fixtureTrainers);

  return vi.spyOn(globalThis, "fetch").mockImplementation(async (input, init) => {
    if (offline) throw new TypeError("Failed to fetch");
    const url = String(input);
    const method = init?.method ?? "GET";
    if (!url.startsWith("/api/")) throw new TypeError("sem rede nos testes");

    const body = init?.body ? JSON.parse(String(init.body)) : null;
    const idMatch = url.match(/^\/api\/pokemons\/(\d+)$/);
    const id = idMatch ? Number(idMatch[1]) : null;

    if (url === "/api/pokemons" && method === "GET") return json(pokemons);
    if (url === "/api/types") return json(fixtureTypes);
    if (url === "/api/trainers") return json(trainers);

    if (url === "/api/pokemons" && method === "POST") {
      if (!body.name?.trim()) return json({ status: 400, message: "Informe o nome", fields: { name: "Informe o nome" } }, 400);
      const created = { ...body, id: Math.max(...pokemons.map((x) => x.id)) + 1, imageUrl: body.imageUrl ?? null };
      pokemons = [...pokemons, created];
      return json(created, 201);
    }
    if (id !== null && method === "PUT") {
      const updated = { ...body, id, imageUrl: body.imageUrl ?? null };
      pokemons = pokemons.map((x) => (x.id === id ? updated : x));
      return json(updated);
    }
    if (id !== null && method === "DELETE") {
      pokemons = pokemons.filter((x) => x.id !== id);
      trainers = trainers.map((t) => ({ ...t, pokemonIds: t.pokemonIds.filter((x) => x !== id) }));
      return new Response(null, { status: 204 });
    }
    return json({ status: 404, message: "Endpoint não encontrado" }, 404);
  });
}
