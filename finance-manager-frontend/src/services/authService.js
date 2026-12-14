
import api from './api'

const authService = {
  async login(email, senha) {
    const response = await api.post('/auth/login', {
      email,
      senha,
    })

    const token = response.data.token
    const perfil = response.data.perfil
    const nome = response.data.nome
    const emailUtilizador = response.data.email

    if (!token) {
      throw new Error('O servidor não devolveu um token de autenticação.')
    }

    if (!perfil) {
      throw new Error('O servidor não devolveu o perfil do utilizador.')
    }

    localStorage.setItem('token', token)
    localStorage.setItem('perfil', perfil)

    if (nome) {
      localStorage.setItem('nomeUtilizador', nome)
    }

    if (emailUtilizador) {
      localStorage.setItem('emailUtilizador', emailUtilizador)
    }

    return response.data
  },

  async registar(nome, email, senha) {
    const response = await api.post('/usuarios', {
      nome,
      email,
      senha,
    })

    return response.data
  },

  async solicitarRecuperacao(email) {
    const response = await api.post('/auth/forgot-password', {
      email,
    })

    return response.data
  },

  async redefinirSenha(token, novaSenha) {
    const response = await api.post('/auth/reset-password', {
      token,
      novaSenha,
    })

    return response.data
  },

  logout() {
    localStorage.removeItem('token')
    localStorage.removeItem('perfil')
    localStorage.removeItem('nomeUtilizador')
    localStorage.removeItem('emailUtilizador')
  },

  getToken() {
    return localStorage.getItem('token')
  },

  getPerfil() {
    return localStorage.getItem('perfil')
  },

  getNome() {
    return localStorage.getItem('nomeUtilizador')
  },

  getEmail() {
    return localStorage.getItem('emailUtilizador')
  },

  isAuthenticated() {
    return Boolean(localStorage.getItem('token'))
  },
}

export default authService
