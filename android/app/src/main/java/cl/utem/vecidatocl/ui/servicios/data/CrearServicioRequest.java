package cl.utem.vecidatocl.ui.servicios.data;

import com.google.gson.annotations.SerializedName;

/**
 * Cuerpo de POST /v1/servicios.
 *
 * IMPORTANTE (caso E02): NO se envía cliente_id. El backend toma siempre el actor
 * desde el JWT (header Authorization), así que el cliente nunca "dice" quién es.
 */
public class CrearServicioRequest {

    @SerializedName("prestador_id")
    public final String prestadorId;

    @SerializedName("oficio_id")
    public final String oficioId;

    @SerializedName("sector_id")
    public final String sectorId;

    @SerializedName("descripcion")
    public final String descripcion;

    public CrearServicioRequest(String prestadorId, String oficioId, String sectorId, String descripcion) {
        this.prestadorId = prestadorId;
        this.oficioId = oficioId;
        this.sectorId = sectorId;
        this.descripcion = descripcion;
    }
}
