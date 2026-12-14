
import { lazy, Suspense } from 'react'
import { Navigate, Route, Routes } from 'react-router-dom'

import Layout from './components/Layout'
import authService from './services/authService'

import './App.css'

const Login = lazy(() => import('./pages/Login'))
const Dashboard = lazy(() => import('./pages/Dashboard'))
const NovaTransacao = lazy(() => import('./pages/NovaTransacao'))
const Transacoes = lazy(() => import('./pages/Transacoes'))
const EditarTransacao = lazy(() => import('./EditarTransacao'))
const Receitas = lazy(() => import('./pages/Receitas'))
const Despesas = lazy(() => import('./pages/Despesas'))
const RedefinirSenha = lazy(() => import('./pages/RedefinirSenha'))
const AdminDashboard = lazy(() => import('./pages/AdminDashboard'))

function App() {
  const autenticado = authService.isAuthenticated()
  const perfil = authService.getPerfil()

  return (
    <Suspense fallback={<div className="page-loading">A carregar FinanceManager...</div>}>
      <Routes>
        <Route
          path="/redefinir-senha"
          element={<RedefinirSenha />}
        />

        {!autenticado ? (
          <Route path="*" element={<Login />} />
        ) : perfil === 'ROLE_ADMIN' ? (
          <Route element={<Layout />}>
            <Route path="/admin" element={<AdminDashboard />} />

            <Route
              path="/"
              element={<Navigate to="/admin" replace />}
            />

            <Route
              path="*"
              element={<Navigate to="/admin" replace />}
            />
          </Route>
        ) : perfil === 'ROLE_USER' ? (
          <Route element={<Layout />}>
            <Route path="/" element={<Dashboard />} />

            <Route path="/transacoes" element={<Transacoes />} />

            <Route path="/nova-transacao" element={<NovaTransacao />} />

            <Route
              path="/transacoes/editar/:id"
              element={<EditarTransacao />}
            />

            <Route path="/receitas" element={<Receitas />} />

            <Route path="/despesas" element={<Despesas />} />

            <Route
              path="/admin"
              element={<Navigate to="/" replace />}
            />

            <Route
              path="*"
              element={<Navigate to="/" replace />}
            />
          </Route>
        ) : (
          <Route path="*" element={<Login />} />
        )}
      </Routes>
    </Suspense>
  )
}

export default App
