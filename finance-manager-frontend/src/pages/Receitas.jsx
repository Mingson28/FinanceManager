
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import transacaoService from '../services/transacaoService'
import './Receitas.css'

function Receitas() {
  const navigate = useNavigate()

  const [receitas, setReceitas] = useState([])
  const [categoria, setCategoria] = useState('')
  const [dataInicial, setDataInicial] = useState('')
  const [dataFinal, setDataFinal] = useState('')
  const [carregando, setCarregando] = useState(true)
  const [eliminando, setEliminando] = useState(null)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  async function carregarReceitas(filtros = {}) {
    try {
      setCarregando(true)
      setErro('')

      const dados = await transacaoService.listar({
        ...filtros,
        tipo: 'RECEITA',
      })

      setReceitas(dados)
    } catch (error) {
      setErro(
        error.response?.data?.mensagem ||
        'Não foi possível carregar as receitas.'
      )
    } finally {
      setCarregando(false)
    }
  }

  useEffect(() => {
    carregarReceitas()
  }, [])

  async function aplicarFiltros(event) {
    event.preventDefault()
    setSucesso('')

    if (dataInicial && dataFinal && dataInicial > dataFinal) {
      setErro('A data inicial não pode ser posterior à data final.')
      return
    }

    await carregarReceitas({
      categoria: categoria.trim(),
      dataInicial,
      dataFinal,
    })
  }

  async function limparFiltros() {
    setCategoria('')
    setDataInicial('')
    setDataFinal('')
    setSucesso('')
    await carregarReceitas()
  }

  async function eliminarReceita(id) {
    const confirmado = window.confirm(
      'Tens a certeza de que pretendes eliminar esta receita? Esta ação não poderá ser desfeita.'
    )

    if (!confirmado) return

    try {
      setEliminando(id)
      setErro('')
      setSucesso('')

      await transacaoService.eliminar(id)

      setReceitas((atuais) =>
        atuais.filter((receita) => receita.id !== id)
      )

      setSucesso('Receita eliminada com sucesso!')
    } catch (error) {
      setErro(
        error.response?.data?.mensagem ||
        error.response?.data?.message ||
        'Não foi possível eliminar a receita.'
      )
    } finally {
      setEliminando(null)
    }
  }

  function formatarMoeda(valor) {
    return `${Number(valor || 0).toLocaleString('pt-MZ', {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    })} MT`
  }

  function formatarData(data) {
    if (!data) return '-'

    const [ano, mes, dia] = data.split('-')
    return `${dia}/${mes}/${ano}`
  }

  const receitasOrdenadas = [...receitas].sort((a, b) => {
    const comparacaoData = String(a.data || '').localeCompare(
      String(b.data || '')
    )

    if (comparacaoData !== 0) return comparacaoData

    return Number(a.id || 0) - Number(b.id || 0)
  })

  const totalReceitas = receitas.reduce(
    (total, receita) => total + Number(receita.valor || 0),
    0
  )

  return (
    <div className="receitas-page">
      <header className="receitas-header">
        <div className="receitas-heading">
          <div className="receitas-icon">↗</div>

          <div>
            <span className="receitas-eyebrow">GESTÃO FINANCEIRA</span>
            <h1>Receitas</h1>
            <p>Controla e acompanha todas as tuas entradas financeiras.</p>
          </div>
        </div>

        <button
          type="button"
          className="receitas-new-button"
          onClick={() => navigate('/nova-transacao')}
        >
          <span>＋</span> Nova receita
        </button>
      </header>

      <section className="receitas-summary">
        <article className="receitas-summary-card receitas-total-card">
          <div className="receitas-card-top">
            <span>Total de receitas</span>
            <div className="receitas-card-icon">MT</div>
          </div>

          <h2>{formatarMoeda(totalReceitas)}</h2>
          <p><span>↗</span> Total das entradas encontradas</p>
        </article>

        <article className="receitas-summary-card">
          <div className="receitas-card-top">
            <span>Quantidade de receitas</span>
            <div className="receitas-card-icon receitas-count-icon">#</div>
          </div>

          <h2>{receitas.length}</h2>
          <p>Registos de entradas financeiras</p>
        </article>
      </section>

      <section className="receitas-content">
        <div className="receitas-section-heading">
          <div>
            <h2>Histórico de receitas</h2>
            <p>Consulta, filtra e gere as tuas entradas financeiras.</p>
          </div>

          <span className="receitas-record-count">
            {receitas.length} registo(s)
          </span>
        </div>

        <form className="receitas-filters" onSubmit={aplicarFiltros}>
          <div className="receitas-filter-field">
            <label htmlFor="receita-categoria">Categoria</label>
            <input
              id="receita-categoria"
              type="text"
              placeholder="Ex.: Salário"
              value={categoria}
              onChange={(event) => setCategoria(event.target.value)}
            />
          </div>

          <div className="receitas-filter-field">
            <label htmlFor="receita-data-inicial">Data inicial</label>
            <input
              id="receita-data-inicial"
              type="date"
              value={dataInicial}
              onChange={(event) => setDataInicial(event.target.value)}
            />
          </div>

          <div className="receitas-filter-field">
            <label htmlFor="receita-data-final">Data final</label>
            <input
              id="receita-data-final"
              type="date"
              value={dataFinal}
              onChange={(event) => setDataFinal(event.target.value)}
            />
          </div>

          <div className="receitas-filter-actions">
            <button
              type="submit"
              className="receitas-filter-button"
              disabled={carregando}
            >
              Filtrar
            </button>

            <button
              type="button"
              className="receitas-clear-button"
              onClick={limparFiltros}
              disabled={carregando}
            >
              Limpar
            </button>
          </div>
        </form>

        {erro && (
          <div className="receitas-alert receitas-alert-error">
            <span>!</span>
            {erro}
          </div>
        )}

        {sucesso && (
          <div className="receitas-alert receitas-alert-success">
            <span>✓</span>
            {sucesso}
          </div>
        )}

        <div className="receitas-table-wrapper">
          {carregando ? (
            <div className="receitas-loading">
              <div className="receitas-spinner" />
              <p>A carregar receitas...</p>
            </div>
          ) : (
            <div className="receitas-table-scroll">
              <table className="receitas-table">
                <thead>
                  <tr>
                    <th>Descrição</th>
                    <th>Categoria</th>
                    <th>Data</th>
                    <th>Valor</th>
                    <th>Ações</th>
                  </tr>
                </thead>

                <tbody>
                  {receitasOrdenadas.map((receita) => (
                    <tr key={receita.id}>
                      <td className="receitas-description">
                        {receita.descricao}
                      </td>

                      <td>
                        <span className="receitas-category">
                          {receita.categoria}
                        </span>
                      </td>

                      <td>{formatarData(receita.data)}</td>

                      <td className="receitas-value">
                        +{formatarMoeda(receita.valor)}
                      </td>

                      <td>
                        <div className="receitas-actions">
                          <button
                            type="button"
                            className="receitas-edit-button"
                            onClick={() =>
                              navigate(`/transacoes/editar/${receita.id}`)
                            }
                            disabled={eliminando !== null}
                          >
                            Editar
                          </button>

                          <button
                            type="button"
                            className="receitas-delete-button"
                            onClick={() => eliminarReceita(receita.id)}
                            disabled={eliminando !== null}
                          >
                            {eliminando === receita.id
                              ? 'A eliminar...'
                              : 'Eliminar'}
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}

                  {receitas.length === 0 && (
                    <tr>
                      <td colSpan="5" className="receitas-empty">
                        <div className="receitas-empty-icon">↗</div>
                        <strong>Nenhuma receita encontrada</strong>
                        <p>Experimenta alterar os filtros ou registar uma nova receita.</p>
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </section>
    </div>
  )
}

export default Receitas
