package com.minimarket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.controller.InventarioController;
import com.minimarket.controller.ProductoController;
import com.minimarket.controller.VentaController;
import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Venta;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.InventarioService;
import com.minimarket.service.ProductoService;
import com.minimarket.service.VentaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        ProductoController.class,
        InventarioController.class,
        VentaController.class
})
@Import(SecurityConfig.class)
public class AutorizacionPorRolTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductoService productoService;
    @MockitoBean
    private InventarioService inventarioService;
    @MockitoBean
    private VentaService ventaService;
    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private Producto producto;
    private Inventario inventario;
    private Venta venta;

    @BeforeEach
    public void setUp() {
        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Leche");
        producto.setPrecio(1200.0);
        producto.setStock(20);

        inventario = new Inventario();
        inventario.setId(1L);
        inventario.setProducto(producto);
        inventario.setCantidad(10);
        inventario.setTipoMovimiento("Entrada");
        inventario.setFechaMovimiento(new Date());

        venta = new Venta();
        venta.setId(1L);
    }

    // =========================================================
    // PRODUCTO — solo ADMIN puede crear, modificar o eliminar
    // =========================================================

    @Test
    @WithMockUser(authorities = "ADMIN")
    public void testCrearProducto_conRolAdmin_debeRetornar200() throws Exception {
        when(productoService.save(any(Producto.class))).thenReturn(producto);

        mockMvc.perform(post("/api/productos").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(producto)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "USER")
    public void testCrearProducto_conRolUser_debeRetornar403() throws Exception {
        mockMvc.perform(post("/api/productos").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(producto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    public void testModificarProducto_conRolAdmin_debeRetornar200() throws Exception {
        when(productoService.findById(1L)).thenReturn(producto);
        when(productoService.save(any(Producto.class))).thenReturn(producto);

        mockMvc.perform(put("/api/productos/1").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(producto)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "USER")
    public void testModificarProducto_conRolUser_debeRetornar403() throws Exception {
        mockMvc.perform(put("/api/productos/1").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(producto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "CAJERO")
    public void testModificarProducto_conRolCajero_debeRetornar403() throws Exception {
        mockMvc.perform(put("/api/productos/1").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(producto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    public void testEliminarProducto_conRolAdmin_debeRetornar204() throws Exception {
        when(productoService.findById(1L)).thenReturn(producto);

        mockMvc.perform(delete("/api/productos/1").with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = "USER")
    public void testEliminarProducto_conRolUser_debeRetornar403() throws Exception {
        mockMvc.perform(delete("/api/productos/1").with(csrf()))
                .andExpect(status().isForbidden());
    }

    // =========================================================
    // INVENTARIO — solo ADMIN puede registrar o modificar
    // =========================================================

    @Test
    @WithMockUser(authorities = "ADMIN")
    public void testRegistrarMovimiento_conRolAdmin_debeRetornar200() throws Exception {
        when(inventarioService.save(any(Inventario.class))).thenReturn(inventario);

        mockMvc.perform(post("/api/inventario").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inventario)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "USER")
    public void testRegistrarMovimiento_conRolUser_debeRetornar403() throws Exception {
        mockMvc.perform(post("/api/inventario").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inventario)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "CAJERO")
    public void testRegistrarMovimiento_conRolCajero_debeRetornar403() throws Exception {
        mockMvc.perform(post("/api/inventario").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inventario)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    public void testModificarInventario_conRolAdmin_debeRetornar200() throws Exception {
        when(inventarioService.findById(1L)).thenReturn(inventario);
        when(inventarioService.save(any(Inventario.class))).thenReturn(inventario);

        mockMvc.perform(put("/api/inventario/1").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inventario)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "USER")
    public void testModificarInventario_conRolUser_debeRetornar403() throws Exception {
        mockMvc.perform(put("/api/inventario/1").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inventario)))
                .andExpect(status().isForbidden());
    }

    // =========================================================
    // VENTA — solo CAJERO puede crear
    // =========================================================

    @Test
    @WithMockUser(authorities = "CAJERO")
    public void testCrearVenta_conRolCajero_debeRetornar200() throws Exception {
        when(ventaService.save(any(Venta.class))).thenReturn(venta);

        mockMvc.perform(post("/api/ventas").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(venta)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "USER")
    public void testCrearVenta_conRolUser_debeRetornar403() throws Exception {
        mockMvc.perform(post("/api/ventas").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(venta)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    public void testCrearVenta_conRolAdmin_debeRetornar403() throws Exception {
        mockMvc.perform(post("/api/ventas").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(venta)))
                .andExpect(status().isForbidden());
    }

    // =========================================================
    // SIN AUTENTICACIÓN — redirige al login (302)
    // =========================================================

    @Test
    public void testAccederProductosSinAutenticacion_debeRedirigirAlLogin() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isFound()); // 302 → redirige al formulario de login
    }

    @Test
    public void testAccederInventarioSinAutenticacion_debeRedirigirAlLogin() throws Exception {
        mockMvc.perform(get("/api/inventario"))
                .andExpect(status().isFound()); // 302 → redirige al formulario de login
    }
}