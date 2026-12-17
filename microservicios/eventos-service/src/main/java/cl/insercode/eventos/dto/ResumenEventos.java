package cl.insercode.eventos.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ResumenEventos(
        long total,
        long pendientes,
        @JsonProperty("en_proceso") long enProceso,
        long atendidos,
        int avance) {
}
