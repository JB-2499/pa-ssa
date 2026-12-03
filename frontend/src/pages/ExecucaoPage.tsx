import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { carregarCatalogo, type QuestaoView } from "../services/catalogo";
import {
  buscarSimulado, buscarTentativa, finalizarTentativa, listarQuestoesDoSimulado,
  listarRespostasDaTentativa, registrarAtividade, responder,
} from "../services/estudoService";
import { mensagemDeErro } from "../services/api";
import { getUsuarioLogado } from "../services/sessao";
import { useCarregar } from "../hooks/useCarregar";
import Alternativas from "../components/Alternativas";
import {
  Badge, Card, Carregando, ErroBox, btnGhost, btnOutline, btnPrimary,
} from "../components/ui";
import { ROTULO_SERIE, formatarTempo } from "../utils";
import type { Resposta, Tentativa } from "../types/api";

interface Dados {
  tentativa: Tentativa; titulo: string; limiteMin: number | null;
  questoes: QuestaoView[]; respostas: Resposta[];
}

export default function ExecucaoPage() {
  const { tentativaId } = useParams();
  const id = Number(tentativaId);
  const navigate = useNavigate();
  const eu = getUsuarioLogado()!;

  const { dados, setDados, carregando, erro } = useCarregar<Dados>(async () => {
    const cat = await carregarCatalogo();
    const tentativa = await buscarTentativa(id);
    let titulo = "";
    let limiteMin: number | null = null;
    let questoes: QuestaoView[] = [];

    if (tentativa.simuladoId) {
      const [sim, sqs] = await Promise.all([
        buscarSimulado(tentativa.simuladoId), listarQuestoesDoSimulado(tentativa.simuladoId),
      ]);
      titulo = sim.nome;
      limiteMin = sim.tempoLimiteMinutos;
      questoes = [...sqs].sort((a, b) => a.ordem - b.ordem)
        .map((sq) => cat.questaoPorId.get(sq.questaoId))
        .filter((q): q is QuestaoView => !!q);
    } else {
      const prova = cat.provaPorId.get(tentativa.provaId!);
      titulo = prova ? `SSA ${prova.ano} — ${ROTULO_SERIE[prova.serie]}` : "Prova";
      limiteMin = prova?.tempoMinutos ?? null;
      questoes = cat.questoes.filter((q) => q.provaId === tentativa.provaId)
        .sort((a, b) => a.numero - b.numero);
    }
    const respostas = await listarRespostasDaTentativa(id);
    return { tentativa, titulo, limiteMin, questoes, respostas };
  }, [id]);

  const [indice, setIndice] = useState(0);
  const [marcada, setMarcada] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);
  const [finalizando, setFinalizando] = useState(false);
  const [erroAcao, setErroAcao] = useState<string | null>(null);
  const [agora, setAgora] = useState(Date.now());

  const finalizada = !!dados?.tentativa.finalizadaEm;
  const fim = dados && dados.limiteMin
    ? new Date(dados.tentativa.iniciadaEm).getTime() + dados.limiteMin * 60000 : null;
  const restante = fim ? (fim - agora) / 1000 : null;


  useEffect(() => {
    if (!dados || finalizada || !fim) return;
    const t = setInterval(() => setAgora(Date.now()), 1000);
    return () => clearInterval(t);
  }, [dados, finalizada, fim]);

  useEffect(() => {
    if (dados && !finalizada && restante !== null && restante <= 0 && !finalizando) {
      void finalizar();
    }
  }, [restante, finalizada]);

  if (carregando) return <Carregando />;
  if (erro || !dados) return <ErroBox>{erro}</ErroBox>;

  const { tentativa, titulo, questoes, respostas } = dados;
  const porQuestao = new Map(respostas.map((r) => [r.questaoId, r]));

  async function finalizar() {
    setFinalizando(true);
    setErroAcao(null);
    try {
      const t = await finalizarTentativa(id);
      await registrarAtividade(eu.id, "SIMULADO", null);
      setDados({ ...dados!, tentativa: t });
    } catch (e) {
      setErroAcao(mensagemDeErro(e));
    } finally {
      setFinalizando(false);
    }
  }

  if (finalizada) {
    const acertos = questoes.filter((q) => porQuestao.get(q.id)?.letraMarcada === q.letraCorreta).length;
    const pct = questoes.length ? Math.round((acertos / questoes.length) * 100) : 0;
    return (
      <div className="space-y-5">
        <div>
          <h1 className="text-2xl font-bold">Resultado — {titulo}</h1>
          <p className="text-sm text-slate-500">Tentativa concluída. Confira o gabarito abaixo.</p>
        </div>
        <div className="grid gap-4 sm:grid-cols-3">
          <Card><div className="text-3xl font-extrabold text-green-600">{acertos}</div><div className="text-xs text-slate-500">Acertos</div></Card>
          <Card><div className="text-3xl font-extrabold text-red-600">{questoes.length - acertos}</div><div className="text-xs text-slate-500">Erros ou em branco</div></Card>
          <Card><div className="text-3xl font-extrabold text-brand">{pct}%</div><div className="text-xs text-slate-500">Aproveitamento</div></Card>
        </div>
        <div className="space-y-3">
          {questoes.map((q, i) => {
            const r = porQuestao.get(q.id);
            return (
              <Card key={q.id} className="space-y-3">
                <div className="flex flex-wrap items-center gap-2">
                  <b className="text-sm">Questão {i + 1}</b>
                  <Badge tom="rosa">{q.disciplinaNome}</Badge>
                  <Badge tom="azul">{q.topicoNome}</Badge>
                  {!r ? <Badge>Em branco</Badge>
                    : r.letraMarcada === q.letraCorreta ? <Badge tom="verde">✓ Correto</Badge>
                    : <Badge tom="vermelho">✕ Errado</Badge>}
                </div>
                <p className="whitespace-pre-line text-sm text-slate-700">{q.enunciado}</p>
                <Alternativas questao={q} marcada={r?.letraMarcada ?? null} revelar desabilitado />
              </Card>
            );
          })}
        </div>
        <div className="flex gap-2">
          <Link to="/simulados" className={btnOutline}>Voltar aos simulados</Link>
          <Link to="/desempenho" className={btnPrimary}>Ver meu desempenho</Link>
        </div>
      </div>
    );
  }

  if (questoes.length === 0) return <ErroBox>Esta prova não possui questões.</ErroBox>;
  const q = questoes[Math.min(indice, questoes.length - 1)];
  const jaRespondida = porQuestao.get(q.id);
  const respondidas = questoes.filter((x) => porQuestao.has(x.id)).length;

  async function confirmar() {
    if (!marcada) return;
    setEnviando(true);
    setErroAcao(null);
    try {
      const r = await responder(eu.id, q.id, marcada, tentativa.id);
      await registrarAtividade(eu.id, "QUESTAO", q.areaId || null);
      setDados({ ...dados!, respostas: [...respostas, r] });
      setMarcada(null);
      if (indice < questoes.length - 1) setIndice(indice + 1);
    } catch (e) {
      setErroAcao(mensagemDeErro(e));
    } finally {
      setEnviando(false);
    }
  }

  function ir(i: number) {
    setIndice(i);
    setMarcada(null);
    setErroAcao(null);
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-xl font-bold">{titulo}</h1>
          <p className="text-xs text-slate-500">{respondidas} de {questoes.length} respondidas</p>
        </div>
        <div className="flex items-center gap-3">
          {restante !== null && (
            <span className={`rounded-lg px-3 py-1.5 font-mono text-sm font-bold ${restante < 300 ? "bg-red-50 text-red-600" : "bg-brand-soft text-brand"}`}>
              ⏱ {formatarTempo(restante)}
            </span>
          )}
          <button className={btnPrimary} disabled={finalizando}
            onClick={() => { if (confirm(`Finalizar agora? ${questoes.length - respondidas} questão(ões) ficarão em branco.`)) void finalizar(); }}>
            {finalizando ? "Finalizando..." : "Finalizar"}
          </button>
        </div>
      </div>

      {erroAcao && <ErroBox>{erroAcao}</ErroBox>}

      <div className="grid gap-4 lg:grid-cols-[1fr_14rem]">
        <Card className="space-y-4">
          <div className="flex flex-wrap items-center gap-2">
            <b>Questão {indice + 1}</b>
            <Badge tom="rosa">{q.disciplinaNome}</Badge>
            <Badge tom="azul">{q.topicoNome}</Badge>
          </div>
          <p className="whitespace-pre-line text-sm text-slate-800">{q.enunciado}</p>
          {q.imagemUrl && <img src={q.imagemUrl} alt="Imagem da questão" className="max-h-64 rounded-lg" />}
          <Alternativas
            questao={q} marcada={jaRespondida?.letraMarcada ?? marcada}
            onMarcar={setMarcada} desabilitado={!!jaRespondida}
          />
          {jaRespondida && (
            <p className="text-xs text-slate-500">✓ Resposta registrada. O gabarito aparece ao finalizar.</p>
          )}
          <div className="flex justify-between">
            <button className={btnGhost} disabled={indice === 0} onClick={() => ir(indice - 1)}>← Anterior</button>
            <div className="flex gap-2">
              {!jaRespondida && (
                <button className={btnPrimary} disabled={!marcada || enviando} onClick={confirmar}>
                  {enviando ? "Enviando..." : "Confirmar resposta"}
                </button>
              )}
              <button className={btnOutline} disabled={indice === questoes.length - 1} onClick={() => ir(indice + 1)}>
                Próxima →
              </button>
            </div>
          </div>
        </Card>

        <Card>
          <p className="mb-2 text-xs font-bold text-slate-500">QUESTÕES</p>
          <div className="grid grid-cols-5 gap-1.5">
            {questoes.map((x, i) => (
              <button key={x.id} onClick={() => ir(i)}
                className={`h-8 rounded-md text-xs font-semibold ${i === indice ? "ring-2 ring-brand" : ""} ${porQuestao.has(x.id) ? "bg-brand text-white" : "bg-slate-100 text-slate-600"}`}>
                {i + 1}
              </button>
            ))}
          </div>
          <button className="mt-4 text-xs text-slate-400 hover:text-slate-700" onClick={() => navigate("/simulados")}>
            Sair (continuar depois)
          </button>
        </Card>
      </div>
    </div>
  );
}
