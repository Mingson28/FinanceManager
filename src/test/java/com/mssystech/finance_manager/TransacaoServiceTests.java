package com.mssystech.finance_manager;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.mockito.junit.jupiter.MockitoExtension;

import com.mssystech.finance_manager.model.Transacao;
import com.mssystech.finance_manager.model.Usuario;
import com.mssystech.finance_manager.repository.TransacaoRepository;
import com.mssystech.finance_manager.repository.UsuarioRepository;
import com.mssystech.finance_manager.service.TransacaoService;

@ExtendWith(MockitoExtension.class)
class TransacaoServiceTests {

    @Mock
    private TransacaoRepository transacaoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private TransacaoService transacaoService;

    // TESTE 1: Registar uma transação válida
    @Test
    void deveRegistarTransacaoComSucesso() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(transacao.getDescricao()).thenReturn("Salário");
        when(transacao.getValor())
                .thenReturn(new BigDecimal("28000"));
        when(transacao.getTipo()).thenReturn("RECEITA");
        when(transacao.getCategoria()).thenReturn("Salário");
        when(transacao.getData())
                .thenReturn(LocalDate.of(2026, 12, 6));

        when(transacaoRepository.save(transacao))
                .thenReturn(transacao);

        Transacao resultado =
                transacaoService.salvar(transacao, email);

        assertSame(transacao, resultado);

