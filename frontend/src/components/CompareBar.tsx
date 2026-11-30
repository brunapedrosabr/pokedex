import { Link } from "react-router";
import type { Pokemon } from "../lib/pokedex";
import { usePokedex } from "../hooks/usePokedex";
import { usePokedexData } from "../hooks/usePokedexData";
import { PokemonImage } from "./PokemonImage";

/** Barra flutuante com os Pokémon escolhidos para comparar. */
export function CompareBar() {
  const { compare, toggleCompare, clearCompare } = usePokedex();
  const { getPokemon } = usePokedexData();
  const chosen = compare.map(getPokemon).filter((p): p is Pokemon => p !== undefined);
  if (chosen.length === 0) return null;

  return (
    <div className="fixed inset-x-3 bottom-3 z-40 mx-auto flex max-w-md items-center gap-2 rounded-full border border-accent bg-card p-2 shadow-glow">
      {chosen.map((p) => (
        <button
          key={p.id}
          onClick={() => toggleCompare(p.id)}
          title={`Remover ${p.name}`}
          className="flex min-w-0 items-center gap-1 rounded-full bg-muted py-1 pl-1 pr-3 text-xs font-bold"
        >
          <PokemonImage pokemon={p} alt="" className="h-7 w-7 object-contain" />
          <span className="truncate">{p.name}</span> ×
        </button>
      ))}
      {chosen.length < 2 && <span className="px-2 text-xs text-muted-foreground">Escolha mais 1</span>}
      <div className="ml-auto flex shrink-0 gap-1">
        <button onClick={clearCompare} className="rounded-full px-3 py-2 text-xs text-muted-foreground hover:text-foreground">
          Limpar
        </button>
        {chosen.length === 2 && (
          <Link to="/comparar" className="rounded-full bg-accent px-4 py-2 text-xs font-bold text-accent-foreground">
            Comparar
          </Link>
        )}
      </div>
    </div>
  );
}
