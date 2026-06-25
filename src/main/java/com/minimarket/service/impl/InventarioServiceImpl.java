package com.minimarket.service.impl;

import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.service.InventarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventarioServiceImpl implements InventarioService {

    @Autowired
    private InventarioRepository inventarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    public List<Inventario> findAll() {
        return inventarioRepository.findAll();
    }

    @Override
    public Inventario findById(Long id) {
        return inventarioRepository.findById(id).orElse(null);
    }

    @Override
    public Inventario save(Inventario inventario, Usuario usuario) {
        validarPermiso(usuario);
        aplicarMovimientoEnStock(inventario);
        return inventarioRepository.save(inventario);
    }

    @Override
    public void deleteById(Long id) {
        inventarioRepository.deleteById(id);
    }

    @Override
    public List<Inventario> findByProductoId(Long productoId) {
        return inventarioRepository.findByProductoId(productoId);
    }

    /**
     * verifica solo si el usuario tiene permiso (semana 6).
     * Mismo patron de roles que VentaServiceImpl.
     */
    private void validarPermiso(Usuario usuario) {

        if (usuario == null) {
            throw new RuntimeException("Usuario obligatorio");
        }

        if (usuario.getRoles() == null || usuario.getRoles().isEmpty()) {
            throw new RuntimeException("Usuario sin roles asignados");
        }

        boolean tienePermiso = usuario.getRoles().stream()
                .map(Rol::getNombre)
                .anyMatch(rol -> rol.equalsIgnoreCase("ADMIN") || rol.equalsIgnoreCase("EMPLEADO"));

        if (!tienePermiso) {
            throw new RuntimeException("Usuario sin permisos para registrar movimientos de inventario");
        }
    }

    /**
     * antes no existía ninguna lógica que reflejara el movimiento
     * (Entrada/Salida) en el stock del producto asociado.
     */
    private void aplicarMovimientoEnStock(Inventario inventario) {

        Producto producto = inventario.getProducto();

        if (producto == null) {
            throw new RuntimeException("El movimiento debe estar asociado a un producto");
        }

        String tipo = inventario.getTipoMovimiento();

        if ("SALIDA".equalsIgnoreCase(tipo)) {
            if (producto.getStock() < inventario.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para " + producto.getNombre());
            }
            producto.setStock(producto.getStock() - inventario.getCantidad());

        } else if ("ENTRADA".equalsIgnoreCase(tipo)) {
            producto.setStock(producto.getStock() + inventario.getCantidad());

        } else {
            throw new RuntimeException("Tipo de movimiento inválido: " + tipo);
        }

        productoRepository.save(producto);
    }
}