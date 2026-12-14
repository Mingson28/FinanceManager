
package com.mssystech.finance_manager.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.mssystech.finance_manager.dto.AlterarEstadoContaRequest;
import com.mssystech.finance_manager.dto.AlterarPerfilRequest;
import com.mssystech.finance_manager.dto.UsuarioAdminResponse;
import com.mssystech.finance_manager.model.PerfilUsuario;
import com.mssystech.finance_manager.model.Usuario;
import com.mssystech.finance_manager.repository.TransacaoRepository;
import com.mssystech.finance_manager.repository.UsuarioRepository;

@Service
public class AdminService {

    private final UsuarioRepository usuarioRepository;
    private final TransacaoRepository transacaoRepository;

    public AdminService(
            UsuarioRepository usuarioRepository,
            TransacaoRepository transacaoRepository) {

        this.usuarioRepository = usuarioRepository;
        this.transacaoRepository = transacaoRepository;
    }

    public List<UsuarioAdminResponse> listarUsuarios() {
        return usuarioRepository.findAll()
                .stream()
                .map(UsuarioAdminResponse::fromEntity)
                .toList();
    }

    public UsuarioAdminResponse buscarUsuario(Long id) {
        Usuario usuario = buscarPorId(id);

        return UsuarioAdminResponse.fromEntity(usuario);
    }

    @Transactional
    public UsuarioAdminResponse alterarPerfil(
            Long id,
            AlterarPerfilRequest request,
            String emailAdmin) {

        Usuario usuario = buscarPorId(id);

        impedirAlteracaoDaPropriaConta(usuario, emailAdmin);

        if (request == null || request.getPerfil() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O perfil informado é obrigatório."
            );
        }

        if (usuario.getPerfil() == PerfilUsuario.ROLE_ADMIN
                && usuario.isAtivo()
                && request.getPerfil() != PerfilUsuario.ROLE_ADMIN) {

            protegerUltimoAdministrador();
        }

        usuario.setPerfil(request.getPerfil());

        return UsuarioAdminResponse.fromEntity(
                usuarioRepository.save(usuario)
        );
    }

    @Transactional
    public UsuarioAdminResponse alterarEstado(
            Long id,
            AlterarEstadoContaRequest request,
            String emailAdmin) {

        Usuario usuario = buscarPorId(id);

        impedirAlteracaoDaPropriaConta(usuario, emailAdmin);

        if (request == null || request.getAtivo() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O estado da conta é obrigatório."
            );
        }

        if (usuario.getPerfil() == PerfilUsuario.ROLE_ADMIN
                && usuario.isAtivo()
                && !request.getAtivo()) {

            protegerUltimoAdministrador();
        }

        usuario.setAtivo(request.getAtivo());

        return UsuarioAdminResponse.fromEntity(
                usuarioRepository.save(usuario)
        );
    }

    @Transactional
    public void eliminarUsuario(Long id, String emailAdmin) {
        Usuario usuario = buscarPorId(id);

        impedirAlteracaoDaPropriaConta(usuario, emailAdmin);

        if (usuario.getPerfil() == PerfilUsuario.ROLE_ADMIN
                && usuario.isAtivo()) {

            protegerUltimoAdministrador();
        }

        long quantidadeTransacoes =
                transacaoRepository.countByUsuarioId(usuario.getId());

        if (quantidadeTransacoes > 0) {
            // Preservar o histórico financeiro da conta.
            usuario.setAtivo(false);
            usuarioRepository.save(usuario);
        } else {
            // Sem transações associadas, permitir eliminação física.
            usuarioRepository.delete(usuario);
        }
    }

    private Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilizador não encontrado."
                ));
    }

    private void impedirAlteracaoDaPropriaConta(
            Usuario usuario,
            String emailAdmin) {

        if (usuario.getEmail().equalsIgnoreCase(emailAdmin)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Não é permitido alterar a própria conta administrativa."
            );
        }
    }

    private void protegerUltimoAdministrador() {
        long administradoresAtivos =
                usuarioRepository.countByPerfilAndAtivoTrue(
                        PerfilUsuario.ROLE_ADMIN
                );

        if (administradoresAtivos <= 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Não é permitido remover ou desactivar o último administrador activo."
            );
        }
    }
}
