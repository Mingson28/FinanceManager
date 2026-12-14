
import { useEffect, useState } from 'react'
import { NavLink, Outlet } from 'react-router-dom'
import authService from '../services/authService'

function Icon({ name }) {
  const common = {
    width: 18,
    height: 18,
    viewBox: '0 0 24 24',
    fill: 'none',
    stroke: 'currentColor',
    strokeWidth: 1.8,
    strokeLinecap: 'round',
    strokeLinejoin: 'round',
    'aria-hidden': true,
  }

  const icons = {
    dashboard: (
      <>
        <rect x="3" y="3" width="8" height="8" rx="2" />
        <rect x="13" y="3" width="8" height="5" rx="2" />
        <rect x="13" y="10" width="8" height="11" rx="2" />
        <rect x="3" y="13" width="8" height="8" rx="2" />
      </>
    ),
    transactions: (
      <>
        <path d="M7 7h14l-3-3" />
        <path d="M21 7l-3 3" />
        <path d="M17 17H3l3 3" />
        <path d="M3 17l3-3" />
      </>
    ),
    add: (
      <>
        <circle cx="12" cy="12" r="9" />
        <path d="M12 8v8M8 12h8" />
      </>
    ),
    income: (
      <>
        <path d="M12 19V5" />
        <path d="m5 12 7-7 7 7" />
        <path d="M5 19h14" />
      </>
    ),
    expense: (
      <>
        <path d="M12 5v14" />
        <path d="m5 12 7 7 7-7" />
        <path d="M5 5h14" />
      </>
    ),
    users: (
      <>
        <path d="M16 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
        <circle cx="10" cy="7" r="4" />
        <path d="M20 21v-2a4 4 0 0 0-3-3.87" />
        <path d="M16 3.13a4 4 0 0 1 0 7.75" />
      </>
    ),
    sun: (
      <>
        <circle cx="12" cy="12" r="4" />
        <path d="M12 2v2M12 20v2M4.93 4.93l1.42 1.42M17.65 17.65l1.42 1.42M2 12h2M20 12h2M4.93 19.07l1.42-1.42M17.65 6.35l1.42-1.42" />
      </>
    ),
    moon: (
      <path d="M20.9 13.1A8.5 8.5 0 0 1 10.9 3.1 8.5 8.5 0 1 0 20.9 13.1Z" />
    ),
    logout: (
      <>
        <path d="M10 17l5-5-5-5" />
        <path d="M15 12H3" />
        <path d="M12 3h6a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-6" />
      </>
    ),
  }

  return <svg {...common}>{icons[name]}</svg>
}

const menuFinanceiro = [
  { to: '/', label: 'Dashboard', icon: 'dashboard', end: true },
  { to: '/transacoes', label: 'Transações', icon: 'transactions' },
  { to: '/nova-transacao', label: 'Nova transação', icon: 'add' },
  { to: '/receitas', label: 'Receitas', icon: 'income' },
  { to: '/despesas', label: 'Despesas', icon: 'expense' },
]

const menuAdministrativo = [
  { to: '/admin', label: 'Gestão de contas', icon: 'users', end: true },
]

function Layout() {
  const perfil = authService.getPerfil()
  const isAdmin = perfil === 'ROLE_ADMIN'

  const [tema, setTema] = useState(() => {
    return localStorage.getItem('financeManagerTema') || 'claro'
  })

  useEffect(() => {
    localStorage.setItem('financeManagerTema', tema)
  }, [tema])

  const menuItems = isAdmin ? menuAdministrativo : menuFinanceiro

  function handleLogout() {
    authService.logout()
    window.location.href = '/'
  }

  function alternarTema() {
    setTema((temaActual) =>
      temaActual === 'claro' ? 'escuro' : 'claro'
    )
  }

  return (
    <div className="dashboard" data-theme={tema}>
      <aside className="sidebar">
        <div className="sidebar-brand">
          <div className="brand-logo">F</div>

          <div className="brand-info">
            <h2>FinanceManager</h2>
            <span>Personal Finance</span>
          </div>
        </div>

        <div className="sidebar-section-label">
          {isAdmin ? 'ADMINISTRAÇÃO' : 'MENU PRINCIPAL'}
        </div>

        <nav className="sidebar-nav">
          {menuItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) =>
                `sidebar-link ${isActive ? 'active' : ''}`
              }
            >
              <span className="sidebar-link-icon">
                <Icon name={item.icon} />
              </span>

              <span>{item.label}</span>
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-footer">
          <div className="sidebar-user-info">
            <div className="sidebar-user-avatar">
              {isAdmin ? 'A' : 'F'}
            </div>

            <div>
              <strong>
                {isAdmin ? 'Administrador' : 'FinanceManager'}
              </strong>

              <small>
                {isAdmin
                  ? 'Gestão de contas'
                  : 'Gestão financeira pessoal'}
              </small>
            </div>
          </div>

          <button
            type="button"
            className="logout-button"
            onClick={handleLogout}
          >
            <Icon name="logout" />
            <span>Terminar sessão</span>
          </button>
        </div>
      </aside>

      <button
        type="button"
        className="theme-floating-button"
        onClick={alternarTema}
        title={tema === 'claro' ? 'Activar tema escuro' : 'Activar tema claro'}
        aria-label={tema === 'claro' ? 'Activar tema escuro' : 'Activar tema claro'}
      >
        <Icon name={tema === 'claro' ? 'moon' : 'sun'} />
      </button>

      <main className="main-content">
        <Outlet />
      </main>
    </div>
  )
}

export default Layout
