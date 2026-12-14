
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import transacaoService from '../services/transacaoService'
import './NovaTransacao.css'

function NovaTransacao() {
  const navigate = useNavigate()

  const [descricao, setDescricao] = useState('')
  const [valor, setValor] = useState('')
  const [tipo, setTipo] = useState('DESPESA')
  const [categoria, setCategoria] = useState('')
  const [data, setData] = useState('')
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const [carregando, setCarregando] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()

    setErro('')
    setSucesso('')

    const dados = {
      descricao: descricao.trim(),
      valor: Number(valor),
      tipo,
      categoria: categoria.trim(),
      data,
    }

    try {
      setCarregando(true)

      await transacaoService.criar(dados)

      setSucesso('Transação registada com sucesso!')

      setDescricao('')
      setValor('')
      setTipo('DESPESA')
      setCategoria('')
      setData('')
    } catch (error) {
      setErro(
        error.response?.data?.mensagem ||
        error.response?.data?.message ||
        error.response?.data?.erro ||
        'Não foi possível registar a transação.'
      )
    } finally {
      setCarregando(false)
    }
  }

  return (
    <div className="nova-transacao-page">
      <header className="topbar">
        <div>
          <h1>Nova Transação</h1>
          <p>Regista uma nova receita ou despesa.</p>
        </div>
      </header>

      <section className="transacao-form-section">
        <div className="transacao-form-header">
          <h2>Dados da transação</h2>
          <p>Preenche os campos abaixo para guardar o registo.</p>
        </div>

        <form onSubmit={handleSubmit} className="transacao-form">
          <div className="transacao-form-group">
            <label htmlFor="descricao">Descrição</label>
            <input
              id="descricao"
              type="text"
              placeholder="Ex.: Compra de supermercado"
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
                placeholder="Ex.: 2500"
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
                placeholder="Ex.: Alimentação"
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

          {erro && (
            <div className="transacao-message error-message">
              {erro}
            </div>
          )}

          {sucesso && (
            <div className="transacao-message success-message">
              {sucesso}
            </div>
          )}

          <div className="transacao-form-actions">
            <button
              type="button"
              className="cancel-button"
              onClick={() => navigate('/')}
              disabled={carregando}
            >
              Cancelar
            </button>

            <button type="submit" disabled={carregando}>
              {carregando ? 'A guardar...' : 'Guardar transação'}
            </button>
          </div>
        </form>
      </section>
    </div>
  )
}

export default NovaTransacao
