package com.minimarket.entity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.minimarket.repository.CarritoRepository;
import com.minimarket.service.impl.CarritoServiceImpl;

class CarritoTest {

    // Disponibilidad de stock
    @Test
    void productoDebeTenerStockDisponible() {

        Categoria categoria = new Categoria();

        Producto producto = new Producto();
        producto.setNombre("Leche");
        producto.setPrecio(1200.0);
        producto.setStock(10);
        producto.setCategoria(categoria);

        Carrito carrito = new Carrito();
        carrito.setProducto(producto);
        carrito.setCantidad(2);

        CarritoRepository carritoRepository = mock(CarritoRepository.class);
        CarritoServiceImpl carritoService = new CarritoServiceImpl();
        org.springframework.test.util.ReflectionTestUtils.setField(carritoService, "carritoRepository", carritoRepository);

            when(carritoRepository.save(carrito)).thenReturn(carrito);

            Carrito resultado = carritoService.agregarProducto(carrito);

            assertNotNull(resultado, "Debe guardar el carrito si hay stock suficiente");
        }

    // Caso sin stock
    @Test
        void productoNoTieneStockSuficiente() {

        Categoria categoria = new Categoria();

        Producto producto = new Producto();
        producto.setNombre("Pan");
        producto.setPrecio(1500.0);
        producto.setStock(1);
        producto.setCategoria(categoria);

        Carrito carrito = new Carrito();
        carrito.setProducto(producto);
        carrito.setCantidad(5);

        CarritoRepository carritoRepository = mock(CarritoRepository.class);
        CarritoServiceImpl carritoService = new CarritoServiceImpl();
        org.springframework.test.util.ReflectionTestUtils.setField(carritoService, "carritoRepository", carritoRepository);

        Carrito resultado = carritoService.agregarProducto(carrito);

        assertNull(resultado, "No debe guardar el carrito si no hay stock suficiente");
    }

    // validacion de relacion usuario-carrito

    @Test
    void validarUsuarioAsociadoAlCarrito() {
        //
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("admin");

        Carrito carrito = new Carrito();
        carrito.setUsuario(usuario);

        assertNotNull(carrito.getUsuario());
        assertEquals(usuario, carrito.getUsuario());
    }

    // validacion de username

    @Test
    void validarUsernameUsuarioAsociado() {

        Usuario usuario = new Usuario();
        usuario.setUsername("admin");

        Carrito carrito = new Carrito();
        carrito.setUsuario(usuario);

        assertEquals("admin", carrito.getUsuario().getUsername());
    }
}