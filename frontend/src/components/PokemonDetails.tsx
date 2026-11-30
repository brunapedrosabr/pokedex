import { useState } from "react";
import { usePokeApi } from "../hooks/usePokeApi";
import { usePokedex } from "../hooks/usePokedex";
import { usePokedexData } from "../hooks/usePokedexData";
import { useToast } from "../hooks/useToast";
import { ApiError } from "../lib/api";
import { LAST_ORIGINAL_ID, STAT_LABELS, formatId, mainTypeClass, totalStats, type Pokemon } from "../lib/pokedex";
import { Modal } from "./Modal";
import { PokemonForm } from "./PokemonForm";
import { PokemonImage } from "./PokemonImage";
import { TypeBadge } from "./TypeBadge";

type Props = { pokemon: Pokemon | null; onClose: () => void };

/** Janela (modal) com os detalhes do Pokémon selecionado, onde também dá para editar e excluir. */
export function PokemonDetails({ pokemon, onClose }: Props) {
  if (!pokemon) return null;
  // A key faz o modal "recomeçar" quando outro Pokémon é aberto.
  return <DetailsDialog key={pokemon.id} selected={pokemon} onClose={onClose} />;
}

type Mode = "view" | "edit" | "confirm-delete";

function DetailsDialog({ selected, onClose }: { selected: Pokemon; onClose: () => void }) {
  const { getPokemon, trainers, deletePokemon } = usePokedexData();
  const { isFavorite, toggleFavorite, compare, toggleCompare } = usePokedex();
  const notify = useToast();
  const [mode, setMode] = useState<Mode>("view");
  const [deleting, setDeleting] = useState(false);

  // Sempre a versão mais recente (depois de editar, a lista da API é atualizada).
  const pokemon = getPokemon(selected.id) ?? selected;
  const owners = trainers.filter((t) => t.pokemonIds.includes(pokemon.id));
  const fav = isFavorite(pokemon.id);
  const comparing = compare.includes(pokemon.id);
  const chip = "rounded-full px-4 py-2 text-xs font-bold transition";

  async function handleDelete() {
    setDeleting(true);
    try {
      await deletePokemon(pokemon.id);
      notify(`${pokemon.name} foi excluído da Pokédex.`);
      onClose();
    } catch (err) {
      notify(err instanceof ApiError ? err.message : "Não foi possível excluir.", "error");
      setDeleting(false);
      setMode("view");
    }
  }

  if (mode === "edit") {
    return (
      <Modal label={`Editar ${pokemon.name}`} onClose={onClose} className={`${mainTypeClass(pokemon)} border-type`}>
        <PokemonForm initial={pokemon} onCancel={() => setMode("view")} onSaved={() => setMode("view")} />
      </Modal>
    );
  }

  return (
    <Modal label={pokemon.name} onClose={onClose} className={`${mainTypeClass(pokemon)} border-type`}>
      <div className="grid gap-4 bg-type-soft p-5 sm:grid-cols-2 sm:gap-6 sm:p-6">
        <div className="flex flex-col items-center justify-center">
          <PokemonImage
            pokemon={pokemon}
            lazy={false}
            className="animate-float h-40 w-40 object-contain drop-shadow-2xl sm:h-52 sm:w-52"
          />
        </div>
        <div>
          <span className="font-display text-xs text-muted-foreground">{formatId(pokemon.id)}</span>
          <h2 className="mt-1 text-3xl font-bold">{pokemon.name}</h2>
          <div className="mt-2 flex flex-wrap gap-1">
            {pokemon.types.length > 0 ? (
              pokemon.types.map((t) => <TypeBadge key={t} name={t} />)
            ) : (
              <TypeBadge name="Typeless" />
            )}
          </div>
          <div className="mt-5 space-y-2.5">
            {STAT_LABELS.map(({ key, label }) => {
              const value = pokemon.stats[key];
              return (
                <div key={key}>
                  <div className="flex justify-between text-xs">
                    <span className="text-muted-foreground">{label}</span>
                    <span className="font-bold">{value}</span>
                  </div>
                  <div className="mt-1 h-2 overflow-hidden rounded-full bg-muted">
                    <div
                      className="animate-fill bg-type h-full rounded-full"
                      style={{ width: `${Math.min(100, (value / 200) * 100)}%` }}
                    />
                  </div>
                </div>
              );
            })}
            <p className="pt-2 text-sm text-muted-foreground">
              Total: <b className="text-foreground">{totalStats(pokemon)}</b>
            </p>
          </div>
        </div>
      </div>

      {mode === "confirm-delete" ? (
        <div role="alertdialog" aria-label="Confirmar exclusão" className="space-y-3 border-t border-border bg-muted/40 px-5 py-4 sm:px-6">
          <p className="font-bold">Excluir {pokemon.name} da Pokédex?</p>
          <p className="text-sm text-muted-foreground">Ele será removido do MongoDB e dos times dos treinadores.</p>
          <div className="flex flex-wrap gap-2">
            <button
              onClick={handleDelete}
              disabled={deleting}
              className={`${chip} bg-primary text-primary-foreground hover:brightness-110 disabled:opacity-50`}
            >
              {deleting ? "Excluindo…" : "🗑️ Sim, excluir"}
            </button>
            <button onClick={() => setMode("view")} disabled={deleting} className={`${chip} bg-muted hover:bg-secondary`}>
              Cancelar
            </button>
          </div>
        </div>
      ) : (
        <div className="flex flex-wrap gap-2 border-t border-border px-5 py-4 sm:px-6">
          <button
            onClick={() => toggleFavorite(pokemon.id)}
            className={`${chip} ${fav ? "bg-accent text-accent-foreground" : "bg-muted hover:bg-secondary"}`}
          >
            {fav ? "★ Favorito" : "☆ Favoritar"}
          </button>
          <button
            onClick={() => toggleCompare(pokemon.id)}
            className={`${chip} ${comparing ? "bg-accent text-accent-foreground" : "bg-muted hover:bg-secondary"}`}
          >
            ⚔ {comparing ? "Na comparação" : "Comparar"}
          </button>
          <span className="flex-1" />
          <button onClick={() => setMode("edit")} className={`${chip} bg-muted hover:bg-secondary`}>
            ✏️ Editar
          </button>
          <button onClick={() => setMode("confirm-delete")} className={`${chip} bg-muted text-primary hover:bg-secondary`}>
            🗑️ Excluir
          </button>
        </div>
      )}

      {pokemon.id <= LAST_ORIGINAL_ID ? (
        <PokeApiSection id={pokemon.id} />
      ) : (
        <p className="border-t border-border px-5 py-4 text-sm text-muted-foreground sm:px-6">
          Pokémon cadastrado na Pokédex — sem dados extras da PokéAPI.
        </p>
      )}

      {owners.length > 0 && (
        <div className="border-t border-border px-5 py-4 text-sm sm:px-6">
          <span className="text-muted-foreground">Treinadores: </span>
          {owners.map((t) => t.name).join(", ")}
        </div>
      )}
    </Modal>
  );
}

