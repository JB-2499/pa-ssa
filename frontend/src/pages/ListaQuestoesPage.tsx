import { useMemo, useState } from "react";
import { carregarCatalogo, type QuestaoView } from "../services/catalogo";
import { listarRespostas } from "../services/estudoService";
import { getUsuarioLogado } from "../services/sessao";
import { useCarregar } from "../hooks/useCarregar";
import QuestaoModal from "../components/QuestaoModal";
import { Badge, Card, Carregando, ErroBox, TituloPagina, btnPrimary, inputCls } from "../components/ui";
import type { Resposta } from "../types/api";

const FILTROS_VAZIOS = { ano: "", serie: "", area: "", disciplina: "", resp: "" };

export default function ListaQuestoesPage() {
  const eu = getUsuarioLogado()!;
  const { dados, setDados, carregando, erro } = useCarregar(async () => {
    const [cat, respostas] = await Promise.all([carregarCatalogo(), listarRespostas(eu.id)]);
    return { cat, respostas };
  });
  const [filtro, setFiltro] = useState(FILTROS_VAZIOS);
  const [aberta, setAberta] = useState<QuestaoView | null>(null);

  const ultima = useMemo(() => {
    const m = new Map<number, Resposta>();
    for (const r of dados?.respostas ?? []) if (!m.has(r.questaoId)) m.set(r.questaoId, r);
    return m;
  }, [dados]);

  if (carregando) return <Carregando />;
  if (erro || !dados) return <ErroBox>{erro}</ErroBox>;
  const { cat } = dados;

  const anos = [...new Set(cat.provas.map((p) => p.ano))].sort((a, b) => b - a);
  const series = [...new Set(cat.questoes.map((q) => q.serie).filter(Boolean))];
  const disciplinas = cat.disciplinas.filter((d) => !filtro.area || String(d.areaId) === filtro.area);

  const lista = cat.questoes
    .filter((q) => !filtro.ano || String(q.ano) === filtro.ano)
    .filter((q) => !filtro.serie || q.serie === filtro.serie)
    .filter((q) => !filtro.area || String(q.areaId) === filtro.area)
    .filter((q) => !filtro.disciplina || String(q.disciplinaId) === filtro.disciplina)
    .filter((q) => {
      const r = ultima.get(q.id);
      if (filtro.resp === "respondidas") return !!r;
      if (filtro.resp === "nao") return !r;
      if (filtro.resp === "acertei") return !!r && r.letraMarcada === q.letraCorreta;
      if (filtro.resp === "errei") return !!r && r.letraMarcada !== q.letraCorreta;
      return true;
    })
    .sort((a, b) => b.ano - a.ano || a.numero - b.numero);

  const set = (k: keyof typeof filtro) => (e: { target: { value: string } }) =>
    setFiltro({ ...filtro, [k]: e.target.value, ...(k === "area" ? { disciplina: "" } : {}) });

  return (
    <div>
      <TituloPagina titulo="Lista de Questões" subtitulo="Questões de edições anteriores do SSA organizadas por área e disciplina" />

      <Card className="mb-4">
        <p className="mb-3 text-xs font-bold tracking-wide text-slate-500">FILTROS</p>
        <div className="grid gap-3 sm:grid-cols-3">
          <select className={inputCls} value={filtro.ano} onChange={set("ano")}>
            <option value="">Todos os anos</option>
            {anos.map((a) => <option key={a}>{a}</option>)}
          </select>
          <select className={inputCls} value={filtro.serie} onChange={set("serie")}>
            <option value="">Todas as séries</option>
            {series.map((s) => <option key={s}>{s}</option>)}
          </select>
          <select className={inputCls} value={filtro.area} onChange={set("area")}>
            <option value="">Todas as áreas</option>
            {cat.areas.map((a) => <option key={a.id} value={a.id}>{a.nome}</option>)}
          </select>
          <select className={inputCls} value={filtro.disciplina} onChange={set("disciplina")}>
            <option value="">Todas as disciplinas</option>
            {disciplinas.map((d) => <option key={d.id} value={d.id}>{d.nome}</option>)}
          </select>
          <select className={inputCls} value={filtro.resp} onChange={set("resp")}>
            <option value="">Todas</option>
            <option value="respondidas">Respondidas</option>
            <option value="nao">Não respondidas</option>
            <option value="acertei">Acertei</option>
            <option value="errei">Errei</option>
          </select>
        </div>
        <div className="mt-3 flex items-center justify-between text-xs text-slate-500">
          <span><b>{lista.length}</b> questão(ões) encontrada(s)</span>
          <button className="text-brand" onClick={() => setFiltro(FILTROS_VAZIOS)}>Limpar filtros</button>
        </div>
      </Card>

      {lista.length === 0 ? (
        <Card><p className="text-center text-sm text-slate-400">Nenhuma questão encontrada.</p></Card>
      ) : (
        <div className="space-y-3">
          {lista.map((q) => {
            const r = ultima.get(q.id);
            return (
              <Card key={q.id} className="flex items-start justify-between gap-4">
                <div className="min-w-0 space-y-2">
                  <div className="flex flex-wrap gap-1.5">
                    <Badge tom="roxo">{q.ano}</Badge>
                    <Badge>{q.serie}</Badge>
                    <Badge tom="rosa">{q.disciplinaNome}</Badge>
                    <Badge tom="azul">{q.topicoNome}</Badge>
                    {r && (r.letraMarcada === q.letraCorreta
                      ? <Badge tom="verde">✓ Correto</Badge>
                      : <Badge tom="vermelho">✕ Errado</Badge>)}
                  </div>
                  <p className="line-clamp-2 text-sm text-slate-700">{q.enunciado}</p>
                </div>
                <button className={`${btnPrimary} shrink-0`} onClick={() => setAberta(q)}>
                  Responder questão
                </button>
              </Card>
            );
          })}
        </div>
      )}

      {aberta && (
        <QuestaoModal
          questao={aberta}
          onClose={() => setAberta(null)}
          onRespondida={(r) => setDados({ cat, respostas: [r, ...dados.respostas] })}
        />
      )}
    </div>
  );
}
