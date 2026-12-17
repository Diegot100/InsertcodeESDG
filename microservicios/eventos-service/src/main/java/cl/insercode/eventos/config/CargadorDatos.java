package cl.insercode.eventos.config;

import java.util.List;

import cl.insercode.eventos.modelo.EstadoAtencion;
import cl.insercode.eventos.modelo.Evento;
import cl.insercode.eventos.modelo.Prioridad;
import cl.insercode.eventos.repositorio.EventoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class CargadorDatos implements CommandLineRunner {

    private final EventoRepository eventos;

    public CargadorDatos(EventoRepository eventos) {
        this.eventos = eventos;
    }

    @Override
    public void run(String... args) {
        if (eventos.count() > 0) {
            return;
        }
        eventos.saveAll(List.of(
                nuevo(1, "Acceso principal", Prioridad.ALTA, EstadoAtencion.PENDIENTE,
                        "Movimiento detectado fuera de horario"),
                nuevo(2, "Estacionamiento norte", Prioridad.MEDIA, EstadoAtencion.EN_PROCESO,
                        "Vehículo detenido por más de 30 minutos"),
                nuevo(3, "Bodega central", Prioridad.ALTA, EstadoAtencion.PENDIENTE,
                        "Puerta lateral abierta"),
                nuevo(4, "Pasillo sur", Prioridad.BAJA, EstadoAtencion.ATENDIDO,
                        "Luminaria con falla reportada"),
                nuevo(1, "Acceso principal", Prioridad.MEDIA, EstadoAtencion.ATENDIDO,
                        "Visita sin registro en recepción")));
    }

    private Evento nuevo(int camaraId, String ubicacion, Prioridad prioridad,
                         EstadoAtencion estado, String descripcion) {
        Evento evento = new Evento();
        evento.setCamaraId(camaraId);
        evento.setUbicacionReferencial(ubicacion);
        evento.setPrioridad(prioridad);
        evento.setEstadoAtencion(estado);
        evento.setDescripcion(descripcion);
        return evento;
    }
}
