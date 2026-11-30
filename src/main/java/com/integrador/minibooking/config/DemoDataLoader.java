package com.integrador.minibooking.config;

import com.integrador.minibooking.model.Rol;
import com.integrador.minibooking.model.Usuario;
import com.integrador.minibooking.repository.RolRepository;
import com.integrador.minibooking.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@Profile("demo")
@Order(20)
public class DemoDataLoader implements CommandLineRunner {
    private static final String CONFIG = "minibooking.demo.";
    private static final String EMAIL_ADMIN1 = "admin1@minibooking.com";
    private static final String EMAIL_ADMIN2 = "admin2@minibooking.com";
    private static final String EMAIL_ADMIN3 = "admin3@minibooking.com";
    private static final String EMAIL_CLIENTE = "cliente@minibooking.com";

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final ProductoDataLoader productos;
    private final Environment config;
    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

    public DemoDataLoader(UsuarioRepository usuarios, RolRepository roles,
                          ProductoDataLoader productos, Environment config) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.productos = productos;
        this.config = config;
    }

    @Override
    @Transactional
    public void run(String... args) {
        String correoSuper = config.getRequiredProperty(CONFIG + "super-admin-email").trim();
        List<Cuenta> cuentas = List.of(
                cuenta(correoSuper, "Superadmin", "SUPER_ADMIN", "super-admin-password"),
                cuenta(EMAIL_ADMIN1, "Admin 1", "ADMIN", "admin1-password"),
                cuenta(EMAIL_ADMIN2, "Admin 2", "ADMIN", "admin2-password"),
                cuenta(EMAIL_ADMIN3, "Admin 3", "ADMIN", "admin3-password"),
                cuenta(EMAIL_CLIENTE, "Cliente", "CLIENTE", "cliente-password")
        );
        validarConfiguracion(cuentas);

        Usuario superAdmin = obtenerCuenta(cuentas.get(0));
        Usuario admin1 = obtenerCuenta(cuentas.get(1));
        Usuario admin2 = obtenerCuenta(cuentas.get(2));
        Usuario admin3 = obtenerCuenta(cuentas.get(3));
        obtenerCuenta(cuentas.get(4));

        productos.cargarCatalogoInicial(superAdmin);
        CatalogoDemoAdicional.cargar(productos, admin1, admin2, admin3);
    }

    private Cuenta cuenta(String email, String nombre, String rol, String clave) {
        return new Cuenta(email, nombre, rol, config.getProperty(CONFIG + clave, ""), clave);
    }

    private void validarConfiguracion(List<Cuenta> cuentas) {
        String correoSuper = cuentas.get(0).email();
        if (correoSuper.isBlank() || cuentas.stream().skip(1)
                .anyMatch(cuenta -> cuenta.email().equalsIgnoreCase(correoSuper))) {
            throw new IllegalStateException("Configurá un email exclusivo para el SUPER_ADMIN de demo");
        }
        Set<String> contrasenas = new HashSet<>();
        for (Cuenta cuenta : cuentas) {
            if (cuenta.password().isEmpty()) continue;
            int bytes = cuenta.password().getBytes(StandardCharsets.UTF_8).length;
            if (bytes < 8 || bytes > 72 || !contrasenas.add(cuenta.password())) {
                throw new IllegalStateException("Usá contraseñas distintas de 8 a 72 bytes para las cuentas de demo");
            }
        }
    }

    private Usuario obtenerCuenta(Cuenta cuenta) {
        return usuarios.findByEmail(cuenta.email())
                .map(usuario -> verificarCuentaExistente(usuario, cuenta))
                .orElseGet(() -> crearCuenta(cuenta));
    }

    private Usuario verificarCuentaExistente(Usuario usuario, Cuenta cuenta) {
        if (!cuenta.rol().equals(usuario.getRol().getNombre())) {
            throw new IllegalStateException("La cuenta " + cuenta.email() + " ya existe con otro rol");
        }
        if (!cuenta.password().isEmpty() && !bcrypt.matches(cuenta.password(), usuario.getPassword())) {
            throw new IllegalStateException("La contraseña configurada no coincide para " + cuenta.email());
        }
        return usuario;
    }

    private Usuario crearCuenta(Cuenta cuenta) {
        if (cuenta.password().isEmpty()) {
            throw new IllegalStateException("Configurá " + CONFIG + cuenta.clave() + " para crear " + cuenta.email());
        }
        Rol rol = roles.findByNombre(cuenta.rol())
                .orElseThrow(() -> new IllegalStateException("Falta inicializar el rol " + cuenta.rol()));
        return usuarios.save(new Usuario(cuenta.nombre(), "Demo", cuenta.email(),
                bcrypt.encode(cuenta.password()), rol));
    }

    private record Cuenta(String email, String nombre, String rol, String password, String clave) {
        @Override
        public String toString() {
            return email;
        }
    }
}
