package com.minimarket.controller;

import com.minimarket.entity.Venta;
import com.minimarket.service.VentaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaControllerTest {

    @Mock
    private VentaService ventaService;

    @InjectMocks
    private VentaController ventaController;

    @Test
    void debeListarVentas() {

        Venta venta1 = new Venta();
        venta1.setId(1L);

        Venta venta2 = new Venta();
        venta2.setId(2L);

        when(ventaService.findAll())
                .thenReturn(Arrays.asList(venta1, venta2));

        var resultado = ventaController.listarVentas();

        assertEquals(2, resultado.size());
    }

    @Test
    void debeObtenerVentaPorIdCuandoExiste() {

        Venta venta = new Venta();
        venta.setId(1L);

        when(ventaService.findById(1L))
                .thenReturn(venta);

        ResponseEntity<Venta> response = ventaController.obtenerVentaPorId(1L);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
    }

    @Test
    void debeRetornar404CuandoVentaNoExiste() {

        when(ventaService.findById(1L))
                .thenReturn(null);

        ResponseEntity<Venta> response = ventaController.obtenerVentaPorId(1L);

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void debeGuardarVenta() {

        Venta venta = new Venta();

        when(ventaService.save(venta))
                .thenReturn(venta);

        Venta resultado = ventaController.guardarVenta(venta);

        assertNotNull(resultado);
    }
}