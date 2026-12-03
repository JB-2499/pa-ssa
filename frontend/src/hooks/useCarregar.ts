import { useEffect, useState, type DependencyList } from "react";
import { mensagemDeErro } from "../services/api";

export function useCarregar<T>(buscar: () => Promise<T>, deps: DependencyList = []) {
  const [dados, setDados] = useState<T | null>(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);
  const [versao, setVersao] = useState(0);

  useEffect(() => {
    let ativo = true;
    setCarregando(true);
    setErro(null);
    buscar()
      .then((d) => { if (ativo) setDados(d); })
      .catch((e) => { if (ativo) setErro(mensagemDeErro(e)); })
      .finally(() => { if (ativo) setCarregando(false); });
    return () => { ativo = false; };
  }, [...deps, versao]);

  return { dados, setDados, carregando, erro, recarregar: () => setVersao((v) => v + 1) };
}
