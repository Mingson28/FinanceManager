package com.mssystech.finance_manager.dto;

import com.mssystech.finance_manager.model.PerfilUsuario;

public class AlterarPerfilRequest {

    private PerfilUsuario perfil;

    public AlterarPerfilRequest() {
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public void setPerfil(PerfilUsuario perfil) {
        this.perfil = perfil;
    }
}