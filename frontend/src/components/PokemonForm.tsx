import { useState, type FormEvent } from "react";
import { usePokedexData } from "../hooks/usePokedexData";
import { useToast } from "../hooks/useToast";
import { ApiError, type PokemonInput } from "../lib/api";
import { STAT_LABELS, formatId, typeClass, type Pokemon, type Stats } from "../lib/pokedex";
import { PokemonImage } from "./PokemonImage";

type Props = {
  /** Sem Pokémon = cadastro; com Pokémon = edição. */
  initial?: Pokemon;
  onCancel: () => void;
  onSaved: (pokemon: Pokemon) => void;
};

const MAX_TYPES = 2;
const DEFAULT_STATS: Stats = { hp: 50, attack: 50, defense: 50, specialAttack: 50, specialDefense: 50, speed: 50 };

/** Formulário de cadastro e edição. Envia para a API (POST ou PUT) e mostra os erros de validação. */
export function PokemonForm({ initial, onCancel, onSaved }: Props) {
  const { types, createPokemon, updatePokemon } = usePokedexData();
  const notify = useToast();
  const editing = initial !== undefined;

  const [name, setName] = useState(initial?.name ?? "");
  const [selectedTypes, setSelectedTypes] = useState<string[]>(initial?.types ?? []);
  const [stats, setStats] = useState<Record<keyof Stats, string>>(() => {
    const base = initial?.stats ?? DEFAULT_STATS;
    return Object.fromEntries(STAT_LABELS.map(({ key }) => [key, String(base[key])])) as Record<keyof Stats, string>;
  });
  const [imageUrl, setImageUrl] = useState(initial?.imageUrl ?? "");
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});

  const choosable = types.filter((t) => t.name !== "Typeless");

  // Ao corrigir um campo, a mensagem de erro dele some.
  const clearError = (key: string) =>
    setFieldErrors((errors) => {
      if (!(key in errors)) return errors;
      const rest = { ...errors };
      delete rest[key];
      return rest;
    });

  const toggleType = (type: string) => {
    clearError("types");
    setSelectedTypes((current) =>
      current.includes(type)
        ? current.filter((t) => t !== type)
        : current.length >= MAX_TYPES
          ? current
          : [...current, type],
    );
  };

  // Prévia da imagem com os dados que estão no formulário.
  const preview: Pokemon = {
    id: initial?.id ?? 0,
    name: name || "Novo Pokémon",
    types: selectedTypes,
    stats: DEFAULT_STATS,
    imageUrl: /^https?:\/\//.test(imageUrl.trim()) ? imageUrl.trim() : editing ? initial?.imageUrl : null,
  };

  function validate(): Record<string, string> {
    const errors: Record<string, string> = {};
    if (!name.trim()) errors.name = "Informe o nome";
    for (const { key } of STAT_LABELS) {
      const value = Number(stats[key]);
      if (!Number.isInteger(value) || value < 1 || value > 255) errors[`stats.${key}`] = "Entre 1 e 255";
    }
    const url = imageUrl.trim();
    if (url && !/^https?:\/\//.test(url)) errors.imageUrl = "A URL deve começar com http:// ou https://";
    return errors;
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    const errors = validate();
    setFieldErrors(errors);
    setError(null);
    if (Object.keys(errors).length > 0) return;

    const input: PokemonInput = {
      name: name.trim(),
      types: selectedTypes,
      stats: Object.fromEntries(STAT_LABELS.map(({ key }) => [key, Number(stats[key])])) as Stats,
      imageUrl: imageUrl.trim() || undefined,
    };

    setSaving(true);
    try {
      const saved = editing ? await updatePokemon(initial.id, input) : await createPokemon(input);
      notify(editing ? `${saved.name} atualizado!` : `${saved.name} cadastrado com o número ${formatId(saved.id)}!`);
      onSaved(saved);
    } catch (err) {
      if (err instanceof ApiError) {
        setError(err.message);
        setFieldErrors(err.fields);
      } else {
        setError("Não foi possível salvar. Tente de novo.");
      }
    } finally {
      setSaving(false);
    }
  }

  const input =
    "w-full rounded-xl border-2 border-border bg-background/40 px-3 py-2 outline-none transition placeholder:text-muted-foreground focus:border-ring";
  const fieldError = (key: string) =>
    fieldErrors[key] ? <span className="mt-1 block text-xs text-primary">{fieldErrors[key]}</span> : null;

  return (
    <form onSubmit={handleSubmit} noValidate className="space-y-5 p-5 sm:p-6">
      <div className="flex items-center gap-4 pr-10">
        <PokemonImage pokemon={preview} lazy={false} alt="" className="h-20 w-20 shrink-0 object-contain" />
        <div>
          <h2 className="text-2xl font-bold">{editing ? `Editar ${initial.name}` : "Novo Pokémon"}</h2>
          <p className="text-sm text-muted-foreground">
            {editing ? `Número ${formatId(initial.id)}` : "O número é gerado automaticamente pela API."}
          </p>
        </div>
      </div>

      {error && (
        <p role="alert" className="rounded-2xl border border-destructive p-3 text-sm">
          {error}
        </p>
      )}

      <label className="block space-y-1">
        <span className="text-sm font-bold">Nome</span>
        <input
          value={name}
          onChange={(e) => {
            setName(e.target.value);
            clearError("name");
          }}
          maxLength={30}
          className={input}
        />
        {fieldError("name")}
      </label>

      <fieldset className="space-y-2">
        <legend className="text-sm font-bold">
          Tipos <span className="font-normal text-muted-foreground">(até {MAX_TYPES})</span>
        </legend>
        <div className="flex flex-wrap gap-2">
          {choosable.map((t) => {
            const on = selectedTypes.includes(t.name);
            const blocked = !on && selectedTypes.length >= MAX_TYPES;
            return (
              <button
                key={t.id}
                type="button"
                onClick={() => toggleType(t.name)}
                disabled={blocked}
                aria-pressed={on}
                className={`${typeClass(t.name)} rounded-full border border-type px-3 py-1 text-xs font-bold uppercase tracking-wide transition disabled:cursor-not-allowed disabled:opacity-30 ${
                  on ? "bg-type text-background" : "text-type hover:bg-type hover:text-background"
                }`}
              >
                {t.name}
              </button>
            );
          })}
        </div>
        {fieldError("types")}
      </fieldset>

      <fieldset>
        <legend className="mb-2 text-sm font-bold">
          Atributos <span className="font-normal text-muted-foreground">(1 a 255)</span>
        </legend>
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
          {STAT_LABELS.map(({ key, label }) => (
            <label key={key} className="block space-y-1">
              <span className="text-xs text-muted-foreground">{label}</span>
              <input
                type="number"
                inputMode="numeric"
                min={1}
                max={255}
                value={stats[key]}
                onChange={(e) => {
                  setStats((s) => ({ ...s, [key]: e.target.value }));
                  clearError(`stats.${key}`);
                }}
                className={input}
              />
              {fieldError(`stats.${key}`)}
            </label>
          ))}
        </div>
      </fieldset>

      <label className="block space-y-1">
        <span className="text-sm font-bold">
          URL da imagem <span className="font-normal text-muted-foreground">(opcional)</span>
        </span>
        <input
          type="url"
          value={imageUrl}
          onChange={(e) => {
            setImageUrl(e.target.value);
            clearError("imageUrl");
          }}
          placeholder={editing && initial.id <= 151 ? "Vazio = arte oficial" : "https://…"}
          className={input}
        />
        {fieldError("imageUrl")}
      </label>

      <div className="flex flex-wrap justify-end gap-2 border-t border-border pt-4">
        <button type="button" onClick={onCancel} className="rounded-full border border-border px-5 py-2 text-sm hover:border-ring">
          Cancelar
        </button>
        <button
          type="submit"
          disabled={saving}
          className="rounded-full bg-gradient-dex px-5 py-2 text-sm font-bold text-dex-foreground shadow-glow transition hover:brightness-110 disabled:opacity-50"
        >
          {saving ? "Salvando…" : editing ? "Salvar alterações" : "Cadastrar"}
        </button>
      </div>
    </form>
  );
}
