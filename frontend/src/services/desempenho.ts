import type { Resposta } from "../types/api";
import type { Catalogo } from "./catalogo";

export interface ItemTaxa { nome: string; acertos: number; erros: number; total: number; taxa: number }
export interface PontoSemana { semana: string; taxa: number | null }

export interface Desempenho {
  total: number; acertos: number; erros: number; taxa: number;
  porArea: ItemTaxa[]; porDisciplina: ItemTaxa[]; porTopico: ItemTaxa[];
  semanal: PontoSemana[];
  pontosFortes: ItemTaxa[]; paraMelhorar: ItemTaxa[];
  desempenhoGlobal: number;
}

const pct = (a: number, t: number) => (t === 0 ? 0 : Math.round((a / t) * 100));

function agrupar(chaves: Map<string, { acertos: number; erros: number }>): ItemTaxa[] {
  return [...chaves.entries()].map(([nome, v]) => {
    const total = v.acertos + v.erros;
    return { nome, acertos: v.acertos, erros: v.erros, total, taxa: pct(v.acertos, total) };
  });
}


export function calcularDesempenho(respostas: Resposta[], cat: Catalogo): Desempenho {
  const area = new Map<string, { acertos: number; erros: number }>();
  const disc = new Map<string, { acertos: number; erros: number }>();
  const top = new Map<string, { acertos: number; erros: number }>();
  const marcar = (m: Map<string, { acertos: number; erros: number }>, k: string, ok: boolean) => {
    if (!k) return;
    const v = m.get(k) ?? { acertos: 0, erros: 0 };
    if (ok) v.acertos++; else v.erros++;
    m.set(k, v);
  };

  let acertos = 0;
  let erros = 0;
  const agora = Date.now();
  const SEMANA = 7 * 24 * 3600 * 1000;
  const semanas = Array.from({ length: 8 }, () => ({ acertos: 0, total: 0 }));

  for (const r of respostas) {
    const q = cat.questaoPorId.get(r.questaoId);
    if (!q) continue;
    const ok = r.letraMarcada === q.letraCorreta;
    if (ok) acertos++; else erros++;
    marcar(area, q.areaNome, ok);
    marcar(disc, q.disciplinaNome, ok);
    marcar(top, q.topicoNome, ok);

    const idade = Math.floor((agora - new Date(r.respondidaEm).getTime()) / SEMANA);
    if (idade >= 0 && idade < 8) {
      const s = semanas[7 - idade];
      s.total++;
      if (ok) s.acertos++;
    }
  }

  const total = acertos + erros;
  const porArea = agrupar(area);
  const porDisciplina = agrupar(disc).sort((a, b) => b.taxa - a.taxa);
  const porTopico = agrupar(top);

  return {
    total, acertos, erros, taxa: pct(acertos, total),
    porArea, porDisciplina, porTopico,
    semanal: semanas.map((s, i) => ({
      semana: `S${i + 1}`, taxa: s.total === 0 ? null : pct(s.acertos, s.total),
    })),
    pontosFortes: porTopico.filter((t) => t.taxa >= 70).sort((a, b) => b.taxa - a.taxa).slice(0, 3),
    paraMelhorar: porTopico.filter((t) => t.taxa < 60).sort((a, b) => a.taxa - b.taxa).slice(0, 3),
    desempenhoGlobal: porArea.length
      ? Math.round(porArea.reduce((s, a) => s + a.taxa, 0) / porArea.length)
      : 0,
  };
}
