package com.minimarket.service;

import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;

import java.util.List;

public interface ProductoService {
    List<Producto> findAll();

    Producto findById(Long id);

    /**
     * ahora recibe el Usuario autenticado para poder validar que
     * solo un ADMIN puede crear/modificar productos.
     */
    Producto save(Producto producto, Usuario usuario);

    void deleteById(Long id);

    List<Producto> findByCategoriaId(Long categoriaId);
}
