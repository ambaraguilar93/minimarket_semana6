package com.minimarket.service.impl;

import com.minimarket.entity.Producto;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoServiceImpl implements ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    public List<Producto> findAll() {
        return productoRepository.findAll();
    }

    @Override
    public Producto findById(Long id) {
        return productoRepository.findById(id).orElse(null);
    }

    @Override
    public Producto save(Producto producto, Usuario usuario) {
        validarPermisoAdministrador(usuario);
        return productoRepository.save(producto);
    }

    @Override
    public void deleteById(Long id) {
        productoRepository.deleteById(id);
    }

    @Override
    public List<Producto> findByCategoriaId(Long categoriaId) {
        return productoRepository.findByCategoriaId(categoriaId);
    }

    /**
     * solo usuarios autenticados con rol de administrador pueden
     * modificar los datos de un producto (semana 6).
     */
    private void validarPermisoAdministrador(Usuario usuario) {

        if (usuario == null) {
            throw new RuntimeException("Usuario obligatorio");
        }

        if (usuario.getRoles() == null || usuario.getRoles().isEmpty()) {
            throw new RuntimeException("Usuario sin roles asignados");
        }

        boolean esAdministrador = usuario.getRoles().stream()
                .map(Rol::getNombre)
                .anyMatch(rol -> rol.equalsIgnoreCase("ADMIN"));

        if (!esAdministrador) {
            throw new RuntimeException("Solo un administrador puede modificar productos");
        }
    }
}