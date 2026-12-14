
import { useState } from 'react'
import authService from '../services/authService'
import './Login.css'

function obterMensagemErro(error, operacao) {
  const status = error.response?.status

  if (status === 401 || status === 403) {
    return operacao === 'login'
      ? 'O email ou a palavra-passe estão incorrectos. Verifica os teus dados e tenta novamente.'
      : 'Não foi possível concluir esta operação. Verifica os teus dados.'
  }

  if (status === 400) {
    return (
      error.response?.data?.mensagem ||
      error.response?.data?.erro ||
      'Os dados introduzidos são inválidos. Verifica e tenta novamente.'
    )
  }

  if (status === 409) {
    return 'Este email já está registado. Experimenta iniciar sessão.'
  }

  if (!error.response) {
    return 'Não foi possível estabelecer ligação ao servidor. Verifica se o sistema está activo e tenta novamente.'
  }

  return (
    error.response?.data?.mensagem ||
    'Ocorreu um erro inesperado. Tenta novamente.'
  )
}

function FieldIcon({ name }) {
  const common = {
    width: 19,
    height: 19,
    viewBox: '0 0 24 24',
    fill: 'none',
    stroke: 'currentColor',
    strokeWidth: 1.8,
    strokeLinecap: 'round',
    strokeLinejoin: 'round',
    'aria-hidden': true,
  }

  const icons = {
    user: (
      <>
        <circle cx="12" cy="8" r="4" />
        <path d="M5 21v-2a7 7 0 0 1 14 0v2" />
      </>
    ),
    email: (
      <>
        <rect x="3" y="5" width="18" height="14" rx="3" />
        <path d="m3 7 9 6 9-6" />
      </>
    ),
    lock: (
      <>
        <rect x="4" y="10" width="16" height="11" rx="2" />
        <path d="M8 10V7a4 4 0 0 1 8 0v3" />
        <path d="M12 14v3" />
      </>
    ),
    eye: (
      <>
        <path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12Z" />
        <circle cx="12" cy="12" r="3" />
      </>
    ),
    eyeOff: (
      <>
        <path d="m3 3 18 18" />
        <path d="M10.6 10.6a2 2 0 0 0 2.8 2.8" />
        <path d="M9.9 5.2A11 11 0 0 1 12 5c6.5 0 10 7 10 7a15 15 0 0 1-3 3.8" />
        <path d="M6.2 6.2C3.5 8 2 12 2 12s3.5 7 10 7c1.3 0 2.5-.3 3.6-.7" />
      </>
    ),
  }

  return <svg {...common}>{icons[name]}</svg>
}

