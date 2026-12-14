
package com.mssystech.finance_manager.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.mssystech.finance_manager.model.Usuario;
import com.mssystech.finance_manager.repository.UsuarioRepository;

import jakarta.servlet.FilterChain;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTests {

    @Mock
    private JwtService jwtService;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private FilterChain filterChain;

    private JwtAuthenticationFilter filter;

    private MockHttpServletRequest request;

    private MockHttpServletResponse response;

    @BeforeEach
    void configurar() {

        filter = new JwtAuthenticationFilter(
                jwtService,
                usuarioRepository
        );

        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();

        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveContinuarQuandoNaoExisteCabecalhoAuthorization()
            throws Exception {

        filter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService, usuarioRepository);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );
    }

    @Test
    void deveContinuarQuandoCabecalhoNaoComecaComBearer()
            throws Exception {

        request.addHeader("Authorization", "Basic abc123");

        filter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService, usuarioRepository);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );
    }

    @Test
    void deveAutenticarQuandoTokenEhValidoEUtilizadorExiste()
            throws Exception {

        request.addHeader("Authorization", "Bearer token-valido");

        Usuario usuario = new Usuario(
                "Utilizador Teste",
                "teste@gmail.com",
                "senha"
        );

        when(jwtService.validarToken("token-valido"))
                .thenReturn(true);

        when(jwtService.extrairEmail("token-valido"))
                .thenReturn("teste@gmail.com");

        when(usuarioRepository.findByEmail("teste@gmail.com"))
                .thenReturn(Optional.of(usuario));

        filter.doFilterInternal(request, response, filterChain);

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        assertEquals("teste@gmail.com", authentication.getName());

        assertEquals(
                "ROLE_USER",
                authentication.getAuthorities()
                        .iterator()
                        .next()
                        .getAuthority()
        );

        assertEquals(true, authentication.isAuthenticated());

        verify(jwtService).validarToken("token-valido");
        verify(jwtService).extrairEmail("token-valido");

        verify(usuarioRepository).findByEmail("teste@gmail.com");

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void naoDeveAutenticarQuandoUtilizadorNaoExiste()
            throws Exception {

        request.addHeader("Authorization", "Bearer token-valido");

        when(jwtService.validarToken("token-valido"))
                .thenReturn(true);

        when(jwtService.extrairEmail("token-valido"))
                .thenReturn("inexistente@gmail.com");

        when(usuarioRepository.findByEmail("inexistente@gmail.com"))
                .thenReturn(Optional.empty());

        filter.doFilterInternal(request, response, filterChain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(usuarioRepository).findByEmail("inexistente@gmail.com");

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void naoDeveAutenticarQuandoTokenEhInvalido()
            throws Exception {

        request.addHeader("Authorization", "Bearer token-invalido");

        when(jwtService.validarToken("token-invalido"))
                .thenReturn(false);

        filter.doFilterInternal(request, response, filterChain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(jwtService).validarToken("token-invalido");

        verify(jwtService, never()).extrairEmail(anyString());

        verifyNoInteractions(usuarioRepository);

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void deveLimparContextoQuandoOcorreErroNaValidacao()
            throws Exception {

        request.addHeader("Authorization", "Bearer token-erro");

        when(jwtService.validarToken("token-erro"))
                .thenThrow(new RuntimeException("Erro de validação"));

        SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication
                        .UsernamePasswordAuthenticationToken(
                                "utilizador-antigo",
                                null
                        )
        );

        filter.doFilterInternal(request, response, filterChain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void deveLimparContextoQuandoOcorreErroAoExtrairEmail()
            throws Exception {

        request.addHeader("Authorization", "Bearer token-valido");

        when(jwtService.validarToken("token-valido"))
                .thenReturn(true);

        when(jwtService.extrairEmail("token-valido"))
                .thenThrow(new RuntimeException("Erro ao extrair email"));

        SecurityContextHolder.getContext().setAuthentication(null);

        filter.doFilterInternal(request, response, filterChain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void deveLimparContextoQuandoOcorreErroAoConsultarUtilizador()
            throws Exception {

        request.addHeader("Authorization", "Bearer token-valido");

        when(jwtService.validarToken("token-valido"))
                .thenReturn(true);

        when(jwtService.extrairEmail("token-valido"))
                .thenReturn("teste@gmail.com");

        when(usuarioRepository.findByEmail("teste@gmail.com"))
                .thenThrow(new RuntimeException("Erro na base de dados"));

        filter.doFilterInternal(request, response, filterChain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(filterChain).doFilter(request, response);
    }
}
