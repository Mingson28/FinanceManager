
import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import transacaoService from '../services/transacaoService'
import './Despesas.css'

function Despesas() {
  const navigate = useNavigate()

  const [despesas, setDespesas] = useState([])
  const [categoria, setCategoria] = useState('')
  const [dataInicial, setDataInicial] = useState('')
  const [dataFinal, setDataFinal] = useState('')
  const [carregando, setCarregando] = useState(true)
  const [eliminando, setEliminando] = useState(null)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  useEffect(() => {
    async function carregarDespesas() {
      try {
        setCarregando(true)
        setErro('')

        const dados = await transacaoService.listar({
          tipo: 'DESPESA',
        })

        setDespesas(Array.isArray(dados) ? dados : [])
      } catch (error) {
        setErro(
          error.response?.data?.mensagem ||
          'Não foi possível carregar as despesas.'
        )
      } finally {
        setCarregando(false)
      }
    }

    carregarDespesas()
  }, [])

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

  const categorias = useMemo(() => {
    return [...new Set(
      despesas
        .map((despesa) => despesa.categoria)
        .filter(Boolean)
    )].sort((a, b) => a.localeCompare(b))
  }, [despesas])

  const despesasFiltradas = useMemo(() => {
    return [...despesas]
      .filter((despesa) => {
        if (categoria && despesa.categoria !== categoria) {
          return false
        }

        if (dataInicial && despesa.data < dataInicial) {
          return false
        }

        if (dataFinal && despesa.data > dataFinal) {
          return false
        }

        return true
      })
      .sort((a, b) => {
        const comparacaoData = (b.data || '').localeCompare(a.data || '')

        if (comparacaoData !== 0) return comparacaoData

        return Number(b.id || 0) - Number(a.id || 0)
      })
  }, [despesas, categoria, dataInicial, dataFinal])

  const totalDespesas = despesasFiltradas.reduce(
    (total, despesa) => total + Number(despesa.valor || 0),
    0
  )

  function limparFiltros() {
    setCategoria('')
    setDataInicial('')
    setDataFinal('')
    setErro('')
    setSucesso('')
  }

  function aplicarFiltros() {
    setErro('')
    setSucesso('')

    if (dataInicial && dataFinal && dataInicial > dataFinal) {
      setErro('A data inicial não pode ser posterior à data final.')
      return
    }

    setSucesso('Filtros aplicados com sucesso.')
  }

  async function eliminarDespesa(id) {
    const confirmar = window.confirm(
      'Tens a certeza de que pretendes eliminar esta despesa? Esta operação não pode ser desfeita.'
    )

    if (!confirmar) return

    try {
      setEliminando(id)
      setErro('')
      setSucesso('')

      await transacaoService.eliminar(id)

      setDespesas((anteriores) =>
        anteriores.filter((despesa) => despesa.id !== id)
      )

      setSucesso('Despesa eliminada com sucesso.')
    } catch (error) {
      setErro(
        error.response?.data?.mensagem ||
        'Não foi possível eliminar a despesa.'
      )
    } finally {
      setEliminando(null)
    }
  }

  function editarDespesa(id) {
    navigate(`/transacoes/editar/${id}`)
  }

  return (
    <div className="despesas-page">
      <header className="despesas-header">
        <div className="despesas-header-content">
          <span className="despesas-eyebrow">
            GESTÃO FINANCEIRA
          </span>

          <h1>Despesas</h1>

          <p>
            Acompanha, organiza e controla todas as tuas despesas.
          </p>
        </div>

        <button
          type="button"
          className="despesas-new-button"
          onClick={() => navigate('/nova-transacao')}
        >
          <span>＋</span>
          Nova despesa
        </button>
      </header>

      <section className="despesas-summary">
        <article className="despesas-summary-card despesas-total-card">
          <div className="despesas-card-icon despesas-icon-total">
            ↓
          </div>

          <div>
            <span>Total de despesas</span>
            <strong>{formatarMoeda(totalDespesas)}</strong>
            <small>Valor dos registos apresentados</small>
          </div>
        </article>

        <article className="despesas-summary-card">
          <div className="despesas-card-icon despesas-icon-count">
            #
          </div>

          <div>
            <span>Quantidade de despesas</span>
            <strong>{despesasFiltradas.length}</strong>
            <small>
              {despesasFiltradas.length === 1
                ? 'Despesa registada'
                : 'Despesas registadas'}
            </small>
          </div>
        </article>
      </section>

      <section className="despesas-content">
        <div className="despesas-section-heading">
          <div>
            <h2>Histórico de despesas</h2>
            <p>Consulta e gere as tuas saídas financeiras.</p>
          </div>

          <span className="despesas-record-count">
            {despesasFiltradas.length} registos
          </span>
        </div>

        <div className="despesas-filters">
          <div className="despesas-filter-group">
            <label htmlFor="despesas-categoria">
              Categoria
            </label>

            <select
              id="despesas-categoria"
              value={categoria}
              onChange={(event) => setCategoria(event.target.value)}
            >
              <option value="">Todas as categorias</option>

              {categorias.map((item) => (
                <option key={item} value={item}>
                  {item}
                </option>
              ))}
            </select>
          </div>

          <div className="despesas-filter-group">
            <label htmlFor="despesas-data-inicial">
              Data inicial
            </label>

            <input
              id="despesas-data-inicial"
              type="date"
              value={dataInicial}
              onChange={(event) => setDataInicial(event.target.value)}
            />
          </div>

          <div className="despesas-filter-group">
            <label htmlFor="despesas-data-final">
              Data final
            </label>

            <input
              id="despesas-data-final"
              type="date"
              value={dataFinal}
              onChange={(event) => setDataFinal(event.target.value)}
            />
          </div>

          <div className="despesas-filter-actions">
            <button
              type="button"
              className="despesas-apply-button"
              onClick={aplicarFiltros}
            >
              Filtrar
            </button>

            <button
              type="button"
              className="despesas-clear-button"
              onClick={limparFiltros}
            >
              Limpar
            </button>
          </div>
        </div>

        {erro && (
          <div className="despesas-alert despesas-alert-error">
            {erro}
          </div>
        )}

        {sucesso && (
          <div className="despesas-alert despesas-alert-success">
            {sucesso}
          </div>
        )}

        {carregando ? (
          <div className="despesas-loading">
            <span className="despesas-spinner"></span>
            <p>A carregar despesas...</p>
          </div>
        ) : (
          <div className="despesas-table-wrapper">
            <table className="despesas-table">
              <thead>
                <tr>
                  <th>Descrição</th>
                  <th>Categoria</th>
                  <th>Data</th>
                  <th>Valor</th>
                  <th className="despesas-actions-heading">
                    Acções
                  </th>
                </tr>
              </thead>

              <tbody>
                {despesasFiltradas.map((despesa) => (
                  <tr key={despesa.id}>
                    <td>
                      <div className="despesas-description">
                        <span className="despesas-row-icon">
                          ↓
                        </span>

                        <strong>{despesa.descricao}</strong>
                      </div>
                    </td>

                    <td>
                      <span className="despesas-category">
                        {despesa.categoria || 'Sem categoria'}
                      </span>
                    </td>

                    <td>
                      <span className="despesas-date">
                        {formatarData(despesa.data)}
                      </span>
                    </td>

                    <td>
                      <strong className="despesas-amount">
                        -{formatarMoeda(despesa.valor)}
                      </strong>
                    </td>

                    <td>
                      <div className="despesas-actions">
                        <button
                          type="button"
                          className="despesas-edit-button"
                          onClick={() => editarDespesa(despesa.id)}
                          disabled={eliminando !== null}
                          title="Editar despesa"
                          aria-label="Editar despesa"
                        >
                          ✎
                        </button>

                        <button
                          type="button"
                          className="despesas-delete-button"
                          onClick={() => eliminarDespesa(despesa.id)}
                          disabled={eliminando !== null}
                          title="Eliminar despesa"
                          aria-label="Eliminar despesa"
                        >
                          {eliminando === despesa.id ? '...' : '×'}
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}

                {despesasFiltradas.length === 0 && (
                  <tr>
                    <td colSpan="5">
                      <div className="despesas-empty">
                        <span className="despesas-empty-icon">
                          ↓
                        </span>

                        <strong>
                          Nenhuma despesa encontrada
                        </strong>

                        <p>
                          As tuas despesas aparecerão aqui quando forem registadas.
                        </p>

                        <button
                          type="button"
                          onClick={() => navigate('/nova-transacao')}
                        >
                          Registar despesa
                        </button>
                      </div>
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  )
}

export default Despesas
