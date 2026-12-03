import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import ProtectedRoute from "./components/ProtectedRoute";
import Layout from "./components/Layout";
import LoginPage from "./pages/LoginPage";
import CadastroPage from "./pages/CadastroPage";
import RecuperarSenhaPage from "./pages/RecuperarSenhaPage";
import InicioPage from "./pages/InicioPage";
import ListaQuestoesPage from "./pages/ListaQuestoesPage";
import SimuladosPage from "./pages/SimuladosPage";
import ExecucaoPage from "./pages/ExecucaoPage";
import DesempenhoPage from "./pages/DesempenhoPage";
import PerfilPage from "./pages/PerfilPage";

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/cadastro" element={<CadastroPage />} />
        <Route path="/recuperar-senha" element={<RecuperarSenhaPage />} />
        <Route element={<ProtectedRoute />}>
          <Route element={<Layout />}>
            <Route path="/" element={<InicioPage />} />
            <Route path="/questoes" element={<ListaQuestoesPage />} />
            <Route path="/simulados" element={<SimuladosPage />} />
            <Route path="/prova/:tentativaId" element={<ExecucaoPage />} />
            <Route path="/desempenho" element={<DesempenhoPage />} />
            <Route path="/perfil" element={<PerfilPage />} />
          </Route>
        </Route>
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
