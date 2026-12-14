import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import transacaoService from "./services/transacaoService";
import './NovaTransacao.css'

function EditarTransacao() {
  const { id } = useParams()
  const navigate = useNavigate()

  const [descricao, setDescricao] = useState('')
  const [valor, setValor] = useState('')
  const [tipo, setTipo] = useState('DESPESA')
  const [categoria, setCategoria] = useState('')
  const [data, setData] = useState('')
  const [carregando, setCarregando] = useState(true)
  const [guardando, setGuardando] = useState(false)
  const [erro, setErro] = useState('')

  useEffect(() => {
    async function carregarTransacao() {
      try {
        setCarregando(true)
        setErro('')

        const transacao = await transacaoService.buscarPorId(id)

        setDescricao(transacao.descricao || '')
        setValor(String(transacao.valor ?? ''))
        setTipo(transacao.tipo || 'DESPESA')
        setCategoria(transacao.categoria || '')
        setData(transacao.data || '')
      } catch (error) {
        setErro(
          error.response?.data?.mensagem ||
          'Não foi possível carregar a transação.'
        )
      } finally {
        setCarregando(false)
      }
    }

    carregarTransacao()
  }, [id])

  async function handleSubmit(event) {
    event.preventDefault()
    setErro('')

    const dados = {
      descricao: descricao.trim(),
      valor: Number(valor),
      tipo,
      categoria: categoria.trim(),
      data,
    }

    try {
      setGuardando(true)

      await transacaoService.atualizar(id, dados)

      navigate('/transacoes')
    } catch (error) {
      setErro(
        error.response?.data?.mensagem ||
        error.response?.data?.message ||
        error.response?.data?.erro ||
        'Não foi possível atualizar a transação.'
      )
    } finally {
      setGuardando(false)
    }
  }

  if (carregando) {
    return <p>A carregar dados da transação...</p>
  }

  return (
    <div className="nova-transacao-page">
      <header className="topbar">
        <div>
          <h1>Editar Transação</h1>
          <p>Atualiza os dados da tua movimentação financeira.</p>
        </div>
      </header>

      <section className="transacao-form-section">
        <div className="transacao-form-header">
          <h2>Dados da transação</h2>
          <p>Altera os campos que pretendes atualizar.</p>
        </div>

        {erro && (
          <div className="transacao-message error-message">
            {erro}
          </div>
        )}

        <form onSubmit={handleSubmit} className="transacao-form">
          <div className="transacao-form-group">
            <label htmlFor="descricao">Descrição</label>
            <input
              id="descricao"
              type="text"
              value={descricao}
              onChange={(event) => setDescricao(event.target.value)}
              maxLength="255"
              required
            />
          </div>

          <div className="transacao-form-row">
            <div className="transacao-form-group">
              <label htmlFor="valor">Valor (MT)</label>
              <input
                id="valor"
                type="number"
                value={valor}
                onChange={(event) => setValor(event.target.value)}
                min="0.01"
                step="0.01"
                required
              />
            </div>

            <div className="transacao-form-group">
              <label htmlFor="tipo">Tipo</label>
              <select
                id="tipo"
                value={tipo}
                onChange={(event) => setTipo(event.target.value)}
                required
              >
                <option value="RECEITA">Receita</option>
                <option value="DESPESA">Despesa</option>
              </select>
            </div>
          </div>

          <div className="transacao-form-row">
            <div className="transacao-form-group">
              <label htmlFor="categoria">Categoria</label>
              <input
                id="categoria"
                type="text"
                value={categoria}
                onChange={(event) => setCategoria(event.target.value)}
                maxLength="100"
                required
              />
            </div>

            <div className="transacao-form-group">
              <label htmlFor="data">Data</label>
              <input
                id="data"
                type="date"
                value={data}
                onChange={(event) => setData(event.target.value)}
                required
              />
            </div>
          </div>

          <div className="transacao-form-actions">
            <button
              type="button"
              className="cancel-button"
              onClick={() => navigate('/transacoes')}
              disabled={guardando}
            >
              Cancelar
            </button>

            <button type="submit" disabled={guardando}>
              {guardando ? 'A atualizar...' : 'Guardar alterações'}
            </button>
          </div>
        </form>
      </section>
    </div>
  )
}

export default EditarTransacao
