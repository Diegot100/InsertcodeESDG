package cl.insercode.camaras.servicio;

import java.util.List;

import cl.insercode.camaras.dto.CamaraRequest;
import cl.insercode.camaras.excepcion.ReglaNegocioException;
import cl.insercode.camaras.excepcion.RecursoNoEncontradoException;
import cl.insercode.camaras.modelo.Camara;
import cl.insercode.camaras.modelo.EstadoCamara;
import cl.insercode.camaras.repositorio.CamaraRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CamaraService {

    private final CamaraRepository camaras;

    public CamaraService(CamaraRepository camaras) {
        this.camaras = camaras;
    }

    public List<Camara> listar() {
        return camaras.findAllByOrderByIdAsc();
    }

    public Camara obtener(Integer id) {
        return camaras.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La cámara " + id + " no existe"));
    }

    @Transactional
    public Camara crear(CamaraRequest datos) {
        Camara camara = new Camara();
        aplicar(camara, datos);
        return camaras.save(camara);
    }

    @Transactional
    public Camara actualizar(Integer id, CamaraRequest datos) {
        Camara camara = obtener(id);
        aplicar(camara, datos);
        return camaras.save(camara);
    }

    @Transactional
    public Camara cambiarGrabacion(Integer id, boolean grabando) {
        Camara camara = obtener(id);
        if (grabando && camara.getEstado() != EstadoCamara.EN_LINEA) {
            throw new ReglaNegocioException("Solo una cámara en línea puede grabar");
        }
        camara.setGrabando(grabando);
        return camaras.save(camara);
    }

    @Transactional
    public void eliminar(Integer id) {
        camaras.delete(obtener(id));
    }

    private void aplicar(Camara camara, CamaraRequest datos) {
        if (datos.grabando() && datos.estado() != EstadoCamara.EN_LINEA) {
            throw new ReglaNegocioException("Solo una cámara en línea puede grabar");
        }
        camara.setNombre(datos.nombre().trim());
        camara.setZona(datos.zona().trim());
        camara.setEstado(datos.estado());
        camara.setGrabando(datos.grabando());
    }
}
