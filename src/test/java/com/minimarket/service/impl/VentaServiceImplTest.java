package com.minimarket.service.impl;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.repository.VentaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * solo los cajeros (EMPLEADO/ADMIN) puedan generar
 * ventas y que las mismas reflejen correctamente los productos vendidos.
 * Se prueba save() de punta a punta, y además cada método público por
 * separado (validarUsuario, validarRol, validarStock, calcularTotal), ya
 * que VentaServiceImpl los expone en la interfaz.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("VentaServiceImpl - permisos, stock y cálculo de venta")
class VentaServiceImplTest {

        @Mock
        private VentaRepository ventaRepository;

        @Mock
        private UsuarioRepository usuarioRepository;

        @InjectMocks
        private VentaServiceImpl ventaService;

        private Usuario crearUsuario(Long id, String... nombresRoles) {
                Usuario usuario = new Usuario();
                usuario.setId(id);
                usuario.setUsername("usuarioTest");
                Set<Rol> roles = new HashSet<>();
                for (String nombre : nombresRoles) {
                        roles.add(new Rol(nombre));
                }
                usuario.setRoles(roles);
                return usuario;
        }

        private Producto crearProducto(Long id, String nombre, int stock) {
                Producto producto = new Producto();
                producto.setId(id);
                producto.setNombre(nombre);
                producto.setStock(stock);
                producto.setPrecio(1000.0);
                return producto;
        }

        // ---------- save() ----------

        @Test
        @DisplayName("Un usuario con rol EMPLEADO puede generar una venta con stock suficiente")
        void save_comoEmpleado_permite() {
                Producto producto = crearProducto(1L, "Pan", 10);
                DetalleVenta detalle = new DetalleVenta();
                detalle.setProducto(producto);
                detalle.setCantidad(3);
                detalle.setPrecio(1000.0);

                Usuario empleado = crearUsuario(1L, "EMPLEADO");
                Venta venta = new Venta();
                venta.setUsuario(empleado);
                venta.setDetalles(List.of(detalle));

                when(usuarioRepository.findById(1L)).thenReturn(Optional.of(empleado));
                when(ventaRepository.save(venta)).thenReturn(venta);

                Venta resultado = ventaService.save(venta);

                assertNotNull(resultado);
                verify(ventaRepository).save(venta);
        }

