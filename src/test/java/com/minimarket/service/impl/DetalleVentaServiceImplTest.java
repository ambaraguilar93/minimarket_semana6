package com.minimarket.service.impl;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.repository.DetalleVentaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DetalleVentaServiceImplTest {

    @Mock
    private DetalleVentaRepository detalleVentaRepository;

    @InjectMocks
    private DetalleVentaServiceImpl detalleVentaService;

    @Test
    void debeBuscarDetallePorId() {
        DetalleVenta detalle = new DetalleVenta();
        detalle.setId(1L);

        when(detalleVentaRepository.findById(1L)).thenReturn(Optional.of(detalle));

        DetalleVenta resultado = detalleVentaService.findById(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
    }

    @Test
    void debeRetornarNullCuandoDetalleNoExiste() {
        when(detalleVentaRepository.findById(99L)).thenReturn(Optional.empty());

        DetalleVenta resultado = detalleVentaService.findById(99L);

        assertNull(resultado);
    }

    @Test
    void debeGuardarDetalle() {
        DetalleVenta detalle = new DetalleVenta();
        detalle.setCantidad(3);

        when(detalleVentaRepository.save(detalle)).thenReturn(detalle);

        DetalleVenta resultado = detalleVentaService.save(detalle);

        assertNotNull(resultado);
        assertEquals(3, resultado.getCantidad());
        verify(detalleVentaRepository, times(1)).save(detalle);
    }

    @Test
    void debeEliminarDetalle() {
        doNothing().when(detalleVentaRepository).deleteById(1L);

        detalleVentaService.deleteById(1L);

        verify(detalleVentaRepository, times(1)).deleteById(1L);
    }

    @Test
    void debeRetornarTodosLosDetalles() {
        when(detalleVentaRepository.findAll()).thenReturn(List.of(new DetalleVenta(), new DetalleVenta()));

        List<DetalleVenta> lista = detalleVentaService.findAll();

        assertEquals(2, lista.size());
    }

    @Test
    void debeBuscarDetallesPorVentaId() {
        when(detalleVentaRepository.findByVentaId(1L)).thenReturn(List.of(new DetalleVenta()));

        List<DetalleVenta> lista = detalleVentaService.findByVentaId(1L);

        assertEquals(1, lista.size());
    }
}
