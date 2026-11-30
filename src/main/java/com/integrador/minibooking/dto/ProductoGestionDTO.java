package com.integrador.minibooking.dto;

import com.integrador.minibooking.model.Categoria;
import com.integrador.minibooking.model.Ciudad;
import com.integrador.minibooking.model.Producto;
import com.integrador.minibooking.model.Usuario;

public record ProductoGestionDTO(
        Integer id, String titulo, String imagenPrincipalUrl, Boolean disponible,
        Categoria categoria, Ciudad ciudad, Propietario propietario
) {
    public record Propietario(Integer id, String nombre, String apellido) {}

    public static ProductoGestionDTO fromEntity(Producto producto) {
        Usuario usuario = producto.getPropietario();
        Propietario propietario = usuario == null ? null
                : new Propietario(usuario.getId(), usuario.getNombre(), usuario.getApellido());
        return new ProductoGestionDTO(producto.getId(), producto.getTitulo(), producto.getImagenPrincipalUrl(),
                producto.getDisponible(), producto.getCategoria(), producto.getCiudad(), propietario);
    }
}
