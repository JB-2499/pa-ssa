import type { ErroAPI, CampoInvalido } from "../types/api";
import { getToken, limparSessao } from "./sessao";

const API_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080";

export class ApiError extends Error {
  status: number;
  campos: CampoInvalido[];
  constructor(status: number, mensagem: string, campos: CampoInvalido[] = []) {
    super(mensagem);
    this.status = status;
    this.campos = campos;
  }
}

export async function apiFetch<T>(caminho: string, opcoes: RequestInit = {}): Promise<T> {
  const token = getToken();
  const headers = new Headers(opcoes.headers);
  headers.set("Content-Type", "application/json");
  if (token) headers.set("Authorization", `Bearer ${token}`);

  const resposta = await fetch(`${API_URL}${caminho}`, { ...opcoes, headers });

  if (resposta.status === 401 && token && caminho !== "/api/auth/login") {
    limparSessao();
    window.location.href = "/login";
  }

  if (!resposta.ok) {
    const erro = (await resposta.json().catch(() => null)) as ErroAPI | null;
    throw new ApiError(
      resposta.status,
      erro?.mensagem || `Erro ${resposta.status}`,
      erro?.camposInvalidos ?? [],
    );
  }
  if (resposta.status === 204) return undefined as T;
  return (await resposta.json()) as T;
}

export function mensagemDeErro(err: unknown): string {
  if (err instanceof ApiError) {
    if (err.campos.length > 0) return err.campos.map((c) => c.mensagem).join(" · ");
    return err.message;
  }
  return "Não foi possível conectar ao servidor.";
}


export function errosPorCampo(err: unknown): Record<string, string> {
  const mapa: Record<string, string> = {};
  if (err instanceof ApiError) for (const c of err.campos) mapa[c.campo] = c.mensagem;
  return mapa;
}
