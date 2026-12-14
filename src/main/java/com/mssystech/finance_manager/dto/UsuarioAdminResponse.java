package com.mssystech.finance_manager.dto;

import com.mssystech.finance_manager.model.PerfilUsuario;
import com.mssystech.finance_manager.model.Usuario;

public class UsuarioAdminResponse {

    private Long id;
    private String nome;
    private String email;
    private PerfilUsuario perfil;
    private boolean ativo;

    public UsuarioAdminResponse(
            Long id,
            String nome,
            String email,
            PerfilUsuario perfil,
            boolean ativo) {

        this.id = id;
        this.nome = nome;
        this.email = email;
        this.perfil = perfil;
        this.ativo = ativo;
    }

    public static UsuarioAdminResponse fromEntity(Usuario usuario) {
        return new UsuarioAdminResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil(),
                usuario.isAtivo()
        );
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public boolean isAtivo() {
        return ativo;
    }
}