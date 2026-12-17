package cl.insercode.eventos.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import cl.insercode.eventos.modelo.EstadoAtencion;
import jakarta.validation.constraints.NotNull;

public record EstadoRequest(
        @NotNull(message = "El estado es obligatorio")
        @JsonProperty("estado_atencion") EstadoAtencion estadoAtencion) {
}
