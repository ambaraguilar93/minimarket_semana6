package com.minimarket.controller;

import com.minimarket.entity.Usuario;
import com.minimarket.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private UsuarioController usuarioController;

    @Test
    void debeListarUsuarios() {

        Usuario usuario1 = new Usuario();
        usuario1.setId(1L);

        Usuario usuario2 = new Usuario();
        usuario2.setId(2L);

        when(usuarioService.findAll())
                .thenReturn(Arrays.asList(usuario1, usuario2));

        var resultado = usuarioController.listarUsuarios();

        assertEquals(2, resultado.size());
    }

    @Test
    void debeObtenerUsuarioPorIdCuandoExiste() {

        Usuario usuario = new Usuario();
        usuario.setId(1L);

        when(usuarioService.findById(1L))
                .thenReturn(Optional.of(usuario));

        ResponseEntity<Usuario> response = usuarioController.obtenerUsuarioPorId(1L);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
    }

    @Test
    void debeRetornar404CuandoUsuarioNoExiste() {

        when(usuarioService.findById(1L))
                .thenReturn(Optional.empty());

        ResponseEntity<Usuario> response = usuarioController.obtenerUsuarioPorId(1L);

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void debeGuardarUsuario() {

        Usuario usuario = new Usuario();
        usuario.setUsername("admin");

        when(usuarioService.save(usuario))
                .thenReturn(usuario);

        Usuario resultado = usuarioController.guardarUsuario(usuario);

        assertNotNull(resultado);
        assertEquals("admin", resultado.getUsername());
    }

    @Test
    void debeActualizarUsuarioExistente() {

        Usuario usuario = new Usuario();
        usuario.setId(1L);

        when(usuarioService.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(usuarioService.save(any(Usuario.class)))
                .thenReturn(usuario);

        ResponseEntity<Usuario> response = usuarioController.actualizarUsuario(1L, usuario);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
    }

    @Test
    void noDebeActualizarUsuarioInexistente() {

        when(usuarioService.findById(1L))
                .thenReturn(Optional.empty());

        ResponseEntity<Usuario> response = usuarioController.actualizarUsuario(1L, new Usuario());

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void debeEliminarUsuarioExistente() {

        Usuario usuario = new Usuario();
        usuario.setId(1L);

        when(usuarioService.findById(1L))
                .thenReturn(Optional.of(usuario));

        ResponseEntity<Void> response = usuarioController.eliminarUsuario(1L);

        assertEquals(204, response.getStatusCode().value());

        verify(usuarioService, times(1))
                .deleteById(1L);
    }

    @Test
    void noDebeEliminarUsuarioInexistente() {

        when(usuarioService.findById(1L))
                .thenReturn(Optional.empty());

        ResponseEntity<Void> response = usuarioController.eliminarUsuario(1L);

        assertEquals(404, response.getStatusCode().value());

        verify(usuarioService, never())
                .deleteById(anyLong());
    }
}