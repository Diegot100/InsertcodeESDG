package cl.insercode.camaras.dto;

import cl.insercode.camaras.modelo.EstadoCamara;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CamaraRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre admite hasta 80 caracteres")
        String nombre,

        @NotBlank(message = "La zona es obligatoria")
        @Size(max = 80, message = "La zona admite hasta 80 caracteres")
        String zona,

        @NotNull(message = "El estado es obligatorio")
        EstadoCamara estado,

        boolean grabando) {
}
