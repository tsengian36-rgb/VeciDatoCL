package cl.utem.vecidatocl.ui.servicios.data;

import java.util.List;

/**
 * Contrato único que usan las pantallas de ui/servicios/.
 * Dos implementaciones: {@link MockServiciosRepo} (USE_MOCK = true) y {@link ApiServiciosRepo} (API real).
 * Las Activities nunca saben cuál de las dos están usando.
 */
public interface ServiciosRepository {

    void listarOficios(ResultCallback<List<ItemCatalogo>> cb);

    void listarSectores(ResultCallback<List<ItemCatalogo>> cb);

    /**
     * POST /v1/servicios.
     * @param idempotencyKey UUID generado una vez por intento de envío: si el usuario reintenta
     *                       tras un corte de red, el backend no crea un servicio duplicado.
     */
    void crearServicio(CrearServicioRequest req, String idempotencyKey, ResultCallback<Servicio> cb);

    /** GET /v1/servicios/{id}. */
    void obtenerServicio(String servicioId, ResultCallback<Servicio> cb);

    /** POST /v1/servicios/{id}/cancelar (solo el cliente, solo si está "solicitado"). */
    void cancelarServicio(String servicioId, ResultCallback<Servicio> cb);
}
