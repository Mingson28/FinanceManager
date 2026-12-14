
package com.mssystech.finance_manager.dto;

import com.mssystech.finance_manager.model.PerfilUsuario;

public class LoginResponse {

    private Long id;
    private String nome;
    private String email;
    private String mensagem;
    private String token;
    private PerfilUsuario perfil;

    public LoginResponse() {
    }

    public LoginResponse(
            Long id,
            String nome,
            String email,
            String mensagem,
            String token) {

        this(id, nome, email, mensagem, token, PerfilUsuario.ROLE_USER);
    }

    public LoginResponse(
            Long id,
            String nome,
            String email,
            String mensagem,
            String token,
            PerfilUsuario perfil) {

        this.id = id;
        this.nome = nome;
        this.email = email;
        this.mensagem = mensagem;
        this.token = token;
        this.perfil = perfil;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public void setPerfil(PerfilUsuario perfil) {
        this.perfil = perfil;
    }
}
