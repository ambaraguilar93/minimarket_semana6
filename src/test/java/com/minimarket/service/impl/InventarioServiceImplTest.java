package com.minimarket.service.impl;

import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.InventarioRepository;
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
 * verifica que se puedan registrar correctamente los
 * movimientos de entrada y salida, solo si el usuario tiene permiso.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("InventarioServiceImpl - permisos y movimientos de stock")
class InventarioServiceImplTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private InventarioServiceImpl inventarioService;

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
    @DisplayName("Un EMPLEADO puede registrar una ENTRADA y el stock aumenta")
    void save_entradaConPermiso_aumentaStock() {
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Bebida 1.5L");
        producto.setStock(20);

        Inventario movimiento = new Inventario();
        movimiento.setProducto(producto);
        movimiento.setCantidad(10);
        movimiento.setTipoMovimiento("Entrada");

        Usuario empleado = crearUsuario("EMPLEADO");

        when(inventarioRepository.save(movimiento)).thenReturn(movimiento);

        inventarioService.save(movimiento, empleado);

        assertEquals(30, producto.getStock());
        verify(productoRepository).save(producto);
        verify(inventarioRepository).save(movimiento);
    }

    @Test
    @DisplayName("Una SALIDA válida descuenta correctamente el stock")
    void save_salidaConPermiso_descuentaStock() {
        Producto producto = new Producto();
        producto.setId(2L);
        producto.setStock(15);

        Inventario movimiento = new Inventario();
        movimiento.setProducto(producto);
        movimiento.setCantidad(4);
        movimiento.setTipoMovimiento("Salida");

        Usuario admin = crearUsuario("ADMIN");

        when(inventarioRepository.save(movimiento)).thenReturn(movimiento);

        inventarioService.save(movimiento, admin);

        assertEquals(11, producto.getStock());
        verify(productoRepository).save(producto);
    }

    @Test
    @DisplayName("Una SALIDA no puede superar el stock disponible")
    void save_salidaStockInsuficiente_rechaza() {
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Bebida 1.5L");
        producto.setStock(5);

        Inventario movimiento = new Inventario();
        movimiento.setProducto(producto);
        movimiento.setCantidad(10);
        movimiento.setTipoMovimiento("Salida");

        Usuario admin = crearUsuario("ADMIN");

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> inventarioService.save(movimiento, admin));

        assertTrue(ex.getMessage().contains("Stock insuficiente"));
        verify(inventarioRepository, never()).save(any());
        verify(productoRepository, never()).save(any());
    }

    @ParameterizedTest(name = "El rol {0} no puede registrar movimientos de inventario")
    @ValueSource(strings = { "CLIENTE" })
    @DisplayName("Roles sin permiso son rechazados")
    void save_sinPermiso_rechaza(String rolNoAutorizado) {
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setStock(10);

        Inventario movimiento = new Inventario();
        movimiento.setProducto(producto);
        movimiento.setCantidad(1);
        movimiento.setTipoMovimiento("Entrada");

        Usuario usuario = crearUsuario(rolNoAutorizado);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> inventarioService.save(movimiento, usuario));

        assertEquals("Usuario sin permisos para registrar movimientos de inventario", ex.getMessage());
        verify(inventarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Un usuario sin roles asignados es rechazado")
    void save_sinRoles_rechaza() {
        Inventario movimiento = new Inventario();
        movimiento.setProducto(new Producto());
        movimiento.setCantidad(1);
        movimiento.setTipoMovimiento("Entrada");

        Usuario usuario = crearUsuario(); // sin roles

        assertThrows(RuntimeException.class,
                () -> inventarioService.save(movimiento, usuario));

        verify(inventarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Un movimiento sin producto asociado es rechazado")
    void save_sinProducto_rechaza() {
        Inventario movimiento = new Inventario();
        movimiento.setCantidad(1);
        movimiento.setTipoMovimiento("Entrada");

        Usuario admin = crearUsuario("ADMIN");

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> inventarioService.save(movimiento, admin));

        assertEquals("El movimiento debe estar asociado a un producto", ex.getMessage());
    }
}