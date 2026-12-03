package cl.utem.vecidatocl.ui.servicios.data;

import com.google.gson.annotations.SerializedName;

/**
 * DTO de un servicio tal como lo devuelve la API (Tabla B4):
 * POST /v1/servicios, GET /v1/servicios/{id}, POST /v1/servicios/{id}/aceptar|rechazar|cancelar.
 *
 * Los nombres "alternate" hacen que el DTO tolere pequeñas diferencias de nombres en el JSON
 * (p. ej. created_at vs creado_en) sin tener que tocar código el día del ensamble.
 */
public class Servicio {

    @SerializedName("id")
    public String id;

    @SerializedName("estado")
    public String estado;

    @SerializedName(value = "cliente_id", alternate = {"clienteId"})
    public String clienteId;

    @SerializedName(value = "prestador_id", alternate = {"prestadorId"})
    public String prestadorId;

    @SerializedName(value = "prestador_nombre", alternate = {"nombre_prestador", "prestadorNombre"})
    public String prestadorNombre;

    @SerializedName(value = "oficio_id", alternate = {"oficioId"})
    public String oficioId;

    @SerializedName(value = "oficio_nombre", alternate = {"oficio"})
    public String oficioNombre;

    @SerializedName(value = "sector_id", alternate = {"sectorId"})
    public String sectorId;

    @SerializedName(value = "sector_nombre", alternate = {"sector"})
    public String sectorNombre;

    @SerializedName("descripcion")
    public String descripcion;

    /** Fecha de creación en UTC, ISO-8601, asignada por el SERVIDOR (no por el teléfono). */
    @SerializedName(value = "creado_en", alternate = {"created_at", "fecha_creacion"})
    public String creadoEn;

    @SerializedName(value = "actualizado_en", alternate = {"updated_at", "fecha_actualizacion"})
    public String actualizadoEn;

    public EstadoServicio getEstado() {
        return EstadoServicio.desdeApi(estado);
    }

    /** Copia defensiva: el repositorio simulado nunca entrega su objeto interno a la UI. */
    public Servicio copia() {
        Servicio s = new Servicio();
        s.id = id;
        s.estado = estado;
        s.clienteId = clienteId;
        s.prestadorId = prestadorId;
        s.prestadorNombre = prestadorNombre;
        s.oficioId = oficioId;
        s.oficioNombre = oficioNombre;
        s.sectorId = sectorId;
        s.sectorNombre = sectorNombre;
        s.descripcion = descripcion;
        s.creadoEn = creadoEn;
        s.actualizadoEn = actualizadoEn;
        return s;
    }
}
