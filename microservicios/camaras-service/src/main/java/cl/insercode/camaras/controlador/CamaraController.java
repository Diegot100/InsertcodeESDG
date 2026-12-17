package cl.insercode.camaras.controlador;

import java.util.List;

import cl.insercode.camaras.dto.CamaraRequest;
import cl.insercode.camaras.dto.GrabacionRequest;
import cl.insercode.camaras.modelo.Camara;
import cl.insercode.camaras.servicio.CamaraService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/camaras")
public class CamaraController {

    private final CamaraService servicio;

    public CamaraController(CamaraService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Camara> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Camara obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Camara crear(@Valid @RequestBody CamaraRequest datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    public Camara actualizar(@PathVariable Integer id, @Valid @RequestBody CamaraRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @PatchMapping("/{id}/grabacion")
    public Camara cambiarGrabacion(@PathVariable Integer id, @Valid @RequestBody GrabacionRequest datos) {
        return servicio.cambiarGrabacion(id, datos.grabando());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        servicio.eliminar(id);
    }
}
