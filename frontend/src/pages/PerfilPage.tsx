import { useState, type FormEvent } from "react";
import { useNavigate } from "react-router-dom";
import { apiFetch, errosPorCampo, mensagemDeErro } from "../services/api";
import { buscarUsuario, logout, verificarSenha } from "../services/authService";
import { getUsuarioLogado, salvarNome } from "../services/sessao";
import { useCarregar } from "../hooks/useCarregar";
import {
  Badge, Campo, Card, Carregando, ErroBox, Modal, SucessoBox, TituloPagina,
  btnDanger, btnGhost, btnOutline, btnPrimary, inputCls,
} from "../components/ui";
import { SERIES_USUARIO, iniciais } from "../utils";
import type { Usuario } from "../types/api";


function atualizarUsuario(u: Usuario, mudancas: Partial<Usuario>, senha: string) {
  const n = { ...u, ...mudancas };
  return apiFetch<Usuario>(`/api/usuarios/${u.id}`, {
    method: "PUT",
    body: JSON.stringify({
      nomeUsuario: n.nomeUsuario, email: n.email, senha,
      dataNascimento: n.dataNascimento, escola: n.escola, serie: n.serie,
    }),
  });
}

export default function PerfilPage() {
  const eu = getUsuarioLogado()!;
  const navigate = useNavigate();
  const { dados: usuario, setDados, carregando, erro } = useCarregar(() => buscarUsuario(eu.id));

  const [form, setForm] = useState<{ nomeUsuario: string; escola: string; serie: string } | null>(null);
  const [senhaConfirma, setSenhaConfirma] = useState("");
  const [erros, setErros] = useState<Record<string, string>>({});
  const [erroGeral, setErroGeral] = useState<string | null>(null);
  const [ok, setOk] = useState(false);
  const [salvando, setSalvando] = useState(false);
  const [modal, setModal] = useState<"senha" | "excluir" | null>(null);

  if (carregando) return <Carregando />;
  if (erro || !usuario) return <ErroBox>{erro}</ErroBox>;

  const f = form ?? { nomeUsuario: usuario.nomeUsuario, escola: usuario.escola, serie: usuario.serie };
  const set = (k: keyof typeof f) => (e: { target: { value: string } }) => {
    setForm({ ...f, [k]: e.target.value });
    setOk(false);
  };

  async function salvar(e: FormEvent) {
    e.preventDefault();
    setErros({}); setErroGeral(null); setOk(false);
    if (!senhaConfirma) return setErros({ senha: "Digite sua senha para confirmar." });
    setSalvando(true);
    try {
      if (!(await verificarSenha(usuario!.email, senhaConfirma))) {
        setErros({ senha: "Senha incorreta." });
        return;
      }
      const novo = await atualizarUsuario(usuario!, f, senhaConfirma);
      setDados(novo);
      salvarNome(novo.nomeUsuario);
      setForm(null);
      setSenhaConfirma("");
      setOk(true);
    } catch (err) {
      const porCampo = errosPorCampo(err);
      setErros(porCampo);
      if (Object.keys(porCampo).length === 0) setErroGeral(mensagemDeErro(err));
    } finally {
      setSalvando(false);
    }
  }

  return (
    <div className="mx-auto max-w-xl space-y-4">
      <TituloPagina titulo="Perfil" subtitulo="Gerencie seus dados pessoais e preferências de segurança" />

      <Card className="flex items-center gap-4">
        <span className="grid h-14 w-14 place-items-center rounded-full bg-brand text-lg font-bold text-white">
          {iniciais(usuario.nomeUsuario)}
        </span>
        <div>
          <div className="font-bold">{usuario.nomeUsuario}</div>
          <div className="text-xs text-slate-400">{usuario.perfil === "ADMIN" ? "administrador" : "aluno"}</div>
          <Badge tom="verde">Conta ativa</Badge>
        </div>
      </Card>

      <Card>
        <form onSubmit={salvar} className="space-y-4" noValidate>
          <h2 className="font-bold">Dados pessoais</h2>
          {ok && <SucessoBox>Perfil atualizado com sucesso!</SucessoBox>}
          {erroGeral && <ErroBox>{erroGeral}</ErroBox>}
          <Campo rotulo="Nome completo" erro={erros.nomeUsuario}>
            <input className={inputCls} value={f.nomeUsuario} onChange={set("nomeUsuario")} />
          </Campo>
          <Campo rotulo="E-mail" dica="O e-mail não pode ser alterado.">
            <input className={inputCls} value={usuario.email} disabled />
          </Campo>
          <div className="grid grid-cols-2 gap-3">
            <Campo rotulo="Escola" erro={erros.escola}>
              <input className={inputCls} value={f.escola} onChange={set("escola")} />
            </Campo>
            <Campo rotulo="Série" erro={erros.serie}>
              <select className={inputCls} value={f.serie} onChange={set("serie")}>
                {SERIES_USUARIO.map((s) => <option key={s}>{s}</option>)}
              </select>
            </Campo>
          </div>
          <Campo rotulo="Confirme sua senha para salvar" erro={erros.senha}>
            <input className={inputCls} type="password" value={senhaConfirma}
              onChange={(e) => setSenhaConfirma(e.target.value)} />
          </Campo>
          <div className="text-right">
            <button className={btnPrimary} disabled={salvando}>{salvando ? "Salvando..." : "Salvar alterações"}</button>
          </div>
        </form>
      </Card>

      <Card className="flex items-center justify-between">
        <div>
          <h2 className="font-bold">Segurança</h2>
          <p className="text-xs text-slate-400">Altere sua senha de acesso</p>
        </div>
        <button className={btnOutline} onClick={() => setModal("senha")}>Alterar senha</button>
      </Card>

      <Card className="border-red-100">
        <h2 className="font-bold text-red-600">Zona de perigo</h2>
        <p className="mb-3 text-xs text-slate-500">
          A exclusão da conta é permanente e irreversível. Todos os seus dados serão removidos.
        </p>
        <button className={btnDanger} onClick={() => setModal("excluir")}>Excluir minha conta</button>
      </Card>

      {modal === "senha" && (
        <AlterarSenha usuario={usuario} onClose={() => setModal(null)} onOk={() => { setModal(null); setOk(true); }} />
      )}
      {modal === "excluir" && (
        <ExcluirConta usuario={usuario} onClose={() => setModal(null)}
          onOk={() => { logout(); navigate("/login", { replace: true }); }} />
      )}
    </div>
  );
}

