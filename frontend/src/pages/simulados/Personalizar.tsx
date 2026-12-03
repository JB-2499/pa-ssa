import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { carregarCatalogo } from "../../services/catalogo";
import {
  adicionarQuestaoAoSimulado, criarSimulado, iniciarTentativa,
} from "../../services/estudoService";
import { mensagemDeErro } from "../../services/api";
import { getUsuarioLogado } from "../../services/sessao";
import { useCarregar } from "../../hooks/useCarregar";
import { Campo, Card, Carregando, ErroBox, btnPrimary, inputCls } from "../../components/ui";
import { QUESTOES_POR_AREA, TEMPO_PADRAO_SSA_MIN, embaralhar } from "../../utils";

export default function Personalizar() {
  const navigate = useNavigate();
  const eu = getUsuarioLogado()!;
  const { dados: cat, carregando, erro: erroCat } = useCarregar(() => carregarCatalogo());

  const [f, setF] = useState({ ano: "", serie: "", area: "", disciplina: "" });
  const [nome, setNome] = useState("");
  const [tempo, setTempo] = useState<"padrao" | "custom" | "sem">("padrao");
  const [minutos, setMinutos] = useState(60);
  const [qtd, setQtd] = useState<"padrao" | "custom">("padrao");
  const [numQuestoes, setNumQuestoes] = useState(10);
  const [erro, setErro] = useState<string | null>(null);
  const [criando, setCriando] = useState(false);

  if (carregando) return <Carregando />;
  if (erroCat || !cat) return <ErroBox>{erroCat}</ErroBox>;

  const anos = [...new Set(cat.provas.map((p) => p.ano))].sort((a, b) => b - a);
  const series = [...new Set(cat.questoes.map((q) => q.serie).filter(Boolean))];
  const disciplinas = cat.disciplinas.filter((d) => !f.area || String(d.areaId) === f.area);

  const pool = cat.questoes
    .filter((q) => !f.ano || String(q.ano) === f.ano)
    .filter((q) => !f.serie || q.serie === f.serie)
    .filter((q) => !f.area || String(q.areaId) === f.area)
    .filter((q) => !f.disciplina || String(q.disciplinaId) === f.disciplina);

  function sortear() {
    if (qtd === "custom") return embaralhar(pool).slice(0, Math.max(1, numQuestoes));
    // Padrão SSA: o mesmo número de questões de cada área
    const porArea = new Map<number, typeof pool>();
    for (const q of pool) porArea.set(q.areaId, [...(porArea.get(q.areaId) ?? []), q]);
    return [...porArea.values()].flatMap((qs) => embaralhar(qs).slice(0, QUESTOES_POR_AREA));
  }

  async function criar() {
    setErro(null);
    const escolhidas = sortear();
    if (escolhidas.length === 0) return setErro("Nenhuma questão encontrada com esses filtros.");
    if (tempo === "custom" && minutos < 1) return setErro("Informe um tempo válido (em minutos).");

    const limite = tempo === "padrao" ? TEMPO_PADRAO_SSA_MIN : tempo === "custom" ? minutos : null;
    const agora = new Date().toLocaleString("pt-BR", { day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" });
    setCriando(true);
    try {
      const simulado = await criarSimulado(eu.id, nome.trim() || `Simulado ${agora}`, limite);
      for (let i = 0; i < escolhidas.length; i++) {
        await adicionarQuestaoAoSimulado(simulado.id, escolhidas[i].id, i + 1);
      }
      const tentativa = await iniciarTentativa(eu.id, { simuladoId: simulado.id });
      navigate(`/prova/${tentativa.id}`);
    } catch (e) {
      setErro(mensagemDeErro(e));
      setCriando(false);
    }
  }

  const set = (k: keyof typeof f) => (e: { target: { value: string } }) =>
    setF({ ...f, [k]: e.target.value, ...(k === "area" ? { disciplina: "" } : {}) });

  return (
    <Card className="max-w-2xl space-y-5">
      <h2 className="font-bold">Configurar simulado personalizado</h2>
      {erro && <ErroBox>{erro}</ErroBox>}

      <Campo rotulo="Nome do simulado (opcional)">
        <input className={inputCls} value={nome} maxLength={150} onChange={(e) => setNome(e.target.value)} />
      </Campo>

      <div className="grid gap-3 sm:grid-cols-2">
        <Campo rotulo="Ano">
          <select className={inputCls} value={f.ano} onChange={set("ano")}>
            <option value="">Todos</option>{anos.map((a) => <option key={a}>{a}</option>)}
          </select>
        </Campo>
        <Campo rotulo="Série">
          <select className={inputCls} value={f.serie} onChange={set("serie")}>
            <option value="">Todos</option>{series.map((s) => <option key={s}>{s}</option>)}
          </select>
        </Campo>
        <Campo rotulo="Área de conhecimento">
          <select className={inputCls} value={f.area} onChange={set("area")}>
            <option value="">Todos</option>
            {cat.areas.map((a) => <option key={a.id} value={a.id}>{a.nome}</option>)}
          </select>
        </Campo>
        <Campo rotulo="Disciplina">
          <select className={inputCls} value={f.disciplina} onChange={set("disciplina")}>
            <option value="">Todos</option>
            {disciplinas.map((d) => <option key={d.id} value={d.id}>{d.nome}</option>)}
          </select>
        </Campo>
      </div>

      <fieldset className="space-y-2 text-sm">
        <legend className="mb-1 text-xs font-bold">Tempo</legend>
        <label className="flex items-center gap-2"><input type="radio" checked={tempo === "padrao"} onChange={() => setTempo("padrao")} /> Padrão SSA (4 horas)</label>
        <label className="flex items-center gap-2"><input type="radio" checked={tempo === "custom"} onChange={() => setTempo("custom")} /> Personalizado
          {tempo === "custom" && <input type="number" min={1} className={`${inputCls} w-24`} value={minutos} onChange={(e) => setMinutos(Number(e.target.value))} />}
          {tempo === "custom" && <span className="text-xs text-slate-500">minutos</span>}
        </label>
        <label className="flex items-center gap-2"><input type="radio" checked={tempo === "sem"} onChange={() => setTempo("sem")} /> Sem limite de tempo</label>
      </fieldset>

      <fieldset className="space-y-2 text-sm">
        <legend className="mb-1 text-xs font-bold">Quantidade de questões</legend>
        <label className="flex items-center gap-2"><input type="radio" checked={qtd === "padrao"} onChange={() => setQtd("padrao")} /> Padrão SSA (por área — {QUESTOES_POR_AREA} de cada)</label>
        <label className="flex items-center gap-2"><input type="radio" checked={qtd === "custom"} onChange={() => setQtd("custom")} /> Personalizada
          {qtd === "custom" && <input type="number" min={1} className={`${inputCls} w-24`} value={numQuestoes} onChange={(e) => setNumQuestoes(Number(e.target.value))} />}
        </label>
      </fieldset>

      <p className="text-xs text-slate-400">{pool.length} questão(ões) disponível(is) com esses filtros.</p>
      <button className={`${btnPrimary} w-full`} onClick={criar} disabled={criando}>
        {criando ? "Criando simulado..." : "Criar Simulado"}
      </button>
    </Card>
  );
}
