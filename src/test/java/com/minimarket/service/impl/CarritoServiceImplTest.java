package com.minimarket.service.impl;

import com.minimarket.entity.Carrito;
import com.minimarket.repository.CarritoRepository;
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
class CarritoServiceImplTest {

    @Mock
    private CarritoRepository carritoRepository;

    @InjectMocks
    private CarritoServiceImpl carritoService;

    @Test
    void debeBuscarCarritoPorId() {
        Carrito carrito = new Carrito();
        carrito.setId(1L);

        when(carritoRepository.findById(1L)).thenReturn(Optional.of(carrito));

        Carrito resultado = carritoService.findById(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
    }

    @Test
    void debeRetornarNullCuandoCarritoNoExiste() {
        when(carritoRepository.findById(99L)).thenReturn(Optional.empty());

        Carrito resultado = carritoService.findById(99L);

        assertNull(resultado);
    }

    @Test
    void debeGuardarCarrito() {
        Carrito carrito = new Carrito();

        when(carritoRepository.save(carrito)).thenReturn(carrito);

        Carrito resultado = carritoService.save(carrito);

        assertNotNull(resultado);
        verify(carritoRepository, times(1)).save(carrito);
    }

    @Test
    void debeEliminarCarrito() {
        doNothing().when(carritoRepository).deleteById(1L);

        carritoService.deleteById(1L);

        verify(carritoRepository, times(1)).deleteById(1L);
    }

    @Test
    void debeRetornarTodosLosCarritos() {
        when(carritoRepository.findAll()).thenReturn(List.of(new Carrito(), new Carrito()));

        List<Carrito> lista = carritoService.findAll();

        assertEquals(2, lista.size());
    }

    @Test
    void debeBuscarCarritosPorUsuarioId() {
        when(carritoRepository.findByUsuarioId(1L)).thenReturn(List.of(new Carrito()));

        List<Carrito> lista = carritoService.findByUsuarioId(1L);

        assertEquals(1, lista.size());
    }
}
