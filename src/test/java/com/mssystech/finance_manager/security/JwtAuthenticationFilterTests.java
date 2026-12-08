package com.mssystech.finance_manager.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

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

import jakarta.servlet.FilterChain;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTests {

    @Mock
    private JwtService jwtService;

    @Mock
    private FilterChain filterChain;

    private JwtAuthenticationFilter filter;

    private MockHttpServletRequest request;

    private MockHttpServletResponse response;

    @BeforeEach
    void configurar() {

        filter = new JwtAuthenticationFilter(jwtService);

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

        verifyNoInteractions(jwtService);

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

        verifyNoInteractions(jwtService);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );
    }

    @Test
    void deveAutenticarQuandoTokenEhValido()
            throws Exception {

        request.addHeader("Authorization", "Bearer token-valido");

        when(jwtService.validarToken("token-valido"))
                .thenReturn(true);

        when(jwtService.extrairEmail("token-valido"))
                .thenReturn("teste@gmail.com");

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
}
