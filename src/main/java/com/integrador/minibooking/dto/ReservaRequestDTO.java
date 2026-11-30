package com.integrador.minibooking.dto;

import com.integrador.minibooking.model.Producto;
import com.integrador.minibooking.model.Reserva;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ReservaRequestDTO(
        @NotNull(message = "La fecha de inicio es obligatoria")
        @FutureOrPresent(message = "La fecha de inicio no puede ser anterior a la fecha actual")
        LocalDate fechaInicio,
        @NotNull(message = "La fecha de fin es obligatoria")
        @FutureOrPresent(message = "La fecha de fin no puede ser anterior a la fecha actual")
        LocalDate fechaFin,
        @NotNull(message = "El producto es obligatorio")
        ProductoRef producto
) {
    public record ProductoRef(Integer id) {}

    public Reserva toEntity() {
        Producto referencia = new Producto();
        referencia.setId(producto.id());
        return new Reserva(fechaInicio, fechaFin, referencia, null);
    }
}
