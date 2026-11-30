import { useEffect, type ReactNode } from "react";

type Props = {
  label: string;
  onClose: () => void;
  children: ReactNode;
  className?: string;
};

/** Janela sobre a página: fecha com Esc ou clicando fora, e trava a rolagem do fundo. */
export function Modal({ label, onClose, children, className = "" }: Props) {
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === "Escape") onClose();
    };
    window.addEventListener("keydown", onKey);
    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    return () => {
      window.removeEventListener("keydown", onKey);
      document.body.style.overflow = previousOverflow;
    };
  }, [onClose]);

  return (
    <div
      className="fixed inset-0 z-50 flex items-end justify-center bg-background/80 backdrop-blur-sm sm:items-center sm:p-4"
      onClick={onClose}
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-label={label}
        onClick={(e) => e.stopPropagation()}
        className={`relative max-h-[92vh] w-full max-w-2xl overflow-y-auto rounded-t-3xl border-2 bg-card shadow-glow sm:rounded-3xl ${className}`}
      >
        <button
          onClick={onClose}
          aria-label="Fechar"
          className="absolute right-4 top-4 z-10 h-9 w-9 rounded-full bg-background/60 text-lg font-bold hover:bg-background"
        >
          ×
        </button>
        {children}
      </div>
    </div>
  );
}
