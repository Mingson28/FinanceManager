package com.mssystech.finance_manager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mssystech.finance_manager.model.Usuario;
import com.mssystech.finance_manager.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTests {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario usuario;

    @BeforeEach
    void configurar() {
        usuario = new Usuario();
        usuario.setNome("Utilizador Teste");
        usuario.setEmail("teste@gmail.com");
        usuario.setSenha("123456");
    }

    @Test
    void deveListarTodosOsUtilizadores() {

        List<Usuario> utilizadores = List.of(usuario);

        when(usuarioRepository.findAll())
                .thenReturn(utilizadores);

        List<Usuario> resultado = usuarioService.listarTodos();

        assertEquals(1, resultado.size());
        assertSame(usuario, resultado.get(0));

        verify(usuarioRepository).findAll();
    }

    @Test
    void deveBuscarUtilizadorPorId() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado =
                usuarioService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertSame(usuario, resultado.get());

        verify(usuarioRepository).findById(1L);
    }

    @Test
    void deveBuscarUtilizadorPorIdEEmail() {

        when(usuarioRepository.findByIdAndEmail(
                1L, "teste@gmail.com"))
                .thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado =
                usuarioService.buscarPorIdEEmail(
                        1L, "teste@gmail.com");

        assertTrue(resultado.isPresent());
        assertSame(usuario, resultado.get());

        verify(usuarioRepository).findByIdAndEmail(
                1L, "teste@gmail.com");
    }

    @Test
    void deveBuscarUtilizadorPorEmail() {

        when(usuarioRepository.findByEmail("teste@gmail.com"))
                .thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado =
                usuarioService.buscarPorEmail("teste@gmail.com");

        assertTrue(resultado.isPresent());
        assertSame(usuario, resultado.get());

        verify(usuarioRepository).findByEmail("teste@gmail.com");
    }

    @Test
    void deveSalvarUtilizadorComSenhaEncriptada() {

        when(usuarioRepository.existsByEmail("teste@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("123456"))
                .thenReturn("senha-encriptada");

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        Usuario resultado = usuarioService.salvar(usuario);

        assertSame(usuario, resultado);
        assertEquals("senha-encriptada", resultado.getSenha());

        verify(usuarioRepository).existsByEmail("teste@gmail.com");
        verify(passwordEncoder).encode("123456");
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void naoDeveSalvarUtilizadorComEmailDuplicado() {

        when(usuarioRepository.existsByEmail("teste@gmail.com"))
                .thenReturn(true);

        IllegalArgumentException excecao =
                org.junit.jupiter.api.Assertions.assertThrows(
                        IllegalArgumentException.class,
                        () -> usuarioService.salvar(usuario)
                );

        assertEquals(
                "Este email já está registado.",
                excecao.getMessage()
        );

        verify(usuarioRepository).existsByEmail("teste@gmail.com");
        verify(usuarioRepository, never()).save(any(Usuario.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void deveEliminarUtilizadorPorId() {

        usuarioService.eliminar(1L);

        verify(usuarioRepository).deleteById(1L);
    }

    @Test
    void deveEliminarUtilizadorPorIdEEmail() {

        when(usuarioRepository.findByIdAndEmail(
                1L, "teste@gmail.com"))
                .thenReturn(Optional.of(usuario));

        boolean resultado =
                usuarioService.eliminarPorIdEEmail(
                        1L, "teste@gmail.com");

        assertTrue(resultado);

        verify(usuarioRepository).findByIdAndEmail(
                1L, "teste@gmail.com");

        verify(usuarioRepository).delete(usuario);
    }

    @Test
    void naoDeveEliminarUtilizadorInexistente() {

        when(usuarioRepository.findByIdAndEmail(
                1L, "teste@gmail.com"))
                .thenReturn(Optional.empty());

        boolean resultado =
                usuarioService.eliminarPorIdEEmail(
                        1L, "teste@gmail.com");

        assertFalse(resultado);

        verify(usuarioRepository).findByIdAndEmail(
                1L, "teste@gmail.com");

        verify(usuarioRepository, never()).delete(any(Usuario.class));
    }
}
