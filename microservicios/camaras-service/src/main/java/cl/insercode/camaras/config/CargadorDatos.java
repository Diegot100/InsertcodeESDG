package cl.insercode.camaras.config;

import java.util.List;

import cl.insercode.camaras.modelo.Camara;
import cl.insercode.camaras.modelo.EstadoCamara;
import cl.insercode.camaras.repositorio.CamaraRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class CargadorDatos implements CommandLineRunner {

    private final CamaraRepository camaras;

    public CargadorDatos(CamaraRepository camaras) {
        this.camaras = camaras;
    }

    @Override
    public void run(String... args) {
        if (camaras.count() > 0) {
            return;
        }
        camaras.saveAll(List.of(
                nueva("CAM-01", "Acceso principal", EstadoCamara.EN_LINEA, true),
                nueva("CAM-02", "Estacionamiento norte", EstadoCamara.EN_LINEA, false),
                nueva("CAM-03", "Bodega central", EstadoCamara.SIN_CONEXION, false),
                nueva("CAM-04", "Pasillo sur", EstadoCamara.MANTENCION, false)));
    }

    private Camara nueva(String nombre, String zona, EstadoCamara estado, boolean grabando) {
        Camara camara = new Camara();
        camara.setNombre(nombre);
        camara.setZona(zona);
        camara.setEstado(estado);
        camara.setGrabando(grabando);
        return camara;
    }
}
