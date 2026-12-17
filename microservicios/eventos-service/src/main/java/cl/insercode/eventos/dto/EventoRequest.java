package cl.insercode.eventos.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import cl.insercode.eventos.modelo.Prioridad;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EventoRequest(
        @NotNull(message = "La cámara es obligatoria")
        @JsonProperty("camara_id") Integer camaraId,

        @NotBlank(message = "La ubicación es obligatoria")
        @Size(max = 120, message = "La ubicación admite hasta 120 caracteres")
        @JsonProperty("ubicacion_referencial") String ubicacionReferencial,

        @NotNull(message = "La prioridad es obligatoria")
        Prioridad prioridad,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 500, message = "La descripción admite hasta 500 caracteres")
        String descripcion) {
}
