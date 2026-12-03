import { useState, type FormEvent } from "react";
import { Link } from "react-router-dom";
import { Campo, ErroBox, btnPrimary, inputCls } from "../components/ui";

export default function RecuperarSenhaPage() {
  const [email, setEmail] = useState("");
  const [erro, setErro] = useState<string | null>(null);
  const [aviso, setAviso] = useState(false);

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setAviso(false);
    if (!email.trim()) return setErro("Informe seu e-mail.(apenas demonstrativo T^T )");
    setErro(null);
    setAviso(true);
  }

  return (
    <div className="grid min-h-screen place-items-center bg-gradient-to-br from-slate-50 to-indigo-50 p-6">
      <form onSubmit={handleSubmit} noValidate className="w-full max-w-sm space-y-4 rounded-2xl bg-white p-6 shadow-lg">
        <span className="grid h-9 w-9 place-items-center rounded-lg bg-amber-100">🔑</span>
        <div>
          <h1 className="text-xl font-bold text-slate-900">Recuperar senha</h1>
          <p className="text-xs text-slate-500">
            Informe seu e-mail cadastrado e enviaremos instruções para redefinir sua senha.
          </p>
        </div>
        {erro && <ErroBox>{erro}</ErroBox>}
        {aviso && (
          <p className="rounded-lg border border-amber-200 bg-amber-50 px-3 py-2 text-sm text-amber-800">
            A recuperação de senha ainda não está disponível no servidor.
          </p>
        )}
        <Campo rotulo="E-mail cadastrado">
          <input className={`${inputCls} ${erro ? "border-red-400" : ""}`} type="email"
            placeholder="seu@email.com" value={email} onChange={(e) => setEmail(e.target.value)} />
        </Campo>
        <button className={`${btnPrimary} w-full`}>Enviar instruções</button>
        <p className="text-center text-xs">
          <Link to="/login" className="text-slate-500">← Voltar ao login</Link>
        </p>
      </form>
    </div>
  );
}
