package com.integrador.minibooking.service;

import com.integrador.minibooking.exception.UnauthorizedException;
import com.integrador.minibooking.model.Usuario;
import com.integrador.minibooking.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

@Service
public class SesionUsuario {
    public static final String USUARIO_AUTENTICADO = "usuarioAutenticado";
    private static final String USUARIO_ID = SesionUsuario.class.getName() + ".usuarioId";

    private final UsuarioRepository usuarioRepository;

    public SesionUsuario(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public void iniciar(HttpServletRequest request, Integer usuarioId) {
        cerrar(request);
        request.getSession(true).setAttribute(USUARIO_ID, usuarioId);
    }

    public Usuario obtener(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null && sesion.getAttribute(USUARIO_ID) instanceof Integer usuarioId) {
            return usuarioRepository.findById(usuarioId)
                    .orElseThrow(() -> new UnauthorizedException("La sesión ya no es válida"));
        }
        throw new UnauthorizedException("Iniciá sesión para continuar");
    }

    public void cerrar(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
    }

    public static boolean esSuperAdmin(Usuario usuario) {
        return usuario.getRol() != null && "SUPER_ADMIN".equals(usuario.getRol().getNombre());
    }

    public static boolean puedeAdministrar(Usuario usuario) {
        return usuario != null && (esSuperAdmin(usuario)
                || (usuario.getRol() != null && "ADMIN".equals(usuario.getRol().getNombre())));
    }
}
