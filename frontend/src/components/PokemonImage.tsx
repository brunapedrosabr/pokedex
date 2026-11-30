import { useState } from "react";
import { PLACEHOLDER_IMAGE, imageOf, type Pokemon } from "../lib/pokedex";

type Props = {
  pokemon: Pokemon;
  className?: string;
  alt?: string;
  lazy?: boolean;
};

/** Imagem do Pokémon; se a URL não tiver imagem (ou falhar), mostra uma Pokébola. */
export function PokemonImage({ pokemon, className = "", alt, lazy = true }: Props) {
  const src = imageOf(pokemon);
  const [failedSrc, setFailedSrc] = useState<string | null>(null);

  return (
    <img
      src={failedSrc === src ? PLACEHOLDER_IMAGE : src}
      alt={alt ?? pokemon.name}
      loading={lazy ? "lazy" : undefined}
      onError={() => setFailedSrc(src)}
      className={className}
    />
  );
}
