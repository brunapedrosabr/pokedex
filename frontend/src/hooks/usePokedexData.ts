import { useContext } from "react";
import { DataContext } from "../context/data-context";

export function usePokedexData() {
  const ctx = useContext(DataContext);
  if (!ctx) throw new Error("usePokedexData precisa estar dentro de <DataProvider>");
  return ctx;
}
