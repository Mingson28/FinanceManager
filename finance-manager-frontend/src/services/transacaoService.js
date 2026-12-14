
import api from './api'

const transacaoService = {
  async listar(filtros = {}) {
    const params = {}

    if (filtros.tipo) {
      params.tipo = filtros.tipo
    }

    if (filtros.categoria) {
      params.categoria = filtros.categoria
    }

    if (filtros.dataInicial) {
      params.dataInicial = filtros.dataInicial
    }

    if (filtros.dataFinal) {
      params.dataFinal = filtros.dataFinal
    }

    const response = await api.get('/transacoes', { params })
    return response.data
  },

  async criar(dados) {
    const response = await api.post('/transacoes', dados)
    return response.data
  },

  async buscarPorId(id) {
    const response = await api.get(`/transacoes/${id}`)
    return response.data
  },

  async atualizar(id, dados) {
    const response = await api.put(`/transacoes/${id}`, dados)
    return response.data
  },

  async eliminar(id) {
    const response = await api.delete(`/transacoes/${id}`)
    return response.data
  },
}

export default transacaoService
