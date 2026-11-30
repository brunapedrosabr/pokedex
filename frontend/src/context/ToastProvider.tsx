import { useCallback, useEffect, useState, type ReactNode } from "react";
import { ToastContext, type ToastKind } from "./toast-context";

type Toast = { id: number; message: string; kind: ToastKind };

export function ToastProvider({ children }: { children: ReactNode }) {
  const [toast, setToast] = useState<Toast | null>(null);

  const notify = useCallback((message: string, kind: ToastKind = "success") => {
    setToast({ id: Date.now(), message, kind });
  }, []);

  // Some sozinho depois de 3,5 segundos.
  useEffect(() => {
    if (!toast) return;
    const timer = setTimeout(() => setToast(null), 3500);
    return () => clearTimeout(timer);
  }, [toast]);

  return (
    <ToastContext.Provider value={notify}>
      {children}
      <div aria-live="polite" className="pointer-events-none fixed inset-x-3 top-20 z-[60] flex justify-center sm:justify-end">
        {toast && (
          <p
            key={toast.id}
            role={toast.kind === "error" ? "alert" : "status"}
            className={`pointer-events-auto rounded-2xl border px-4 py-3 text-sm font-bold shadow-glow ${
              toast.kind === "error"
                ? "border-destructive bg-card text-foreground"
                : "border-accent bg-accent text-accent-foreground"
            }`}
          >
            <span aria-hidden="true">{toast.kind === "error" ? "⚠️ " : "✓ "}</span>
            <span>{toast.message}</span>
          </p>
        )}
      </div>
    </ToastContext.Provider>
  );
}