        verify(transacao).setUsuario(usuario);
        verify(transacaoRepository).save(transacao);
    }

    // TESTE 2: Impedir descrição vazia
    @Test
    void naoDeveRegistarTransacaoComDescricaoVazia() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(transacao.getDescricao()).thenReturn(" ");

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> transacaoService.salvar(transacao, email)
        );

        assertEquals(
                "A descrição é obrigatória.",
                excecao.getMessage()
        );

        verify(transacaoRepository, never()).save(transacao);
    }

    // TESTE 3: Impedir valor igual a zero
    @Test
    void naoDeveRegistarTransacaoComValorZero() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(transacao.getDescricao()).thenReturn("Compra");
        when(transacao.getValor())
                .thenReturn(BigDecimal.ZERO);

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> transacaoService.salvar(transacao, email)
        );

        assertEquals(
                "O valor deve ser superior a zero.",
                excecao.getMessage()
        );

        verify(transacaoRepository, never()).save(transacao);
    }

    // TESTE 4: Impedir valor negativo
    @Test
    void naoDeveRegistarTransacaoComValorNegativo() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(transacao.getDescricao()).thenReturn("Compra");
        when(transacao.getValor())
                .thenReturn(new BigDecimal("-500"));

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> transacaoService.salvar(transacao, email)
        );

        assertEquals(
                "O valor deve ser superior a zero.",
                excecao.getMessage()
        );

        verify(transacaoRepository, never()).save(transacao);
    }

    // TESTE 5: Aceitar o tipo RECEITA
    @Test
    void deveAceitarTipoReceita() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(transacao.getDescricao()).thenReturn("Salário");
        when(transacao.getValor())
                .thenReturn(new BigDecimal("28000"));
        when(transacao.getTipo()).thenReturn("RECEITA");
        when(transacao.getCategoria()).thenReturn("Salário");
        when(transacao.getData())
                .thenReturn(LocalDate.of(2026, 12, 6));

        when(transacaoRepository.save(transacao))
                .thenReturn(transacao);

        Transacao resultado =
                transacaoService.salvar(transacao, email);

        assertSame(transacao, resultado);

        verify(transacaoRepository).save(transacao);
    }

    // TESTE 6: Aceitar o tipo DESPESA
    @Test
    void deveAceitarTipoDespesa() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(transacao.getDescricao())
                .thenReturn("Material escolar");
        when(transacao.getValor())
                .thenReturn(new BigDecimal("1500"));
        when(transacao.getTipo()).thenReturn("DESPESA");
        when(transacao.getCategoria()).thenReturn("Educação");
        when(transacao.getData())
                .thenReturn(LocalDate.of(2026, 12, 6));

        when(transacaoRepository.save(transacao))
                .thenReturn(transacao);

        Transacao resultado =
                transacaoService.salvar(transacao, email);

        assertSame(transacao, resultado);

        verify(transacaoRepository).save(transacao);
    }

    // TESTE 7: Impedir tipo inválido
    @Test
    void naoDeveRegistarTransacaoComTipoInvalido() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(transacao.getDescricao()).thenReturn("Transferência");
        when(transacao.getValor())
                .thenReturn(new BigDecimal("500"));
        when(transacao.getTipo()).thenReturn("TRANSFERENCIA");

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> transacaoService.salvar(transacao, email)
        );

        assertEquals(
                "O tipo deve ser RECEITA ou DESPESA.",
                excecao.getMessage()
        );

        verify(transacaoRepository, never()).save(transacao);
    }

    // TESTE 8: Aceitar categoria válida
    @Test
    void deveAceitarCategoriaValida() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(transacao.getDescricao())
                .thenReturn("Compra de alimentos");
        when(transacao.getValor())
                .thenReturn(new BigDecimal("1200"));
        when(transacao.getTipo()).thenReturn("DESPESA");
        when(transacao.getCategoria()).thenReturn("Alimentação");
        when(transacao.getData())
                .thenReturn(LocalDate.of(2026, 12, 6));

        when(transacaoRepository.save(transacao))
                .thenReturn(transacao);

        Transacao resultado =
                transacaoService.salvar(transacao, email);

        assertSame(transacao, resultado);

        verify(transacaoRepository).save(transacao);
    }

    // TESTE 9: Impedir categoria vazia
    @Test
    void naoDeveRegistarTransacaoComCategoriaVazia() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(transacao.getDescricao()).thenReturn("Compra");
        when(transacao.getValor())
                .thenReturn(new BigDecimal("500"));
        when(transacao.getTipo()).thenReturn("DESPESA");
        when(transacao.getCategoria()).thenReturn("");

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> transacaoService.salvar(transacao, email)
        );

        assertEquals(
                "A categoria é obrigatória.",
                excecao.getMessage()
        );

        verify(transacaoRepository, never()).save(transacao);
    }

    // TESTE 10: Impedir categoria preenchida apenas com espaços
    @Test
    void naoDeveRegistarTransacaoComCategoriaComEspacos() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(transacao.getDescricao()).thenReturn("Compra");
        when(transacao.getValor())
                .thenReturn(new BigDecimal("500"));
        when(transacao.getTipo()).thenReturn("DESPESA");
        when(transacao.getCategoria()).thenReturn("   ");

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> transacaoService.salvar(transacao, email)
        );

        assertEquals(
                "A categoria é obrigatória.",
                excecao.getMessage()
        );

        verify(transacaoRepository, never()).save(transacao);
    }

    // TESTE 11: Aceitar data válida
    @Test
    void deveAceitarDataValida() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(transacao.getDescricao()).thenReturn("Salário");
        when(transacao.getValor())
                .thenReturn(new BigDecimal("28000"));
        when(transacao.getTipo()).thenReturn("RECEITA");
        when(transacao.getCategoria()).thenReturn("Salário");
        when(transacao.getData())
                .thenReturn(LocalDate.of(2026, 12, 6));

        when(transacaoRepository.save(transacao))
                .thenReturn(transacao);

        Transacao resultado =
                transacaoService.salvar(transacao, email);

        assertSame(transacao, resultado);

        verify(transacaoRepository).save(transacao);
    }

    // TESTE 12: Impedir data nula
    @Test
    void naoDeveRegistarTransacaoComDataNula() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(transacao.getDescricao()).thenReturn("Salário");
        when(transacao.getValor())
                .thenReturn(new BigDecimal("28000"));
        when(transacao.getTipo()).thenReturn("RECEITA");
        when(transacao.getCategoria()).thenReturn("Salário");
        when(transacao.getData()).thenReturn(null);

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> transacaoService.salvar(transacao, email)
        );

        assertEquals(
                "A data é obrigatória.",
                excecao.getMessage()
        );

        verify(transacaoRepository, never()).save(transacao);
    }

    // TESTE 13: Impedir a criação de uma data impossível
    @Test
    void naoDevePermitirCriarDataImpossivel() {

        assertThrows(
                DateTimeException.class,
                () -> LocalDate.of(2026, 2, 31)
        );
    }

    // TESTE 14: Listar transações de um utilizador
    @Test
    void deveListarTransacoesDoUtilizador() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);

        Transacao transacao1 = mock(Transacao.class);
        Transacao transacao2 = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(usuario.getId()).thenReturn(1L);

        List<Transacao> transacoesEsperadas =
                List.of(transacao1, transacao2);

        when(transacaoRepository.findByUsuarioId(1L))
                .thenReturn(transacoesEsperadas);

        List<Transacao> resultado =
                transacaoService.listarPorUsuario(email);

        assertEquals(2, resultado.size());
        assertEquals(transacoesEsperadas, resultado);

        verify(usuarioRepository).findByEmail(email);
        verify(transacaoRepository).findByUsuarioId(1L);
    }

    // TESTE 15: Impedir listagem quando o utilizador não existe
    @Test
    void naoDeveListarTransacoesDeUtilizadorInexistente() {

        String email = "inexistente@gmail.com";

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> transacaoService.listarPorUsuario(email)
        );

        assertEquals(
                "Utilizador não encontrado.",
                excecao.getMessage()
        );

        verify(usuarioRepository).findByEmail(email);
        verify(transacaoRepository, never()).findByUsuarioId(1L);
    }

    // TESTE 16: Filtrar transações pelo tipo RECEITA
    @Test
    void deveFiltrarTransacoesPorTipoReceita() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));
        when(usuario.getId()).thenReturn(1L);

        List<Transacao> esperadas = List.of(transacao);

        when(transacaoRepository.filtrarPorUsuario(
                1L, "RECEITA", null, null, null))
                .thenReturn(esperadas);

        List<Transacao> resultado =
                transacaoService.filtrarPorUsuario(
                        email, "RECEITA", null, null, null);

        assertEquals(esperadas, resultado);

        verify(transacaoRepository).filtrarPorUsuario(
                1L, "RECEITA", null, null, null);
    }

    // TESTE 17: Filtrar transações pelo tipo DESPESA
    @Test
    void deveFiltrarTransacoesPorTipoDespesa() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));
        when(usuario.getId()).thenReturn(1L);

        List<Transacao> esperadas = List.of(transacao);

        when(transacaoRepository.filtrarPorUsuario(
                1L, "DESPESA", null, null, null))
                .thenReturn(esperadas);

        List<Transacao> resultado =
                transacaoService.filtrarPorUsuario(
                        email, "DESPESA", null, null, null);

        assertEquals(esperadas, resultado);

        verify(transacaoRepository).filtrarPorUsuario(
                1L, "DESPESA", null, null, null);
    }

    // TESTE 18: Filtrar transações pela categoria
    @Test
    void deveFiltrarTransacoesPorCategoria() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));
        when(usuario.getId()).thenReturn(1L);

        List<Transacao> esperadas = List.of(transacao);

        when(transacaoRepository.filtrarPorUsuario(
                1L, null, "Educação", null, null))
                .thenReturn(esperadas);

        List<Transacao> resultado =
                transacaoService.filtrarPorUsuario(
                        email, null, "Educação", null, null);

        assertEquals(esperadas, resultado);

        verify(transacaoRepository).filtrarPorUsuario(
                1L, null, "Educação", null, null);
    }

    // TESTE 19: Filtrar transações por período
    @Test
    void deveFiltrarTransacoesPorPeriodo() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        LocalDate dataInicial = LocalDate.of(2026, 12, 1);
        LocalDate dataFinal = LocalDate.of(2026, 12, 31);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));
        when(usuario.getId()).thenReturn(1L);

        List<Transacao> esperadas = List.of(transacao);

        when(transacaoRepository.filtrarPorUsuario(
                1L, null, null, dataInicial, dataFinal))
                .thenReturn(esperadas);

        List<Transacao> resultado =
                transacaoService.filtrarPorUsuario(
                        email, null, null, dataInicial, dataFinal);

        assertEquals(esperadas, resultado);

        verify(transacaoRepository).filtrarPorUsuario(
                1L, null, null, dataInicial, dataFinal);
    }

    // TESTE 20: Normalizar tipo e categoria
    @Test
    void deveNormalizarTipoECategoriaAoFiltrar() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));
        when(usuario.getId()).thenReturn(1L);

        List<Transacao> esperadas = List.of(transacao);

        when(transacaoRepository.filtrarPorUsuario(
                1L, "RECEITA", "Alimentação", null, null))
                .thenReturn(esperadas);

        List<Transacao> resultado =
                transacaoService.filtrarPorUsuario(
                        email, " receita ", "  Alimentação  ",
                        null, null);

        assertEquals(esperadas, resultado);

        verify(transacaoRepository).filtrarPorUsuario(
                1L, "RECEITA", "Alimentação", null, null);
    }

    // TESTE 21: Impedir filtragem com tipo inválido
    @Test
    void naoDeveFiltrarComTipoInvalido() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> transacaoService.filtrarPorUsuario(
                        email, "TRANSFERENCIA", null, null, null)
        );

        assertEquals(
                "O tipo deve ser RECEITA ou DESPESA.",
                excecao.getMessage()
        );

        verify(transacaoRepository, never()).filtrarPorUsuario(
                1L, "TRANSFERENCIA", null, null, null);
    }

    // TESTE 22: Impedir período com data inicial posterior à final
    @Test
    void naoDeveFiltrarComPeriodoInvalido() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);

        LocalDate dataInicial = LocalDate.of(2026, 12, 31);
        LocalDate dataFinal = LocalDate.of(2026, 12, 1);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> transacaoService.filtrarPorUsuario(
                        email, null, null, dataInicial, dataFinal)
        );

        assertEquals(
                "A data inicial não pode ser posterior à data final.",
                excecao.getMessage()
        );

        verify(transacaoRepository, never()).filtrarPorUsuario(
                1L, null, null, dataInicial, dataFinal);
    }

    // TESTE 23: Converter filtros vazios em null
    @Test
    void deveIgnorarFiltrosVazios() {

        String email = "mingson@gmail.com";

        Usuario usuario = mock(Usuario.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));
        when(usuario.getId()).thenReturn(1L);

        List<Transacao> esperadas = List.of();

        when(transacaoRepository.filtrarPorUsuario(
                1L, null, null, null, null))
                .thenReturn(esperadas);

        List<Transacao> resultado =
                transacaoService.filtrarPorUsuario(
                        email, "   ", "   ", null, null);

        assertEquals(esperadas, resultado);

        verify(transacaoRepository).filtrarPorUsuario(
                1L, null, null, null, null);
    }


    // TESTE 24: Impedir descrição nula
    @Test
    void naoDeveRegistarTransacaoComDescricaoNula() {

        String email = "mingson@gmail.com";
        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));
        when(transacao.getDescricao()).thenReturn(null);

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> transacaoService.salvar(transacao, email)
        );

        assertEquals("A descrição é obrigatória.", excecao.getMessage());
        verify(transacaoRepository, never()).save(transacao);
    }

    // TESTE 25: Impedir valor nulo
    @Test
    void naoDeveRegistarTransacaoComValorNulo() {

        String email = "mingson@gmail.com";
        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));
        when(transacao.getDescricao()).thenReturn("Compra");
        when(transacao.getValor()).thenReturn(null);

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> transacaoService.salvar(transacao, email)
        );

        assertEquals(
                "O valor deve ser superior a zero.",
                excecao.getMessage()
        );
        verify(transacaoRepository, never()).save(transacao);
    }

    // TESTE 26: Impedir tipo nulo
    @Test
    void naoDeveRegistarTransacaoComTipoNulo() {

        String email = "mingson@gmail.com";
        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));
        when(transacao.getDescricao()).thenReturn("Compra");
        when(transacao.getValor()).thenReturn(new BigDecimal("500"));
        when(transacao.getTipo()).thenReturn(null);

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> transacaoService.salvar(transacao, email)
        );

        assertEquals(
                "O tipo deve ser RECEITA ou DESPESA.",
                excecao.getMessage()
        );
        verify(transacaoRepository, never()).save(transacao);
    }

    // TESTE 27: Impedir categoria nula
    @Test
    void naoDeveRegistarTransacaoComCategoriaNula() {

        String email = "mingson@gmail.com";
        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));
        when(transacao.getDescricao()).thenReturn("Compra");
        when(transacao.getValor()).thenReturn(new BigDecimal("500"));
        when(transacao.getTipo()).thenReturn("DESPESA");
        when(transacao.getCategoria()).thenReturn(null);

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> transacaoService.salvar(transacao, email)
        );

        assertEquals("A categoria é obrigatória.", excecao.getMessage());
        verify(transacaoRepository, never()).save(transacao);
    }

    // TESTE 28: Filtrar com apenas a data inicial preenchida
    @Test
    void deveFiltrarQuandoApenasDataInicialEstaPreenchida() {

        String email = "mingson@gmail.com";
        Usuario usuario = mock(Usuario.class);

        LocalDate dataInicial = LocalDate.of(2026, 12, 1);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));
        when(usuario.getId()).thenReturn(1L);

        List<Transacao> esperadas = List.of();

        when(transacaoRepository.filtrarPorUsuario(
                1L, null, null, dataInicial, null))
                .thenReturn(esperadas);

        List<Transacao> resultado =
                transacaoService.filtrarPorUsuario(
                        email, null, null, dataInicial, null);

        assertEquals(esperadas, resultado);

        verify(transacaoRepository).filtrarPorUsuario(
                1L, null, null, dataInicial, null);
    }

}
