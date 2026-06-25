package com.minimarket.entity;

import com.minimarket.repository.VentaRepository;
import com.minimarket.service.impl.VentaServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VentaTest {

    @Mock
    private VentaRepository ventaRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    @Test
    void debeAsignarYObtenerDatosVenta() {

        Usuario usuario = new Usuario();
        usuario.setId(1L);

        Venta venta = new Venta();
        venta.setId(10L);
        venta.setUsuario(usuario);
        venta.setFecha(new Date());

        DetalleVenta detalle = new DetalleVenta();
        venta.setDetalles(List.of(detalle));

        assertEquals(10L, venta.getId());
        assertEquals(1L, venta.getUsuario().getId());
        assertNotNull(venta.getFecha());
        assertEquals(1, venta.getDetalles().size());
    }

    @Test
    void debeBuscarVentaPorIdUsandoServicio() {

        Venta venta = new Venta();
        venta.setId(10L);
        venta.setFecha(new Date());

        // Aqui si se usa el mock: simula que el repositorio devuelve la venta
        when(ventaRepository.findById(10L)).thenReturn(Optional.of(venta));

        Venta resultado = ventaService.findById(10L);

        assertNotNull(resultado);
        assertEquals(10L, resultado.getId());
        assertNotNull(resultado.getFecha());
    }

    @Test
    void debeRetornarNullCuandoVentaNoExiste() {

        when(ventaRepository.findById(99L)).thenReturn(Optional.empty());

        Venta resultado = ventaService.findById(99L);

        assertNull(resultado);
    }
}