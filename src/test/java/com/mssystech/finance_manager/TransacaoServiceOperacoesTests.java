
package com.mssystech.finance_manager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.ArgumentMatchers.any;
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
class TransacaoServiceOperacoesTests {

    @Mock
    private TransacaoRepository transacaoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private TransacaoService transacaoService;

    // TESTE 24: Buscar transação pertencente ao utilizador
    @Test
    void deveBuscarTransacaoDoUtilizador() {

        String email = "mingson@gmail.com";
        Long idTransacao = 1L;

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(usuario.getId()).thenReturn(1L);

        when(transacaoRepository.findByIdAndUsuarioId(
                idTransacao, 1L))
                .thenReturn(Optional.of(transacao));

        Optional<Transacao> resultado =
                transacaoService.buscarPorIdEUsuario(
                        idTransacao, email);

        assertTrue(resultado.isPresent());
        assertSame(transacao, resultado.get());

        verify(transacaoRepository).findByIdAndUsuarioId(
                idTransacao, 1L);
    }

    // TESTE 25: Não encontrar transação inexistente
    @Test
    void naoDeveBuscarTransacaoInexistente() {

        String email = "mingson@gmail.com";
        Long idTransacao = 99L;

        Usuario usuario = mock(Usuario.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(usuario.getId()).thenReturn(1L);

        when(transacaoRepository.findByIdAndUsuarioId(
                idTransacao, 1L))
                .thenReturn(Optional.empty());

        Optional<Transacao> resultado =
                transacaoService.buscarPorIdEUsuario(
                        idTransacao, email);

        assertTrue(resultado.isEmpty());

        verify(transacaoRepository).findByIdAndUsuarioId(
                idTransacao, 1L);
    }

    // TESTE 26: Atualizar uma transação com sucesso
    @Test
    void deveAtualizarTransacaoComSucesso() {

        String email = "mingson@gmail.com";
        Long idTransacao = 1L;

        Usuario usuario = mock(Usuario.class);
        Transacao transacaoExistente = mock(Transacao.class);
        Transacao novosDados = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(usuario.getId()).thenReturn(1L);

        when(transacaoRepository.findByIdAndUsuarioId(
                idTransacao, 1L))
                .thenReturn(Optional.of(transacaoExistente));

        when(novosDados.getDescricao())
                .thenReturn("Compra de alimentos");

        when(novosDados.getValor())
                .thenReturn(new BigDecimal("1200"));

        when(novosDados.getTipo())
                .thenReturn("despesa");

        when(novosDados.getCategoria())
                .thenReturn(" Alimentação ");

        when(novosDados.getData())
                .thenReturn(LocalDate.of(2026, 12, 7));

        when(transacaoRepository.save(transacaoExistente))
                .thenReturn(transacaoExistente);

        Optional<Transacao> resultado =
                transacaoService.atualizar(
                        idTransacao, novosDados, email);

        assertTrue(resultado.isPresent());
        assertSame(transacaoExistente, resultado.get());

        verify(transacaoExistente).setDescricao(
                "Compra de alimentos");

        verify(transacaoExistente).setValor(
                new BigDecimal("1200"));

        verify(transacaoExistente).setTipo("DESPESA");

        verify(transacaoExistente).setCategoria(
                "Alimentação");

        verify(transacaoExistente).setData(
                LocalDate.of(2026, 12, 7));

        verify(transacaoRepository).save(transacaoExistente);
    }

    // TESTE 27: Impedir atualização de transação inexistente
    @Test
    void naoDeveAtualizarTransacaoInexistente() {

        String email = "mingson@gmail.com";
        Long idTransacao = 99L;

        Usuario usuario = mock(Usuario.class);
        Transacao novosDados = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(usuario.getId()).thenReturn(1L);

        when(transacaoRepository.findByIdAndUsuarioId(
                idTransacao, 1L))
                .thenReturn(Optional.empty());

        Optional<Transacao> resultado =
                transacaoService.atualizar(
                        idTransacao, novosDados, email);

        assertTrue(resultado.isEmpty());

        verify(transacaoRepository, never())
                .save(any(Transacao.class));
    }

    // TESTE 28: Eliminar uma transação com sucesso
    @Test
    void deveEliminarTransacaoComSucesso() {

        String email = "mingson@gmail.com";
        Long idTransacao = 1L;

        Usuario usuario = mock(Usuario.class);
        Transacao transacao = mock(Transacao.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(usuario.getId()).thenReturn(1L);

        when(transacaoRepository.findByIdAndUsuarioId(
                idTransacao, 1L))
                .thenReturn(Optional.of(transacao));

        boolean resultado =
                transacaoService.eliminar(idTransacao, email);

        assertTrue(resultado);

        verify(transacaoRepository)
                .delete(transacao);
    }

    // TESTE 29: Impedir eliminação de transação inexistente
    @Test
    void naoDeveEliminarTransacaoInexistente() {

        String email = "mingson@gmail.com";
        Long idTransacao = 99L;

        Usuario usuario = mock(Usuario.class);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(usuario.getId()).thenReturn(1L);

        when(transacaoRepository.findByIdAndUsuarioId(
                idTransacao, 1L))
                .thenReturn(Optional.empty());

        boolean resultado =
                transacaoService.eliminar(idTransacao, email);

        assertFalse(resultado);

        verify(transacaoRepository, never())
                .delete(any(Transacao.class));
    }
}
