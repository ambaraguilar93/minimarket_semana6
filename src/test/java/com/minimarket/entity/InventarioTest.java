package com.minimarket.entity;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;

import org.junit.jupiter.api.Test;

class InventarioTest {

    @Test
    void validarInformacionMovimiento() {

        // Arrange
        Inventario inventario = new Inventario();

        inventario.setTipoMovimiento("Entrada");
        inventario.setCantidad(10);
        inventario.setFechaMovimiento(new Date());

        // Assert
        assertNotNull(inventario.getTipoMovimiento(),
                "El tipo de movimiento no debe ser nulo");

        assertFalse(inventario.getTipoMovimiento().isEmpty(),
                "El tipo de movimiento no debe estar vacío");

        assertNotNull(inventario.getCantidad(),
                "La cantidad no debe ser nula");

        assertTrue(inventario.getCantidad() > 0,
                "La cantidad debe ser mayor que cero");
    }

    @Test
    void validarProductoAsociadoInventario() {

        // Arrange
        Categoria categoria = new Categoria();

        Producto producto = new Producto();
        producto.setNombre("Leche");
        producto.setPrecio(1200.0);
        producto.setStock(20);
        producto.setCategoria(categoria);

        Inventario inventario = new Inventario();
        inventario.setProducto(producto);

        // Assert
        assertNotNull(inventario.getProducto(),
                "El producto asociado no debe ser nulo");

        assertEquals(producto, inventario.getProducto(),
                "El producto asociado debe ser el correcto");

        assertEquals("Leche",
                inventario.getProducto().getNombre(),
                "El nombre del producto debe coincidir");
    }
}