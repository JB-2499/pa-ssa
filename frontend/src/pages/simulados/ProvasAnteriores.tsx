import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { carregarCatalogo } from "../../services/catalogo";
import {
  iniciarTentativa, listarProvasSalvas, listarTentativas, removerProvaSalva, salvarProva,
} from "../../services/estudoService";
import { mensagemDeErro } from "../../services/api";
import { getUsuarioLogado } from "../../services/sessao";
import { useCarregar } from "../../hooks/useCarregar";
import { Badge, Card, Carregando, ErroBox, btnOutline, btnPrimary } from "../../components/ui";
import { ROTULO_SERIE } from "../../utils";

export default function ProvasAnteriores() {
  const navigate = useNavigate();
  const eu = getUsuarioLogado()!;
  const { dados, setDados, carregando, erro } = useCarregar(async () => {
    const [cat, salvas, tentativas] = await Promise.all([
      carregarCatalogo(), listarProvasSalvas(eu.id), listarTentativas(eu.id),
    ]);
    return { cat, salvas: new Set(salvas.map((s) => s.provaId)), tentativas };
  });
  const [erroAcao, setErroAcao] = useState<string | null>(null);

  if (carregando) return <Carregando />;
  if (erro || !dados) return <ErroBox>{erro}</ErroBox>;
  const { cat, salvas, tentativas } = dados;

  async function fazer(provaId: number) {
    setErroAcao(null);
    try {
      // Continua a tentativa em andamento, se existir; senão começa uma nova
      const aberta = tentativas.find((t) => t.provaId === provaId && !t.finalizadaEm);
      const t = aberta ?? (await iniciarTentativa(eu.id, { provaId }));
      navigate(`/prova/${t.id}`);
    } catch (e) {
      setErroAcao(mensagemDeErro(e));
    }
  }

  async function alternarSalva(provaId: number) {
    setErroAcao(null);
    try {
      const novas = new Set(salvas);
      if (salvas.has(provaId)) {
        await removerProvaSalva(eu.id, provaId);
        novas.delete(provaId);
      } else {
        await salvarProva(eu.id, provaId);
        novas.add(provaId);
      }
      setDados({ ...dados!, salvas: novas });
    } catch (e) {
      setErroAcao(mensagemDeErro(e));
    }
  }

  const provas = [...cat.provas].sort((a, b) => b.ano - a.ano);

  return (
    <div className="space-y-3">
      {erroAcao && <ErroBox>{erroAcao}</ErroBox>}
      {provas.length === 0 && <Card><p className="text-sm text-slate-400">Nenhuma prova cadastrada.</p></Card>}
      {provas.map((p) => {
        const n = cat.questoes.filter((q) => q.provaId === p.id).length;
        const emAndamento = tentativas.some((t) => t.provaId === p.id && !t.finalizadaEm);
        return (
          <Card key={p.id} className="flex flex-wrap items-center justify-between gap-3">
            <div>
              <div className="flex items-center gap-2">
                <h3 className="font-bold">SSA {p.ano}</h3>
                <Badge tom="roxo">{ROTULO_SERIE[p.serie]}</Badge>
              </div>
              <p className="text-xs text-slate-500">{n} questões · {p.tempoMinutos} minutos</p>
            </div>
            <div className="flex gap-2">
              <button className={btnOutline} onClick={() => alternarSalva(p.id)}>
                {salvas.has(p.id) ? "★ Salva" : "☆ Salvar"}
              </button>
              <button className={btnPrimary} disabled={n === 0} onClick={() => fazer(p.id)}>
                {emAndamento ? "Continuar prova" : "Fazer prova"}
              </button>
            </div>
          </Card>
        );
      })}
    </div>
  );
}
