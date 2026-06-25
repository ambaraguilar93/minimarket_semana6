package com.minimarket.service;

import com.minimarket.entity.Inventario;
import com.minimarket.entity.Usuario;

import java.util.List;

public interface InventarioService {

    List<Inventario> findAll();

    Inventario findById(Long id);

    /**
     * hora recibe el Usuario autenticado para validar permisos
     * y aplica el movimiento (entrada/salida) sobre el stock del producto.
     */
    Inventario save(Inventario inventario, Usuario usuario);

    void deleteById(Long id);

    List<Inventario> findByProductoId(Long productoId);
}