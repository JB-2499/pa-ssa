import { apiFetch } from "./api";
import type {
  Resposta, Simulado, SimuladoQuestao, Tentativa, Atividade, ProvaSalva,
} from "../types/api";

const post = (corpo: unknown): RequestInit => ({ method: "POST", body: JSON.stringify(corpo) });

export const listarRespostas = (usuarioId: number) =>
  apiFetch<Resposta[]>(`/api/respostas/usuario/${usuarioId}`);

export const listarRespostasDaTentativa = (tentativaId: number) =>
  apiFetch<Resposta[]>(`/api/respostas/tentativa/${tentativaId}`);

export const responder = (
  usuarioId: number, questaoId: number, letraMarcada: string, tentativaId?: number,
) => apiFetch<Resposta>("/api/respostas", post({ usuarioId, questaoId, letraMarcada, tentativaId }));

export const listarAtividades = (usuarioId: number) =>
  apiFetch<Atividade[]>(`/api/atividades/usuario/${usuarioId}`);

export async function registrarAtividade(usuarioId: number, tipo: string, areaId: number | null) {
  try {
    await apiFetch<Atividade>("/api/atividades", post({ usuarioId, tipo, areaId }));
  } catch {
  }
}

export const criarSimulado = (usuarioId: number, nome: string, tempoLimiteMinutos: number | null) =>
  apiFetch<Simulado>("/api/simulados", post({ usuarioId, nome, tempoLimiteMinutos }));

export const listarSimulados = (usuarioId: number) =>
  apiFetch<Simulado[]>(`/api/simulados/usuario/${usuarioId}`);

export const buscarSimulado = (id: number) => apiFetch<Simulado>(`/api/simulados/${id}`);

export const excluirSimulado = (id: number) =>
  apiFetch<void>(`/api/simulados/${id}`, { method: "DELETE" });

export const adicionarQuestaoAoSimulado = (simuladoId: number, questaoId: number, ordem: number) =>
  apiFetch<SimuladoQuestao>(`/api/simulados/${simuladoId}/questoes`, post({ questaoId, ordem }));

export const listarQuestoesDoSimulado = (simuladoId: number) =>
  apiFetch<SimuladoQuestao[]>(`/api/simulados/${simuladoId}/questoes`);

export const iniciarTentativa = (usuarioId: number, alvo: { simuladoId?: number; provaId?: number }) =>
  apiFetch<Tentativa>("/api/tentativas", post({ usuarioId, ...alvo }));

export const listarTentativas = (usuarioId: number) =>
  apiFetch<Tentativa[]>(`/api/tentativas/usuario/${usuarioId}`);

export const buscarTentativa = (id: number) => apiFetch<Tentativa>(`/api/tentativas/${id}`);

export const finalizarTentativa = (id: number) =>
  apiFetch<Tentativa>(`/api/tentativas/${id}/finalizar`, { method: "PATCH" });

export const listarProvasSalvas = (usuarioId: number) =>
  apiFetch<ProvaSalva[]>(`/api/provas-salvas/usuario/${usuarioId}`);

export const salvarProva = (usuarioId: number, provaId: number) =>
  apiFetch<ProvaSalva>(`/api/provas-salvas/${usuarioId}/${provaId}`, { method: "POST" });

export const removerProvaSalva = (usuarioId: number, provaId: number) =>
  apiFetch<void>(`/api/provas-salvas/${usuarioId}/${provaId}`, { method: "DELETE" });
