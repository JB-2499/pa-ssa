import type { Perfil } from "../types/api";

const TOKEN = "passa_token";
const NOME = "passa_nome";

export interface UsuarioLogado { id: number; email: string; perfil: Perfil }

export const salvarToken = (t: string) => localStorage.setItem(TOKEN, t);
export const getToken = () => localStorage.getItem(TOKEN);
export const salvarNome = (n: string) => {
  localStorage.setItem(NOME, n);
  window.dispatchEvent(new Event("sessao"));
};
export const getNome = () => localStorage.getItem(NOME) ?? "";

export function limparSessao() {
  localStorage.removeItem(TOKEN);
  localStorage.removeItem(NOME);
}


export function getUsuarioLogado(): UsuarioLogado | null {
  const token = getToken();
  if (!token) return null;
  try {
    const base64 = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
    const claims = JSON.parse(atob(base64));
    if (claims.exp * 1000 < Date.now()) {
      limparSessao();
      return null;
    }
    return { id: Number(claims.sub), email: claims.email, perfil: claims.perfil };
  } catch {
    return null;
  }
}

export const estaLogado = () => getUsuarioLogado() !== null;
