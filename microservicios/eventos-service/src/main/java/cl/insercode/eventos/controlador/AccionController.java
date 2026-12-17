package cl.insercode.eventos.controlador;

import java.util.List;

import cl.insercode.eventos.modelo.Accion;
import cl.insercode.eventos.servicio.EventoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/acciones")
public class AccionController {

    private final EventoService servicio;

    public AccionController(EventoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Accion> listar() {
        return servicio.listarAcciones();
    }
}
