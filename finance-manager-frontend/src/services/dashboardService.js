
import api from './api'

const dashboardService = {
  async obterResumo() {
    const response = await api.get('/resumo')
    return response.data
  },

  async obterTransacoes() {
    const response = await api.get('/transacoes')
    return response.data
  },
}

export default dashboardService
