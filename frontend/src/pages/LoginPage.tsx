import { useState, type FormEvent } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { login } from "../services/authService";
import { mensagemDeErro } from "../services/api";
import { estaLogado } from "../services/sessao";
import { Campo, ErroBox, Logo, btnPrimary, inputCls } from "../components/ui";

export default function LoginPage() {
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const [ver, setVer] = useState(false);
  const [erro, setErro] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  if (estaLogado()) return <Navigate to="/" replace />;

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setErro(null);
    if (!email.trim()) return setErro("Informe seu e-mail.");
    if (!senha) return setErro("Informe sua senha.");
    setEnviando(true);
    try {
      await login(email.trim(), senha);
      navigate("/", { replace: true });
    } catch (err) {
      setErro(mensagemDeErro(err)); 
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className="grid min-h-screen place-items-center bg-gradient-to-br from-slate-50 to-indigo-50 p-6">
      <div className="grid w-full max-w-5xl items-center gap-10 md:grid-cols-2">
        <div className="space-y-5">
          <Logo grande />
          <h1 className="text-4xl font-extrabold leading-tight text-slate-900">
            Prepare-se para o <span className="text-brand">SSA com confiança.</span>
          </h1>
          <p className="max-w-md text-slate-600">
            Questões de edições anteriores, simulados cronometrados e análise detalhada do seu
            desempenho — tudo em um só lugar.
          </p>
          <ul className="space-y-2 text-sm text-slate-600">
            <li>📚 Questões organizadas por área e tópico</li>
            <li>⏱️ Simulados com tempo real e gabarito</li>
            <li>📈 Relatórios de desempenho por disciplina e evolução</li>
          </ul>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4 rounded-2xl bg-white p-6 shadow-lg" noValidate>
          <div>
            <h2 className="text-xl font-bold text-slate-900">Entrar</h2>
            <p className="text-xs text-slate-500">Acesse sua conta para continuar</p>
          </div>
          {erro && <ErroBox>{erro}</ErroBox>}
          <Campo rotulo="E-mail">
            <input className={inputCls} type="email" placeholder="seu@email.com" autoComplete="email"
              value={email} onChange={(e) => setEmail(e.target.value)} />
          </Campo>
          <Campo rotulo="Senha">
            <div className="relative">
              <input className={inputCls} type={ver ? "text" : "password"} placeholder="••••••••"
                autoComplete="current-password" value={senha} onChange={(e) => setSenha(e.target.value)} />
              <button type="button" onClick={() => setVer(!ver)}
                className="absolute right-3 top-2 text-xs text-slate-400 hover:text-slate-700">
                {ver ? "Ocultar" : "Ver"}
              </button>
            </div>
          </Campo>
          <div className="text-right">
            <Link to="/recuperar-senha" className="text-xs font-semibold text-brand">Esqueci minha senha</Link>
          </div>
          <button className={`${btnPrimary} w-full`} disabled={enviando}>
            {enviando ? "Entrando..." : "Entrar"}
          </button>
          <p className="text-center text-xs text-slate-500">
            Não tem conta? <Link to="/cadastro" className="font-semibold text-brand">Cadastre-se</Link>
          </p>
        </form>
      </div>
    </div>
  );
}
