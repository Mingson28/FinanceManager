
package com.mssystech.finance_manager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mssystech.finance_manager.model.Usuario;
import com.mssystech.finance_manager.repository.TransacaoRepository;
import com.mssystech.finance_manager.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class ResumoServiceTests {

    @Mock
    private TransacaoRepository transacaoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ResumoService resumoService;

    private Usuario usuario;

    @BeforeEach
    void configurar() {
        usuario = mock(Usuario.class);
    }

    @Test
    void deveObterResumoFinanceiroDoUtilizador() {

        when(usuario.getId()).thenReturn(1L);

        when(usuarioRepository.findByEmail("teste@gmail.com"))
                .thenReturn(Optional.of(usuario));

        when(transacaoRepository.somarPorUsuarioETipo(1L, "RECEITA"))
                .thenReturn(new BigDecimal("28000"));

        when(transacaoRepository.somarPorUsuarioETipo(1L, "DESPESA"))
                .thenReturn(new BigDecimal("1500"));

        when(transacaoRepository.countByUsuarioId(1L))
                .thenReturn(2L);

        Map<String, Object> resultado =
                resumoService.obterResumo("teste@gmail.com");

        assertEquals(new BigDecimal("28000"),
                resultado.get("totalReceitas"));

        assertEquals(new BigDecimal("1500"),
                resultado.get("totalDespesas"));

        assertEquals(new BigDecimal("26500"),
                resultado.get("saldoAtual"));

        assertEquals(2L,
                resultado.get("quantidadeTransacoes"));

        verify(usuarioRepository).findByEmail("teste@gmail.com");
        verify(transacaoRepository).somarPorUsuarioETipo(1L, "RECEITA");
        verify(transacaoRepository).somarPorUsuarioETipo(1L, "DESPESA");
        verify(transacaoRepository).countByUsuarioId(1L);
    }

    @Test
    void naoDeveObterResumoDeUtilizadorInexistente() {

        when(usuarioRepository.findByEmail("inexistente@gmail.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> resumoService.obterResumo("inexistente@gmail.com")
        );

        assertEquals("Utilizador não encontrado.", excecao.getMessage());

        verify(usuarioRepository).findByEmail("inexistente@gmail.com");
        verifyNoInteractions(transacaoRepository);
    }

    @Test
    void deveCalcularSaldoQuandoDespesasSaoSuperioresAsReceitas() {

        when(usuario.getId()).thenReturn(1L);

        when(usuarioRepository.findByEmail("teste@gmail.com"))
                .thenReturn(Optional.of(usuario));

        when(transacaoRepository.somarPorUsuarioETipo(1L, "RECEITA"))
                .thenReturn(new BigDecimal("1000"));

        when(transacaoRepository.somarPorUsuarioETipo(1L, "DESPESA"))
                .thenReturn(new BigDecimal("2500"));

        when(transacaoRepository.countByUsuarioId(1L))
                .thenReturn(3L);

        Map<String, Object> resultado =
                resumoService.obterResumo("teste@gmail.com");

        assertEquals(new BigDecimal("-1500"),
                resultado.get("saldoAtual"));

        assertEquals(3L,
                resultado.get("quantidadeTransacoes"));
    }
}
