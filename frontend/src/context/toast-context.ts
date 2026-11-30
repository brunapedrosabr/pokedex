import { createContext } from "react";

export type ToastKind = "success" | "error";

/** Mostra uma mensagem rápida no canto da tela (ex.: "Pikachu cadastrado!"). */
export const ToastContext = createContext<((message: string, kind?: ToastKind) => void) | null>(null);
