import { Link } from "react-router-dom";
import { CartesianGrid, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { carregarCatalogo } from "../services/catalogo";
import { calcularDesempenho } from "../services/desempenho";
import { listarAtividades, listarRespostas, listarTentativas } from "../services/estudoService";
import { getNome, getUsuarioLogado } from "../services/sessao";
import { useCarregar } from "../hooks/useCarregar";
import { BarraTaxa, Card, Carregando, ErroBox, corDaTaxa } from "../components/ui";
import { formatarDataHora, primeiroNome } from "../utils";

export default function InicioPage() {
  const eu = getUsuarioLogado()!;
  const { dados, carregando, erro } = useCarregar(async () => {
    const [cat, respostas, tentativas, atividades] = await Promise.all([
      carregarCatalogo(), listarRespostas(eu.id), listarTentativas(eu.id), listarAtividades(eu.id),
    ]);
    return { cat, d: calcularDesempenho(respostas, cat), tentativas, atividades };
  });

  if (carregando) return <Carregando />;
  if (erro || !dados) return <ErroBox>{erro}</ErroBox>;
  const { cat, d, tentativas, atividades } = dados;
  const simuladosFeitos = tentativas.filter((t) => t.finalizadaEm).length;

  const cards = [
    { icone: "📝", valor: String(d.total), rotulo: "Questões respondidas", cor: "text-brand" },
    { icone: "🎯", valor: `${d.taxa}%`, rotulo: "Taxa de acertos", cor: "text-green-600" },
    { icone: "📋", valor: String(simuladosFeitos), rotulo: "Simulados realizados", cor: "text-fuchsia-600" },
    { icone: "📈", valor: `${d.desempenhoGlobal}%`, rotulo: "Desempenho global (média das áreas)", cor: "text-orange-500" },
  ];

  const recentes = [...atividades]
    .sort((a, b) => b.ocorridaEm.localeCompare(a.ocorridaEm)).slice(0, 5);

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-2xl font-bold">Olá, {primeiroNome(getNome())} 👋</h1>
        <p className="text-sm text-slate-500">Bem-vindo(a) de volta ao PA-SSA. Continue de onde parou!</p>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {cards.map((c) => (
          <Card key={c.rotulo}>
            <div className="mb-2 text-xl">{c.icone}</div>
            <div className={`text-3xl font-extrabold ${c.cor}`}>{c.valor}</div>
            <div className="text-xs text-slate-500">{c.rotulo}</div>
          </Card>
        ))}
      </div>

      <div className="grid gap-4 lg:grid-cols-3">
        <Card className="lg:col-span-2">
          <h2 className="font-bold">Evolução de acertos</h2>
          <p className="mb-2 text-xs text-slate-400">Percentual de acertos nas últimas 8 semanas</p>
          <div className="h-52">
            <ResponsiveContainer>
              <LineChart data={d.semanal}>
                <CartesianGrid strokeDasharray="3 3" vertical={false} />
                <XAxis dataKey="semana" tick={{ fontSize: 11 }} />
                <YAxis domain={[0, 100]} tick={{ fontSize: 11 }} />
                <Tooltip formatter={(v) => `${v}%`} />
                <Line type="monotone" dataKey="taxa" stroke="#4f1ae6" strokeWidth={2} connectNulls name="Acertos" />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </Card>

        <Card>
          <h2 className="mb-3 font-bold">Acesso rápido</h2>
          <div className="space-y-2">
            {[
              { to: "/questoes", t: "Lista de questões", s: "Pratique por disciplina" },
              { to: "/simulados", t: "Simulados", s: "Crie ou inicie um simulado" },
              { to: "/desempenho", t: "Meu desempenho", s: "Análise por área e tópico" },
            ].map((l) => (
              <Link key={l.to} to={l.to} className="block rounded-lg border border-slate-100 px-3 py-2 hover:bg-brand-soft">
                <div className="text-sm font-semibold">{l.t}</div>
                <div className="text-xs text-slate-400">{l.s}</div>
              </Link>
            ))}
          </div>
        </Card>
      </div>

      <div className="grid gap-4 lg:grid-cols-3">
        <Card className="lg:col-span-2">
          <h2 className="mb-3 font-bold">Atividade recente</h2>
          {recentes.length === 0 ? (
            <p className="text-sm text-slate-400">Nada por aqui ainda. Responda uma questão para começar!</p>
          ) : (
            <ul className="space-y-3 text-sm">
              {recentes.map((a) => {
                const area = a.areaId ? cat.areaPorId.get(a.areaId)?.nome : null;
                const texto = a.tipo === "SIMULADO" ? "Concluiu um simulado"
                  : a.tipo === "QUESTAO" ? `Respondeu uma questão${area ? ` de ${area}` : ""}` : a.tipo;
                return (
                  <li key={a.id} className="flex justify-between gap-3">
                    <span>{a.tipo === "SIMULADO" ? "✅" : "📝"} {texto}</span>
                    <span className="text-xs text-slate-400">{formatarDataHora(a.ocorridaEm)}</span>
                  </li>
                );
              })}
            </ul>
          )}
        </Card>

        <Card>
          <h2 className="mb-3 font-bold">Por área de conhecimento</h2>
          {d.porArea.length === 0 ? (
            <p className="text-sm text-slate-400">Sem dados ainda.</p>
          ) : (
            <div className="space-y-3">
              {d.porArea.map((a) => (
                <div key={a.nome}>
                  <div className="mb-1 flex justify-between text-xs">
                    <span>{a.nome}</span>
                    <span className="font-bold" style={{ color: corDaTaxa(a.taxa) }}>{a.taxa}%</span>
                  </div>
                  <BarraTaxa taxa={a.taxa} />
                </div>
              ))}
            </div>
          )}
        </Card>
      </div>
    </div>
  );
}
