import { useState } from "react";
import type { QuestaoView } from "../services/catalogo";
import type { Resposta } from "../types/api";
import { responder, registrarAtividade } from "../services/estudoService";
import { mensagemDeErro } from "../services/api";
import { getUsuarioLogado } from "../services/sessao";
import Alternativas from "./Alternativas";
import { Badge, ErroBox, Modal, btnGhost, btnPrimary } from "./ui";

interface Props {
  questao: QuestaoView;
  onClose: () => void;
  onRespondida: (r: Resposta) => void;
}

export default function QuestaoModal({ questao, onClose, onRespondida }: Props) {
  const [letra, setLetra] = useState<string | null>(null);
  const [enviado, setEnviado] = useState(false);
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState<string | null>(null);

  async function confirmar() {
    if (!letra) return;
    const eu = getUsuarioLogado()!;
    setEnviando(true);
    setErro(null);
    try {
      const r = await responder(eu.id, questao.id, letra);
      await registrarAtividade(eu.id, "QUESTAO", questao.areaId || null);
      setEnviado(true);
      onRespondida(r);
    } catch (e) {
      setErro(mensagemDeErro(e));
    } finally {
      setEnviando(false);
    }
  }

  const acertou = enviado && letra === questao.letraCorreta;

  return (
    <Modal titulo={`Questão ${questao.numero} — SSA ${questao.ano}`} onClose={onClose}>
      <div className="space-y-4">
        <div className="flex flex-wrap gap-1.5">
          <Badge tom="roxo">{questao.ano}</Badge>
          <Badge>{questao.serie}</Badge>
          <Badge tom="rosa">{questao.disciplinaNome}</Badge>
          <Badge tom="azul">{questao.topicoNome}</Badge>
        </div>
        <p className="whitespace-pre-line text-sm text-slate-800">{questao.enunciado}</p>
        {questao.imagemUrl && (
          <img src={questao.imagemUrl} alt="Imagem da questão" className="max-h-64 rounded-lg" />
        )}
        <Alternativas
          questao={questao} marcada={letra} onMarcar={setLetra}
          revelar={enviado} desabilitado={enviado}
        />
        {erro && <ErroBox>{erro}</ErroBox>}
        {enviado && (
          <p className={`rounded-lg px-3 py-2 text-sm font-medium ${acertou ? "bg-green-50 text-green-700" : "bg-red-50 text-red-700"}`}>
            {acertou ? "✓ Você acertou!" : `✕ Resposta incorreta. A alternativa correta é a ${questao.letraCorreta}.`}
          </p>
        )}
        <div className="flex justify-end gap-2">
          <button className={btnGhost} onClick={onClose}>{enviado ? "Fechar" : "Cancelar"}</button>
          {!enviado && (
            <button className={btnPrimary} disabled={!letra || enviando} onClick={confirmar}>
              {enviando ? "Enviando..." : "Confirmar resposta"}
            </button>
          )}
        </div>
      </div>
    </Modal>
  );
}
