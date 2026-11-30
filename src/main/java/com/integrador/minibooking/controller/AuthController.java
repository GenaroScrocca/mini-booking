package com.integrador.minibooking.controller;

import com.integrador.minibooking.config.RequiereSesion;
import com.integrador.minibooking.dto.LoginRequestDTO;
import com.integrador.minibooking.dto.RegistroRequestDTO;
import com.integrador.minibooking.dto.UsuarioResponseDTO;
import com.integrador.minibooking.service.AuthService;
import com.integrador.minibooking.model.Usuario;
import com.integrador.minibooking.service.SesionUsuario;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final SesionUsuario sesiones;

    public AuthController(AuthService authService, SesionUsuario sesiones) {
        this.authService = authService;
        this.sesiones = sesiones;
    }

    @PostMapping("/register")
    public UsuarioResponseDTO registrar(@Valid @RequestBody RegistroRequestDTO registroRequestDTO) {
        return authService.registrar(registroRequestDTO);
    }

    @PostMapping("/login")
    public UsuarioResponseDTO login(@Valid @RequestBody LoginRequestDTO loginRequestDTO, HttpServletRequest request) {
        UsuarioResponseDTO usuario = authService.login(loginRequestDTO);
        sesiones.iniciar(request, usuario.getId());
        return usuario;
    }

    @GetMapping("/me")
    @RequiereSesion
    public UsuarioResponseDTO sesionActual(
            @Parameter(hidden = true) @RequestAttribute(SesionUsuario.USUARIO_AUTENTICADO) Usuario usuario
    ) {
        return UsuarioResponseDTO.fromEntity(usuario);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        sesiones.cerrar(request);
        return ResponseEntity.noContent().build();
    }
}
