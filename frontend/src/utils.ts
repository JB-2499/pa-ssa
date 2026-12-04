export const SERIES_USUARIO = ["9º Ano", "1ª Série", "2ª Série", "3ª Série"];

export const ROTULO_SERIE: Record<string, string> = {
  NONO_ANO: "9º Ano",
  PRIMEIRA_SERIE: "1ª Série",
  SEGUNDA_SERIE: "2ª Série",
  TERCEIRA_SERIE: "3ª Série",
};

// Padrão SSA por área: quantas questões de cada área entram no simulado (ajuste se precisar)
export const QUESTOES_POR_AREA = 5;
export const TEMPO_PADRAO_SSA_MIN = 240; // 4 horas

export const iniciais = (nome: string) =>
  nome.trim().split(/\s+/).slice(0, 2).map((p) => p[0]?.toUpperCase() ?? "").join("") || "?";

export const primeiroNome = (nome: string) => nome.trim().split(/\s+/)[0] ?? "";

export function formatarDataHora(iso: string) {
  return new Date(iso).toLocaleString("pt-BR", {
    day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit",
  });
}

export function embaralhar<T>(lista: T[]): T[] {
  const copia = [...lista];
  for (let i = copia.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [copia[i], copia[j]] = [copia[j], copia[i]];
  }
  return copia;
}

export function formatarTempo(segundos: number) {
  const s = Math.max(0, Math.floor(segundos));
  const h = Math.floor(s / 3600);
  const m = Math.floor((s % 3600) / 60);
  const ss = s % 60;
  const dois = (n: number) => String(n).padStart(2, "0");
  return h > 0 ? `${dois(h)}:${dois(m)}:${dois(ss)}` : `${dois(m)}:${dois(ss)}`;
}
