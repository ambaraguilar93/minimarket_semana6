package com.minimarket.service;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.security.model.CustomUserDetails;
import com.minimarket.security.service.CustomUserDetailsService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Prueba el comportamiento del sistema frente a intentos de autenticación
 * válidos y no válidos.
 * Lógica usada por Spring Security
 * en el login configurado en SecurityConfig).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CustomUserDetailsService - autenticación válida e inválida")
class CustomUserDetailsServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @DisplayName("Un username existente retorna un UserDetails con sus roles como authorities")
    void loadUserByUsername_usuarioExistente_retornaUserDetails() {
        Usuario usuario = new Usuario();
        usuario.setUsername("jperez");
        usuario.setPassword("hashBcrypt");
        usuario.setRoles(Set.of(new Rol("ADMIN")));

        when(usuarioRepository.findByUsername("jperez")).thenReturn(Optional.of(usuario));

        UserDetails resultado = customUserDetailsService.loadUserByUsername("jperez");

        assertNotNull(resultado);
        assertEquals("jperez", resultado.getUsername());
        assertEquals("hashBcrypt", resultado.getPassword());
        assertTrue(resultado instanceof CustomUserDetails);
        assertTrue(resultado.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ADMIN")));
    }

    @Test
    @DisplayName("Un username inexistente lanza UsernameNotFoundException")
    void loadUserByUsername_usuarioInexistente_lanzaExcepcion() {
        when(usuarioRepository.findByUsername("noexiste")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername("noexiste"));
    }
}