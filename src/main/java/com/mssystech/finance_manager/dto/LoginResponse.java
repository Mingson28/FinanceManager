package com.mssystech.finance_manager.dto;

public class LoginResponse {

    private Long id;
    private String nome;
    private String email;
    private String mensagem;
    private String token;

    public LoginResponse() {
    }

    public LoginResponse(
            Long id,
            String nome,
            String email,
            String mensagem,
            String token) {

        this.id = id;
        this.nome = nome;
        this.email = email;
        this.mensagem = mensagem;
        this.token = token;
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
}
