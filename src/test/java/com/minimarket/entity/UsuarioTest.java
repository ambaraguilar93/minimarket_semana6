package com.minimarket.entity;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioTest {

    @Test
    void debeAsignarYObtenerDatosUsuario() {

        Rol rol = new Rol("ADMIN");

        Usuario usuario = new Usuario();

        usuario.setId(1L);
        usuario.setUsername("admin");
        usuario.setPassword("1234");
        usuario.setRoles(Set.of(rol));

        assertEquals(1L, usuario.getId());
        assertEquals("admin", usuario.getUsername());
        assertEquals("1234", usuario.getPassword());
        assertEquals(1, usuario.getRoles().size());
    }
}