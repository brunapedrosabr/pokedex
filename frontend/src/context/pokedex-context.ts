import { createContext } from "react";

export type Theme = "dark" | "light";

/** Preferências do usuário salvas no navegador: favoritos, comparação e tema. */
export type PokedexStore = {
  favorites: number[];
  isFavorite: (id: number) => boolean;
  toggleFavorite: (id: number) => void;
  compare: number[];
  toggleCompare: (id: number) => void;
  clearCompare: () => void;
  /** Tira o Pokémon dos favoritos e da comparação (usado quando ele é excluído). */
  forget: (id: number) => void;
  theme: Theme;
  toggleTheme: () => void;
};

export const PokedexContext = createContext<PokedexStore | null>(null);
