package com.integrador.minibooking.controller;

import com.integrador.minibooking.config.CorsConfig;
import com.integrador.minibooking.config.SeguridadApiInterceptor;
import com.integrador.minibooking.model.*;
import com.integrador.minibooking.repository.*;
import com.integrador.minibooking.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest
@Import({CorsConfig.class, SeguridadApiInterceptor.class, SesionUsuario.class, AuthService.class,
        ProductoService.class, ReservaService.class, CategoriaService.class, CiudadService.class,
        UsuarioService.class, RolService.class})
class PermisosApiTest {
    private static final String HEADER = "X-Mini-Booking";
    private static final String HASH = new BCryptPasswordEncoder(4).encode("clave-demo");
    private static final String PRODUCTO = """
            {
              "id": 90, "titulo": "Casa editada", "imagenPrincipalUrl": "https://example.test/casa.jpg",
              "puntaje": "4.8", "descripcionCard": "Descripción", "disponible": true,
              "categoria": {"id": 1}, "ciudad": {"id": 1},
              "ubicacion": {"descripcion": "Zona céntrica", "latitud": 0, "longitud": 0, "direccion": "Calle 1"},
              "propietario": {"id": 2}, "usuarioId": 2
            }
            """;
    private static final LocalDate ENTRADA = LocalDate.now().plusDays(10);
    private static final LocalDate SALIDA = ENTRADA.plusDays(2);
    private static final String RESERVA = """
            {"id": 30, "fechaInicio": "%s", "fechaFin": "%s", "producto": {"id": 10},
             "usuario": {"id": 2}, "usuarioId": 2}
            """.formatted(ENTRADA, SALIDA);

    @Autowired private MockMvc mvc;
    @MockitoBean private UsuarioRepository usuarios;
    @MockitoBean private RolRepository roles;
    @MockitoBean private ProductoRepository productos;
    @MockitoBean private ReservaRepository reservas;
    @MockitoBean private CategoriaRepository categorias;
    @MockitoBean private CiudadRepository ciudades;

    private final Usuario admin = usuario(1, "ADMIN");
    private final Usuario otro = usuario(2, "ADMIN");
    private final Usuario superAdmin = usuario(3, "SUPER_ADMIN");
    private final Usuario cliente = usuario(4, "CLIENTE");
    private final Categoria categoria = new Categoria(1, "Casa", "Casa de prueba", "https://example.test/casa.jpg");
    private final Ciudad ciudad = new Ciudad(1, "Ciudad", "Argentina", "Provincia");

    @BeforeEach
    void prepararCatalogo() {
        when(categorias.findById(1)).thenReturn(Optional.of(categoria));
        when(ciudades.findById(1)).thenReturn(Optional.of(ciudad));
    }

