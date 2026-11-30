package com.integrador.minibooking.service;

import com.integrador.minibooking.exception.BadRequestException;
import com.integrador.minibooking.exception.ConflictException;
import com.integrador.minibooking.exception.ForbiddenException;
import com.integrador.minibooking.exception.ResourceNotFoundException;
import com.integrador.minibooking.model.Categoria;
import com.integrador.minibooking.model.Ciudad;
import com.integrador.minibooking.model.Producto;
import com.integrador.minibooking.model.Rol;
import com.integrador.minibooking.model.Ubicacion;
import com.integrador.minibooking.model.Usuario;
import com.integrador.minibooking.repository.CategoriaRepository;
import com.integrador.minibooking.repository.CiudadRepository;
import com.integrador.minibooking.repository.ProductoRepository;
import com.integrador.minibooking.repository.ReservaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private CiudadRepository ciudadRepository;

    @Mock
    private ReservaRepository reservaRepository;

    @InjectMocks
    private ProductoService productoService;

    private final Usuario admin = new Usuario(10, "Admin", "Demo", "admin@example.test", "", new Rol("ADMIN"));
    private final Usuario superAdmin = new Usuario(20, "Super", "Demo", "super@example.test", "", new Rol("SUPER_ADMIN"));

    @Test
    void guardarConCategoriaSinIdLanzaBadRequestException() {
        Producto producto = new Producto();
        producto.setCategoria(new Categoria());
        Ciudad ciudad = new Ciudad();
        ciudad.setId(1);
        producto.setCiudad(ciudad);

        assertThrows(BadRequestException.class, () -> productoService.guardar(producto, admin));

        verifyNoInteractions(categoriaRepository, ciudadRepository);
        verify(productoRepository, never()).save(producto);
    }

    @Test
    void guardarConCategoriaInexistenteLanzaResourceNotFoundException() {
        Producto producto = new Producto();
        Categoria categoria = new Categoria();
        categoria.setId(99);
        Ciudad ciudad = new Ciudad();
        ciudad.setId(1);
        producto.setCategoria(categoria);
        producto.setCiudad(ciudad);

        when(categoriaRepository.findById(99)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> productoService.guardar(producto, admin)
        );

        assertEquals("No se encontró la categoría con id 99", exception.getMessage());
        verifyNoInteractions(ciudadRepository);
        verify(productoRepository, never()).save(producto);
    }

    @Test
    void buscarDisponiblesDevuelveProductosSinReservasSuperpuestas() {
        LocalDate fechaInicio = LocalDate.of(2026, 11, 20);
        LocalDate fechaFin = LocalDate.of(2026, 11, 25);
        Producto producto1 = crearProducto(1);
        Producto producto2 = crearProducto(2);

        when(productoRepository.findDisponiblesEntreFechas(fechaInicio, fechaFin))
                .thenReturn(List.of(producto1, producto2));

        List<Producto> resultado = productoService.buscarDisponibles(fechaInicio, fechaFin);

        assertEquals(List.of(producto1, producto2), resultado);
    }

    @Test
    void buscarDisponiblesExcluyeProductoOcupado() {
        LocalDate fechaInicio = LocalDate.of(2026, 11, 20);
        LocalDate fechaFin = LocalDate.of(2026, 11, 25);
        Producto productoDisponible = crearProducto(2);

        when(productoRepository.findDisponiblesEntreFechas(fechaInicio, fechaFin))
                .thenReturn(List.of(productoDisponible));

        List<Producto> resultado = productoService.buscarDisponibles(fechaInicio, fechaFin);

        assertEquals(List.of(productoDisponible), resultado);
        verify(productoRepository).findDisponiblesEntreFechas(fechaInicio, fechaFin);
    }

    @Test
    void buscarDisponiblesPermiteComenzarCuandoOtraReservaTermina() {
        LocalDate finReservaExistente = LocalDate.of(2026, 11, 15);
        LocalDate fechaFinBuscada = LocalDate.of(2026, 11, 20);
        Producto producto = crearProducto(1);

        when(productoRepository.findDisponiblesEntreFechas(finReservaExistente, fechaFinBuscada))
                .thenReturn(List.of(producto));

        List<Producto> resultado = productoService.buscarDisponibles(finReservaExistente, fechaFinBuscada);

        assertEquals(List.of(producto), resultado);
    }

    @Test
    void buscarDisponiblesConFechaFinNoPosteriorLanzaBadRequestException() {
        LocalDate fecha = LocalDate.of(2026, 11, 20);

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> productoService.buscarDisponibles(fecha, fecha)
        );

        assertEquals("La fecha de fin debe ser posterior a la fecha de inicio", exception.getMessage());
        verifyNoInteractions(productoRepository);
    }

    private Producto crearProducto(Integer id) {
        Producto producto = new Producto();
        producto.setId(id);
        return producto;
    }

    @Test
    void adminCreaConIdentidadDeLaSesion() {
        Producto producto = productoParaGuardar();
        producto.setId(99);
        producto.setPropietario(superAdmin);
        when(productoRepository.save(producto)).thenReturn(producto);

        Producto resultado = productoService.guardar(producto, admin);

        assertNull(resultado.getId());
        assertSame(admin, resultado.getPropietario());
        verify(productoRepository).save(producto);
    }

    @Test
    void adminActualizaSuPropiedadSinCambiarPropietario() {
        Producto existente = productoExistente(admin);
        Producto cambios = productoParaGuardar();
        cambios.setTitulo("Título actualizado");
        cambios.setPropietario(superAdmin);
        when(productoRepository.save(existente)).thenReturn(existente);

        Producto resultado = productoService.actualizar(1, cambios, admin);

        assertEquals("Título actualizado", resultado.getTitulo());
        assertSame(admin, resultado.getPropietario());
        verify(productoRepository).save(existente);
    }

    @Test
    void superAdminActualizaPropiedadAjenaSinCambiarPropietario() {
        Producto existente = productoExistente(admin);
        Producto cambios = productoParaGuardar();
        when(productoRepository.save(existente)).thenReturn(existente);

        assertSame(admin, productoService.actualizar(1, cambios, superAdmin).getPropietario());
        verify(productoRepository).save(existente);
    }

    @Test
    void adminSoloPuedeEliminarPropiedadesPropias() {
        Producto existente = productoExistente(superAdmin);

        assertThrows(ForbiddenException.class, () -> productoService.eliminar(1, admin));
        verifyNoInteractions(reservaRepository);
        verify(productoRepository, never()).delete(existente);
    }

    @Test
    void adminNoPuedeEditarPropiedadesAjenas() {
        Producto existente = productoExistente(superAdmin);

        assertThrows(ForbiddenException.class, () -> productoService.actualizar(1, new Producto(), admin));
        verifyNoInteractions(categoriaRepository, ciudadRepository);
        verify(productoRepository, never()).save(existente);
    }

    @Test
    void adminEliminaUnaPropiedadPropiaSinReservas() {
        Producto existente = productoExistente(admin);

        productoService.eliminar(1, admin);

        verify(productoRepository).delete(existente);
    }

    @Test
    void superAdminPuedeEliminarPropiedadAjenaSinReservas() {
        Producto existente = productoExistente(admin);

        productoService.eliminar(1, superAdmin);

        verify(productoRepository).delete(existente);
    }

    @Test
    void propiedadConReservasNoSeElimina() {
        Producto existente = productoExistente(admin);
        when(reservaRepository.existsByProductoId(1)).thenReturn(true);

        assertThrows(ConflictException.class, () -> productoService.eliminar(1, superAdmin));
        verify(productoRepository, never()).delete(existente);
    }

    @Test
    void adminNoPuedeEditarUnaUbicacionAjenaDesdeSuPropiedad() {
        Producto existente = productoExistente(admin);
        existente.setUbicacion(new Ubicacion(7, "Ubicación propia", 0.0, 0.0, "Dirección"));
        Producto cambios = productoParaGuardar();
        cambios.setUbicacion(new Ubicacion(8, "Ubicación ajena", 0.0, 0.0, "Dirección"));

        assertThrows(BadRequestException.class, () -> productoService.actualizar(1, cambios, admin));
        verify(productoRepository, never()).save(existente);
    }

    private Producto productoExistente(Usuario propietario) {
        Producto producto = crearProducto(1);
        producto.setPropietario(propietario);
        when(productoRepository.findById(1)).thenReturn(Optional.of(producto));
        return producto;
    }

    private Producto productoParaGuardar() {
        Categoria categoria = new Categoria();
        categoria.setId(2);
        Ciudad ciudad = new Ciudad();
        ciudad.setId(3);
        when(categoriaRepository.findById(2)).thenReturn(Optional.of(categoria));
        when(ciudadRepository.findById(3)).thenReturn(Optional.of(ciudad));
        Producto producto = new Producto();
        producto.setCategoria(categoria);
        producto.setCiudad(ciudad);
        return producto;
    }
}
