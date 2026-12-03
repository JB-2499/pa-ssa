import { apiFetch, ApiError } from "./api";
import { salvarToken, salvarNome, getUsuarioLogado, limparSessao } from "./sessao";
import type { LoginResponse, Usuario } from "../types/api";

export async function login(email: string, senha: string) {
  const r = await apiFetch<LoginResponse>("/api/auth/login", {
    method: "POST",
    body: JSON.stringify({ email, senha }),
  });
  salvarToken(r.token);

  const eu = getUsuarioLogado()!;
  const usuario = await apiFetch<Usuario>(`/api/usuarios/${eu.id}`);
  salvarNome(usuario.nomeUsuario);
}

export interface CadastroDados {
  nomeUsuario: string; email: string; senha: string;
  dataNascimento: string; escola: string; serie: string;
}

export const cadastrar = (dados: CadastroDados) =>
  apiFetch<Usuario>("/api/usuarios", { method: "POST", body: JSON.stringify(dados) });

export async function verificarSenha(email: string, senha: string): Promise<boolean> {
  try {
    await apiFetch<LoginResponse>("/api/auth/login", {
      method: "POST",
      body: JSON.stringify({ email, senha }),
    });
    return true;
  } catch (err) {
    if (err instanceof ApiError && err.status === 401) return false;
    throw err;
  }
}

export const buscarUsuario = (id: number) => apiFetch<Usuario>(`/api/usuarios/${id}`);

export const logout = () => limparSessao();
