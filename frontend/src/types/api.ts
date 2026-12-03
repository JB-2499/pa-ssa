
export type Perfil = "ALUNO" | "ADMIN";
export type SerieProva = "NONO_ANO" | "PRIMEIRA_SERIE" | "SEGUNDA_SERIE" | "TERCEIRA_SERIE";

export interface LoginResponse { token: string; tipo: string; expiraEmMinutos: number }

export interface Usuario {
  id: number; nomeUsuario: string; email: string; verificado: boolean;
  dataNascimento: string; escola: string; serie: string; perfil: Perfil;
}

export interface Area { id: number; nome: string }
export interface Disciplina { id: number; nome: string; areaId: number }
export interface Topico { id: number; nome: string; disciplinaId: number }
export interface Prova { id: number; ano: number; serie: SerieProva; tempoMinutos: number }

export interface Alternativa { id: number; questaoId: number; letra: string; texto: string }
export interface QuestaoAPI {
  id: number; numero: number; enunciado: string; letraCorreta: string;
  imagemUrl: string | null; provaId: number; topicoId: number; alternativas: Alternativa[];
}

export interface Resposta {
  id: number; usuarioId: number; questaoId: number;
  tentativaId: number | null; letraMarcada: string; respondidaEm: string;
}
export interface Simulado {
  id: number; usuarioId: number; nome: string; criadoEm: string; tempoLimiteMinutos: number | null;
}
export interface SimuladoQuestao { simuladoId: number; questaoId: number; ordem: number }
export interface Tentativa {
  id: number; usuarioId: number; simuladoId: number | null; provaId: number | null;
  iniciadaEm: string; finalizadaEm: string | null;
}
export interface Atividade {
  id: number; usuarioId: number; areaId: number | null; tipo: string; ocorridaEm: string;
}
export interface ProvaSalva { usuarioId: number; provaId: number; salvoEm: string }

export interface CampoInvalido { campo: string; mensagem: string }
export interface ErroAPI {
  status: number; erro: string; mensagem: string; caminho: string; camposInvalidos?: CampoInvalido[];
}
