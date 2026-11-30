package com.integrador.minibooking.controller;

import com.integrador.minibooking.config.RequiereSesion;
import com.integrador.minibooking.dto.ProductoGestionDTO;
import com.integrador.minibooking.model.Producto;
import com.integrador.minibooking.model.Usuario;
import com.integrador.minibooking.service.ProductoService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

import static com.integrador.minibooking.config.RequiereSesion.Acceso.ADMINISTRACION;
import static com.integrador.minibooking.service.SesionUsuario.USUARIO_AUTENTICADO;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public List<Producto> listarTodos() {
        return productoService.listarTodos();
    }

    @GetMapping("/ciudad/{ciudadId}")
    public List<Producto> buscarPorCiudad(@PathVariable Integer ciudadId) {
        return productoService.buscarPorCiudad(ciudadId);
    }

    @GetMapping("/categoria/{categoriaId}")
    public List<Producto> buscarPorCategoria(@PathVariable Integer categoriaId) {
        return productoService.buscarPorCategoria(categoriaId);
    }

    @GetMapping("/disponibles")
    public List<Producto> buscarDisponibles(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin
    ) {
        return productoService.buscarDisponibles(fechaInicio, fechaFin);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> buscarPorId(@PathVariable Integer id) {
        Producto producto = productoService.buscarPorId(id);
        return ResponseEntity.ok(producto);
    }

    @PostMapping
    @RequiereSesion(ADMINISTRACION)
    public Producto guardar(@Valid @RequestBody Producto producto,
                            @Parameter(hidden = true) @RequestAttribute(USUARIO_AUTENTICADO) Usuario usuario) {
        return productoService.guardar(producto, usuario);
    }

    @PutMapping("/{id}")
    @RequiereSesion(ADMINISTRACION)
    public ResponseEntity<Producto> actualizar(@PathVariable Integer id, @Valid @RequestBody Producto producto,
                                               @Parameter(hidden = true) @RequestAttribute(USUARIO_AUTENTICADO) Usuario usuario) {
        Producto productoActualizado = productoService.actualizar(id, producto, usuario);
        return ResponseEntity.ok(productoActualizado);
    }

    @DeleteMapping("/{id}")
    @RequiereSesion(ADMINISTRACION)
    public ResponseEntity<Void> eliminar(@PathVariable Integer id,
                                        @Parameter(hidden = true) @RequestAttribute(USUARIO_AUTENTICADO) Usuario usuario) {
        productoService.eliminar(id, usuario);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/gestion")
    @RequiereSesion(ADMINISTRACION)
    public List<ProductoGestionDTO> listarParaGestion(
            @Parameter(hidden = true) @RequestAttribute(USUARIO_AUTENTICADO) Usuario usuario
    ) {
        return productoService.listarParaGestion(usuario).stream().map(ProductoGestionDTO::fromEntity).toList();
    }

    @GetMapping("/gestion/{id}")
    @RequiereSesion(ADMINISTRACION)
    public Producto buscarParaGestion(@PathVariable Integer id,
                                      @Parameter(hidden = true) @RequestAttribute(USUARIO_AUTENTICADO) Usuario usuario) {
        return productoService.buscarParaGestion(id, usuario);
    }
}
