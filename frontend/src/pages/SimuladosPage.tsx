import { useState } from "react";
import { TituloPagina } from "../components/ui";
import Personalizar from "./simulados/Personalizar";
import ProvasAnteriores from "./simulados/ProvasAnteriores";
import MeusSimulados from "./simulados/MeusSimulados";

const abas = ["Personalizar Simulado", "Provas Anteriores", "Meus Simulados"] as const;

export default function SimuladosPage() {
  const [aba, setAba] = useState<(typeof abas)[number]>("Personalizar Simulado");
  return (
    <div>
      <TituloPagina titulo="Simulados" subtitulo="Crie simulados personalizados ou pratique com provas anteriores do SSA" />
      <div className="mb-5 inline-flex rounded-lg bg-slate-100 p-1">
        {abas.map((a) => (
          <button key={a} onClick={() => setAba(a)}
            className={`rounded-md px-4 py-1.5 text-sm font-medium ${aba === a ? "bg-white text-brand shadow-sm" : "text-slate-500"}`}>
            {a}
          </button>
        ))}
      </div>
      {aba === "Personalizar Simulado" && <Personalizar />}
      {aba === "Provas Anteriores" && <ProvasAnteriores />}
      {aba === "Meus Simulados" && <MeusSimulados />}
    </div>
  );
}
