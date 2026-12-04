import { apiFetch } from "./api";
import { getToken } from "./sessao";
import { ROTULO_SERIE } from "../utils";
import type { Area, Disciplina, Topico, Prova, QuestaoAPI, Alternativa } from "../types/api";


export interface QuestaoView {
  id: number; numero: number; enunciado: string; letraCorreta: string;
  imagemUrl: string | null; alternativas: Alternativa[];
  provaId: number; ano: number; serie: string;
  topicoId: number; topicoNome: string;
  disciplinaId: number; disciplinaNome: string;
  areaId: number; areaNome: string;
}

export interface Catalogo {
  areas: Area[]; disciplinas: Disciplina[]; topicos: Topico[]; provas: Prova[];
  questoes: QuestaoView[];
  questaoPorId: Map<number, QuestaoView>;
  provaPorId: Map<number, Prova>;
  areaPorId: Map<number, Area>;
}

let cache: { token: string | null; promessa: Promise<Catalogo> } | null = null;

export function carregarCatalogo(forcar = false): Promise<Catalogo> {
  const token = getToken();
  if (!forcar && cache && cache.token === token) return cache.promessa;
  const promessa = montar();
  cache = { token, promessa };
  promessa.catch(() => { cache = null; });
  return promessa;
}

async function montar(): Promise<Catalogo> {
  const [areas, disciplinas, topicos, provas, questoesApi] = await Promise.all([
    apiFetch<Area[]>("/api/areas"),
    apiFetch<Disciplina[]>("/api/disciplinas"),
    apiFetch<Topico[]>("/api/topicos"),
    apiFetch<Prova[]>("/api/provas"),
    apiFetch<QuestaoAPI[]>("/api/questoes"),
  ]);

  const areaPorId = new Map(areas.map((a) => [a.id, a]));
  const discPorId = new Map(disciplinas.map((d) => [d.id, d]));
  const topPorId = new Map(topicos.map((t) => [t.id, t]));
  const provaPorId = new Map(provas.map((p) => [p.id, p]));

  const questoes: QuestaoView[] = questoesApi.map((q) => {
    const topico = topPorId.get(q.topicoId);
    const disc = topico ? discPorId.get(topico.disciplinaId) : undefined;
    const area = disc ? areaPorId.get(disc.areaId) : undefined;
    const prova = provaPorId.get(q.provaId);
    return {
      id: q.id, numero: q.numero, enunciado: q.enunciado, letraCorreta: q.letraCorreta,
      imagemUrl: q.imagemUrl,
      alternativas: [...q.alternativas].sort((a, b) => a.letra.localeCompare(b.letra)),
      provaId: q.provaId, ano: prova?.ano ?? 0, serie: prova ? ROTULO_SERIE[prova.serie] : "",
      topicoId: q.topicoId, topicoNome: topico?.nome ?? "",
      disciplinaId: disc?.id ?? 0, disciplinaNome: disc?.nome ?? "",
      areaId: area?.id ?? 0, areaNome: area?.nome ?? "",
    };
  });

  return {
    areas, disciplinas, topicos, provas, questoes, areaPorId, provaPorId,
    questaoPorId: new Map(questoes.map((q) => [q.id, q])),
  };
}
