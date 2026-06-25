package com.minimarket.service.impl;

import com.minimarket.entity.Producto;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.ProductoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * valida que solo usuarios autenticados con rol de
 * administrador puedan modificar los datos de un producto.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductoServiceImpl - autorización de administrador")
class ProductoServiceImplTest {

        @Mock
        private ProductoRepository productoRepository;

        @InjectMocks
        private ProductoServiceImpl productoService;

        private Usuario crearUsuario(String... nombresRoles) {
                Usuario usuario = new Usuario();
                usuario.setId(1L);
                usuario.setUsername("usuarioTest");
                Set<Rol> roles = new HashSet<>();
                for (String nombre : nombresRoles) {
                        roles.add(new Rol(nombre));
                }
                usuario.setRoles(roles);
                return usuario;
        }

        @Test
        @DisplayName("Un usuario con rol ADMIN puede guardar/modificar un producto")
        void save_comoAdmin_permite() {
                Producto producto = new Producto();
                producto.setId(1L);
                producto.setNombre("Arroz 1kg");
                producto.setPrecio(1500.0);
                producto.setStock(50);

                Usuario admin = crearUsuario("ADMIN");

                when(productoRepository.save(producto)).thenReturn(producto);

                Producto resultado = productoService.save(producto, admin);

                assertNotNull(resultado);
                verify(productoRepository).save(producto);
        }

        @ParameterizedTest(name = "El rol {0} no puede modificar productos")
        @ValueSource(strings = { "EMPLEADO", "CLIENTE" })
        @DisplayName("Roles distintos de ADMIN son rechazados")
        void save_conRolNoAutorizado_rechaza(String rolNoAutorizado) {
                Producto producto = new Producto();
                producto.setId(1L);

                Usuario usuario = crearUsuario(rolNoAutorizado);

                RuntimeException ex = assertThrows(RuntimeException.class,
                                () -> productoService.save(producto, usuario));

                assertEquals("Solo un administrador puede modificar productos", ex.getMessage());
                verify(productoRepository, never()).save(any());
        }

        @Test
        @DisplayName("Un usuario sin roles asignados es rechazado")
        void save_sinRoles_rechaza() {
                Producto producto = new Producto();
                Usuario usuario = crearUsuario(); // sin roles

                RuntimeException ex = assertThrows(RuntimeException.class,
                                () -> productoService.save(producto, usuario));

                assertEquals("Usuario sin roles asignados", ex.getMessage());
                verify(productoRepository, never()).save(any());
        }

        @Test
        @DisplayName("Un usuario nulo (no autenticado) es rechazado")
        void save_usuarioNulo_rechaza() {
                Producto producto = new Producto();

                RuntimeException ex = assertThrows(RuntimeException.class,
                                () -> productoService.save(producto, null));

                assertEquals("Usuario obligatorio", ex.getMessage());
                verify(productoRepository, never()).save(any());
        }
}