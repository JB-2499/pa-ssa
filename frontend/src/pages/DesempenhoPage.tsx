import {
  Bar, BarChart, CartesianGrid, Legend, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis,
} from "recharts";
import { carregarCatalogo } from "../services/catalogo";
import { calcularDesempenho } from "../services/desempenho";
import { listarRespostas } from "../services/estudoService";
import { getUsuarioLogado } from "../services/sessao";
import { useCarregar } from "../hooks/useCarregar";
import { BarraTaxa, Card, Carregando, ErroBox, TituloPagina, corDaTaxa } from "../components/ui";

export default function DesempenhoPage() {
  const eu = getUsuarioLogado()!;
  const { dados: d, carregando, erro } = useCarregar(async () => {
    const [cat, respostas] = await Promise.all([carregarCatalogo(), listarRespostas(eu.id)]);
    return calcularDesempenho(respostas, cat);
  });

  if (carregando) return <Carregando />;
  if (erro || !d) return <ErroBox>{erro}</ErroBox>;

  const resumo = [
    { v: d.total, r: "Total de questões", c: "text-brand" },
    { v: d.acertos, r: "Acertos", c: "text-green-600" },
    { v: d.erros, r: "Erros", c: "text-red-600" },
    { v: `${d.taxa}%`, r: "Taxa global", c: "text-green-600" },
  ];

  return (
    <div className="space-y-5">
      <TituloPagina titulo="Meu Desempenho" subtitulo="Análise detalhada dos seus acertos e erros por área, disciplina e tópico" />

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {resumo.map((x) => (
          <Card key={x.r}>
            <div className={`text-3xl font-extrabold ${x.c}`}>{x.v}</div>
            <div className="text-xs text-slate-500">{x.r}</div>
          </Card>
        ))}
      </div>

      <div className="grid gap-4 lg:grid-cols-2">
        <Card>
          <h2 className="mb-2 font-bold">Acertos e erros por área</h2>
          <div className="h-60">
            <ResponsiveContainer>
              <BarChart data={d.porArea}>
                <CartesianGrid strokeDasharray="3 3" vertical={false} />
                <XAxis dataKey="nome" tick={{ fontSize: 11 }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 11 }} />
                <Tooltip />
                <Legend />
                <Bar dataKey="acertos" name="Acertos" fill="#16a34a" radius={[4, 4, 0, 0]} />
                <Bar dataKey="erros" name="Erros" fill="#fda4af" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Card>
        <Card>
          <h2 className="mb-2 font-bold">Evolução semanal</h2>
          <div className="h-60">
            <ResponsiveContainer>
              <LineChart data={d.semanal}>
                <CartesianGrid strokeDasharray="3 3" vertical={false} />
                <XAxis dataKey="semana" tick={{ fontSize: 11 }} />
                <YAxis domain={[0, 100]} tick={{ fontSize: 11 }} />
                <Tooltip formatter={(v) => `${v}%`} />
                <Line type="monotone" dataKey="taxa" name="Acertos" stroke="#4f1ae6" strokeWidth={2} connectNulls />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </Card>
      </div>

      <Card>
        <h2 className="mb-4 font-bold">Desempenho por disciplina</h2>
        {d.porDisciplina.length === 0 ? (
          <p className="text-sm text-slate-400">Responda questões para ver sua análise.</p>
        ) : (
          <div className="space-y-3">
            {d.porDisciplina.map((x) => (
              <div key={x.nome} className="grid grid-cols-[8rem_1fr_6rem] items-center gap-3 text-sm">
                <span className="truncate">{x.nome}</span>
                <BarraTaxa taxa={x.taxa} />
                <span className="text-right text-xs">
                  <b style={{ color: corDaTaxa(x.taxa) }}>{x.taxa}%</b>{" "}
                  <span className="text-slate-400">{x.acertos}/{x.total}</span>
                </span>
              </div>
            ))}
          </div>
        )}
      </Card>

      <div className="grid gap-4 lg:grid-cols-2">
        <Card>
          <h2 className="mb-3 font-bold">💪 Pontos fortes</h2>
          {d.pontosFortes.length === 0 ? <p className="text-sm text-slate-400">Ainda sem tópicos com 70% ou mais.</p> : (
            <ul className="space-y-2 text-sm">
              {d.pontosFortes.map((t) => (
                <li key={t.nome} className="flex justify-between"><span>{t.nome}</span><b className="text-green-600">{t.taxa}%</b></li>
              ))}
            </ul>
          )}
        </Card>
        <Card>
          <h2 className="mb-3 font-bold">📚 Conteúdos para melhorar</h2>
          {d.paraMelhorar.length === 0 ? <p className="text-sm text-slate-400">Nenhum tópico abaixo de 60%.</p> : (
            <ul className="space-y-2 text-sm">
              {d.paraMelhorar.map((t) => (
                <li key={t.nome} className="flex justify-between"><span>{t.nome}</span><b className="text-red-600">{t.taxa}%</b></li>
              ))}
            </ul>
          )}
        </Card>
      </div>
    </div>
  );
}
