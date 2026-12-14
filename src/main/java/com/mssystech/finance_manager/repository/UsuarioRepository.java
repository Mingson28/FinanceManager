package com.mssystech.finance_manager.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mssystech.finance_manager.model.PerfilUsuario;
import com.mssystech.finance_manager.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Usuario> findByIdAndEmail(Long id, String email);

    long countByPerfil(PerfilUsuario perfil);

    long countByPerfilAndAtivoTrue(PerfilUsuario perfil);
}