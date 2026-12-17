package cl.insercode.eventos.repositorio;

import java.util.List;

import cl.insercode.eventos.modelo.Accion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccionRepository extends JpaRepository<Accion, Long> {

    List<Accion> findAllByOrderByCreadoEnDesc();

    List<Accion> findByEventoIdOrderByCreadoEnDesc(Long eventoId);

    void deleteByEventoId(Long eventoId);
}
