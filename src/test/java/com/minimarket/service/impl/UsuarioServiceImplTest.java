package com.minimarket.service.impl;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Prueba la validación de datos de Usuario (UsuarioServiceImpl.validarUsuario).
 * El comportamiento de autenticación real (login valido/no valido) se prueba
 * por separado en CustomUserDetailsServiceTest, que es donde efectivamente
 * vive esa logica en el proyecto.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UsuarioServiceImpl - validación de datos de usuario")
class UsuarioServiceImplTest {

        @Mock
        private UsuarioRepository usuarioRepository;

        @InjectMocks
        private UsuarioServiceImpl usuarioService;

        @Test
        @DisplayName("Un usuario sin username lanza excepción")
        void validarUsuario_sinUsername_lanzaExcepcion() {
                Usuario usuario = new Usuario();
                usuario.setUsername("");
                usuario.setPassword("clave123");
                usuario.setRoles(Set.of(new Rol("CLIENTE")));

                RuntimeException ex = assertThrows(RuntimeException.class,
                                () -> usuarioService.validarUsuario(usuario));
                assertEquals("Username obligatorio", ex.getMessage());
        }

        @Test
        @DisplayName("Un usuario sin roles asignados lanza excepción")
        void validarUsuario_sinRoles_lanzaExcepcion() {
                Usuario usuario = new Usuario();
                usuario.setUsername("jperez");
                usuario.setPassword("clave123");
                usuario.setRoles(new HashSet<>());

                RuntimeException ex = assertThrows(RuntimeException.class,
                                () -> usuarioService.validarUsuario(usuario));
                assertEquals("Usuario sin roles asignados", ex.getMessage());
        }

        @Test
        @DisplayName("Un usuario sin password lanza excepción")
        void validarUsuario_sinPassword_lanzaExcepcion() {
                Usuario usuario = new Usuario();
                usuario.setUsername("jperez");
                usuario.setPassword("");
                usuario.setRoles(Set.of(new Rol("CLIENTE")));

                RuntimeException ex = assertThrows(RuntimeException.class,
                                () -> usuarioService.validarUsuario(usuario));
                assertEquals("Password obligatorio", ex.getMessage());
        }

        @Test
        @DisplayName("Un usuario con todos los datos válidos no lanza excepción")
        void validarUsuario_datosValidos_noLanzaExcepcion() {
                Usuario usuario = new Usuario();
                usuario.setUsername("jperez");
                usuario.setPassword("hashDeClave");
                usuario.setRoles(Set.of(new Rol("CLIENTE")));

                assertDoesNotThrow(() -> usuarioService.validarUsuario(usuario));
        }
}