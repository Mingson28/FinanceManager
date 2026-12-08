
package com.mssystech.finance_manager.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.mssystech.finance_manager.model.Transacao;
import com.mssystech.finance_manager.model.Usuario;
import com.mssystech.finance_manager.repository.TransacaoRepository;
import com.mssystech.finance_manager.repository.UsuarioRepository;

@Service
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final UsuarioRepository usuarioRepository;

    public TransacaoService(
            TransacaoRepository transacaoRepository,
            UsuarioRepository usuarioRepository) {

        this.transacaoRepository = transacaoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Transacao> listarPorUsuario(String email) {
        Usuario usuario = obterUsuario(email);
        return transacaoRepository.findByUsuarioId(usuario.getId());
    }

    public List<Transacao> filtrarPorUsuario(
            String email,
            String tipo,
            String categoria,
            LocalDate dataInicial,
            LocalDate dataFinal) {

        Usuario usuario = obterUsuario(email);

        // Normalizar e validar o tipo
        if (tipo != null && !tipo.isBlank()) {

            tipo = tipo.trim().toUpperCase();

            if (!tipo.equals("RECEITA") &&
                    !tipo.equals("DESPESA")) {

                throw new IllegalArgumentException(
                        "O tipo deve ser RECEITA ou DESPESA.");
            }

        } else {
            tipo = null;
        }

        // Normalizar a categoria
        if (categoria != null) {

            categoria = categoria.trim();

            if (categoria.isBlank()) {
                categoria = null;
            }
        }

        // Validar o período
        if (dataInicial != null && dataFinal != null &&
                dataInicial.isAfter(dataFinal)) {

            throw new IllegalArgumentException(
                    "A data inicial não pode ser posterior à data final.");
        }

        return transacaoRepository.filtrarPorUsuario(
                usuario.getId(),
                tipo,
                categoria,
                dataInicial,
                dataFinal
        );
    }

    public Optional<Transacao> buscarPorIdEUsuario(
            Long id, String email) {

        Usuario usuario = obterUsuario(email);

        return transacaoRepository.findByIdAndUsuarioId(
                id, usuario.getId());
    }

    public Transacao salvar(Transacao transacao, String email) {

        Usuario usuario = obterUsuario(email);

        validarTransacao(transacao);

        transacao.setUsuario(usuario);

        return transacaoRepository.save(transacao);
    }

    public Optional<Transacao> atualizar(
            Long id, Transacao dados, String email) {

        Usuario usuario = obterUsuario(email);

        Optional<Transacao> resultado =
                transacaoRepository.findByIdAndUsuarioId(
                        id, usuario.getId());

        if (resultado.isEmpty()) {
            return Optional.empty();
        }

        validarTransacao(dados);

        Transacao transacao = resultado.get();

        transacao.setDescricao(dados.getDescricao());
        transacao.setValor(dados.getValor());
        transacao.setTipo(dados.getTipo().trim().toUpperCase());
        transacao.setCategoria(dados.getCategoria().trim());
        transacao.setData(dados.getData());

        return Optional.of(transacaoRepository.save(transacao));
    }

    public boolean eliminar(Long id, String email) {

        Optional<Transacao> resultado =
                buscarPorIdEUsuario(id, email);

        if (resultado.isEmpty()) {
            return false;
        }

        transacaoRepository.delete(resultado.get());

        return true;
    }

    private Usuario obterUsuario(String email) {

        return usuarioRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Utilizador não encontrado."));
    }

    private void validarTransacao(Transacao transacao) {

        if (transacao.getDescricao() == null ||
                transacao.getDescricao().isBlank()) {

            throw new IllegalArgumentException(
                    "A descrição é obrigatória.");
        }

        if (transacao.getValor() == null ||
                transacao.getValor().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "O valor deve ser superior a zero.");
        }

        if (transacao.getTipo() == null ||
                !(transacao.getTipo().equalsIgnoreCase("RECEITA") ||
                  transacao.getTipo().equalsIgnoreCase("DESPESA"))) {

            throw new IllegalArgumentException(
                    "O tipo deve ser RECEITA ou DESPESA.");
        }

        if (transacao.getCategoria() == null ||
                transacao.getCategoria().isBlank()) {

            throw new IllegalArgumentException(
                    "A categoria é obrigatória.");
        }

        if (transacao.getData() == null) {

            throw new IllegalArgumentException(
                    "A data é obrigatória.");
        }
    }
}
