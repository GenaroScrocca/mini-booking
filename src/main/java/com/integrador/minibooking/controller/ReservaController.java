package com.integrador.minibooking.controller;

import com.integrador.minibooking.config.RequiereSesion;
import com.integrador.minibooking.dto.ReservaRequestDTO;
import com.integrador.minibooking.dto.ReservaResponseDTO;
import com.integrador.minibooking.exception.ForbiddenException;
import com.integrador.minibooking.model.Reserva;
import com.integrador.minibooking.model.Usuario;
import com.integrador.minibooking.service.ReservaService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.integrador.minibooking.service.SesionUsuario.USUARIO_AUTENTICADO;

@RestController
@RequestMapping("/api/reservas")
@RequiereSesion
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping
    public List<ReservaResponseDTO> listarPropias(
            @Parameter(hidden = true) @RequestAttribute(USUARIO_AUTENTICADO) Usuario usuario
    ) {
        return reservaService.buscarPorUsuario(usuario.getId())
                .stream()
                .map(ReservaResponseDTO::fromEntity)
                .toList();
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<ReservaResponseDTO> buscarPorUsuario(@PathVariable Integer usuarioId,
                                                     @Parameter(hidden = true) @RequestAttribute(USUARIO_AUTENTICADO) Usuario usuario) {
        if (!usuario.getId().equals(usuarioId)) {
            throw new ForbiddenException("Solo podés consultar tus propias reservas");
        }
        return listarPropias(usuario);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservaResponseDTO> buscarPorId(@PathVariable Integer id,
                                                         @Parameter(hidden = true) @RequestAttribute(USUARIO_AUTENTICADO) Usuario usuario) {
        Reserva reserva = reservaService.buscarPorId(id, usuario);
        return ResponseEntity.ok(ReservaResponseDTO.fromEntity(reserva));
    }

    @PostMapping
    public ReservaResponseDTO guardar(@Valid @RequestBody ReservaRequestDTO reserva,
                                      @Parameter(hidden = true) @RequestAttribute(USUARIO_AUTENTICADO) Usuario usuario) {
        Reserva reservaGuardada = reservaService.guardar(reserva.toEntity(), usuario);
        return ReservaResponseDTO.fromEntity(reservaGuardada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservaResponseDTO> actualizar(@PathVariable Integer id, @Valid @RequestBody ReservaRequestDTO reserva,
                                                         @Parameter(hidden = true) @RequestAttribute(USUARIO_AUTENTICADO) Usuario usuario) {
        Reserva reservaActualizada = reservaService.actualizar(id, reserva.toEntity(), usuario);
        return ResponseEntity.ok(ReservaResponseDTO.fromEntity(reservaActualizada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id,
                                        @Parameter(hidden = true) @RequestAttribute(USUARIO_AUTENTICADO) Usuario usuario) {
        reservaService.eliminar(id, usuario);
        return ResponseEntity.noContent().build();
    }
}
