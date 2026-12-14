package com.mssystech.finance_manager;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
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

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mssystech.finance_manager.config.SecurityConfig;
import com.mssystech.finance_manager.controller.UsuarioController;
import com.mssystech.finance_manager.model.Usuario;
import com.mssystech.finance_manager.security.JwtService;
import com.mssystech.finance_manager.repository.UsuarioRepository;
import com.mssystech.finance_manager.service.UsuarioService;

@WebMvcTest(UsuarioController.class)
@Import(SecurityConfig.class)
class UsuarioControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    private final String email = "mingson@gmail.com";

    // 1. Consultar utilizador existente

    @Test
    @WithMockUser(username = "mingson@gmail.com")
    void deveBuscarUtilizadorPorIdComSucesso() throws Exception {

        Usuario usuario = new Usuario(
                "Mingson",
                email,
                "senha123"
        );

        when(usuarioService.buscarPorIdEEmail(1L, email))
                .thenReturn(Optional.of(usuario));

        mockMvc.perform(get("/api/usuarios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Mingson"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.senha").doesNotExist());

        verify(usuarioService).buscarPorIdEEmail(1L, email);
    }

    // 2. Consultar utilizador inexistente

    @Test
    @WithMockUser(username = "mingson@gmail.com")
    void deveRetornar404QuandoUtilizadorNaoExiste() throws Exception {

        when(usuarioService.buscarPorIdEEmail(99L, email))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/usuarios/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Utilizador não encontrado."));
    }

    // 3. Registar utilizador com sucesso

    @Test
    void deveRegistarUtilizadorComSucesso() throws Exception {

        when(usuarioService.salvar(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "nome": "Novo Utilizador",
                            "email": "novo@gmail.com",
                            "senha": "senha123"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome")
                        .value("Novo Utilizador"))
                .andExpect(jsonPath("$.email")
                        .value("novo@gmail.com"))
                .andExpect(jsonPath("$.senha").doesNotExist());

        verify(usuarioService).salvar(any(Usuario.class));
    }

    // 4. Registar utilizador com email duplicado

    @Test
    void naoDeveRegistarUtilizadorComEmailDuplicado()
            throws Exception {

        when(usuarioService.salvar(any(Usuario.class)))
                .thenThrow(new IllegalArgumentException(
                        "Este email jÃ¡ estÃ¡ registado."
                ));

        mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "nome": "Utilizador Existente",
                            "email": "mingson@gmail.com",
                            "senha": "senha123"
                        }
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Este email jÃ¡ estÃ¡ registado."));
    }

    // 5. Eliminar utilizador existente

    @Test
    @WithMockUser(username = "mingson@gmail.com")
    void deveEliminarUtilizadorComSucesso() throws Exception {

        when(usuarioService.eliminarPorIdEEmail(1L, email))
                .thenReturn(true);

        mockMvc.perform(delete("/api/usuarios/1"))
                .andExpect(status().isNoContent());

        verify(usuarioService)
                .eliminarPorIdEEmail(1L, email);
    }

    // 6. Tentar eliminar utilizador inexistente

    @Test
    @WithMockUser(username = "mingson@gmail.com")
    void deveRetornar404AoEliminarUtilizadorInexistente()
            throws Exception {

        when(usuarioService.eliminarPorIdEEmail(99L, email))
                .thenReturn(false);

        mockMvc.perform(delete("/api/usuarios/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Utilizador não encontrado."));
    }

    // 7. Impedir consulta sem autenticaÃ§Ã£o

    @Test
    void naoDevePermitirConsultaSemAutenticacao()
            throws Exception {

        mockMvc.perform(get("/api/usuarios/1"))
                .andExpect(status().isUnauthorized());
    }

    // 8. Impedir eliminaÃ§Ã£o sem autenticaÃ§Ã£o

    @Test
    void naoDevePermitirEliminacaoSemAutenticacao()
            throws Exception {

        mockMvc.perform(delete("/api/usuarios/1"))
                .andExpect(status().isUnauthorized());
    }
}


