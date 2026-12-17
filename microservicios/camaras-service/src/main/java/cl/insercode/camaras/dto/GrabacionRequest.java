package cl.insercode.camaras.dto;

import jakarta.validation.constraints.NotNull;

public record GrabacionRequest(
        @NotNull(message = "Indica si la cámara graba o no")
        Boolean grabando) {
}