function AlterarSenha({ usuario, onClose, onOk }: { usuario: Usuario; onClose: () => void; onOk: () => void }) {
  const [atual, setAtual] = useState("");
  const [nova, setNova] = useState("");
  const [conf, setConf] = useState("");
  const [erro, setErro] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  async function enviar() {
    setErro(null);
    if (nova.length < 6 || nova.length > 72) return setErro("A nova senha deve ter de 6 a 72 caracteres.");
    if (nova !== conf) return setErro("As senhas não coincidem.");
    setEnviando(true);
    try {
      if (!(await verificarSenha(usuario.email, atual))) return setErro("Senha atual incorreta.");
      await atualizarUsuario(usuario, {}, nova);
      onOk();
    } catch (e) {
      setErro(mensagemDeErro(e));
    } finally {
      setEnviando(false);
    }
  }

  return (
    <Modal titulo="Alterar senha" onClose={onClose}>
      <div className="space-y-3">
        {erro && <ErroBox>{erro}</ErroBox>}
        <Campo rotulo="Senha atual"><input className={inputCls} type="password" value={atual} onChange={(e) => setAtual(e.target.value)} /></Campo>
        <Campo rotulo="Nova senha"><input className={inputCls} type="password" value={nova} onChange={(e) => setNova(e.target.value)} /></Campo>
        <Campo rotulo="Confirmar nova senha"><input className={inputCls} type="password" value={conf} onChange={(e) => setConf(e.target.value)} /></Campo>
        <div className="flex justify-end gap-2">
          <button className={btnGhost} onClick={onClose}>Cancelar</button>
          <button className={btnPrimary} disabled={enviando} onClick={enviar}>{enviando ? "Salvando..." : "Alterar senha"}</button>
        </div>
      </div>
    </Modal>
  );
}

function ExcluirConta({ usuario, onClose, onOk }: { usuario: Usuario; onClose: () => void; onOk: () => void }) {
  const [senha, setSenha] = useState("");
  const [erro, setErro] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  async function excluir() {
    setErro(null);
    if (!senha) return setErro("Digite sua senha para confirmar.");
    setEnviando(true);
    try {
      // O back não confere a senha no DELETE, então confirmamos aqui com um login
      if (!(await verificarSenha(usuario.email, senha))) return setErro("Senha incorreta.");
      await apiFetch<void>(`/api/usuarios/${usuario.id}`, { method: "DELETE" });
      onOk();
    } catch (e) {
      setErro(mensagemDeErro(e));
    } finally {
      setEnviando(false);
    }
  }

  return (
    <Modal titulo="Excluir conta permanentemente" onClose={onClose}>
      <div className="space-y-3">
        <p className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          ⚠ Esta ação é permanente e não pode ser desfeita. Todos os seus dados, simulados e histórico serão excluídos.
        </p>
        {erro && <ErroBox>{erro}</ErroBox>}
        <Campo rotulo="Para confirmar, digite sua senha:">
          <input className={inputCls} type="password" placeholder="Sua senha atual" value={senha} onChange={(e) => setSenha(e.target.value)} />
        </Campo>
        <div className="flex gap-2">
          <button className={btnDanger} disabled={enviando} onClick={excluir}>
            {enviando ? "Excluindo..." : "Excluir conta definitivamente"}
          </button>
          <button className={btnGhost} onClick={onClose}>Cancelar</button>
        </div>
      </div>
    </Modal>
  );
}
