import { useContext } from "react";
import { ToastContext } from "../context/toast-context";

export function useToast() {
  const notify = useContext(ToastContext);
  if (!notify) throw new Error("useToast precisa estar dentro de <ToastProvider>");
  return notify;
}
