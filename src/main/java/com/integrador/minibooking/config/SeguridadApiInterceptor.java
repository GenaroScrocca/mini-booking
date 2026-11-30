package com.integrador.minibooking.config;

import com.integrador.minibooking.exception.ForbiddenException;
import com.integrador.minibooking.model.Usuario;
import com.integrador.minibooking.service.SesionUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

@Component
public class SeguridadApiInterceptor implements HandlerInterceptor {
    static final String HEADER_CSRF = "X-Mini-Booking";
    static final String VALOR_CSRF = "1";
    private static final Set<String> METODOS_SEGUROS = Set.of("GET", "HEAD", "OPTIONS");

    private final SesionUsuario sesiones;

    public SeguridadApiInterceptor(SesionUsuario sesiones) {
        this.sesiones = sesiones;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equals(request.getMethod()) || !(handler instanceof HandlerMethod metodo)) {
            return true;
        }

        RequiereSesion requisito = metodo.getMethodAnnotation(RequiereSesion.class);
        if (requisito == null) {
            requisito = metodo.getBeanType().getAnnotation(RequiereSesion.class);
        }
        if (requisito != null) {
            response.setHeader("Cache-Control", "no-store");
            Usuario usuario = sesiones.obtener(request);
            boolean permitido = switch (requisito.value()) {
                case AUTENTICADO -> true;
                case ADMINISTRACION -> SesionUsuario.puedeAdministrar(usuario);
                case SUPER_ADMIN -> SesionUsuario.esSuperAdmin(usuario);
            };
            if (!permitido) {
                throw new ForbiddenException("No tenés permisos para realizar esta operación");
            }
            request.setAttribute(SesionUsuario.USUARIO_AUTENTICADO, usuario);
        }

        // Un formulario de otro sitio no puede enviar este encabezado. Un fetch
        // desde otro origen necesita un preflight que apruebe el CORS de la API.
        if (!METODOS_SEGUROS.contains(request.getMethod())
                && !VALOR_CSRF.equals(request.getHeader(HEADER_CSRF))) {
            throw new ForbiddenException("Falta el encabezado de protección de la solicitud");
        }
        return true;
    }
}
