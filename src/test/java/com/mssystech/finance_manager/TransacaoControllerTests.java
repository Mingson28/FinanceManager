
package com.mssystech.finance_manager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mssystech.finance_manager.config.SecurityConfig;
import com.mssystech.finance_manager.controller.TransacaoController;
import com.mssystech.finance_manager.model.Transacao;
import com.mssystech.finance_manager.security.JwtService;
import com.mssystech.finance_manager.repository.UsuarioRepository;
import com.mssystech.finance_manager.service.TransacaoService;

@WebMvcTest(TransacaoController.class)
@Import(SecurityConfig.class)
class TransacaoControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransacaoService transacaoService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    private final String email = "mingson@gmail.com";

    private Transacao criarTransacao() {
        return new Transacao(
                "SalÃ¡rio",
                new BigDecimal("28000"),
                "RECEITA",
                "SalÃ¡rio",
                LocalDate.of(2026, 12, 6),
                null
        );
    }

    // TESTE 1: Listar transaÃ§Ãµes
    @Test
    @WithMockUser(username = "mingson@gmail.com")
    void deveListarTransacoesComSucesso() throws Exception {

        Transacao transacao = criarTransacao();

        when(transacaoService.filtrarPorUsuario(
                email, null, null, null, null
        )).thenReturn(List.of(transacao));

        mockMvc.perform(get("/api/transacoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].descricao").value("SalÃ¡rio"))
                .andExpect(jsonPath("$[0].tipo").value("RECEITA"));

        verify(transacaoService).filtrarPorUsuario(
                email, null, null, null, null
        );
    }

    // TESTE 2: Consultar transaÃ§Ã£o existente
    @Test
    @WithMockUser(username = "mingson@gmail.com")
    void deveBuscarTransacaoPorIdComSucesso() throws Exception {

        Transacao transacao = criarTransacao();

        when(transacaoService.buscarPorIdEUsuario(1L, email))
                .thenReturn(Optional.of(transacao));

        mockMvc.perform(get("/api/transacoes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("SalÃ¡rio"));

        verify(transacaoService).buscarPorIdEUsuario(1L, email);
    }

    // TESTE 3: Consultar transaÃ§Ã£o inexistente
    @Test
    @WithMockUser(username = "mingson@gmail.com")
    void deveRetornar404QuandoTransacaoNaoExiste() throws Exception {

        when(transacaoService.buscarPorIdEUsuario(99L, email))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/transacoes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Transação não encontrada."));
    }

    // TESTE 4: Registar transaÃ§Ã£o
    @Test
    @WithMockUser(username = "mingson@gmail.com")
    void deveRegistarTransacaoComSucesso() throws Exception {

        Transacao transacao = criarTransacao();

        when(transacaoService.salvar(
                any(Transacao.class), eq(email)
        )).thenReturn(transacao);

        String json = """
                {
                    "descricao": "SalÃ¡rio",
                    "valor": 28000,
                    "tipo": "RECEITA",
                    "categoria": "SalÃ¡rio",
                    "data": "2026-12-06"
                }
                """;

        mockMvc.perform(post("/api/transacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.descricao").value("SalÃ¡rio"))
                .andExpect(jsonPath("$.tipo").value("RECEITA"));

        verify(transacaoService).salvar(
                any(Transacao.class), eq(email)
        );
    }

    // TESTE 5: Actualizar transaÃ§Ã£o existente
    @Test
    @WithMockUser(username = "mingson@gmail.com")
    void deveAtualizarTransacaoComSucesso() throws Exception {

        Transacao transacao = criarTransacao();

        when(transacaoService.atualizar(
                eq(1L), any(Transacao.class), eq(email)
        )).thenReturn(Optional.of(transacao));

        String json = """
                {
                    "descricao": "SalÃ¡rio actualizado",
                    "valor": 30000,
                    "tipo": "RECEITA",
                    "categoria": "SalÃ¡rio",
                    "data": "2026-12-06"
                }
                """;

        mockMvc.perform(put("/api/transacoes/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("SalÃ¡rio"));

        verify(transacaoService).atualizar(
                eq(1L), any(Transacao.class), eq(email)
        );
    }

    // TESTE 6: Actualizar transaÃ§Ã£o inexistente
    @Test
    @WithMockUser(username = "mingson@gmail.com")
    void deveRetornar404AoAtualizarTransacaoInexistente()
            throws Exception {

        when(transacaoService.atualizar(
                eq(99L), any(Transacao.class), eq(email)
        )).thenReturn(Optional.empty());

        String json = """
                {
                    "descricao": "SalÃ¡rio",
                    "valor": 28000,
                    "tipo": "RECEITA",
                    "categoria": "SalÃ¡rio",
                    "data": "2026-12-06"
                }
                """;

        mockMvc.perform(put("/api/transacoes/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Transação não encontrada."));
    }

    // TESTE 7: Eliminar transaÃ§Ã£o existente
    @Test
    @WithMockUser(username = "mingson@gmail.com")
    void deveEliminarTransacaoComSucesso() throws Exception {

        when(transacaoService.eliminar(1L, email))
                .thenReturn(true);

        mockMvc.perform(delete("/api/transacoes/1"))
                .andExpect(status().isNoContent());

        verify(transacaoService).eliminar(1L, email);
    }

    // TESTE 8: Eliminar transaÃ§Ã£o inexistente
    @Test
    @WithMockUser(username = "mingson@gmail.com")
    void deveRetornar404AoEliminarTransacaoInexistente()
            throws Exception {

        when(transacaoService.eliminar(99L, email))
                .thenReturn(false);

        mockMvc.perform(delete("/api/transacoes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Transação não encontrada."));
    }

    // TESTE 9: Impedir acesso sem autenticaÃ§Ã£o
    @Test
    void naoDevePermitirAcessoSemAutenticacao() throws Exception {

        mockMvc.perform(get("/api/transacoes"))
                .andExpect(status().isUnauthorized());
    }

    // TESTE 10: Listar transaÃ§Ãµes com todos os filtros
    @Test
    @WithMockUser(username = "mingson@gmail.com")
    void deveListarTransacoesComFiltros() throws Exception {

        Transacao transacao = criarTransacao();

        LocalDate dataInicial = LocalDate.of(2026, 12, 1);
        LocalDate dataFinal = LocalDate.of(2026, 12, 31);

        when(transacaoService.filtrarPorUsuario(
                email,
                "RECEITA",
                "SalÃ¡rio",
                dataInicial,
                dataFinal
        )).thenReturn(List.of(transacao));

        mockMvc.perform(get("/api/transacoes")
                .param("tipo", "RECEITA")
                .param("categoria", "SalÃ¡rio")
                .param("dataInicial", "2026-12-01")
                .param("dataFinal", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo").value("RECEITA"))
                .andExpect(jsonPath("$[0].descricao").value("SalÃ¡rio"));

        verify(transacaoService).filtrarPorUsuario(
                email,
                "RECEITA",
                "SalÃ¡rio",
                dataInicial,
                dataFinal
        );
    }

    // TESTE 11: Listar quando nÃ£o existem transaÃ§Ãµes
    @Test
    @WithMockUser(username = "mingson@gmail.com")
    void deveRetornarListaVaziaQuandoNaoExistemTransacoes()
            throws Exception {

        when(transacaoService.filtrarPorUsuario(
                email, null, null, null, null
        )).thenReturn(List.of());

        mockMvc.perform(get("/api/transacoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(transacaoService).filtrarPorUsuario(
                email, null, null, null, null
        );
    }
}

