package cl.insercode.camaras.repositorio;

import java.util.List;

import cl.insercode.camaras.modelo.Camara;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CamaraRepository extends JpaRepository<Camara, Integer> {

    List<Camara> findAllByOrderByIdAsc();
}
