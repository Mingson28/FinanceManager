
package com.mssystech.finance_manager.service;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.mssystech.finance_manager.dto.LoginRequest;
import com.mssystech.finance_manager.dto.LoginResponse;
import com.mssystech.finance_manager.dto.RegisterRequest;
import com.mssystech.finance_manager.model.Usuario;
import com.mssystech.finance_manager.repository.UsuarioRepository;
import com.mssystech.finance_manager.security.JwtService;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UsuarioService usuarioService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            UsuarioService usuarioService) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.usuarioService = usuarioService;
    }

    // Registar novo utilizador
    public Usuario registar(RegisterRequest request) {

        Usuario usuario = new Usuario(
            request.getNome(),
            request.getEmail(),
            request.getSenha()
        );

        return usuarioService.salvar(usuario);
    }

    // Autenticar utilizador
    public Optional<LoginResponse> login(LoginRequest request) {

        Optional<Usuario> usuarioOptional =
            usuarioRepository.findByEmail(request.getEmail());

        if (usuarioOptional.isEmpty()) {
            return Optional.empty();
        }

        Usuario usuario = usuarioOptional.get();

        // Impedir login de contas desactivadas
        if (!usuario.isAtivo()) {
            return Optional.empty();
        }

        boolean senhaValida = passwordEncoder.matches(
            request.getSenha(),
            usuario.getSenha()
        );

        if (!senhaValida) {
            return Optional.empty();
        }

        String token = jwtService.gerarToken(usuario.getEmail());

        LoginResponse resposta = new LoginResponse(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail(),
            "Login realizado com sucesso!",
            token,
            usuario.getPerfil()
        );

        return Optional.of(resposta);
    }
}
