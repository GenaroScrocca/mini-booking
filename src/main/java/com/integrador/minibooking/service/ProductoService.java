package com.integrador.minibooking.service;

import com.integrador.minibooking.exception.BadRequestException;
import com.integrador.minibooking.exception.ConflictException;
import com.integrador.minibooking.exception.ForbiddenException;
import com.integrador.minibooking.exception.ResourceNotFoundException;
import com.integrador.minibooking.model.Categoria;
import com.integrador.minibooking.model.Caracteristica;
import com.integrador.minibooking.model.Ciudad;
import com.integrador.minibooking.model.Descripcion;
import com.integrador.minibooking.model.Imagen;
import com.integrador.minibooking.model.Politica;
import com.integrador.minibooking.model.Producto;
import com.integrador.minibooking.model.Usuario;
import com.integrador.minibooking.repository.CategoriaRepository;
import com.integrador.minibooking.repository.CiudadRepository;
import com.integrador.minibooking.repository.ProductoRepository;
import com.integrador.minibooking.repository.ReservaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final CiudadRepository ciudadRepository;
    private final ReservaRepository reservaRepository;

    public ProductoService(
            ProductoRepository productoRepository,
            CategoriaRepository categoriaRepository,
            CiudadRepository ciudadRepository,
            ReservaRepository reservaRepository
    ) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.ciudadRepository = ciudadRepository;
        this.reservaRepository = reservaRepository;
    }

    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    public List<Producto> buscarPorCiudad(Integer ciudadId) {
        return productoRepository.findByCiudadId(ciudadId);
    }

    public List<Producto> buscarPorCategoria(Integer categoriaId) {
        return productoRepository.findByCategoriaId(categoriaId);
    }

    public List<Producto> buscarDisponibles(LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio == null || fechaFin == null) {
            throw new BadRequestException("Las fechas de búsqueda son obligatorias");
        }

        if (!fechaFin.isAfter(fechaInicio)) {
            throw new BadRequestException("La fecha de fin debe ser posterior a la fecha de inicio");
        }

        return productoRepository.findDisponiblesEntreFechas(fechaInicio, fechaFin);
    }

    public Producto buscarPorId(Integer id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el producto con id " + id));
    }

    public List<Producto> listarParaGestion(Usuario administrador) {
        verificarAdministrador(administrador);
        return SesionUsuario.esSuperAdmin(administrador)
                ? productoRepository.findAll()
                : productoRepository.findByPropietarioId(administrador.getId());
    }

    public Producto buscarParaGestion(Integer id, Usuario administrador) {
        verificarAdministrador(administrador);
        Producto producto = buscarPorId(id);
        if (!SesionUsuario.esSuperAdmin(administrador)
                && (producto.getPropietario() == null
                || !administrador.getId().equals(producto.getPropietario().getId()))) {
            throw new ForbiddenException("Solo podés gestionar tus propias propiedades");
        }
        return producto;
    }

    public Producto guardar(Producto producto, Usuario administrador) {
        verificarAdministrador(administrador);
        Categoria categoria = buscarCategoriaDelProducto(producto);
        Ciudad ciudad = buscarCiudadDelProducto(producto);
        validarDatosAnidados(producto, new Producto());

        producto.setId(null);
        producto.setPropietario(administrador);
        producto.setCategoria(categoria);
        producto.setCiudad(ciudad);

        return productoRepository.save(producto);
    }

    public Producto actualizar(Integer id, Producto productoActualizado, Usuario administrador) {
        Producto productoExistente = buscarParaGestion(id, administrador);

        Categoria categoria = buscarCategoriaDelProducto(productoActualizado);
        Ciudad ciudad = buscarCiudadDelProducto(productoActualizado);
        validarDatosAnidados(productoActualizado, productoExistente);

        productoExistente.setTitulo(productoActualizado.getTitulo());
        productoExistente.setImagenPrincipalUrl(productoActualizado.getImagenPrincipalUrl());
        productoExistente.setPuntaje(productoActualizado.getPuntaje());
        productoExistente.setDescripciones(productoActualizado.getDescripciones());
        productoExistente.setDescripcionCard(productoActualizado.getDescripcionCard());
        productoExistente.setDisponible(productoActualizado.getDisponible());
        productoExistente.setPolitica(productoActualizado.getPolitica());
        productoExistente.setCategoria(categoria);
        productoExistente.setUbicacion(productoActualizado.getUbicacion());
        productoExistente.setCaracteristicas(productoActualizado.getCaracteristicas());
        productoExistente.setImagenesSecundarias(productoActualizado.getImagenesSecundarias());
        productoExistente.setCiudad(ciudad);

        return productoRepository.save(productoExistente);
    }

    public void eliminar(Integer id, Usuario administrador) {
        Producto productoExistente = buscarParaGestion(id, administrador);
        if (reservaRepository.existsByProductoId(id)) {
            throw new ConflictException("No se puede eliminar una propiedad que tiene reservas asociadas");
        }

        productoRepository.delete(productoExistente);
    }

    private void verificarAdministrador(Usuario usuario) {
        if (!SesionUsuario.puedeAdministrar(usuario)) {
            throw new ForbiddenException("No tenés permisos para gestionar propiedades");
        }
    }

    private void validarDatosAnidados(Producto nuevo, Producto existente) {
        // Las asociaciones en cascada solo pueden editar registros de este producto.
        if (nuevo.getUbicacion() != null && nuevo.getUbicacion().getId() != null
                && (existente.getUbicacion() == null
                || !nuevo.getUbicacion().getId().equals(existente.getUbicacion().getId()))) {
            throw new BadRequestException("La ubicación no pertenece a esta propiedad");
        }
        validarIds(nuevo.getDescripciones(), existente.getDescripciones(), Descripcion::getId);
        validarIds(nuevo.getCaracteristicas(), existente.getCaracteristicas(), Caracteristica::getId);
        validarIds(nuevo.getImagenesSecundarias(), existente.getImagenesSecundarias(), Imagen::getId);
        validarIds(nuevo.getPolitica(), existente.getPolitica(), Politica::getId);
    }

    private <T> void validarIds(Set<T> nuevos, Set<T> existentes, Function<T, Integer> obtenerId) {
        if (nuevos == null) return;
        Set<Integer> ids = existentes == null ? Set.of()
                : existentes.stream().map(obtenerId).collect(Collectors.toSet());
        for (T dato : nuevos) {
            if (dato == null) {
                throw new BadRequestException("Los datos asociados no pueden contener elementos nulos");
            }
            Integer id = obtenerId.apply(dato);
            if (id != null && !ids.contains(id)) {
                throw new BadRequestException("Los datos asociados no pertenecen a esta propiedad");
            }
        }
    }

    private Categoria buscarCategoriaDelProducto(Producto producto) {
        if (producto.getCategoria() == null || producto.getCategoria().getId() == null) {
            throw new BadRequestException("El id de la categoría es obligatorio para el producto");
        }

        Integer categoriaId = producto.getCategoria().getId();

        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la categoría con id " + categoriaId));
    }

    private Ciudad buscarCiudadDelProducto(Producto producto) {
        if (producto.getCiudad() == null || producto.getCiudad().getId() == null) {
            throw new BadRequestException("El id de la ciudad es obligatorio para el producto");
        }

        Integer ciudadId = producto.getCiudad().getId();

        return ciudadRepository.findById(ciudadId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la ciudad con id " + ciudadId));
    }
}
