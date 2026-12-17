package cl.insercode.eventos.controlador;

import java.util.List;

import cl.insercode.eventos.dto.EstadoRequest;
import cl.insercode.eventos.dto.EventoRequest;
import cl.insercode.eventos.dto.ResumenEventos;
import cl.insercode.eventos.modelo.Accion;
import cl.insercode.eventos.modelo.Evento;
import cl.insercode.eventos.servicio.EventoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/eventos")
public class EventoController {

    private final EventoService servicio;

    public EventoController(EventoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Evento> listar() {
        return servicio.listar();
    }

    @GetMapping("/resumen")
    public ResumenEventos resumen() {
        return servicio.resumen();
    }

    @GetMapping("/{id}")
    public Evento obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @GetMapping("/{id}/acciones")
    public List<Accion> acciones(@PathVariable Long id) {
        return servicio.accionesDeEvento(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Evento crear(@Valid @RequestBody EventoRequest datos,
                        @RequestHeader(value = "X-Usuario-Email", required = false) String email) {
        return servicio.crear(datos, email);
    }

    @PutMapping("/{id}")
    public Evento actualizar(@PathVariable Long id,
                             @Valid @RequestBody EventoRequest datos,
                             @RequestHeader(value = "X-Usuario-Email", required = false) String email) {
        return servicio.actualizar(id, datos, email);
    }

    @PatchMapping("/{id}/estado")
    public Evento cambiarEstado(@PathVariable Long id,
                                @Valid @RequestBody EstadoRequest datos,
                                @RequestHeader(value = "X-Usuario-Email", required = false) String email) {
        return servicio.cambiarEstado(id, datos.estadoAtencion(), email);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
