
package com.mssystech.finance_manager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.mssystech.finance_manager.dto.LoginRequest;
import com.mssystech.finance_manager.dto.LoginResponse;
import com.mssystech.finance_manager.dto.RegisterRequest;
import com.mssystech.finance_manager.model.Usuario;
import com.mssystech.finance_manager.repository.UsuarioRepository;
import com.mssystech.finance_manager.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTests {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private AuthService authService;

    @Test
    void deveRegistarNovoUtilizador() {

        RegisterRequest request = new RegisterRequest(
                "Utilizador Teste",
                "teste@gmail.com",
                "senha123"
        );

        Usuario usuarioSalvo = mock(Usuario.class);

        when(usuarioService.salvar(any(Usuario.class)))
                .thenReturn(usuarioSalvo);

        Usuario resultado = authService.registar(request);

        assertSame(usuarioSalvo, resultado);

        ArgumentCaptor<Usuario> captor =
                ArgumentCaptor.forClass(Usuario.class);

        verify(usuarioService).salvar(captor.capture());

        Usuario usuarioEnviado = captor.getValue();

        assertEquals("Utilizador Teste", usuarioEnviado.getNome());
        assertEquals("teste@gmail.com", usuarioEnviado.getEmail());
        assertEquals("senha123", usuarioEnviado.getSenha());

        verifyNoInteractions(usuarioRepository);
        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(jwtService);
    }

    @Test
    void deveRealizarLoginComCredenciaisValidas() {

        LoginRequest request = new LoginRequest(
                "teste@gmail.com",
                "senha123"
        );

        Usuario usuario = mock(Usuario.class);

        when(usuarioRepository.findByEmail("teste@gmail.com"))
                .thenReturn(Optional.of(usuario));

        when(usuario.isAtivo()).thenReturn(true);
        when(usuario.getSenha()).thenReturn("senhaCodificada");
        when(usuario.getId()).thenReturn(1L);
        when(usuario.getNome()).thenReturn("Utilizador Teste");
        when(usuario.getEmail()).thenReturn("teste@gmail.com");

        when(passwordEncoder.matches(
                "senha123",
                "senhaCodificada"
        )).thenReturn(true);

        when(jwtService.gerarToken("teste@gmail.com"))
                .thenReturn("token-jwt-teste");

        Optional<LoginResponse> resultado =
                authService.login(request);

        assertTrue(resultado.isPresent());

        LoginResponse resposta = resultado.get();

        assertEquals(1L, resposta.getId());
        assertEquals("Utilizador Teste", resposta.getNome());
        assertEquals("teste@gmail.com", resposta.getEmail());
        assertEquals(
                "Login realizado com sucesso!",
                resposta.getMensagem()
        );
        assertEquals("token-jwt-teste", resposta.getToken());

        verify(usuarioRepository).findByEmail("teste@gmail.com");

        verify(passwordEncoder).matches(
                "senha123",
                "senhaCodificada"
        );

        verify(jwtService).gerarToken("teste@gmail.com");

        verifyNoInteractions(usuarioService);
    }

    @Test
    void naoDeveRealizarLoginComEmailInexistente() {

        LoginRequest request = new LoginRequest(
                "inexistente@gmail.com",
                "senha123"
        );

        when(usuarioRepository.findByEmail("inexistente@gmail.com"))
                .thenReturn(Optional.empty());

        Optional<LoginResponse> resultado =
                authService.login(request);

        assertTrue(resultado.isEmpty());

        verify(usuarioRepository)
                .findByEmail("inexistente@gmail.com");

        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(jwtService);
        verifyNoInteractions(usuarioService);
    }

    @Test
    void naoDeveRealizarLoginComSenhaIncorreta() {

        LoginRequest request = new LoginRequest(
                "teste@gmail.com",
                "senhaErrada"
        );

        Usuario usuario = mock(Usuario.class);

        when(usuarioRepository.findByEmail("teste@gmail.com"))
                .thenReturn(Optional.of(usuario));

        when(usuario.isAtivo()).thenReturn(true);
        when(usuario.getSenha()).thenReturn("senhaCodificada");

        when(passwordEncoder.matches(
                "senhaErrada",
                "senhaCodificada"
        )).thenReturn(false);

        Optional<LoginResponse> resultado =
                authService.login(request);

        assertTrue(resultado.isEmpty());

        verify(usuarioRepository).findByEmail("teste@gmail.com");

        verify(passwordEncoder).matches(
                "senhaErrada",
                "senhaCodificada"
        );

        verifyNoInteractions(jwtService);
        verifyNoInteractions(usuarioService);
    }

    @Test
    void naoDeveRealizarLoginComContaDesactivada() {

        LoginRequest request = new LoginRequest(
                "teste@gmail.com",
                "senha123"
        );

        Usuario usuario = mock(Usuario.class);

        when(usuarioRepository.findByEmail("teste@gmail.com"))
                .thenReturn(Optional.of(usuario));

        when(usuario.isAtivo()).thenReturn(false);

        Optional<LoginResponse> resultado =
                authService.login(request);

        assertTrue(resultado.isEmpty());

        verify(usuarioRepository).findByEmail("teste@gmail.com");

        verify(usuario).isAtivo();

        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(jwtService);
        verifyNoInteractions(usuarioService);
    }
}
