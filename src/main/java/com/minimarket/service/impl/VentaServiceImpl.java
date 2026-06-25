package com.minimarket.service.impl;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.repository.VentaRepository;
import com.minimarket.service.VentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VentaServiceImpl implements VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public List<Venta> findAll() {
        return ventaRepository.findAll();
    }

    @Override
    public Venta findById(Long id) {
        return ventaRepository.findById(id).orElse(null);
    }

    @Override
    public Venta save(Venta venta) {

        // 1. usuario obligatorio
        if (venta.getUsuario() == null) {
            throw new RuntimeException("Usuario obligatorio");
        }

        // 2. id obligatorio
        if (venta.getUsuario().getId() == null) {
            throw new RuntimeException("Usuario inválido");
        }

        Long id = venta.getUsuario().getId();

        // 3. obtener usuario
        Usuario usuario = usuarioRepository.findById(id).orElse(null);

        if (usuario == null) {
            throw new RuntimeException("Usuario no existe");
        }

        // 4. roles obligatorios
        if (usuario.getRoles() == null || usuario.getRoles().isEmpty()) {
            throw new RuntimeException("Usuario sin roles asignados");
        }

        // 5. permisos (NUEVA LÓGICA DE ROLES)
        boolean puedeVender = usuario.getRoles().stream()
                .map(Rol::getNombre)
                .anyMatch(rol -> rol.equalsIgnoreCase("EMPLEADO") ||
                        rol.equalsIgnoreCase("ADMIN"));

        if (!puedeVender) {
            throw new RuntimeException("Usuario sin permisos para registrar ventas");
        }

        // 6. validar stock
        validarStock(venta);

        // 7. calcular total
        Double total = calcularTotal(venta);

        System.out.println("Total calculado: " + total);

        // 8. guardar venta
        return ventaRepository.save(venta);
    }

    @Override
    public List<Venta> findByUsuarioId(Long usuarioId) {
        return ventaRepository.findByUsuarioId(usuarioId);
    }

    @Override
    public void validarUsuario(Venta venta) {

        if (venta.getUsuario() == null) {
            throw new RuntimeException("Usuario obligatorio");
        }

        if (venta.getUsuario().getId() == null) {
            throw new RuntimeException("Usuario inválido");
        }

        if (!usuarioRepository.existsById(venta.getUsuario().getId())) {
            throw new RuntimeException("Usuario no existe");
        }
    }

    @Override
    public void validarRol(Venta venta) {

        if (venta.getUsuario().getRoles() == null) {
            throw new RuntimeException("Usuario sin roles asignados");
        }

        boolean rolValido = venta.getUsuario()
                .getRoles()
                .stream()
                .anyMatch(rol -> rol.getNombre().equalsIgnoreCase("ADMIN")
                        || rol.getNombre().equalsIgnoreCase("EMPLEADO"));

        if (!rolValido) {
            throw new RuntimeException(
                    "Usuario sin permisos para registrar ventas");
        }
    }

    @Override
    public void validarStock(Venta venta) {

        for (DetalleVenta detalle : venta.getDetalles()) {

            Producto producto = detalle.getProducto();

            if (producto.getStock() < detalle.getCantidad()) {

                throw new RuntimeException(
                        "Stock insuficiente para "
                                + producto.getNombre());
            }
        }
    }

    @Override
    public Double calcularTotal(Venta venta) {

        return venta.getDetalles()
                .stream()
                .mapToDouble(detalle -> detalle.getPrecio()
                        * detalle.getCantidad())
                .sum();
    }
}