/** Altura, peso, habilidades e descrição vindos da PokéAPI (só para os 151 originais). */
function PokeApiSection({ id }: { id: number }) {
  const extra = usePokeApi(id);

  return (
    <section className="border-t border-border px-5 py-4 text-sm sm:px-6">
      <h3 className="mb-2 text-xs font-bold uppercase tracking-wide text-muted-foreground">Mais informações (PokéAPI)</h3>
      {extra.status === "loading" && <p className="text-muted-foreground">Carregando…</p>}
      {extra.status === "error" && <p className="text-muted-foreground">Não foi possível carregar dados extras agora.</p>}
      {extra.status === "success" && (
        <div className="space-y-3">
          {extra.data.description && <p className="italic">“{extra.data.description}”</p>}
          <dl className="grid grid-cols-3 gap-2 text-center">
            <div className="rounded-lg bg-muted p-2">
              <dt className="text-[10px] text-muted-foreground">Altura</dt>
              <dd className="font-bold">{extra.data.height} m</dd>
            </div>
            <div className="rounded-lg bg-muted p-2">
              <dt className="text-[10px] text-muted-foreground">Peso</dt>
              <dd className="font-bold">{extra.data.weight} kg</dd>
            </div>
            <div className="rounded-lg bg-muted p-2">
              <dt className="text-[10px] text-muted-foreground">Habilidades</dt>
              <dd className="text-xs font-bold capitalize">{extra.data.abilities.join(", ")}</dd>
            </div>
          </dl>
        </div>
      )}
    </section>
  );
}
