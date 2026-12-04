import type { ReactNode } from "react";

export const inputCls =
  "w-full rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm outline-none focus:border-brand focus:ring-2 focus:ring-brand/20 disabled:bg-slate-50 disabled:text-slate-400";
export const btnPrimary =
  "rounded-lg bg-brand px-4 py-2 text-sm font-semibold text-white hover:bg-brand-dark disabled:cursor-not-allowed disabled:opacity-60";
export const btnOutline =
  "rounded-lg border border-brand px-4 py-2 text-sm font-semibold text-brand hover:bg-brand-soft disabled:cursor-not-allowed disabled:opacity-60";
export const btnDanger =
  "rounded-lg bg-red-600 px-4 py-2 text-sm font-semibold text-white hover:bg-red-700 disabled:cursor-not-allowed disabled:opacity-60";
export const btnGhost =
  "rounded-lg px-4 py-2 text-sm font-medium text-slate-600 hover:bg-slate-100";

export function Card({ children, className = "" }: { children: ReactNode; className?: string }) {
  return (
    <div className={`rounded-xl border border-slate-100 bg-white p-5 shadow-sm ${className}`}>
      {children}
    </div>
  );
}

const tons = {
  roxo: "bg-violet-100 text-violet-700",
  rosa: "bg-fuchsia-100 text-fuchsia-700",
  verde: "bg-green-100 text-green-700",
  azul: "bg-sky-100 text-sky-700",
  cinza: "bg-slate-100 text-slate-600",
  vermelho: "bg-red-100 text-red-700",
};

export function Badge({ children, tom = "cinza" }: { children: ReactNode; tom?: keyof typeof tons }) {
  return (
    <span className={`rounded-md px-2 py-0.5 text-xs font-medium ${tons[tom]}`}>{children}</span>
  );
}

export function ErroBox({ children }: { children: ReactNode }) {
  return (
    <p className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
      ✕ {children}
    </p>
  );
}

export function SucessoBox({ children }: { children: ReactNode }) {
  return (
    <p className="rounded-lg border border-green-200 bg-green-50 px-3 py-2 text-sm text-green-700">
      ✓ {children}
    </p>
  );
}

export function Carregando({ texto = "Carregando..." }: { texto?: string }) {
  return <p className="py-10 text-center text-sm text-slate-500">{texto}</p>;
}

export function TituloPagina({ titulo, subtitulo }: { titulo: string; subtitulo?: string }) {
  return (
    <div className="mb-5">
      <h1 className="text-2xl font-bold text-slate-900">{titulo}</h1>
      {subtitulo && <p className="mt-1 text-sm text-slate-500">{subtitulo}</p>}
    </div>
  );
}

export function Campo({
  rotulo, erro, dica, children,
}: { rotulo: string; erro?: string; dica?: string; children: ReactNode }) {
  return (
    <label className="block space-y-1">
      <span className="text-xs font-semibold text-slate-700">{rotulo}</span>
      {children}
      {erro ? <span className="block text-xs text-red-600">{erro}</span>
        : dica ? <span className="block text-xs text-slate-400">{dica}</span> : null}
    </label>
  );
}

export function Modal({
  titulo, onClose, children,
}: { titulo: string; onClose: () => void; children: ReactNode }) {
  return (
    <div className="fixed inset-0 z-50 grid place-items-center bg-slate-900/40 p-4" onClick={onClose}>
      <div
        className="max-h-[90vh] w-full max-w-lg overflow-y-auto rounded-xl bg-white p-6 shadow-xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="mb-4 flex items-start justify-between gap-4">
          <h2 className="text-lg font-bold text-slate-900">{titulo}</h2>
          <button onClick={onClose} className="text-slate-400 hover:text-slate-700" aria-label="Fechar">
            ×
          </button>
        </div>
        {children}
      </div>
    </div>
  );
}

export function corDaTaxa(taxa: number) {
  return taxa >= 70 ? "#16a34a" : taxa >= 55 ? "#ea7a0b" : "#dc2626";
}

export function BarraTaxa({ taxa }: { taxa: number }) {
  return (
    <div className="h-2 w-full overflow-hidden rounded-full bg-slate-100">
      <div className="h-full rounded-full" style={{ width: `${taxa}%`, background: corDaTaxa(taxa) }} />
    </div>
  );
}

export function Logo({ grande = false }: { grande?: boolean }) {
  return (
    <span className="inline-flex items-center gap-2 font-bold text-brand">
      <span className={`grid place-items-center rounded-md bg-brand text-white ${grande ? "h-9 w-9 text-sm" : "h-7 w-7 text-xs"}`}>
        PA
      </span>
      <span className={grande ? "text-lg" : "text-base"}>PA-SSA</span>
    </span>
  );
}