        @Test
        @DisplayName("Un usuario con rol ADMIN también puede generar ventas")
        void save_comoAdmin_permite() {
                Producto producto = crearProducto(1L, "Pan", 10);
                DetalleVenta detalle = new DetalleVenta();
                detalle.setProducto(producto);
                detalle.setCantidad(2);
                detalle.setPrecio(1000.0);

                Usuario admin = crearUsuario(1L, "ADMIN");
                Venta venta = new Venta();
                venta.setUsuario(admin);
                venta.setDetalles(List.of(detalle));

                when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));
                when(ventaRepository.save(venta)).thenReturn(venta);

                Venta resultado = ventaService.save(venta);

                assertNotNull(resultado);
                verify(ventaRepository).save(venta);
        }

        @Test
        @DisplayName("Una venta sin usuario es rechazada")
        void save_sinUsuario_rechaza() {
                Venta venta = new Venta();

                RuntimeException ex = assertThrows(RuntimeException.class, () -> ventaService.save(venta));
                assertEquals("Usuario obligatorio", ex.getMessage());
                verify(ventaRepository, never()).save(any());
        }

        @Test
        @DisplayName("Una venta con usuario sin id es rechazada")
        void save_usuarioSinId_rechaza() {
                Venta venta = new Venta();
                venta.setUsuario(new Usuario());

                RuntimeException ex = assertThrows(RuntimeException.class, () -> ventaService.save(venta));
                assertEquals("Usuario inválido", ex.getMessage());
        }

        @Test
        @DisplayName("Una venta de un usuario que no existe en la base de datos es rechazada")
        void save_usuarioNoExiste_rechaza() {
                Usuario usuario = new Usuario();
                usuario.setId(99L);
                Venta venta = new Venta();
                venta.setUsuario(usuario);

                when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

                RuntimeException ex = assertThrows(RuntimeException.class, () -> ventaService.save(venta));
                assertEquals("Usuario no existe", ex.getMessage());
                verify(ventaRepository, never()).save(any());
        }

        @Test
        @DisplayName("Un usuario sin roles asignados no puede generar ventas")
        void save_usuarioSinRoles_rechaza() {
                Usuario usuario = crearUsuario(1L); // sin roles
                Venta venta = new Venta();
                venta.setUsuario(usuario);

                when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

                RuntimeException ex = assertThrows(RuntimeException.class, () -> ventaService.save(venta));
                assertEquals("Usuario sin roles asignados", ex.getMessage());
        }

        @ParameterizedTest(name = "El rol {0} no puede generar ventas")
        @ValueSource(strings = { "CLIENTE" })
        @DisplayName("Roles distintos de EMPLEADO/ADMIN son rechazados")
        void save_rolNoAutorizado_rechaza(String rolNoAutorizado) {
                Usuario usuario = crearUsuario(1L, rolNoAutorizado);
                Venta venta = new Venta();
                venta.setUsuario(usuario);

                when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

                RuntimeException ex = assertThrows(RuntimeException.class, () -> ventaService.save(venta));
                assertEquals("Usuario sin permisos para registrar ventas", ex.getMessage());
                verify(ventaRepository, never()).save(any());
        }

        @Test
        @DisplayName("No se confirma una venta si el stock de algún producto es insuficiente")
        void save_stockInsuficiente_rechaza() {
                Producto producto = crearProducto(1L, "Pan", 2);
                DetalleVenta detalle = new DetalleVenta();
                detalle.setProducto(producto);
                detalle.setCantidad(5);
                detalle.setPrecio(1000.0);

                Usuario empleado = crearUsuario(1L, "EMPLEADO");
                Venta venta = new Venta();
                venta.setUsuario(empleado);
                venta.setDetalles(List.of(detalle));

                when(usuarioRepository.findById(1L)).thenReturn(Optional.of(empleado));

                RuntimeException ex = assertThrows(RuntimeException.class, () -> ventaService.save(venta));
                assertTrue(ex.getMessage().contains("Stock insuficiente"));
                verify(ventaRepository, never()).save(any());
        }

        // ---------- validarUsuario() ----------

        @Test
        @DisplayName("validarUsuario lanza excepción si la venta no tiene usuario")
        void validarUsuario_sinUsuario_lanzaExcepcion() {
                Venta venta = new Venta();
                assertThrows(RuntimeException.class, () -> ventaService.validarUsuario(venta));
        }

        @Test
        @DisplayName("validarUsuario lanza excepción si el usuario no existe en la base de datos")
        void validarUsuario_usuarioNoExiste_lanzaExcepcion() {
                Usuario usuario = new Usuario();
                usuario.setId(5L);
                Venta venta = new Venta();
                venta.setUsuario(usuario);

                when(usuarioRepository.existsById(5L)).thenReturn(false);

                assertThrows(RuntimeException.class, () -> ventaService.validarUsuario(venta));
        }

        @Test
        @DisplayName("validarUsuario no lanza excepción si el usuario existe")
        void validarUsuario_usuarioExiste_noLanzaExcepcion() {
                Usuario usuario = new Usuario();
                usuario.setId(5L);
                Venta venta = new Venta();
                venta.setUsuario(usuario);

                when(usuarioRepository.existsById(5L)).thenReturn(true);

                assertDoesNotThrow(() -> ventaService.validarUsuario(venta));
        }

        // ---------- validarRol() ----------

        @Test
        @DisplayName("validarRol lanza excepción si el usuario no tiene roles")
        void validarRol_sinRoles_lanzaExcepcion() {
                Usuario usuario = new Usuario();
                usuario.setRoles(null);
                Venta venta = new Venta();
                venta.setUsuario(usuario);

                assertThrows(RuntimeException.class, () -> ventaService.validarRol(venta));
        }

        @ParameterizedTest(name = "El rol {0} permite generar ventas")
        @ValueSource(strings = { "ADMIN", "EMPLEADO" })
        @DisplayName("ADMIN y EMPLEADO son roles válidos para vender")
        void validarRol_rolValido_noLanzaExcepcion(String rolValido) {
                Usuario usuario = crearUsuario(1L, rolValido);
                Venta venta = new Venta();
                venta.setUsuario(usuario);

                assertDoesNotThrow(() -> ventaService.validarRol(venta));
        }

        @Test
        @DisplayName("Un rol distinto de ADMIN/EMPLEADO lanza excepción")
        void validarRol_rolInvalido_lanzaExcepcion() {
                Usuario usuario = crearUsuario(1L, "CLIENTE");
                Venta venta = new Venta();
                venta.setUsuario(usuario);

                assertThrows(RuntimeException.class, () -> ventaService.validarRol(venta));
        }

        // ---------- validarStock() ----------

        @Test
        @DisplayName("validarStock lanza excepción cuando la cantidad solicitada supera el stock")
        void validarStock_insuficiente_lanzaExcepcion() {
                Producto producto = crearProducto(1L, "Pan", 2);
                DetalleVenta detalle = new DetalleVenta();
                detalle.setProducto(producto);
                detalle.setCantidad(5);

                Venta venta = new Venta();
                venta.setDetalles(List.of(detalle));

                RuntimeException ex = assertThrows(RuntimeException.class, () -> ventaService.validarStock(venta));
                assertTrue(ex.getMessage().contains("Pan"));
        }

        @Test
        @DisplayName("validarStock no lanza excepción cuando hay stock suficiente para todos los productos")
        void validarStock_suficiente_noLanzaExcepcion() {
                Producto pan = crearProducto(1L, "Pan", 10);
                Producto leche = crearProducto(2L, "Leche", 5);

                DetalleVenta detallePan = new DetalleVenta();
                detallePan.setProducto(pan);
                detallePan.setCantidad(3);

                DetalleVenta detalleLeche = new DetalleVenta();
                detalleLeche.setProducto(leche);
                detalleLeche.setCantidad(2);

                Venta venta = new Venta();
                venta.setDetalles(List.of(detallePan, detalleLeche));

                assertDoesNotThrow(() -> ventaService.validarStock(venta));
        }

        // ---------- calcularTotal() ----------

        @Test
        @DisplayName("calcularTotal suma correctamente cantidad x precio de cada detalle")
        void calcularTotal_calculaSumaCorrecta() {
                DetalleVenta detallePan = new DetalleVenta();
                detallePan.setCantidad(2);
                detallePan.setPrecio(1000.0);

                DetalleVenta detalleLeche = new DetalleVenta();
                detalleLeche.setCantidad(1);
                detalleLeche.setPrecio(1200.0);

                Venta venta = new Venta();
                venta.setDetalles(List.of(detallePan, detalleLeche));

                Double total = ventaService.calcularTotal(venta);

                assertEquals(3200.0, total);
        }
}