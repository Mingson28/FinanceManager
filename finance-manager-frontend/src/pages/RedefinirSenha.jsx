
import { useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import authService from '../services/authService'
import './Login.css'
import './RedefinirSenha.css'

function RedefinirSenha() {
  const [searchParams] = useSearchParams()
  const token = searchParams.get('token')

  const [novaSenha, setNovaSenha] = useState('')
  const [confirmarSenha, setConfirmarSenha] = useState('')
  const [mostrarSenha, setMostrarSenha] = useState(false)

  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const [carregando, setCarregando] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()

    setErro('')
    setSucesso('')

    if (!token) {
      setErro('O link de recuperação é inválido. Solicita um novo link.')
      return
    }

    if (novaSenha.length < 8) {
      setErro('A palavra-passe deve ter pelo menos 8 caracteres.')
      return
    }

    if (novaSenha !== confirmarSenha) {
      setErro('As palavras-passe não coincidem. Verifica e tenta novamente.')
      return
    }

    setCarregando(true)

    try {
      const response = await authService.redefinirSenha(token, novaSenha)

      setSucesso(
        response.data?.mensagem ||
        'Palavra-passe redefinida com sucesso! Já podes iniciar sessão.'
      )

      setNovaSenha('')
      setConfirmarSenha('')
    } catch (error) {
      setErro(
        error.response?.data?.mensagem ||
        error.response?.data?.erro ||
        error.response?.data?.message ||
        'Não foi possível redefinir a palavra-passe. O link pode ter expirado ou já ter sido utilizado.'
      )
    } finally {
      setCarregando(false)
    }
  }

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
            SEGURANÇA DA TUA CONTA
          </span>

          <h1>
            A tua conta está
            <span> nas tuas mãos.</span>
          </h1>

          <p className="showcase-description">
            Estamos aqui para ajudar a recuperar o acesso à tua conta.
            Define uma nova palavra-passe e continua a gerir as tuas
            finanças com segurança e confiança.
          </p>

          <div className="showcase-features">
            <div>
              <span className="feature-icon">◈</span>
              Recuperação segura
            </div>

            <div>
              <span className="feature-icon">✓</span>
              Protecção da conta
            </div>

            <div>
              <span className="feature-icon">⌁</span>
              Acesso renovado
            </div>
          </div>

          <div className="recovery-visual">
            <div className="recovery-lock">
              <svg
                width="75"
                height="75"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="1.2"
                strokeLinecap="round"
                strokeLinejoin="round"
                aria-hidden="true"
              >
                <rect x="3" y="10" width="18" height="11" rx="2" />
                <path d="M7 10V7a5 5 0 0 1 10 0v3" />
                <circle cx="12" cy="15" r="1.5" />
                <path d="M12 16.5v2" />
              </svg>
            </div>

            <div className="recovery-orbit recovery-orbit-one"></div>
            <div className="recovery-orbit recovery-orbit-two"></div>
          </div>

        </div>

        <div className="showcase-footer">
          <span>FinanceManager © 2026</span>
          <span>Gestão financeira pessoal</span>
        </div>

      </section>

      <section className="auth-form-panel">

        <div className="mobile-brand">
          <div className="showcase-logo">F</div>
          <span>FinanceManager</span>
        </div>

        <div className="auth-form-container">

          <div className="auth-form-content">

            <div className="form-heading">
              <span className="form-welcome">
                RECUPERAÇÃO DE CONTA
              </span>

              <h2>Nova palavra-passe</h2>

              <p>
                Introduz a tua nova palavra-passe e confirma-a
                para concluir a recuperação da tua conta.
              </p>
            </div>

            {!token ? (
              <div className="login-error" role="alert">
                O link de recuperação não contém um token válido.
                Solicita um novo link de recuperação.
              </div>
            ) : (
              <form onSubmit={handleSubmit}>

                <div className="form-group">
                  <label htmlFor="novaSenha">
                    Nova palavra-passe
                  </label>

                  <div className="auth-input-wrapper password-input-wrapper">
                    <span className="auth-input-icon">
                      <svg
                        width="19"
                        height="19"
                        viewBox="0 0 24 24"
                        fill="none"
                        stroke="currentColor"
                        strokeWidth="1.8"
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        aria-hidden="true"
                      >
                        <rect x="4" y="10" width="16" height="11" rx="2" />
                        <path d="M8 10V7a4 4 0 0 1 8 0v3" />
                      </svg>
                    </span>

                    <input
                      id="novaSenha"
                      type={mostrarSenha ? 'text' : 'password'}
                      placeholder="Introduz a nova palavra-passe"
                      value={novaSenha}
                      onChange={(event) => setNovaSenha(event.target.value)}
                      minLength={8}
                      required
                      autoComplete="new-password"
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
                    >
                      {mostrarSenha ? '◉' : '◎'}
                    </button>
                  </div>

                  <small className="recovery-hint">
                    Mínimo de 8 caracteres.
                  </small>
                </div>

                <div className="form-group">
                  <label htmlFor="confirmarSenha">
                    Confirmar palavra-passe
                  </label>

                  <div className="auth-input-wrapper password-input-wrapper">
                    <span className="auth-input-icon">
                      <svg
                        width="19"
                        height="19"
                        viewBox="0 0 24 24"
                        fill="none"
                        stroke="currentColor"
                        strokeWidth="1.8"
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        aria-hidden="true"
                      >
                        <rect x="4" y="10" width="16" height="11" rx="2" />
                        <path d="M8 10V7a4 4 0 0 1 8 0v3" />
                      </svg>
                    </span>

                    <input
                      id="confirmarSenha"
                      type={mostrarSenha ? 'text' : 'password'}
                      placeholder="Confirma a nova palavra-passe"
                      value={confirmarSenha}
                      onChange={(event) => setConfirmarSenha(event.target.value)}
                      required
                      autoComplete="new-password"
                    />
                  </div>
                </div>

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
                  disabled={carregando || Boolean(sucesso)}
                >
                  {carregando
                    ? 'A actualizar...'
                    : sucesso
                      ? 'Palavra-passe actualizada'
                      : 'Guardar nova palavra-passe'}

                  {!carregando && !sucesso && <span>→</span>}
                </button>

              </form>
            )}

            <div className="auth-switch">
              <span>Já te lembras da palavra-passe?</span>

              <Link to="/" className="recovery-login-link">
                Voltar ao Login
              </Link>
            </div>

          </div>

          <div className="auth-security-note">
            <span>◈</span>
            A tua segurança é a nossa prioridade.
          </div>

        </div>

      </section>

    </div>
  )
}

export default RedefinirSenha
