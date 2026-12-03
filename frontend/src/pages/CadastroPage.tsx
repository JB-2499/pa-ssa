import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { cadastrar, login } from "../services/authService";
import { errosPorCampo, mensagemDeErro } from "../services/api";
import { Campo, ErroBox, btnPrimary, inputCls } from "../components/ui";
import { SERIES_USUARIO } from "../utils";

export default function CadastroPage() {
  const navigate = useNavigate();
  const [f, setF] = useState({
    nomeUsuario: "", dataNascimento: "", email: "", escola: "",
    serie: "", senha: "", confirmar: "",
  });
  const [termos, setTermos] = useState(false);
  const [erros, setErros] = useState<Record<string, string>>({});
  const [erroGeral, setErroGeral] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  const set = (campo: keyof typeof f) => (e: { target: { value: string } }) =>
    setF({ ...f, [campo]: e.target.value });

  function validar() {
    const e: Record<string, string> = {};
    if (!f.nomeUsuario.trim()) e.nomeUsuario = "Informe seu nome.";
    if (f.nomeUsuario.length > 50) e.nomeUsuario = "Máximo de 50 caracteres.";
    if (!f.dataNascimento) e.dataNascimento = "Informe a data de nascimento.";
    else if (new Date(f.dataNascimento) >= new Date()) e.dataNascimento = "Você não nasceu hoje engraçadinho.";
    if (!/^\S+@\S+\.\S+$/.test(f.email)) e.email = "E-mail inválido.";
    if (!f.escola.trim()) e.escola = "Informe sua escola.";
    if (!f.serie) e.serie = "Selecione sua série.";
    if (f.senha.length < 6) e.senha = "Mínimo de 6 caracteres.";
    if (f.confirmar !== f.senha) e.confirmar = "As senhas não coincidem.";
    if (!termos) e.termos = "Aceite os termos para continuar (não temos termos ainda...).";
    return e;
  }

  async function handleSubmit(ev: FormEvent) {
    ev.preventDefault();
    setErroGeral(null);
    const e = validar();
    setErros(e);
    if (Object.keys(e).length) return;

    setEnviando(true);
    try {
      await cadastrar({
        nomeUsuario: f.nomeUsuario.trim(), email: f.email.trim(), senha: f.senha,
        dataNascimento: f.dataNascimento, escola: f.escola.trim(), serie: f.serie,
      });
      await login(f.email.trim(), f.senha);
      navigate("/", { replace: true });
    } catch (err) {
      const porCampo = errosPorCampo(err);
      setErros(porCampo);
      if (Object.keys(porCampo).length === 0) setErroGeral(mensagemDeErro(err));
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className="grid min-h-screen place-items-center bg-gradient-to-br from-slate-50 to-indigo-50 p-6">
      <form onSubmit={handleSubmit} noValidate className="w-full max-w-md space-y-4 rounded-2xl bg-white p-6 shadow-lg">
        <Link to="/login" className="text-xs text-slate-500">← Voltar ao login</Link>
        <div>
          <h1 className="text-xl font-bold text-slate-900">Criar conta</h1>
          <p className="text-xs text-slate-500">Preencha os dados abaixo para começar</p>
        </div>
        {erroGeral && <ErroBox>{erroGeral}</ErroBox>}
        <Campo rotulo="Nome completo" erro={erros.nomeUsuario}>
          <input className={inputCls} value={f.nomeUsuario} onChange={set("nomeUsuario")} />
        </Campo>
        <Campo rotulo="Data de nascimento" erro={erros.dataNascimento}>
          <input className={inputCls} type="date" value={f.dataNascimento} onChange={set("dataNascimento")} />
        </Campo>
        <Campo rotulo="E-mail" erro={erros.email}>
          <input className={inputCls} type="email" value={f.email} onChange={set("email")} />
        </Campo>
        <div className="grid grid-cols-2 gap-3">
          <Campo rotulo="Escola" erro={erros.escola}>
            <input className={inputCls} value={f.escola} onChange={set("escola")} />
          </Campo>
          <Campo rotulo="Série" erro={erros.serie}>
            <select className={inputCls} value={f.serie} onChange={set("serie")}>
              <option value="">Selecione</option>
              {SERIES_USUARIO.map((s) => <option key={s}>{s}</option>)}
            </select>
          </Campo>
        </div>
        <div className="grid grid-cols-2 gap-3">
          <Campo rotulo="Senha" erro={erros.senha}>
            <input className={inputCls} type="password" value={f.senha} onChange={set("senha")} />
          </Campo>
          <Campo rotulo="Confirmar senha" erro={erros.confirmar}>
            <input className={inputCls} type="password" value={f.confirmar} onChange={set("confirmar")} />
          </Campo>
        </div>
        <div>
          <label className="flex items-center gap-2 text-xs text-slate-600">
            <input type="checkbox" checked={termos} onChange={(e) => setTermos(e.target.checked)} />
            Li e aceito os <b className="text-brand">Termos de Uso</b> e a <b className="text-brand">Política de Privacidade</b>
          </label>
          {erros.termos && <span className="text-xs text-red-600">{erros.termos}</span>}
        </div>
        <button className={`${btnPrimary} w-full`} disabled={enviando}>
          {enviando ? "Criando..." : "Criar conta"}
        </button>
        <p className="text-center text-xs text-slate-500">
          Já tem conta? <Link to="/login" className="font-semibold text-brand">Entrar</Link>
        </p>
      </form>
    </div>
  );
}
