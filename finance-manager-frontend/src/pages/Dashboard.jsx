
import { useEffect, useState } from 'react'
import dashboardService from '../services/dashboardService'
import authService from '../services/authService'

function IconeResumo({ tipo }) {
  const icones = {
    saldo: (
      <>
        <rect x="3" y="6" width="18" height="14" rx="3" />
        <path d="M3 10h18" />
        <path d="M15 15h3" />
        <path d="M7 6V4h11" />
        <circle cx="16.5" cy="15" r="0.7" fill="currentColor" />
      </>
    ),

    receitas: (
      <>
        <path d="M12 20V5" />
        <path d="m6 11 6-6 6 6" />
        <path d="M4 20h16" />
      </>
    ),

    despesas: (
      <>
        <path d="M12 4v15" />
        <path d="m6 13 6 6 6-6" />
        <path d="M4 4h16" />
      </>
    ),

    transacoes: (
      <>
        <path d="M4 8h15" />
        <path d="m15 4 4 4-4 4" />
        <path d="M20 16H5" />
        <path d="m9 12-4 4 4 4" />
      </>
    ),
  }

  return (
    <span className={`summary-icon summary-icon-${tipo}`} aria-hidden="true">
      <svg
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        strokeWidth="1.8"
        strokeLinecap="round"
        strokeLinejoin="round"
      >
        {icones[tipo]}
      </svg>
    </span>
  )
}

function IconeTransacao({ receita }) {
  return (
    <span
      className={`transaction-icon ${receita ? 'transaction-icon-income' : 'transaction-icon-expense'}`}
      aria-hidden="true"
    >
      {receita ? '↙' : '↗'}
    </span>
  )
}

