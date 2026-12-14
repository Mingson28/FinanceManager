
package com.mssystech.finance_manager.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.mssystech.finance_manager.model.PerfilUsuario;
import com.mssystech.finance_manager.model.Usuario;
import com.mssystech.finance_manager.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Optional<Usuario> buscarPorIdEEmail(Long id, String email) {
        return usuarioRepository.findByIdAndEmail(id, email);
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    public Usuario salvar(Usuario usuario) {

        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new IllegalArgumentException(
                "Este email já está registado."
            );
        }

        // Todo o registo público recebe obrigatoriamente ROLE_USER.
        usuario.setPerfil(PerfilUsuario.ROLE_USER);

        // Codificar a palavra-passe antes de guardar.
        usuario.setSenha(
            passwordEncoder.encode(usuario.getSenha())
        );

        return usuarioRepository.save(usuario);
    }

    public void eliminar(Long id) {
        usuarioRepository.deleteById(id);
    }

    public boolean eliminarPorIdEEmail(Long id, String email) {

        Optional<Usuario> usuario =
            usuarioRepository.findByIdAndEmail(id, email);

        if (usuario.isEmpty()) {
            return false;
        }

        usuarioRepository.delete(usuario.get());
        return true;
    }
}
