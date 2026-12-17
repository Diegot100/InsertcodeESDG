package cl.insercode.eventos.servicio;

import java.util.List;

import cl.insercode.eventos.dto.EventoRequest;
import cl.insercode.eventos.dto.ResumenEventos;
import cl.insercode.eventos.excepcion.RecursoNoEncontradoException;
import cl.insercode.eventos.modelo.Accion;
import cl.insercode.eventos.modelo.EstadoAtencion;
import cl.insercode.eventos.modelo.Evento;
import cl.insercode.eventos.repositorio.AccionRepository;
import cl.insercode.eventos.repositorio.EventoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventoService {

    private final EventoRepository eventos;
    private final AccionRepository acciones;

    public EventoService(EventoRepository eventos, AccionRepository acciones) {
        this.eventos = eventos;
        this.acciones = acciones;
    }

    public List<Evento> listar() {
        return eventos.findAllByOrderByCreadoEnDesc();
    }

    public Evento obtener(Long id) {
        return eventos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El evento " + id + " no existe"));
    }

    @Transactional
    public Evento crear(EventoRequest datos, String email) {
        Evento evento = new Evento();
        aplicar(evento, datos);
        evento.setEstadoAtencion(EstadoAtencion.PENDIENTE);
        Evento guardado = eventos.save(evento);
        registrar(guardado.getId(), email, "Registró el evento");
        return guardado;
    }

    @Transactional
    public Evento actualizar(Long id, EventoRequest datos, String email) {
        Evento evento = obtener(id);
        aplicar(evento, datos);
        Evento guardado = eventos.save(evento);
        registrar(guardado.getId(), email, "Editó los datos del evento");
        return guardado;
    }

    @Transactional
    public Evento cambiarEstado(Long id, EstadoAtencion nuevoEstado, String email) {
        Evento evento = obtener(id);
        evento.setEstadoAtencion(nuevoEstado);
        Evento guardado = eventos.save(evento);
        registrar(guardado.getId(), email, "Cambió el estado a " + nuevoEstado.name());
        return guardado;
    }

    @Transactional
    public void eliminar(Long id) {
        Evento evento = obtener(id);
        acciones.deleteByEventoId(evento.getId());
        eventos.delete(evento);
    }

    public List<Accion> listarAcciones() {
        return acciones.findAllByOrderByCreadoEnDesc();
    }

    public List<Accion> accionesDeEvento(Long id) {
        obtener(id);
        return acciones.findByEventoIdOrderByCreadoEnDesc(id);
    }

    public ResumenEventos resumen() {
        long total = eventos.count();
        long pendientes = eventos.countByEstadoAtencion(EstadoAtencion.PENDIENTE);
        long enProceso = eventos.countByEstadoAtencion(EstadoAtencion.EN_PROCESO);
        long atendidos = eventos.countByEstadoAtencion(EstadoAtencion.ATENDIDO);
        int avance = total == 0 ? 0 : (int) (atendidos * 100 / total);
        return new ResumenEventos(total, pendientes, enProceso, atendidos, avance);
    }

    private void aplicar(Evento evento, EventoRequest datos) {
        evento.setCamaraId(datos.camaraId());
        evento.setUbicacionReferencial(datos.ubicacionReferencial().trim());
        evento.setPrioridad(datos.prioridad());
        evento.setDescripcion(datos.descripcion().trim());
    }

    private void registrar(Long eventoId, String email, String texto) {
        Accion accion = new Accion();
        accion.setEventoId(eventoId);
        accion.setUsuarioEmail(email == null || email.isBlank() ? "desconocido" : email);
        accion.setAccion(texto);
        acciones.save(accion);
    }
}
