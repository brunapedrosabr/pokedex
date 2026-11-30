import { describe, expect, it } from "vitest";
import { compareStats, filterPokemons, sortPokemons, usedTypes } from "../lib/pokedex";
import { fixturePokemons as pokemons, fixtureTypes } from "./fixtures";

const byId = (id: number) => pokemons.find((p) => p.id === id)!;

describe("tipos", () => {
  it("só oferece filtros de tipos que têm Pokémon", () => {
    const names = usedTypes(fixtureTypes, pokemons).map((t) => t.name);
    expect(names).toContain("Fire");
    expect(names).not.toContain("Dark");
  });
});

describe("pesquisa e filtro", () => {
  it("encontra Bulbasaur ao digitar 'Bulba'", () => {
    expect(filterPokemons(pokemons, "Bulba", null).map((p) => p.name)).toEqual(["Bulbasaur"]);
  });
  it("pesquisa pelo ID 25, 025 ou #25 retorna Pikachu", () => {
    for (const q of ["25", "025", "#25"]) {
      expect(filterPokemons(pokemons, q, null).map((p) => p.name)).toEqual(["Pikachu"]);
    }
  });
  it("filtro por tipo Dragon só retorna Pokémon do tipo", () => {
    expect(filterPokemons(pokemons, "", "Dragon").map((p) => p.name)).toEqual(["Dratini", "Dragonair"]);
  });
  it("retorna vazio quando nada corresponde", () => {
    expect(filterPokemons(pokemons, "xyzxyz", null)).toEqual([]);
  });
});

describe("ordenação e comparação", () => {
  it("ordena por HP decrescente com Chansey primeiro", () => {
    expect(sortPokemons(pokemons, "hp", "desc")[0]?.name).toBe("Chansey");
  });
  it("ordena por nome crescente com Abra primeiro", () => {
    expect(sortPokemons(pokemons, "name", "asc")[0]?.name).toBe("Abra");
  });
  it("Mewtwo vence Pikachu no total", () => {
    expect(compareStats(byId(150), byId(25)).total).toBe("a");
  });
});
