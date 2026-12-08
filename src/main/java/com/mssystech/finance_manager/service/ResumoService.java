package com.mssystech.finance_manager.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.mssystech.finance_manager.model.Usuario;
import com.mssystech.finance_manager.repository.TransacaoRepository;
import com.mssystech.finance_manager.repository.UsuarioRepository;

@Service
public class ResumoService {

    private final TransacaoRepository transacaoRepository;
    private final UsuarioRepository usuarioRepository;

    public ResumoService(
            TransacaoRepository transacaoRepository,
            UsuarioRepository usuarioRepository) {

        this.transacaoRepository = transacaoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public Map<String, Object> obterResumo(String email) {

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() ->
                    new IllegalArgumentException("Utilizador não encontrado.")
                );

        Long usuarioId = usuario.getId();

        BigDecimal receitas =
                transacaoRepository.somarPorUsuarioETipo(
                        usuarioId, "RECEITA"
                );

        BigDecimal despesas =
                transacaoRepository.somarPorUsuarioETipo(
                        usuarioId, "DESPESA"
                );

        BigDecimal saldo = receitas.subtract(despesas);

        long quantidade =
                transacaoRepository.countByUsuarioId(usuarioId);

        Map<String, Object> resumo = new HashMap<>();

        resumo.put("totalReceitas", receitas);
        resumo.put("totalDespesas", despesas);
        resumo.put("saldoAtual", saldo);
        resumo.put("quantidadeTransacoes", quantidade);

        return resumo;
    }
}

