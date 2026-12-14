
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'

import transacaoService from '../services/transacaoService'
import './Transacoes.css'

function Transacoes() {
  const navigate = useNavigate()

  const [transacoes, setTransacoes] = useState([])
  const [tipo, setTipo] = useState('')
  const [categoria, setCategoria] = useState('')
  const [dataInicial, setDataInicial] = useState('')
  const [dataFinal, setDataFinal] = useState('')
  const [carregando, setCarregando] = useState(true)
  const [eliminando, setEliminando] = useState(null)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  async function carregarTransacoes(filtros = {}) {
    try {
      setCarregando(true)
      setErro('')

      const dados = await transacaoService.listar(filtros)

      setTransacoes(Array.isArray(dados) ? dados : [])
    } catch (error) {
      setErro(
        error.response?.data?.mensagem ||
        error.response?.data?.message ||
        'Não foi possível carregar as transações.'
      )
    } finally {
      setCarregando(false)
    }
  }

  useEffect(() => {
    carregarTransacoes()
  }, [])

  async function aplicarFiltros(event) {
    event.preventDefault()
    setSucesso('')

    if (dataInicial && dataFinal && dataInicial > dataFinal) {
      setErro('A data inicial não pode ser posterior à data final.')
      return
    }

    await carregarTransacoes({
      tipo,
      categoria: categoria.trim(),
      dataInicial,
      dataFinal,
    })
  }

  async function limparFiltros() {
    setTipo('')
    setCategoria('')
    setDataInicial('')
    setDataFinal('')
    setSucesso('')
    setErro('')

    await carregarTransacoes()
  }

  async function eliminarTransacao(id) {
    const confirmado = window.confirm(
      'Tens a certeza de que pretendes eliminar esta transação? Esta ação não poderá ser desfeita.'
    )

    if (!confirmado) return

    try {
      setEliminando(id)
      setErro('')
      setSucesso('')

      await transacaoService.eliminar(id)

      setTransacoes((atuais) =>
        atuais.filter((transacao) => transacao.id !== id)
      )

      setSucesso('Transação eliminada com sucesso!')
    } catch (error) {
      setErro(
        error.response?.data?.mensagem ||
        error.response?.data?.message ||
        'Não foi possível eliminar a transação.'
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

    const [ano, mes, dia] = String(data).split('-')
    return `${dia}/${mes}/${ano}`
  }

  function obterResumo() {
    const receitas = transacoes
      .filter((transacao) => transacao.tipo === 'RECEITA')
      .reduce(
        (total, transacao) => total + Number(transacao.valor || 0),
        0
      )

    const despesas = transacoes
      .filter((transacao) => transacao.tipo === 'DESPESA')
      .reduce(
        (total, transacao) => total + Number(transacao.valor || 0),
        0
      )

    return {
      receitas,
      despesas,
      saldo: receitas - despesas,
    }
  }

  function obterNomeFicheiro(extensao) {
    const data = new Date().toISOString().slice(0, 10)
    return `FinanceManager_Relatorio_${data}.${extensao}`
  }

  async function exportarExcel() {
    try {
      setErro('')
      setSucesso('')

      const XLSX = await import('xlsx')
      const resumo = obterResumo()

      const dadosResumo = [
        ['FINANCEMANAGER - RELATÓRIO FINANCEIRO'],
        ['Data de exportação', new Date().toLocaleString('pt-MZ')],
        ['Número de transações', transacoesOrdenadas.length],
        ['Total de receitas', resumo.receitas],
        ['Total de despesas', resumo.despesas],
        ['Saldo', resumo.saldo],
        [],
        ['Filtros aplicados'],
        ['Tipo', tipo || 'Todos'],
        ['Categoria', categoria.trim() || 'Todas'],
        ['Data inicial', dataInicial ? formatarData(dataInicial) : 'Não definida'],
        ['Data final', dataFinal ? formatarData(dataFinal) : 'Não definida'],
      ]

      const folhaResumo = XLSX.utils.aoa_to_sheet(dadosResumo)

      folhaResumo['!cols'] = [
        { wch: 28 },
        { wch: 32 },
      ]

      const dadosTransacoes = [
        ['ID', 'Descrição', 'Categoria', 'Data', 'Tipo', 'Valor (MT)'],
        ...transacoesOrdenadas.map((transacao) => [
          transacao.id,
          transacao.descricao,
          transacao.categoria,
          formatarData(transacao.data),
          transacao.tipo === 'RECEITA' ? 'Receita' : 'Despesa',
          Number(transacao.valor || 0),
        ]),
      ]

      const folhaTransacoes = XLSX.utils.aoa_to_sheet(dadosTransacoes)

      folhaTransacoes['!cols'] = [
        { wch: 10 },
        { wch: 35 },
        { wch: 22 },
        { wch: 15 },
        { wch: 15 },
        { wch: 20 },
      ]

      const livro = XLSX.utils.book_new()

      XLSX.utils.book_append_sheet(livro, folhaResumo, 'Resumo')
      XLSX.utils.book_append_sheet(livro, folhaTransacoes, 'Transacoes')

      XLSX.writeFile(livro, obterNomeFicheiro('xlsx'))

      setSucesso('Relatório Excel exportado com sucesso!')
    } catch (error) {
      console.error('Erro ao exportar Excel:', error)
      setErro('Não foi possível gerar o relatório Excel.')
    }
  }

  async function exportarPDF() {
    try {
      setErro('')
      setSucesso('')

      const [{ jsPDF }, { default: autoTable }] = await Promise.all([
        import('jspdf'),
        import('jspdf-autotable'),
      ])

      const resumo = obterResumo()

      const documento = new jsPDF({
        orientation: 'landscape',
        unit: 'mm',
        format: 'a4',
      })

      documento.setFontSize(18)
      documento.text('FinanceManager', 14, 18)

      documento.setFontSize(12)
      documento.text('Relatório de Transações', 14, 27)

      documento.setFontSize(9)
      documento.text(
        `Data de exportação: ${new Date().toLocaleString('pt-MZ')}`,
        14,
        35
      )

      documento.text(
        `Número de transações: ${transacoesOrdenadas.length}`,
        14,
        43
      )

      documento.text(
        `Total de receitas: ${formatarMoeda(resumo.receitas)}`,
        14,
        51
      )

      documento.text(
        `Total de despesas: ${formatarMoeda(resumo.despesas)}`,
        105,
        51
      )

      documento.text(
        `Saldo: ${formatarMoeda(resumo.saldo)}`,
        205,
        51
      )

      documento.setFontSize(8)
      documento.text(
        `Filtros: Tipo: ${tipo || 'Todos'} | Categoria: ${categoria.trim() || 'Todas'} | Data inicial: ${dataInicial ? formatarData(dataInicial) : 'Não definida'} | Data final: ${dataFinal ? formatarData(dataFinal) : 'Não definida'}`,
        14,
        61
      )

      const linhas = transacoesOrdenadas.map((transacao) => [
        transacao.id,
        transacao.descricao || '-',
        transacao.categoria || '-',
        formatarData(transacao.data),
        transacao.tipo === 'RECEITA' ? 'Receita' : 'Despesa',
        formatarMoeda(transacao.valor),
      ])

      autoTable(documento, {
        startY: 68,
        head: [[
          'ID',
          'Descrição',
          'Categoria',
          'Data',
          'Tipo',
          'Valor',
        ]],
        body: linhas,
        theme: 'grid',
        styles: {
          fontSize: 8,
          cellPadding: 3,
        },
        headStyles: {
          fillColor: [37, 99, 235],
          textColor: 255,
          fontStyle: 'bold',
        },
        alternateRowStyles: {
          fillColor: [245, 247, 250],
        },
        columnStyles: {
          0: { cellWidth: 15 },
          1: { cellWidth: 65 },
          2: { cellWidth: 40 },
          3: { cellWidth: 30 },
          4: { cellWidth: 30 },
          5: { cellWidth: 40 },
        },
      })

      documento.save(obterNomeFicheiro('pdf'))

      setSucesso('Relatório PDF exportado com sucesso!')
    } catch (error) {
      console.error('Erro ao exportar PDF:', error)
      setErro('Não foi possível gerar o relatório PDF.')
    }
  }

  const resumo = obterResumo()

  // Ordenação cronológica: mais antiga primeiro.
  // Em datas iguais, o ID crescente respeita a ordem de criação.
  const transacoesOrdenadas = [...transacoes].sort((a, b) => {
    const comparacaoData = String(a.data || '').localeCompare(
      String(b.data || '')
    )

    if (comparacaoData !== 0) {
      return comparacaoData
    }

    return Number(a.id || 0) - Number(b.id || 0)
  })

  return (
    <div className="transacoes-page">

      {/* CABEÇALHO */}
      <header className="topbar">
        <div>
          <span className="page-eyebrow">GESTÃO FINANCEIRA</span>
          <h1>Histórico de Transações</h1>
          <p>
            Consulta, acompanha e gere todas as tuas movimentações financeiras.
          </p>
        </div>
      </header>

      {/* CARTÕES DE RESUMO */}
      <section className="transaction-summary-grid">

        <article className="transaction-summary-card income-summary">
          <div className="summary-card-top">
            <span className="summary-card-label">Total de Receitas</span>
            <span className="summary-card-icon income-summary-icon">↙</span>
          </div>

          <strong>{formatarMoeda(resumo.receitas)}</strong>

          <span className="summary-card-description">
            Entradas financeiras
          </span>
        </article>

        <article className="transaction-summary-card expense-summary">
          <div className="summary-card-top">
            <span className="summary-card-label">Total de Despesas</span>
            <span className="summary-card-icon expense-summary-icon">↗</span>
          </div>

          <strong>{formatarMoeda(resumo.despesas)}</strong>

          <span className="summary-card-description">
            Saídas financeiras
          </span>
        </article>

        <article className="transaction-summary-card balance-summary">
          <div className="summary-card-top">
            <span className="summary-card-label">Saldo do Período</span>
            <span className="summary-card-icon balance-summary-icon">◈</span>
          </div>

          <strong>{formatarMoeda(resumo.saldo)}</strong>

          <span className="summary-card-description">
            Resultado das transações apresentadas
          </span>
        </article>

      </section>

      {/* HISTÓRICO E EXPORTAÇÃO */}
      <section className="transactions-section">

        <div className="section-header">
          <div>
            <span className="page-eyebrow">MOVIMENTAÇÕES</span>
            <h2>Todas as transações</h2>
            <p>{transacoes.length} registo(s) encontrado(s).</p>
          </div>

          <div className="export-actions">
            <button
              type="button"
              className="export-excel-button"
              onClick={exportarExcel}
              disabled={carregando || transacoes.length === 0}
            >
              <span aria-hidden="true">▦</span>
              Exportar Excel
            </button>

            <button
              type="button"
              className="export-pdf-button"
              onClick={exportarPDF}
              disabled={carregando || transacoes.length === 0}
            >
              <span aria-hidden="true">▤</span>
              Exportar PDF
            </button>
          </div>
        </div>

        {/* FILTROS */}
        <form className="filters-form" onSubmit={aplicarFiltros}>

          <div className="filters-heading">
            <div>
              <h3>Filtrar transações</h3>
              <p>Refina os resultados de acordo com os teus critérios.</p>
            </div>
            <span className="filter-heading-icon" aria-hidden="true">⌕</span>
          </div>

          <div className="filter-fields">

            <div className="filter-group">
              <label htmlFor="filtro-tipo">Tipo de transação</label>
              <select
                id="filtro-tipo"
                value={tipo}
                onChange={(event) => setTipo(event.target.value)}
              >
                <option value="">Todos os tipos</option>
                <option value="RECEITA">Receitas</option>
                <option value="DESPESA">Despesas</option>
              </select>
            </div>

            <div className="filter-group">
              <label htmlFor="filtro-categoria">Categoria</label>
              <input
                id="filtro-categoria"
                type="text"
                placeholder="Ex.: Alimentação"
                value={categoria}
                onChange={(event) => setCategoria(event.target.value)}
              />
            </div>

            <div className="filter-group">
              <label htmlFor="data-inicial">Data inicial</label>
              <input
                id="data-inicial"
                type="date"
                value={dataInicial}
                onChange={(event) => setDataInicial(event.target.value)}
              />
            </div>

            <div className="filter-group">
              <label htmlFor="data-final">Data final</label>
              <input
                id="data-final"
                type="date"
                value={dataFinal}
                onChange={(event) => setDataFinal(event.target.value)}
              />
            </div>

          </div>

          <div className="filter-actions">
            <button type="submit" disabled={carregando}>
              <span aria-hidden="true">⌕</span>
              Aplicar filtros
            </button>

            <button
              type="button"
              className="clear-filters-button"
              onClick={limparFiltros}
              disabled={carregando}
            >
              Limpar filtros
            </button>
          </div>

        </form>

        {/* MENSAGENS */}
        {erro && (
          <div className="login-error" role="alert">
            {erro}
          </div>
        )}

        {sucesso && (
          <div className="transacao-message success-message" role="status">
            {sucesso}
          </div>
        )}

        {/* TABELA */}
        <div className="transactions-table-card">

          <div className="table-title">
            <div>
              <h3>Registos financeiros</h3>
              <p>Detalhes das tuas movimentações.</p>
            </div>
            <span className="table-count">
              {transacoesOrdenadas.length} registos
            </span>
          </div>

          {carregando ? (
            <div className="transactions-loading">
              <span className="loading-spinner" />
              <p>A carregar transações...</p>
            </div>
          ) : (
            <div className="table-container">
              <table className="transactions-list-table">
                <thead>
                  <tr>
                    <th>Descrição</th>
                    <th>Categoria</th>
                    <th>Data</th>
                    <th>Tipo</th>
                    <th>Valor</th>
                    <th>Ações</th>
                  </tr>
                </thead>

                <tbody>
                  {transacoesOrdenadas.map((transacao) => {
                    const receita = transacao.tipo === 'RECEITA'

                    return (
                      <tr key={transacao.id}>
                        <td>
                          <div className="transaction-description">
                            <span
                              className={`transaction-icon ${
                                receita
                                  ? 'transaction-icon-income'
                                  : 'transaction-icon-expense'
                              }`}
                              aria-hidden="true"
                            >
                              {receita ? '↙' : '↗'}
                            </span>
                            <span>{transacao.descricao}</span>
                          </div>
                        </td>

                        <td>
                          <span className="transaction-category">
                            {transacao.categoria}
                          </span>
                        </td>

                        <td className="transaction-date">
                          {formatarData(transacao.data)}
                        </td>

                        <td>
                          <span className={`tag ${receita ? 'income-tag' : 'expense-tag'}`}>
                            <span className="transaction-tag-dot" />
                            {receita ? 'Receita' : 'Despesa'}
                          </span>
                        </td>

                        <td className={`transaction-amount ${receita ? 'income' : 'expense'}`}>
                          {receita ? '+' : '-'}{formatarMoeda(transacao.valor)}
                        </td>

                        <td>
                          <div className="transaction-actions">
                            <button
                              type="button"
                              className="edit-button"
                              onClick={() =>
                                navigate(`/transacoes/editar/${transacao.id}`)
                              }
                              disabled={eliminando !== null}
                              aria-label={`Editar transação ${transacao.descricao}`}
                            >
                              Editar
                            </button>

                            <button
                              type="button"
                              className="delete-button"
                              onClick={() => eliminarTransacao(transacao.id)}
                              disabled={eliminando !== null}
                              aria-label={`Eliminar transação ${transacao.descricao}`}
                            >
                              {eliminando === transacao.id
                                ? 'A eliminar...'
                                : 'Eliminar'}
                            </button>
                          </div>
                        </td>
                      </tr>
                    )
                  })}

                  {transacoesOrdenadas.length === 0 && (
                    <tr>
                      <td colSpan="6">
                        <div className="transactions-empty">
                          <span className="transactions-empty-icon">⌕</span>
                          <strong>Nenhuma transação encontrada</strong>
                          <p>
                            Experimenta alterar os filtros para encontrar registos.
                          </p>
                        </div>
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

export default Transacoes