    @Test
    void loginCambiaLaSesionYLogoutLaInvalida() throws Exception {
        MockHttpSession previa = new MockHttpSession();
        MockHttpSession sesion = login(admin, previa);
        assertTrue(previa.isInvalid());
        assertNotEquals(previa.getId(), sesion.getId());

        mvc.perform(get("/api/auth/me").session(sesion))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rol.nombre").value("ADMIN"))
                .andExpect(jsonPath("$.password").doesNotExist());
        mvc.perform(post("/api/auth/logout").session(sesion).header(HEADER, "1"))
                .andExpect(status().isNoContent());
        assertTrue(sesion.isInvalid());
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void adminCreaPropiedadConSuIdentidadAunqueElJsonEnvieOtroPropietario() throws Exception {
        when(productos.save(any(Producto.class))).thenAnswer(invocacion -> {
            Producto guardado = invocacion.getArgument(0);
            assertNull(guardado.getId());
            assertSame(admin, guardado.getPropietario());
            guardado.setId(10);
            return guardado;
        });

        mvc.perform(post("/api/productos").session(login(admin)).header(HEADER, "1")
                        .contentType(MediaType.APPLICATION_JSON).content(PRODUCTO))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.propietario").doesNotExist());
        verify(productos).save(any(Producto.class));
    }

    @Test
    void adminPuedeEditarYEliminarLaPropiedadPropia() throws Exception {
        Producto propia = prepararProducto(admin);
        when(productos.save(propia)).thenReturn(propia);
        MockHttpSession sesion = login(admin);

        mvc.perform(put("/api/productos/10").session(sesion).header(HEADER, "1")
                        .contentType(MediaType.APPLICATION_JSON).content(PRODUCTO))
                .andExpect(status().isOk()).andExpect(jsonPath("$.titulo").value("Casa editada"));
        assertSame(admin, propia.getPropietario());
        mvc.perform(delete("/api/productos/10").session(sesion).header(HEADER, "1"))
                .andExpect(status().isNoContent());
        verify(productos).delete(propia);
    }

    @Test
    void adminNoPuedeEditarEliminarNiAbrirElEditorDePropiedadAjena() throws Exception {
        prepararProducto(otro);
        MockHttpSession sesion = login(admin);

        mvc.perform(get("/api/productos/gestion/10").session(sesion)).andExpect(status().isForbidden());
        mvc.perform(put("/api/productos/10").session(sesion).header(HEADER, "1")
                        .contentType(MediaType.APPLICATION_JSON).content(PRODUCTO))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/productos/10").session(sesion).header(HEADER, "1"))
                .andExpect(status().isForbidden());
        verify(productos, never()).save(any());
        verify(productos, never()).delete(any());
    }

    @Test
    void superAdminPuedeEditarYEliminarPropiedadAjenaPeroRespetaLasReservas() throws Exception {
        Producto ajena = prepararProducto(otro);
        when(productos.save(ajena)).thenReturn(ajena);
        when(reservas.existsByProductoId(10)).thenReturn(true, false);
        MockHttpSession sesion = login(superAdmin);

        mvc.perform(put("/api/productos/10").session(sesion).header(HEADER, "1")
                        .contentType(MediaType.APPLICATION_JSON).content(PRODUCTO))
                .andExpect(status().isOk());
        assertSame(otro, ajena.getPropietario());
        mvc.perform(delete("/api/productos/10").session(sesion).header(HEADER, "1"))
                .andExpect(status().isConflict());
        verify(productos, never()).delete(any());
        mvc.perform(delete("/api/productos/10").session(sesion).header(HEADER, "1"))
                .andExpect(status().isNoContent());
        verify(productos).delete(ajena);
    }

    @Test
    void gestionMuestraSoloPropiasAlAdminYAlSuperTodasConPropietarioSeguro() throws Exception {
        Producto propia = prepararProducto(admin);
        Producto sinAsignar = new Producto();
        sinAsignar.setId(11);
        sinAsignar.setTitulo("Semilla");
        when(productos.findByPropietarioId(1)).thenReturn(List.of(propia));
        when(productos.findAll()).thenReturn(List.of(propia, sinAsignar));

        mvc.perform(get("/api/productos/gestion").session(login(admin)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/productos/gestion").session(login(superAdmin)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].propietario.id").value(1))
                .andExpect(jsonPath("$[0].propietario.password").doesNotExist())
                .andExpect(jsonPath("$[1].propietario").doesNotExist());
        mvc.perform(get("/api/productos")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].propietario").doesNotExist());
    }

    @Test
    void clienteYAnonimoNoPuedenGestionarProductos() throws Exception {
        MockHttpSession sesion = login(cliente);
        mvc.perform(get("/api/productos/gestion").session(sesion)).andExpect(status().isForbidden());
        mvc.perform(post("/api/productos").session(sesion).header(HEADER, "1"))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/productos/10").session(sesion).header(HEADER, "1"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/productos/10").session(sesion).header(HEADER, "1"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/productos/gestion")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/productos").header(HEADER, "1")).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/productos/10").header(HEADER, "1")).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/productos/10").header(HEADER, "1")).andExpect(status().isUnauthorized());
        verifyNoInteractions(productos);
    }

    @Test
    void soloSuperAdminPuedeEscribirCategoriasYCiudades() throws Exception {
        MockHttpSession sesion = login(admin);
        for (String recurso : List.of("categorias", "ciudades")) {
            mvc.perform(post("/api/" + recurso).session(sesion).header(HEADER, "1"))
                    .andExpect(status().isForbidden());
            mvc.perform(put("/api/" + recurso + "/1").session(sesion).header(HEADER, "1"))
                    .andExpect(status().isForbidden());
            mvc.perform(delete("/api/" + recurso + "/1").session(sesion).header(HEADER, "1"))
                    .andExpect(status().isForbidden());
        }
        MockHttpSession superSesion = login(superAdmin);
        mvc.perform(delete("/api/categorias/1").session(superSesion).header(HEADER, "1"))
                .andExpect(status().isNoContent());
        mvc.perform(delete("/api/ciudades/1").session(superSesion).header(HEADER, "1"))
                .andExpect(status().isNoContent());
        verify(categorias).delete(categoria);
        verify(ciudades).delete(ciudad);
    }

    @Test
    void registroPublicoAsignaClienteYCierraAlternativasDeEscalada() throws Exception {
        when(roles.findByNombre("CLIENTE")).thenReturn(Optional.of(new Rol("CLIENTE")));
        when(usuarios.save(any(Usuario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        mvc.perform(post("/api/auth/register").header(HEADER, "1").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Test","apellido":"Demo","email":"registro@example.test",
                                 "password":"clave-demo","rol":{"id":3,"nombre":"SUPER_ADMIN"}}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rol.nombre").value("CLIENTE"))
                .andExpect(jsonPath("$.password").doesNotExist());
        MockHttpSession sesion = login(cliente);
        mvc.perform(put("/api/usuarios/4").session(sesion).header(HEADER, "1"))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/roles/1").session(sesion).header(HEADER, "1"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/usuarios").header(HEADER, "1")).andExpect(status().isUnauthorized());
    }

    @Test
    void reservaUsaSesionYNoAdmiteGestionDeOtroUsuario() throws Exception {
        Producto producto = prepararProducto(otro);
        Reserva ajena = new Reserva(30, ENTRADA, SALIDA, producto, otro);
        when(reservas.findById(30)).thenReturn(Optional.of(ajena));
        when(reservas.save(any(Reserva.class))).thenAnswer(invocacion -> {
            Reserva guardada = invocacion.getArgument(0);
            assertNull(guardada.getId());
            assertSame(cliente, guardada.getUsuario());
            return guardada;
        });
        MockHttpSession sesion = login(cliente);

        mvc.perform(post("/api/reservas").session(sesion).header(HEADER, "1")
                        .contentType(MediaType.APPLICATION_JSON).content(RESERVA))
                .andExpect(status().isOk()).andExpect(jsonPath("$.usuario.id").value(4));
        mvc.perform(get("/api/reservas").session(sesion).param("usuarioId", "2"))
                .andExpect(status().isOk());
        verify(reservas).findByUsuarioId(4);
        mvc.perform(get("/api/reservas/usuario/2").session(sesion)).andExpect(status().isForbidden());
        mvc.perform(get("/api/reservas/30").session(sesion)).andExpect(status().isForbidden());
        mvc.perform(put("/api/reservas/30").session(sesion).header(HEADER, "1")
                        .contentType(MediaType.APPLICATION_JSON).content(RESERVA)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/reservas/30").session(sesion).header(HEADER, "1"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/reservas")).andExpect(status().isUnauthorized());
        verify(reservas, times(1)).save(any());
        verify(reservas, never()).delete(any());
    }

    @Test
    void usuarioModificaYCancelaSuReservaSinCambiarTitular() throws Exception {
        Producto producto = prepararProducto(otro);
        Reserva propia = new Reserva(30, ENTRADA.plusDays(5), SALIDA.plusDays(5), producto, cliente);
        when(reservas.findById(30)).thenReturn(Optional.of(propia));
        when(reservas.save(propia)).thenReturn(propia);
        MockHttpSession sesion = login(cliente);

        mvc.perform(put("/api/reservas/30").session(sesion).header(HEADER, "1")
                        .contentType(MediaType.APPLICATION_JSON).content(RESERVA))
                .andExpect(status().isOk()).andExpect(jsonPath("$.usuario.id").value(4))
                .andExpect(jsonPath("$.fechaInicio").value(ENTRADA.toString()));
        mvc.perform(delete("/api/reservas/30").session(sesion).header(HEADER, "1"))
                .andExpect(status().isNoContent());
        verify(reservas).delete(propia);
    }

    @Test
    void compruebaRolActualAunqueYaExistaSesion() throws Exception {
        MockHttpSession sesion = login(admin);
        when(usuarios.findById(1)).thenReturn(Optional.of(usuario(1, "CLIENTE")));
        mvc.perform(get("/api/productos/gestion").session(sesion)).andExpect(status().isForbidden());
    }

    @Test
    void escrituraRequiereEncabezadoYPreflightConOrigenPermitido() throws Exception {
        mvc.perform(post("/api/productos").session(login(admin))
                        .contentType(MediaType.APPLICATION_JSON).content(PRODUCTO))
                .andExpect(status().isForbidden());
        mvc.perform(request(HttpMethod.OPTIONS, "/api/productos")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", HEADER))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
        mvc.perform(request(HttpMethod.OPTIONS, "/api/productos")
                        .header("Origin", "https://example.test")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", HEADER))
                .andExpect(status().isForbidden());
        verifyNoInteractions(productos);
    }

    private MockHttpSession login(Usuario usuario) throws Exception {
        return login(usuario, new MockHttpSession());
    }

    private MockHttpSession login(Usuario usuario, MockHttpSession previa) throws Exception {
        when(usuarios.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(usuarios.findById(usuario.getId())).thenReturn(Optional.of(usuario));
        var respuesta = mvc.perform(post("/api/auth/login").session(previa).header(HEADER, "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"clave-demo"}
                                """.formatted(usuario.getEmail())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotExist()).andReturn();
        return (MockHttpSession) respuesta.getRequest().getSession(false);
    }

    private Producto prepararProducto(Usuario propietario) {
        Producto producto = new Producto();
        producto.setId(10);
        producto.setTitulo("Casa original");
        producto.setPropietario(propietario);
        when(productos.findById(10)).thenReturn(Optional.of(producto));
        return producto;
    }

    private static Usuario usuario(int id, String rol) {
        return new Usuario(id, "Usuario", "Demo", "usuario" + id + "@example.test", HASH, new Rol(rol));
    }
}
