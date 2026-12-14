
import { useCallback, useEffect, useMemo, useState } from 'react'
import api from '../services/api'

function CircularStat({ titulo, valor, percentagem, cor, icone }) {
  const progresso = Math.min(100, Math.max(0, percentagem))

  return (
    <article className="admin-circle-card">
      <div
        className="admin-stat-icon"
        style={{ color: cor }}
        aria-hidden="true"
      >
        {icone}
      </div>

      <div
        className="admin-stat-circle"
        style={{
          background: `conic-gradient(${cor} ${progresso}%, #e8edf5 ${progresso}% 100%)`,
        }}
      >
        <div className="admin-stat-circle-inner">
          <strong>{valor}</strong>
          <small>{Math.round(progresso)}%</small>
        </div>
      </div>

      <h3>{titulo}</h3>
    </article>
  )
}

function obterIniciais(nome) {
  return (nome || 'Utilizador')
    .trim()
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((parte) => parte.charAt(0).toUpperCase())
    .join('')
}

function AdminDashboard() {
  const [usuarios, setUsuarios] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')
  const [mensagem, setMensagem] = useState('')
  const [acaoEmCurso, setAcaoEmCurso] = useState(null)

  const [usuarioSelecionado, setUsuarioSelecionado] = useState(null)

  const [pesquisa, setPesquisa] = useState('')
  const [filtroPerfil, setFiltroPerfil] = useState('TODOS')
  const [filtroEstado, setFiltroEstado] = useState('TODOS')

  const [paginaAtual, setPaginaAtual] = useState(1)
  const [itensPorPagina, setItensPorPagina] = useState(5)

  const [ordenacao, setOrdenacao] = useState({
    campo: 'nome',
    direcao: 'asc',
  })

  const carregarUsuarios = useCallback(async () => {
    try {
      setCarregando(true)
      setErro('')

      const response = await api.get('/admin/usuarios')

      if (!Array.isArray(response.data)) {
        throw new Error('A resposta do servidor não contém uma lista válida.')
      }

      setUsuarios(response.data)
    } catch (error) {
      setErro(
        error.response?.data?.message ||
        error.message ||
        'Não foi possível carregar as contas dos utilizadores.'
      )
    } finally {
      setCarregando(false)
    }
  }, [])

  useEffect(() => {
    carregarUsuarios()
  }, [carregarUsuarios])

  useEffect(() => {
    setPaginaAtual(1)
  }, [pesquisa, filtroPerfil, filtroEstado, itensPorPagina])

  useEffect(() => {
    function fecharComEscape(event) {
      if (event.key === 'Escape') {
        setUsuarioSelecionado(null)
      }
    }

    window.addEventListener('keydown', fecharComEscape)

    return () => {
      window.removeEventListener('keydown', fecharComEscape)
    }
  }, [])

  async function alterarPerfil(usuario) {
    const novoPerfil =
      usuario.perfil === 'ROLE_ADMIN' ? 'ROLE_USER' : 'ROLE_ADMIN'

    const confirmado = window.confirm(
      `Pretende alterar o perfil de ${usuario.nome} para ${novoPerfil}?`
    )

    if (!confirmado) return

    try {
      setAcaoEmCurso(usuario.id)
      setMensagem('')
      setErro('')

      await api.patch(`/admin/usuarios/${usuario.id}/perfil`, {
        perfil: novoPerfil,
      })

      setMensagem('Perfil actualizado com sucesso.')
      await carregarUsuarios()
    } catch (error) {
      setErro(
        error.response?.data?.message ||
        'Não foi possível alterar o perfil.'
      )
    } finally {
      setAcaoEmCurso(null)
    }
  }

  async function alterarEstado(usuario) {
    const novoEstado = !usuario.ativo

    const confirmado = window.confirm(
      `Pretende ${novoEstado ? 'activar' : 'desactivar'} a conta de ${usuario.nome}?`
    )

    if (!confirmado) return

    try {
      setAcaoEmCurso(usuario.id)
      setMensagem('')
      setErro('')

      await api.patch(`/admin/usuarios/${usuario.id}/estado`, {
        ativo: novoEstado,
      })

      setMensagem('Estado da conta actualizado com sucesso.')
      await carregarUsuarios()
    } catch (error) {
      setErro(
        error.response?.data?.message ||
        'Não foi possível alterar o estado da conta.'
      )
    } finally {
      setAcaoEmCurso(null)
    }
  }

  async function eliminarUsuario(usuario) {
    const confirmado = window.confirm(
      `Tem a certeza de que pretende eliminar a conta de ${usuario.nome}?`
    )

    if (!confirmado) return

    try {
      setAcaoEmCurso(usuario.id)
      setMensagem('')
      setErro('')

      await api.delete(`/admin/usuarios/${usuario.id}`)

      setUsuarioSelecionado(null)
      setMensagem('Operação de eliminação concluída com sucesso.')

      await carregarUsuarios()
    } catch (error) {
      setErro(
        error.response?.data?.message ||
        'Não foi possível eliminar a conta.'
      )
    } finally {
      setAcaoEmCurso(null)
    }
  }

  const totalUsuarios = usuarios.length

  const usuariosAtivos = usuarios.filter(
    (usuario) => usuario.ativo
  ).length

  const usuariosInativos = totalUsuarios - usuariosAtivos

  const totalAdministradores = usuarios.filter(
    (usuario) => usuario.perfil === 'ROLE_ADMIN'
  ).length

  const totalUtilizadores = usuarios.filter(
    (usuario) => usuario.perfil === 'ROLE_USER'
  ).length

  function calcularPercentagem(valor) {
    return totalUsuarios > 0
      ? (valor / totalUsuarios) * 100
      : 0
  }

  const usuariosFiltrados = useMemo(() => {
    return usuarios.filter((usuario) => {
      const termo = pesquisa.trim().toLowerCase()

      const correspondePesquisa =
        usuario.nome?.toLowerCase().includes(termo) ||
        usuario.email?.toLowerCase().includes(termo)

      const correspondePerfil =
        filtroPerfil === 'TODOS' ||
        usuario.perfil === filtroPerfil

      const correspondeEstado =
        filtroEstado === 'TODOS' ||
        (filtroEstado === 'ATIVO' && usuario.ativo) ||
        (filtroEstado === 'INATIVO' && !usuario.ativo)

      return (
        correspondePesquisa &&
        correspondePerfil &&
        correspondeEstado
      )
    })
  }, [usuarios, pesquisa, filtroPerfil, filtroEstado])

  const usuariosOrdenados = useMemo(() => {
    return [...usuariosFiltrados].sort((a, b) => {
      let valorA
      let valorB

      if (ordenacao.campo === 'estado') {
        valorA = a.ativo ? 1 : 0
        valorB = b.ativo ? 1 : 0
      } else {
        valorA = String(a[ordenacao.campo] || '').toLowerCase()
        valorB = String(b[ordenacao.campo] || '').toLowerCase()
      }

      if (valorA < valorB) {
        return ordenacao.direcao === 'asc' ? -1 : 1
      }

      if (valorA > valorB) {
        return ordenacao.direcao === 'asc' ? 1 : -1
      }

      return 0
    })
  }, [usuariosFiltrados, ordenacao])

  const totalFiltrado = usuariosOrdenados.length
  const totalPaginas = Math.ceil(totalFiltrado / itensPorPagina)

  const paginaSegura = Math.min(
    paginaAtual,
    Math.max(totalPaginas, 1)
  )

  const inicio = (paginaSegura - 1) * itensPorPagina
  const fim = inicio + itensPorPagina

  const usuariosPaginados = usuariosOrdenados.slice(inicio, fim)

  function ordenarPor(campo) {
    setOrdenacao((actual) => ({
      campo,
      direcao:
        actual.campo === campo && actual.direcao === 'asc'
          ? 'desc'
          : 'asc',
    }))

    setPaginaAtual(1)
  }

  function indicadorOrdenacao(campo) {
    if (ordenacao.campo !== campo) return '↕'
    return ordenacao.direcao === 'asc' ? '↑' : '↓'
  }

  function limparFiltros() {
    setPesquisa('')
    setFiltroPerfil('TODOS')
    setFiltroEstado('TODOS')
    setPaginaAtual(1)
  }

  function abrirDetalhes(usuario) {
    setUsuarioSelecionado(usuario)
  }

  function fecharDetalhes() {
    setUsuarioSelecionado(null)
  }

  return (
    <div className="admin-dashboard">
      <header className="admin-header">
        <div>
          <span className="admin-eyebrow">PAINEL DE CONTROLO</span>
          <h1>Administração</h1>
          <p>Gestão de contas e permissões dos utilizadores.</p>
        </div>

        <button
          type="button"
          className="admin-refresh-button"
          onClick={carregarUsuarios}
          disabled={carregando}
        >
          {carregando ? 'A actualizar...' : 'Actualizar lista'}
        </button>
      </header>

      {erro && (
        <div className="admin-alert admin-alert-error" role="alert">
          {erro}
        </div>
      )}

      {mensagem && (
        <div className="admin-alert admin-alert-success" role="status">
          {mensagem}
        </div>
      )}

      <section className="admin-stats-circles">
        <CircularStat
          titulo="Total de contas"
          valor={totalUsuarios}
          percentagem={calcularPercentagem(totalUsuarios)}
          cor="#2563eb"
          icone="▦"
        />

        <CircularStat
          titulo="Contas activas"
          valor={usuariosAtivos}
          percentagem={calcularPercentagem(usuariosAtivos)}
          cor="#16a34a"
          icone="✓"
        />

        <CircularStat
          titulo="Contas inactivas"
          valor={usuariosInativos}
          percentagem={calcularPercentagem(usuariosInativos)}
          cor="#dc2626"
          icone="×"
        />

        <CircularStat
          titulo="Administradores"
          valor={totalAdministradores}
          percentagem={calcularPercentagem(totalAdministradores)}
          cor="#9333ea"
          icone="◆"
        />

        <CircularStat
          titulo="Utilizadores"
          valor={totalUtilizadores}
          percentagem={calcularPercentagem(totalUtilizadores)}
          cor="#ea580c"
          icone="●"
        />
      </section>

      <section className="admin-users-section">
        <div className="admin-section-heading">
          <div>
            <h2>Contas registadas</h2>
            <p>Consulte e administre as contas da plataforma.</p>
          </div>

          <span>
            {totalFiltrado} de {totalUsuarios} conta(s)
          </span>
        </div>

        <div className="admin-filters">
          <input
            type="search"
            className="admin-search-input"
            placeholder="Pesquisar por nome ou email..."
            value={pesquisa}
            onChange={(event) => setPesquisa(event.target.value)}
          />

          <select
            className="admin-filter-select"
            value={filtroPerfil}
            onChange={(event) => setFiltroPerfil(event.target.value)}
          >
            <option value="TODOS">Todos os perfis</option>
            <option value="ROLE_ADMIN">Administradores</option>
            <option value="ROLE_USER">Utilizadores</option>
          </select>

          <select
            className="admin-filter-select"
            value={filtroEstado}
            onChange={(event) => setFiltroEstado(event.target.value)}
          >
            <option value="TODOS">Todos os estados</option>
            <option value="ATIVO">Activos</option>
            <option value="INATIVO">Inactivos</option>
          </select>

          <button
            type="button"
            className="admin-clear-filters"
            onClick={limparFiltros}
          >
            Limpar filtros
          </button>
        </div>

        {carregando ? (
          <div className="admin-loading">
            A carregar contas...
          </div>
        ) : usuarios.length === 0 ? (
          <div className="admin-empty">
            Não existem contas registadas.
          </div>
        ) : totalFiltrado === 0 ? (
          <div className="admin-empty">
            Nenhuma conta corresponde aos filtros seleccionados.
          </div>
        ) : (
          <>
            <div className="admin-table-wrapper">
              <table className="admin-users-table">
                <thead>
                  <tr>
                    <th>
                      <button
                        type="button"
                        className="admin-sort-button"
                        onClick={() => ordenarPor('nome')}
                      >
                        Utilizador {indicadorOrdenacao('nome')}
                      </button>
                    </th>

                    <th>
                      <button
                        type="button"
                        className="admin-sort-button"
                        onClick={() => ordenarPor('email')}
                      >
                        Email {indicadorOrdenacao('email')}
                      </button>
                    </th>

                    <th>
                      <button
                        type="button"
                        className="admin-sort-button"
                        onClick={() => ordenarPor('perfil')}
                      >
                        Perfil {indicadorOrdenacao('perfil')}
                      </button>
                    </th>

                    <th>
                      <button
                        type="button"
                        className="admin-sort-button"
                        onClick={() => ordenarPor('estado')}
                      >
                        Estado {indicadorOrdenacao('estado')}
                      </button>
                    </th>

                    <th>Acções</th>
                  </tr>
                </thead>

                <tbody>
                  {usuariosPaginados.map((usuario) => (
                    <tr key={usuario.id}>
                      <td>
                        <div className="admin-user-identity">
                          <div
                            className="admin-user-avatar"
                            aria-hidden="true"
                          >
                            {obterIniciais(usuario.nome)}
                          </div>

                          <div className="admin-user-info">
                            <strong>
                              {usuario.nome || 'Utilizador'}
                            </strong>
                            <small>Conta #{usuario.id}</small>
                          </div>
                        </div>
                      </td>

                      <td>{usuario.email}</td>

                      <td>
                        <span
                          className={`admin-role ${
                            usuario.perfil === 'ROLE_ADMIN'
                              ? 'admin-role-admin'
                              : 'admin-role-user'
                          }`}
                        >
                          {usuario.perfil === 'ROLE_ADMIN'
                            ? 'Administrador'
                            : 'Utilizador'}
                        </span>
                      </td>

                      <td>
                        <span
                          className={`admin-status ${
                            usuario.ativo
                              ? 'admin-status-active'
                              : 'admin-status-inactive'
                          }`}
                        >
                          {usuario.ativo ? 'Activa' : 'Inactiva'}
                        </span>
                      </td>

                      <td>
                        <div className="admin-actions">
                          <button
                            type="button"
                            onClick={() => abrirDetalhes(usuario)}
                          >
                            Ver detalhes
                          </button>

                          <button
                            type="button"
                            onClick={() => alterarPerfil(usuario)}
                            disabled={acaoEmCurso === usuario.id}
                          >
                            Alterar perfil
                          </button>

                          <button
                            type="button"
                            onClick={() => alterarEstado(usuario)}
                            disabled={acaoEmCurso === usuario.id}
                          >
                            {usuario.ativo ? 'Desactivar' : 'Activar'}
                          </button>

                          <button
                            type="button"
                            className="admin-delete-button"
                            onClick={() => eliminarUsuario(usuario)}
                            disabled={acaoEmCurso === usuario.id}
                          >
                            Eliminar
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="admin-pagination">
              <div className="admin-pagination-info">
                A mostrar {inicio + 1}–{Math.min(fim, totalFiltrado)} de {totalFiltrado} contas
              </div>

              <div className="admin-pagination-controls">
                <label htmlFor="admin-page-size">
                  Por página:
                </label>

                <select
                  id="admin-page-size"
                  value={itensPorPagina}
                  onChange={(event) =>
                    setItensPorPagina(Number(event.target.value))
                  }
                >
                  <option value={5}>5</option>
                  <option value={10}>10</option>
                  <option value={15}>15</option>
                </select>

                <button
                  type="button"
                  onClick={() =>
                    setPaginaAtual((pagina) => Math.max(1, pagina - 1))
                  }
                  disabled={paginaSegura <= 1}
                >
                  Anterior
                </button>

                <span>
                  Página {paginaSegura} de {Math.max(totalPaginas, 1)}
                </span>

                <button
                  type="button"
                  onClick={() =>
                    setPaginaAtual((pagina) =>
                      Math.min(Math.max(totalPaginas, 1), pagina + 1)
                    )
                  }
                  disabled={paginaSegura >= totalPaginas}
                >
                  Seguinte
                </button>
              </div>
            </div>
          </>
        )}
      </section>

      {usuarioSelecionado && (
        <div
          className="admin-modal-overlay"
          onMouseDown={(event) => {
            if (event.target === event.currentTarget) {
              fecharDetalhes()
            }
          }}
        >
          <section
            className="admin-user-modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="admin-modal-title"
          >
            <header className="admin-modal-header">
              <div>
                <span className="admin-eyebrow">INFORMAÇÕES DA CONTA</span>
                <h2 id="admin-modal-title">Detalhes do utilizador</h2>
              </div>

              <button
                type="button"
                className="admin-modal-close"
                onClick={fecharDetalhes}
                aria-label="Fechar janela"
              >
                ×
              </button>
            </header>

            <div className="admin-modal-content">
              <div className="admin-detail-item">
                <span>Identificação</span>
                <strong>Conta #{usuarioSelecionado.id}</strong>
              </div>

              <div className="admin-detail-item">
                <span>Nome completo</span>
                <strong>
                  {usuarioSelecionado.nome || 'Não disponível'}
                </strong>
              </div>

              <div className="admin-detail-item">
                <span>Email</span>
                <strong>
                  {usuarioSelecionado.email || 'Não disponível'}
                </strong>
              </div>

              <div className="admin-detail-item">
                <span>Perfil</span>
                <strong>
                  {usuarioSelecionado.perfil === 'ROLE_ADMIN'
                    ? 'Administrador'
                    : 'Utilizador'}
                </strong>
              </div>

              <div className="admin-detail-item">
                <span>Estado da conta</span>
                <strong>
                  {usuarioSelecionado.ativo ? 'Activa' : 'Inactiva'}
                </strong>
              </div>
            </div>

            <footer className="admin-modal-footer">
              <button
                type="button"
                onClick={fecharDetalhes}
              >
                Fechar
              </button>
            </footer>
          </section>
        </div>
      )}
    </div>
  )
}

export default AdminDashboard
