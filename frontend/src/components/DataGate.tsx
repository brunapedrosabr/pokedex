import type { ReactNode } from "react";
import { usePokedexData } from "../hooks/usePokedexData";

/** Mostra "carregando" ou o erro da API; quando os dados chegam, mostra o conteúdo da página. */
export function DataGate({ children }: { children: ReactNode }) {
  const { status, error, reload } = usePokedexData();

  if (status === "loading") {
    return (
      <div role="status" className="flex flex-col items-center gap-4 py-24 text-center">
        <span className="h-12 w-12 animate-spin rounded-full border-4 border-border border-t-primary" />
        <p className="text-muted-foreground">Carregando a Pokédex…</p>
      </div>
    );
  }

  if (status === "error") {
    return (
      <div role="alert" className="mx-auto my-10 max-w-lg rounded-3xl border-2 border-destructive bg-card p-6 text-center">
        <p className="font-display text-sm leading-relaxed text-primary">Sem conexão com a API</p>
        <p className="mt-4">{error}</p>
        <p className="mt-2 text-sm text-muted-foreground">
          Confira se o backend (Spring Boot) está rodando e se o MongoDB está configurado. Veja o README.
        </p>
        <button onClick={reload} className="mt-6 rounded-full bg-primary px-5 py-2 font-bold text-primary-foreground">
          Tentar de novo
        </button>
      </div>
    );
  }

  return <>{children}</>;
}
