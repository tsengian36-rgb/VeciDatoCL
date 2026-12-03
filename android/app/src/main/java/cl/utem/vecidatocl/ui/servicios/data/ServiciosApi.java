package cl.utem.vecidatocl.ui.servicios.data;

import com.google.gson.JsonElement;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;

/**
 * Rutas del contrato congelado que consume el módulo de servicios.
 * El header Authorization: Bearer &lt;jwt&gt; lo agrega un interceptor en {@link ApiServiciosRepo}.
 * (Aceptar/rechazar los ejecuta Prestador B desde Postman/Swagger en la demo, por eso no están aquí.)
 */
public interface ServiciosApi {

    /** Puede venir como arreglo [...] o como {"items": [...]}; el repo acepta ambos. */
    @GET("v1/oficios")
    Call<JsonElement> listarOficios();

    @GET("v1/sectores")
    Call<JsonElement> listarSectores();

    @POST("v1/servicios")
    Call<Servicio> crearServicio(@Header("Idempotency-Key") String idempotencyKey,
                                 @Body CrearServicioRequest body);

    @GET("v1/servicios/{id}")
    Call<Servicio> obtenerServicio(@Path("id") String servicioId);

    /** El cuerpo de la respuesta se ignora: tras cancelar se vuelve a leer el servicio con GET. */
    @POST("v1/servicios/{id}/cancelar")
    Call<JsonElement> cancelarServicio(@Path("id") String servicioId);
}
