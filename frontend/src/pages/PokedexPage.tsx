import { useCallback, useMemo, useState } from "react";
import { DataGate } from "../components/DataGate";
import { Filters } from "../components/Filters";
import { Modal } from "../components/Modal";
import { PokemonDetails } from "../components/PokemonDetails";
import { PokemonForm } from "../components/PokemonForm";
import { PokemonList } from "../components/PokemonList";
import { SearchBar } from "../components/SearchBar";
import { Toolbar } from "../components/Toolbar";
import { useDocumentTitle } from "../hooks/useDocumentTitle";
import { usePokedex } from "../hooks/usePokedex";
import { usePokedexData } from "../hooks/usePokedexData";
import { filterPokemons, sortPokemons, usedTypes, type Pokemon, type SortDir, type SortKey } from "../lib/pokedex";

export function PokedexPage() {
  useDocumentTitle("Pokédex — Os Pokémon de Kanto");

  return (
    <main className="mx-auto max-w-7xl space-y-5 px-3 py-6 pb-24 sm:px-4 sm:py-8">
      <DataGate>
        <Pokedex />
      </DataGate>
    </main>
  );
}

function Pokedex() {
  const { pokemons, types } = usePokedexData();
  const { favorites } = usePokedex();

  const [query, setQuery] = useState("");
  const [type, setType] = useState<string | null>(null);
  const [sortKey, setSortKey] = useState<SortKey>("id");
  const [sortDir, setSortDir] = useState<SortDir>("asc");
  const [onlyFavorites, setOnlyFavorites] = useState(false);
  const [selected, setSelected] = useState<Pokemon | null>(null);
  const [creating, setCreating] = useState(false);

  const filterTypes = useMemo(() => usedTypes(types, pokemons), [types, pokemons]);

  // Estado derivado: a lista exibida é recalculada a partir da pesquisa, do filtro e da ordenação.
  const visible = useMemo(() => {
    let list = filterPokemons(pokemons, query, type);
    if (onlyFavorites) list = list.filter((p) => favorites.includes(p.id));
    return sortPokemons(list, sortKey, sortDir);
  }, [pokemons, query, type, onlyFavorites, favorites, sortKey, sortDir]);

  const closeDetails = useCallback(() => setSelected(null), []);
  const closeForm = useCallback(() => setCreating(false), []);
  const openRandom = () => setSelected(pokemons[Math.floor(Math.random() * pokemons.length)] ?? null);

  return (
    <>
      <section className="space-y-2">
        <h1 className="font-display text-lg leading-relaxed sm:text-2xl">Temos que pegar!</h1>
        <p className="text-muted-foreground" aria-live="polite">
          {visible.length} de {pokemons.length} Pokémon
        </p>
      </section>

      <SearchBar value={query} onChange={setQuery} />
      <Filters types={filterTypes} selected={type} onChange={setType} />
      <Toolbar
        sortKey={sortKey}
        sortDir={sortDir}
        onSortKey={setSortKey}
        onToggleDir={() => setSortDir((d) => (d === "asc" ? "desc" : "asc"))}
        onlyFavorites={onlyFavorites}
        onToggleFavorites={() => setOnlyFavorites((v) => !v)}
        favoritesCount={favorites.length}
        onRandom={openRandom}
        onCreate={() => setCreating(true)}
      />

      <PokemonList pokemons={visible} onSelect={setSelected} />
      <PokemonDetails pokemon={selected} onClose={closeDetails} />

      {creating && (
        <Modal label="Novo Pokémon" onClose={closeForm} className="border-accent">
          <PokemonForm
            onCancel={closeForm}
            onSaved={(created) => {
              setCreating(false);
              setSelected(created);
            }}
          />
        </Modal>
      )}
    </>
  );
}
