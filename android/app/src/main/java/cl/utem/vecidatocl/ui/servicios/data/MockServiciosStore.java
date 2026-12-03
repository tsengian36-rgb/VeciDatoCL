package cl.utem.vecidatocl.ui.servicios.data;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * "Backend de bolsillo" en memoria que imita las reglas de la API real (Tabla B2):
 *  - 401 si no hay actor (sin token).
 *  - 422 si los datos no cumplen el formulario.
 *  - 409 PARTES_IGUALES si el cliente se solicita a sí mismo (E03).
 *  - 403 PROHIBIDO si un tercero lee o modifica un servicio ajeno (E06).
 *  - 409 ESTADO_INVALIDO si se intenta una transición desde un estado que no es "solicitado".
 *  - Idempotency-Key: repetir la misma clave devuelve el mismo servicio (no duplica).
 *
 * Es Java puro (sin Android) para poder probarlo con JUnit en el PC.
 */
public class MockServiciosStore {

    private final Clock reloj;
    private final Map<String, Servicio> servicios = new LinkedHashMap<>();
    private final Map<String, String> idempotencia = new HashMap<>();

    public MockServiciosStore() {
        this(Clock.systemUTC());
    }

    /** Constructor para pruebas: permite fijar la hora. */
    public MockServiciosStore(Clock reloj) {
        this.reloj = reloj;
    }

    public synchronized Servicio crear(String actorId, CrearServicioRequest req, String idempotencyKey) {
        exigirActor(actorId);
        if (idempotencyKey != null && idempotencia.containsKey(idempotencyKey)) {
            return servicios.get(idempotencia.get(idempotencyKey)).copia();
        }
        ValidadorSolicitud.Resultado v = ValidadorSolicitud.validar(
                req.prestadorId, req.oficioId, req.sectorId, req.descripcion);
        if (!v.esValido()) {
            throw new MockApiException(422, ApiError.VALIDACION, v.primerError());
        }
        String oficio = DatosDemo.nombreDe(DatosDemo.OFICIOS, req.oficioId);
        String sector = DatosDemo.nombreDe(DatosDemo.SECTORES, req.sectorId);
        if (oficio == null || sector == null) {
            throw new MockApiException(422, ApiError.VALIDACION, "Oficio o sector inexistente.");
        }
        if (actorId.equals(req.prestadorId)) {
            throw new MockApiException(409, ApiError.PARTES_IGUALES,
                    "El cliente y el prestador no pueden ser la misma persona.");
        }

        Servicio s = new Servicio();
        s.id = UUID.randomUUID().toString();
        s.estado = EstadoServicio.SOLICITADO.valorApi;
        s.clienteId = actorId; // E02: el actor sale de la sesión, nunca del cuerpo.
        s.prestadorId = req.prestadorId;
        s.prestadorNombre = DatosDemo.PRESTADOR_B_ID.equals(req.prestadorId) ? DatosDemo.PRESTADOR_B_NOMBRE : null;
        s.oficioId = req.oficioId;
        s.oficioNombre = oficio;
        s.sectorId = req.sectorId;
        s.sectorNombre = sector;
        s.descripcion = ValidadorSolicitud.normalizar(req.descripcion);
        s.creadoEn = ahoraUtc();
        s.actualizadoEn = s.creadoEn;

        servicios.put(s.id, s);
        if (idempotencyKey != null) idempotencia.put(idempotencyKey, s.id);
        return s.copia();
    }

    public synchronized Servicio obtener(String actorId, String servicioId) {
        exigirActor(actorId);
        Servicio s = buscar(servicioId);
        if (!actorId.equals(s.clienteId) && !actorId.equals(s.prestadorId)) {
            throw prohibido();
        }
        return s.copia();
    }

    public synchronized Servicio aceptar(String actorId, String servicioId) {
        return transicionPrestador(actorId, servicioId, EstadoServicio.ACEPTADO);
    }

    public synchronized Servicio rechazar(String actorId, String servicioId) {
        return transicionPrestador(actorId, servicioId, EstadoServicio.RECHAZADO);
    }

    public synchronized Servicio cancelar(String actorId, String servicioId) {
        exigirActor(actorId);
        Servicio s = buscar(servicioId);
        if (!actorId.equals(s.clienteId)) throw prohibido();
        return cambiarEstado(s, EstadoServicio.CANCELADO);
    }

    /** Prestador del servicio (para simular su aceptación en modo demo, sea cual sea su id). */
    public synchronized String prestadorDe(String servicioId) {
        return buscar(servicioId).prestadorId;
    }

    public synchronized int cantidad() {
        return servicios.size();
    }

    // ----------------------------------------------------------------------------------------

    private Servicio transicionPrestador(String actorId, String servicioId, EstadoServicio destino) {
        exigirActor(actorId);
        Servicio s = buscar(servicioId);
        if (!actorId.equals(s.prestadorId)) throw prohibido();
        return cambiarEstado(s, destino);
    }

    private Servicio cambiarEstado(Servicio s, EstadoServicio destino) {
        if (s.getEstado() != EstadoServicio.SOLICITADO) {
            throw new MockApiException(409, ApiError.ESTADO_INVALIDO,
                    "No se puede pasar de '" + s.estado + "' a '" + destino.valorApi + "'.");
        }
        s.estado = destino.valorApi;
        s.actualizadoEn = ahoraUtc();
        return s.copia();
    }

    private Servicio buscar(String servicioId) {
        Servicio s = servicioId == null ? null : servicios.get(servicioId);
        if (s == null) {
            throw new MockApiException(404, ApiError.NO_ENCONTRADO, "Servicio no encontrado.");
        }
        return s;
    }

    private static void exigirActor(String actorId) {
        if (actorId == null || actorId.isEmpty()) {
            throw new MockApiException(401, ApiError.NO_AUTENTICADO, "Falta el token.");
        }
    }

    private static MockApiException prohibido() {
        return new MockApiException(403, ApiError.PROHIBIDO, "El actor no participa en este servicio.");
    }

    /** Igual que el servidor: hora UTC en ISO-8601 (ej. 2026-12-14T15:04:05Z). */
    private String ahoraUtc() {
        return Instant.now(reloj).truncatedTo(ChronoUnit.SECONDS).toString();
    }
}
