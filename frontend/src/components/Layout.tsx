import { useEffect, useState } from "react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { getNome } from "../services/sessao";
import { logout } from "../services/authService";
import { iniciais, primeiroNome } from "../utils";
import { Logo } from "./ui";

const links = [
  { to: "/", rotulo: "Início", fim: true },
  { to: "/questoes", rotulo: "Lista de Questões" },
  { to: "/simulados", rotulo: "Simulados" },
  { to: "/desempenho", rotulo: "Desempenho" },
];

export default function Layout() {
  const navigate = useNavigate();
  const [nome, setNome] = useState(getNome());

  useEffect(() => {
    const atualizar = () => setNome(getNome());
    window.addEventListener("sessao", atualizar);
    return () => window.removeEventListener("sessao", atualizar);
  }, []);

  function sair() {
    logout();
    navigate("/login", { replace: true });
  }

  return (
    <div className="min-h-screen">
      <header className="sticky top-0 z-40 border-b border-slate-100 bg-white">
        <div className="mx-auto flex h-14 max-w-6xl items-center justify-between px-4">
          <NavLink to="/"><Logo /></NavLink>
          <nav className="hidden gap-1 md:flex">
            {links.map((l) => (
              <NavLink
                key={l.to} to={l.to} end={l.fim}
                className={({ isActive }) =>
                  `rounded-md px-3 py-1.5 text-sm font-medium ${isActive ? "bg-brand-soft text-brand" : "text-slate-600 hover:text-slate-900"}`}
              >
                {l.rotulo}
              </NavLink>
            ))}
          </nav>
          <div className="flex items-center gap-3 text-sm">
            <NavLink to="/perfil" className="flex items-center gap-2" title="Meu perfil">
              <span className="grid h-7 w-7 place-items-center rounded-full bg-brand text-xs font-bold text-white">
                {iniciais(nome)}
              </span>
              <span className="hidden font-medium text-slate-700 sm:inline">{primeiroNome(nome)}</span>
            </NavLink>
            <button onClick={sair} className="text-slate-500 hover:text-slate-900">Sair</button>
          </div>
        </div>
        {/* menu para telas pequenas */}
        <nav className="flex gap-1 overflow-x-auto border-t border-slate-100 px-2 py-1 md:hidden">
          {links.map((l) => (
            <NavLink
              key={l.to} to={l.to} end={l.fim}
              className={({ isActive }) =>
                `whitespace-nowrap rounded-md px-3 py-1.5 text-sm font-medium ${isActive ? "bg-brand-soft text-brand" : "text-slate-600"}`}
            >
              {l.rotulo}
            </NavLink>
          ))}
        </nav>
      </header>
      <main className="mx-auto max-w-6xl px-4 py-6">
        <Outlet />
      </main>
    </div>
  );
}
