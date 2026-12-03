import type { QuestaoView } from "../services/catalogo";

interface Props {
  questao: QuestaoView;
  marcada: string | null;
  onMarcar?: (letra: string) => void;
  revelar?: boolean;
  desabilitado?: boolean;
}

export default function Alternativas({ questao, marcada, onMarcar, revelar, desabilitado }: Props) {
  return (
    <div className="space-y-2">
      {questao.alternativas.map((a) => {
        const escolhida = marcada === a.letra;
        const correta = revelar && a.letra === questao.letraCorreta;
        const errada = revelar && escolhida && a.letra !== questao.letraCorreta;
        const cor = correta
          ? "border-green-500 bg-green-50"
          : errada
            ? "border-red-500 bg-red-50"
            : escolhida
              ? "border-brand bg-brand-soft"
              : "border-slate-200 hover:border-slate-300";
        return (
          <button
            key={a.id} type="button" disabled={desabilitado}
            onClick={() => onMarcar?.(a.letra)}
            className={`flex w-full items-start gap-3 rounded-lg border px-3 py-2 text-left text-sm ${cor}`}
          >
            <span className="font-bold text-slate-700">{a.letra})</span>
            <span className="flex-1 text-slate-700">{a.texto}</span>
            {correta && <span className="text-green-600">✓</span>}
            {errada && <span className="text-red-600">✕</span>}
          </button>
        );
      })}
    </div>
  );
}
