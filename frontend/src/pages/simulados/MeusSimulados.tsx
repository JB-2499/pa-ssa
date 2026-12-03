import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { carregarCatalogo } from "../../services/catalogo";
import {
  excluirSimulado, iniciarTentativa, listarSimulados, listarTentativas,
} from "../../services/estudoService";
import { mensagemDeErro } from "../../services/api";
import { getUsuarioLogado } from "../../services/sessao";
import { useCarregar } from "../../hooks/useCarregar";
import { Badge, Card, Carregando, ErroBox, btnGhost, btnOutline, btnPrimary } from "../../components/ui";
import { formatarDataHora, ROTULO_SERIE } from "../../utils";

export default function MeusSimulados() {
  const navigate = useNavigate();
  const eu = getUsuarioLogado()!;
  const { dados, carregando, erro, recarregar } = useCarregar(async () => {
    const [cat, simulados, tentativas] = await Promise.all([
      carregarCatalogo(), listarSimulados(eu.id), listarTentativas(eu.id),
    ]);
    return { cat, simulados, tentativas };
  });
  const [erroAcao, setErroAcao] = useState<string | null>(null);

  if (carregando) return <Carregando />;
  if (erro || !dados) return <ErroBox>{erro}</ErroBox>;
  const { cat, simulados, tentativas } = dados;
  const provasFeitas = tentativas.filter((t) => t.provaId !== null);

  async function novaTentativa(simuladoId: number) {
    setErroAcao(null);
    try {
      const t = await iniciarTentativa(eu.id, { simuladoId });
      navigate(`/prova/${t.id}`);
    } catch (e) {
      setErroAcao(mensagemDeErro(e));
    }
  }

  async function excluir(id: number) {
    if (!confirm("Excluir este simulado?")) return;
    setErroAcao(null);
    try {
      await excluirSimulado(id);
      recarregar();
    } catch (e) {
      setErroAcao(mensagemDeErro(e));
    }
  }

  return (
    <div className="space-y-6">
      {erroAcao && <ErroBox>{erroAcao}</ErroBox>}

      <section className="space-y-3">
        <h2 className="font-bold">Simulados criados</h2>
        {simulados.length === 0 && (
          <Card><p className="text-sm text-slate-400">Você ainda não criou nenhum simulado.</p></Card>
        )}
        {simulados.map((s) => {
          const ts = tentativas.filter((t) => t.simuladoId === s.id);
          const aberta = ts.find((t) => !t.finalizadaEm);
          const ultima = ts.find((t) => t.finalizadaEm); // lista já vem da mais nova para a mais antiga
          return (
            <Card key={s.id} className="flex flex-wrap items-center justify-between gap-3">
              <div>
                <h3 className="font-bold">{s.nome}</h3>
                <p className="text-xs text-slate-500">
                  Criado em {formatarDataHora(s.criadoEm)} ·{" "}
                  {s.tempoLimiteMinutos ? `${s.tempoLimiteMinutos} min` : "sem limite de tempo"} ·{" "}
                  {ts.filter((t) => t.finalizadaEm).length} tentativa(s) concluída(s)
                </p>
              </div>
              <div className="flex flex-wrap gap-2">
                <button className={btnGhost} onClick={() => excluir(s.id)}>Excluir</button>
                {ultima && (
                  <button className={btnOutline} onClick={() => navigate(`/prova/${ultima.id}`)}>Ver resultado</button>
                )}
                {aberta ? (
                  <button className={btnPrimary} onClick={() => navigate(`/prova/${aberta.id}`)}>Continuar</button>
                ) : (
                  <button className={btnPrimary} onClick={() => novaTentativa(s.id)}>
                    {ultima ? "Refazer" : "Iniciar"}
                  </button>
                )}
              </div>
            </Card>
          );
        })}
      </section>

      <section className="space-y-3">
        <h2 className="font-bold">Provas anteriores realizadas</h2>
        {provasFeitas.length === 0 && (
          <Card><p className="text-sm text-slate-400">Nenhuma prova realizada ainda.</p></Card>
        )}
        {provasFeitas.map((t) => {
          const p = cat.provaPorId.get(t.provaId!);
          return (
            <Card key={t.id} className="flex items-center justify-between gap-3">
              <div>
                <h3 className="font-bold">SSA {p?.ano} {p && <Badge tom="roxo">{ROTULO_SERIE[p.serie]}</Badge>}</h3>
                <p className="text-xs text-slate-500">
                  Iniciada em {formatarDataHora(t.iniciadaEm)} · {t.finalizadaEm ? "concluída" : "em andamento"}
                </p>
              </div>
              <button className={t.finalizadaEm ? btnOutline : btnPrimary} onClick={() => navigate(`/prova/${t.id}`)}>
                {t.finalizadaEm ? "Ver resultado" : "Continuar"}
              </button>
            </Card>
          );
        })}
      </section>
    </div>
  );
}