function Dashboard() {
  const [resumo, setResumo] = useState(null)
  const [transacoes, setTransacoes] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')
  const [periodo, setPeriodo] = useState('30')

  const nomeUtilizador = authService.getNome() || 'Utilizador'

  useEffect(() => {
    async function carregarDashboard() {
      try {
        setCarregando(true)
        setErro('')

        const [dadosResumo, dadosTransacoes] = await Promise.all([
          dashboardService.obterResumo(),
          dashboardService.obterTransacoes(),
        ])

        setResumo(dadosResumo)
        setTransacoes(
          Array.isArray(dadosTransacoes) ? dadosTransacoes : []
        )
      } catch (error) {
        setErro(
          error.response?.data?.mensagem ||
          'Não foi possível carregar os dados do dashboard.'
        )
      } finally {
        setCarregando(false)
      }
    }

    carregarDashboard()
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

  function converterData(data) {
    const [ano, mes, dia] = data.split('-')
    return new Date(Number(ano), Number(mes) - 1, Number(dia))
  }

  function criarChaveData(data) {
    const ano = data.getFullYear()
    const mes = String(data.getMonth() + 1).padStart(2, '0')
    const dia = String(data.getDate()).padStart(2, '0')

    return `${ano}-${mes}-${dia}`
  }

  function obterDadosGrafico() {
    if (transacoes.length === 0) return []

    const hoje = new Date()
    hoje.setHours(0, 0, 0, 0)

    const transacoesValidas = transacoes.filter(
      (transacao) =>
        transacao.data &&
        (transacao.tipo === 'RECEITA' || transacao.tipo === 'DESPESA')
    )

    if (transacoesValidas.length === 0) return []

    const datas = transacoesValidas
      .map((transacao) => transacao.data)
      .sort()

    let dataInicial

    if (periodo === 'todos') {
      dataInicial = converterData(datas[0])
    } else {
      dataInicial = new Date(hoje)
      dataInicial.setDate(
        dataInicial.getDate() - Number(periodo) + 1
      )
    }

    let saldoAcumulado = 0
    const movimentacoesPeriodo = {}

    transacoesValidas.forEach((transacao) => {
      const valor = Number(transacao.valor || 0)

      const variacao = transacao.tipo === 'RECEITA'
        ? valor
        : -valor

      if (transacao.data < criarChaveData(dataInicial)) {
        saldoAcumulado += variacao
        return
      }

      if (transacao.data > criarChaveData(hoje)) return

      movimentacoesPeriodo[transacao.data] =
        (movimentacoesPeriodo[transacao.data] || 0) + variacao
    })

    const dados = []
    const cursor = new Date(dataInicial)

    while (cursor <= hoje) {
      const chave = criarChaveData(cursor)

      saldoAcumulado += movimentacoesPeriodo[chave] || 0

      dados.push({
        data: chave,
        saldo: saldoAcumulado,
      })

      cursor.setDate(cursor.getDate() + 1)
    }

    return dados
  }

  function obterCoordenadas(dados) {
    if (dados.length === 0) {
      return {
        pontos: [],
        etiquetas: [],
        linhaZero: 205,
      }
    }

    const valores = dados.map((item) => item.saldo)

    const menorValor = Math.min(...valores, 0)
    const maiorValor = Math.max(...valores, 0)

    const amplitude = maiorValor - menorValor
    const margem = amplitude > 0 ? amplitude * 0.12 : 1

    const minimo = menorValor - margem
    const maximo = maiorValor + margem
    const escala = maximo - minimo

    function calcularY(valor) {
      return 45 + ((maximo - valor) / escala) * 160
    }

    const pontos = dados.map((item, index) => {
      const x = dados.length === 1
        ? 360
        : 55 + (index / (dados.length - 1)) * 610

      return {
        x,
        y: calcularY(item.saldo),
        data: item.data,
        saldo: item.saldo,
      }
    })

    const etiquetas = [0, 1, 2, 3].map((indice) => {
      const valor = maximo - (indice / 3) * escala

      return {
        y: calcularY(valor),
        valor,
      }
    })

    return {
      pontos,
      etiquetas,
      linhaZero: calcularY(0),
    }
  }

  const dadosGrafico = obterDadosGrafico()

  const {
    pontos: pontosGrafico,
    etiquetas: etiquetasEixo,
    linhaZero,
  } = obterCoordenadas(dadosGrafico)

  const linhaSaldo = pontosGrafico
    .map((ponto) => `${ponto.x},${ponto.y}`)
    .join(' ')

  const areaSaldo = pontosGrafico.length > 0
    ? `${pontosGrafico[0].x},${linhaZero} ${linhaSaldo} ${pontosGrafico[pontosGrafico.length - 1].x},${linhaZero}`
    : ''

  const saldo = Number(resumo?.saldoAtual ?? 0)
  const receitas = Number(resumo?.totalReceitas ?? 0)
  const despesas = Number(resumo?.totalDespesas ?? 0)

  const progressoSaldo = receitas > 0
    ? Math.min(Math.max((Math.max(saldo, 0) / receitas) * 100, 0), 100)
    : saldo > 0 ? 100 : 0

  const raio = 78
  const circunferencia = 2 * Math.PI * raio
  const deslocamento = circunferencia -
    (progressoSaldo / 100) * circunferencia

  const saldoInicialPeriodo = dadosGrafico.length > 0
    ? (() => {
        const primeiraData = dadosGrafico[0].data

        return transacoes
          .filter((transacao) => transacao.data && transacao.data < primeiraData)
          .reduce((total, transacao) => {
            const valor = Number(transacao.valor || 0)

            return total + (
              transacao.tipo === 'RECEITA'
                ? valor
                : transacao.tipo === 'DESPESA'
                  ? -valor
                  : 0
            )
          }, 0)
      })()
    : 0

  const saldoFinalPeriodo = dadosGrafico.length > 0
    ? dadosGrafico[dadosGrafico.length - 1].saldo
    : 0

  const etiquetasDatas = pontosGrafico.length > 0
    ? [0, 0.25, 0.5, 0.75, 1].map((fracao) => {
        const indice = Math.min(
          Math.round(fracao * (pontosGrafico.length - 1)),
          pontosGrafico.length - 1
        )

        return pontosGrafico[indice]
      }).filter((ponto, index, array) =>
        array.findIndex((item) => item.data === ponto.data) === index
      )
    : []

  const transacoesRecentes = [...transacoes]
    .sort((a, b) => (b.data || '').localeCompare(a.data || ''))
    .slice(0, 8)

  return (
    <>
      <header className="topbar">
        <div>
          <h1>Dashboard</h1>
          <p>
            Bem-vindo ao teu painel financeiro, {nomeUtilizador}!
          </p>
        </div>
      </header>

      {carregando && (
        <p className="dashboard-message">
          A carregar os dados financeiros...
        </p>
      )}

      {erro && (
        <div className="dashboard-error">
          {erro}
        </div>
      )}

      {!carregando && !erro && resumo && (
        <>
          <section className="summary-grid">
            <article className="summary-card">
              <div className="summary-card-heading">
                <IconeResumo tipo="saldo" />
                <p>Saldo total</p>
              </div>
              <h2>{formatarMoeda(saldo)}</h2>
              <span className="neutral">Saldo disponível</span>
            </article>

            <article className="summary-card">
              <div className="summary-card-heading">
                <IconeResumo tipo="receitas" />
                <p>Receitas</p>
              </div>
              <h2 className="income">
                {formatarMoeda(receitas)}
              </h2>
              <span className="positive">↑ Entradas</span>
            </article>

            <article className="summary-card">
              <div className="summary-card-heading">
                <IconeResumo tipo="despesas" />
                <p>Despesas</p>
              </div>
              <h2 className="expense">
                {formatarMoeda(despesas)}
              </h2>
              <span className="negative">↓ Saídas</span>
            </article>

            <article className="summary-card">
              <div className="summary-card-heading">
                <IconeResumo tipo="transacoes" />
                <p>Transacções</p>
              </div>
              <h2>{resumo.quantidadeTransacoes ?? transacoes.length}</h2>
              <span className="neutral">Registos totais</span>
            </article>
          </section>

          <section className="analytics-grid">
            <article className="balance-panel">
              <div className="analytics-heading">
                <h2>O teu saldo</h2>
                <p>Visão geral da tua situação financeira</p>
              </div>

              <div className="balance-circle">
                <svg viewBox="0 0 200 200" aria-hidden="true">
                  <circle
                    className="balance-circle-background"
                    cx="100"
                    cy="100"
                    r={raio}
                  />

                  <circle
                    className="balance-circle-progress"
                    cx="100"
                    cy="100"
                    r={raio}
                    strokeDasharray={`${circunferencia} ${circunferencia}`}
                    strokeDashoffset={deslocamento}
                    transform="rotate(-90 100 100)"
                  />
                </svg>

                <div className="balance-circle-content">
                  <span>Saldo actual</span>
                  <strong className={saldo >= 0 ? 'income' : 'expense'}>
                    {formatarMoeda(saldo)}
                  </strong>
                  <small>{progressoSaldo.toFixed(0)}% das receitas</small>
                </div>
              </div>

              <div className="balance-details">
                <div>
                  <span className="legend-dot income-dot"></span>
                  <span>Receitas</span>
                  <strong>{formatarMoeda(receitas)}</strong>
                </div>

                <div>
                  <span className="legend-dot expense-dot"></span>
                  <span>Despesas</span>
                  <strong>{formatarMoeda(despesas)}</strong>
                </div>
              </div>
            </article>

            <article className="chart-panel">
              <div className="analytics-heading chart-heading">
                <div>
                  <h2>Evolução do saldo</h2>
                  <p>Acompanha as subidas e descidas do teu saldo</p>
                </div>

                <select
                  value={periodo}
                  onChange={(event) => setPeriodo(event.target.value)}
                  aria-label="Período do gráfico"
                >
                  <option value="7">Últimos 7 dias</option>
                  <option value="30">Últimos 30 dias</option>
                  <option value="90">Últimos 90 dias</option>
                  <option value="todos">Todo o período</option>
                </select>
              </div>

              <div className="dashboard-chart-summary">
                <div>
                  <span>Saldo inicial do período</span>
                  <strong className={saldoInicialPeriodo >= 0 ? 'income' : 'expense'}>
                    {formatarMoeda(saldoInicialPeriodo)}
                  </strong>
                </div>

                <div>
                  <span>Saldo final do período</span>
                  <strong className={saldoFinalPeriodo >= 0 ? 'income' : 'expense'}>
                    {formatarMoeda(saldoFinalPeriodo)}
                  </strong>
                </div>
              </div>

              {dadosGrafico.length === 0 ? (
                <div className="dashboard-chart-empty">
                  Ainda não existem transações para apresentar.
                </div>
              ) : (
                <div className="dashboard-chart-container">
                  <svg
                    className="dashboard-expense-chart"
                    viewBox="0 0 700 255"
                    role="img"
                    aria-label="Gráfico da evolução diária do saldo"
                  >
                    {etiquetasEixo.map((etiqueta, index) => (
                      <g key={index}>
                        <line
                          x1="55"
                          y1={etiqueta.y}
                          x2="665"
                          y2={etiqueta.y}
                          className="dashboard-chart-grid"
                        />

                        <text
                          x="47"
                          y={etiqueta.y + 4}
                          textAnchor="end"
                          className="dashboard-chart-label"
                        >
                          {Math.round(etiqueta.valor).toLocaleString('pt-MZ')}
                        </text>
                      </g>
                    ))}

                    <line
                      x1="55"
                      y1={linhaZero}
                      x2="665"
                      y2={linhaZero}
                      className="dashboard-chart-grid"
                      strokeDasharray="5 4"
                    />

                    <polygon
                      points={areaSaldo}
                      className="dashboard-expense-area"
                    />

                    <polyline
                      points={linhaSaldo}
                      className="dashboard-expense-line"
                    />

                    {pontosGrafico.map((ponto) => (
                      <circle
                        key={ponto.data}
                        cx={ponto.x}
                        cy={ponto.y}
                        r="3.5"
                        className="dashboard-expense-point"
                      >
                        <title>
                          {formatarData(ponto.data)}: {formatarMoeda(ponto.saldo)}
                        </title>
                      </circle>
                    ))}

                    {etiquetasDatas.map((ponto) => (
                      <text
                        key={ponto.data}
                        x={ponto.x}
                        y="235"
                        textAnchor="middle"
                        className="dashboard-chart-label"
                      >
                        {formatarData(ponto.data).slice(0, 5)}
                      </text>
                    ))}
                  </svg>
                </div>
              )}

              <div className="dashboard-chart-footer">
                <span>{dadosGrafico.length} dias apresentados</span>
                <span>Saldo em MT</span>
              </div>
            </article>
          </section>

          <section className="transactions-section">
            <div className="section-header">
              <div>
                <h2>Transacções recentes</h2>
                <p>Acompanha as tuas últimas movimentações.</p>
              </div>
            </div>

            <div className="table-container">
              <table className="recent-transactions-table">
                <thead>
                  <tr>
                    <th>Descrição</th>
                    <th>Categoria</th>
                    <th>Data</th>
                    <th>Tipo</th>
                    <th className="amount-heading">Valor</th>
                  </tr>
                </thead>

                <tbody>
                  {transacoesRecentes.map((transacao) => {
                    const receita = transacao.tipo === 'RECEITA'

                    return (
                      <tr key={transacao.id}>
                        <td>
                          <div className="transaction-description">
                            <IconeTransacao receita={receita} />
                            <strong>{transacao.descricao}</strong>
                          </div>
                        </td>

                        <td>
                          <span className="transaction-category">
                            {transacao.categoria || 'Sem categoria'}
                          </span>
                        </td>

                        <td>
                          <span className="transaction-date">
                            {formatarData(transacao.data)}
                          </span>
                        </td>

                        <td>
                          <span className={`tag ${receita ? 'income-tag' : 'expense-tag'}`}>
                            <span className="transaction-tag-dot"></span>
                            {receita ? 'Receita' : 'Despesa'}
                          </span>
                        </td>

                        <td className={`transaction-amount ${receita ? 'income' : 'expense'}`}>
                          {receita ? '+' : '-'}{formatarMoeda(transacao.valor)}
                        </td>
                      </tr>
                    )
                  })}

                  {transacoesRecentes.length === 0 && (
                    <tr>
                      <td colSpan="5" className="transactions-empty">
                        <span className="transactions-empty-icon">↗</span>
                        <strong>Sem transacções recentes</strong>
                        <span>As tuas movimentações aparecerão aqui.</span>
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </section>
        </>
      )}
    </>
  )
}

export default Dashboard