function Login() {
  const [modoRegisto, setModoRegisto] = useState(false)
  const [modoRecuperacao, setModoRecuperacao] = useState(false)

  const [nome, setNome] = useState('')
  const [email, setEmail] = useState('')
  const [senha, setSenha] = useState('')

  const [mostrarSenha, setMostrarSenha] = useState(false)

  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const [carregando, setCarregando] = useState(false)

  function alternarModo() {
    setModoRegisto(!modoRegisto)
    setModoRecuperacao(false)
    setNome('')
    setEmail('')
    setSenha('')
    setMostrarSenha(false)
    setErro('')
    setSucesso('')
  }

  function abrirRecuperacao() {
    setModoRecuperacao(true)
    setModoRegisto(false)
    setSenha('')
    setMostrarSenha(false)
    setErro('')
    setSucesso('')
  }

  function voltarAoLogin() {
    setModoRecuperacao(false)
    setModoRegisto(false)
    setSenha('')
    setErro('')
    setSucesso('')
  }

  async function handleLogin(event) {
    event.preventDefault()

    setErro('')
    setSucesso('')
    setCarregando(true)

    try {
      await authService.login(email, senha)
      window.location.href = '/'
    } catch (error) {
      setErro(obterMensagemErro(error, 'login'))
    } finally {
      setCarregando(false)
    }
  }

  async function handleRegisto(event) {
    event.preventDefault()

    setErro('')
    setSucesso('')
    setCarregando(true)

    try {
      await authService.registar(nome, email, senha)

      setSucesso('Conta criada com sucesso! Já podes iniciar sessão.')
      setModoRegisto(false)
      setNome('')
      setSenha('')
      setMostrarSenha(false)
    } catch (error) {
      setErro(obterMensagemErro(error, 'registo'))
    } finally {
      setCarregando(false)
    }
  }

  async function handleRecuperacao(event) {
    event.preventDefault()

    setErro('')
    setSucesso('')
    setCarregando(true)

    try {
      await authService.solicitarRecuperacao(email)

      setSucesso(
        'Se o email estiver registado, receberás uma mensagem com o link para recuperar a tua palavra-passe. Verifica também a pasta de spam.'
      )
    } catch (error) {
      setErro(obterMensagemErro(error, 'recuperacao'))
    } finally {
      setCarregando(false)
    }
  }

  const titulo = modoRecuperacao
    ? 'Recuperar palavra-passe'
    : modoRegisto
      ? 'Criar conta'
      : 'Iniciar sessão'

  return (
    <div className="login-page auth-page">

      <div className="auth-background">
        <div className="auth-orb auth-orb-one"></div>
        <div className="auth-orb auth-orb-two"></div>
        <div className="auth-orb auth-orb-three"></div>
        <div className="auth-grid"></div>
      </div>

      <section className="auth-showcase">

        <div className="showcase-brand">
          <div className="showcase-logo">F</div>
          <span>FinanceManager</span>
        </div>

        <div className="showcase-content">
          <span className="showcase-label">
            <span className="status-dot"></span>
            GESTÃO FINANCEIRA INTELIGENTE
          </span>

          <h1>
            O controlo das tuas
            <span> finanças começa aqui.</span>
          </h1>

          <p className="showcase-description">
            Organiza as tuas receitas, acompanha as despesas
            e toma decisões financeiras com mais confiança.
            Tudo num único lugar.
          </p>

          <div className="showcase-features">
            <div>
              <span className="feature-icon">↗</span>
              Gestão de receitas
            </div>

            <div>
              <span className="feature-icon">◈</span>
              Controlo de despesas
            </div>

            <div>
              <span className="feature-icon">▥</span>
              Relatórios financeiros
            </div>
          </div>

          <div className="finance-visual">

            <div className="floating-card balance-preview">
              <div className="preview-card-header">
                <span>Saldo disponível</span>
                <span className="preview-icon">◉</span>
              </div>

              <strong>28.450,00 MT</strong>

              <div className="balance-preview-footer">
                <span>Visão geral financeira</span>
                <span className="preview-positive">+12,8%</span>
              </div>
            </div>

            <div className="floating-card income-preview">
              <span className="preview-small-label">Receitas</span>
              <strong>+ 35.000 MT</strong>
              <span className="preview-positive">↑ Entradas</span>
            </div>

            <div className="floating-card expense-preview">
              <span className="preview-small-label">Despesas</span>
              <strong>- 6.550 MT</strong>
              <span className="preview-expense">↓ Saídas</span>
            </div>

            <div className="floating-card chart-preview">
              <div className="chart-preview-header">
                <span>Atividade financeira</span>
                <span>7 dias</span>
              </div>

              <div className="preview-chart-bars">
                {[35, 55, 42, 75, 48, 90, 65].map((altura, index) => (
                  <div
                    key={index}
                    className="preview-chart-bar"
                    style={{ height: `${altura}%` }}
                  ></div>
                ))}
              </div>
            </div>

            <div className="visual-decoration decoration-one"></div>
            <div className="visual-decoration decoration-two"></div>

          </div>
        </div>

        <div className="showcase-footer">
          <span>MS-SysTech © 2026</span>
          <span>Gestão financeira pessoal</span>
        </div>

      </section>

      <section className="auth-form-panel">

        <div className="mobile-brand">
          <div className="showcase-logo">F</div>
          <span>FinanceManager</span>
        </div>

        <div className="auth-form-container">

          <div
            key={modoRecuperacao ? 'recuperacao' : modoRegisto ? 'registo' : 'login'}
            className="auth-form-content"
          >

            <div className="form-heading">
              <span className="form-welcome">
                {modoRecuperacao
                  ? 'RECUPERAÇÃO DE CONTA'
                  : modoRegisto
                    ? 'JUNTA-TE A NÓS'
                    : 'BEM-VINDO DE VOLTA'}
              </span>

              <h2>{titulo}</h2>

              <p>
                {modoRecuperacao
                  ? 'Introduz o email associado à tua conta. Enviaremos um link para criares uma nova palavra-passe.'
                  : modoRegisto
                    ? 'Preenche os dados abaixo para começares.'
                    : 'Introduz os teus dados para acederes à tua conta.'}
              </p>
            </div>

            <form
              onSubmit={
                modoRecuperacao
                  ? handleRecuperacao
                  : modoRegisto
                    ? handleRegisto
                    : handleLogin
              }
            >

              {modoRegisto && (
                <div className="form-group">
                  <label htmlFor="nome">Nome completo</label>

                  <div className="auth-input-wrapper">
                    <span className="auth-input-icon">
                      <FieldIcon name="user" />
                    </span>

                    <input
                      id="nome"
                      type="text"
                      placeholder="Introduz o teu nome"
                      value={nome}
                      onChange={(event) => setNome(event.target.value)}
                      required
                      autoComplete="name"
                    />
                  </div>
                </div>
              )}

              <div className="form-group">
                <label htmlFor="email">Email</label>

                <div className="auth-input-wrapper">
                  <span className="auth-input-icon">
                    <FieldIcon name="email" />
                  </span>

                  <input
                    id="email"
                    type="email"
                    placeholder="exemplo@email.com"
                    value={email}
                    onChange={(event) => setEmail(event.target.value)}
                    required
                    autoComplete="email"
                  />
                </div>
              </div>

              {!modoRecuperacao && (
                <div className="form-group">
                  <label htmlFor="senha">Palavra-passe</label>

                  <div className="auth-input-wrapper password-input-wrapper">
                    <span className="auth-input-icon">
                      <FieldIcon name="lock" />
                    </span>

                    <input
                      id="senha"
                      type={mostrarSenha ? 'text' : 'password'}
                      placeholder="Introduz a tua palavra-passe"
                      value={senha}
                      onChange={(event) => setSenha(event.target.value)}
                      required
                      autoComplete={
                        modoRegisto ? 'new-password' : 'current-password'
                      }
                    />

                    <button
                      type="button"
                      className="password-toggle"
                      onClick={() => setMostrarSenha(!mostrarSenha)}
                      aria-label={
                        mostrarSenha
                          ? 'Ocultar palavra-passe'
                          : 'Mostrar palavra-passe'
                      }
                      aria-pressed={mostrarSenha}
                      title={
                        mostrarSenha
                          ? 'Ocultar palavra-passe'
                          : 'Mostrar palavra-passe'
                      }
                    >
                      <FieldIcon name={mostrarSenha ? 'eyeOff' : 'eye'} />
                    </button>
                  </div>
                </div>
              )}

              {!modoRegisto && !modoRecuperacao && (
                <div className="auth-switch recovery-request-switch">
                  <button
                    type="button"
                    onClick={abrirRecuperacao}
                    disabled={carregando}
                  >
                    Esqueceu a palavra-passe?
                  </button>
                </div>
              )}

              {erro && (
                <div className="login-error" role="alert">
                  {erro}
                </div>
              )}

              {sucesso && (
                <div className="login-success" role="status">
                  {sucesso}
                </div>
              )}

              <button
                type="submit"
                className="auth-submit-button"
                disabled={carregando || (modoRecuperacao && Boolean(sucesso))}
              >
                {carregando
                  ? 'A processar...'
                  : modoRecuperacao
                    ? 'Enviar link de recuperação'
                    : modoRegisto
                      ? 'Criar a minha conta'
                      : 'Entrar na minha conta'}

                {!carregando && <span>→</span>}
              </button>

            </form>

            <div className="auth-switch">
              {modoRecuperacao ? (
                <>
                  <span>Já te lembras da palavra-passe?</span>

                  <button
                    type="button"
                    onClick={voltarAoLogin}
                    disabled={carregando}
                  >
                    Voltar ao Login
                  </button>
                </>
              ) : (
                <>
                  <span>
                    {modoRegisto
                      ? 'Já tens uma conta?'
                      : 'Ainda não tens uma conta?'}
                  </span>

                  <button
                    type="button"
                    onClick={alternarModo}
                    disabled={carregando}
                  >
                    {modoRegisto ? 'Iniciar sessão' : 'Criar conta'}
                  </button>
                </>
              )}
            </div>

          </div>

          <div className="auth-security-note">
            <span>◈</span>
            A tua gestão financeira num só lugar.
          </div>

        </div>

      </section>

    </div>
  )
}

export default Login
