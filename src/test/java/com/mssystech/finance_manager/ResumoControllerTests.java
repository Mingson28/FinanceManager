package com.mssystech.finance_manager;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mssystech.finance_manager.config.SecurityConfig;
import com.mssystech.finance_manager.controller.ResumoController;
import com.mssystech.finance_manager.security.JwtService;
import com.mssystech.finance_manager.repository.UsuarioRepository;
import com.mssystech.finance_manager.service.ResumoService;

@WebMvcTest(ResumoController.class)
@Import(SecurityConfig.class)
class ResumoControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ResumoService resumoService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    private final String email = "mingson@gmail.com";

    // 1. Obter resumo com sucesso

    @Test
    @WithMockUser(username = "mingson@gmail.com")
    void deveObterResumoComSucesso() throws Exception {

        Map<String, Object> resumo = Map.of(
                "totalReceitas", new BigDecimal("28000"),
                "totalDespesas", new BigDecimal("1500"),
                "saldoAtual", new BigDecimal("26500"),
                "quantidadeTransacoes", 2
        );

        when(resumoService.obterResumo(email))
                .thenReturn(resumo);

        mockMvc.perform(get("/api/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalReceitas").value(28000))
                .andExpect(jsonPath("$.totalDespesas").value(1500))
                .andExpect(jsonPath("$.saldoAtual").value(26500))
                .andExpect(jsonPath("$.quantidadeTransacoes").value(2));

        verify(resumoService).obterResumo(email);
    }

    // 2. Impedir acesso sem autenticaÃ§Ã£o

    @Test
    void naoDevePermitirAcessoSemAutenticacao()
            throws Exception {

        mockMvc.perform(get("/api/resumo"))
                .andExpect(status().isUnauthorized());
    }
}


