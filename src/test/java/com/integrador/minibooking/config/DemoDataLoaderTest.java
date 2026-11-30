package com.integrador.minibooking.config;

import com.integrador.minibooking.model.Producto;
import com.integrador.minibooking.model.Rol;
import com.integrador.minibooking.model.Usuario;
import com.integrador.minibooking.repository.CategoriaRepository;
import com.integrador.minibooking.repository.CiudadRepository;
import com.integrador.minibooking.repository.ProductoRepository;
import com.integrador.minibooking.repository.RolRepository;
import com.integrador.minibooking.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DemoDataLoaderTest {
    @Test
    void noPromueveCuentaExistentePorCoincidenciaDeEmail() {
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        RolRepository roles = mock(RolRepository.class);
        ProductoDataLoader productos = mock(ProductoDataLoader.class);
        MockEnvironment config = new MockEnvironment()
                .withProperty("minibooking.demo.super-admin-email", "superadmin@minibooking.com");
        Usuario existente = usuario(1, "superadmin@minibooking.com", "CLIENTE");
        when(usuarios.findByEmail(existente.getEmail())).thenReturn(Optional.of(existente));

        DemoDataLoader demo = new DemoDataLoader(usuarios, roles, productos, config);
        assertThrows(IllegalStateException.class, demo::run);
        assertEquals("CLIENTE", existente.getRol().getNombre());
        verify(usuarios, never()).save(any());
        verifyNoInteractions(roles, productos);
    }

    @Test
    void semillaExistenteConDuenoConservaSuPropietarioYDatos() {
        ProductoRepository repositorio = mock(ProductoRepository.class);
        ProductoDataLoader loader = new ProductoDataLoader(repositorio, mock(CategoriaRepository.class),
                mock(CiudadRepository.class));
        Usuario titular = usuario(1, "admin1@minibooking.com", "ADMIN");
        Usuario superAdmin = usuario(2, "superadmin@minibooking.com", "SUPER_ADMIN");
        Producto existente = new Producto();
        existente.setTitulo("Casa con patio");
        existente.setDescripcionCard("Descripción que se debe preservar.");
        existente.setPropietario(titular);
        when(repositorio.findByTituloIgnoreCase(existente.getTitulo())).thenReturn(List.of(existente));

        Producto semilla = new Producto();
        semilla.setTitulo(existente.getTitulo());
        loader.guardarSiFalta(semilla, superAdmin, true);

        assertSame(titular, existente.getPropietario());
        assertEquals("Descripción que se debe preservar.", existente.getDescripcionCard());
        verify(repositorio, never()).save(any());
    }

    private Usuario usuario(int id, String email, String rol) {
        return new Usuario(id, "Demo", "Prueba", email, "hash-existente", new Rol(rol));
    }
}
