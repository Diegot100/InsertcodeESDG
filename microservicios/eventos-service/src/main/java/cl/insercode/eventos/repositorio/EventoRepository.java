package cl.insercode.eventos.repositorio;

import java.util.List;

import cl.insercode.eventos.modelo.EstadoAtencion;
import cl.insercode.eventos.modelo.Evento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    List<Evento> findAllByOrderByCreadoEnDesc();

    long countByEstadoAtencion(EstadoAtencion estadoAtencion);
}
