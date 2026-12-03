package cl.utem.vecidatocl.ui.servicios;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;
import java.util.UUID;

import cl.utem.vecidatocl.ui.servicios.data.ApiError;
import cl.utem.vecidatocl.ui.servicios.data.CrearServicioRequest;
import cl.utem.vecidatocl.ui.servicios.data.ItemCatalogo;
import cl.utem.vecidatocl.ui.servicios.data.ResultCallback;
import cl.utem.vecidatocl.ui.servicios.data.Servicio;
import cl.utem.vecidatocl.ui.servicios.data.ServiciosRepoProvider;
import cl.utem.vecidatocl.ui.servicios.data.ServiciosRepository;
import cl.utem.vecidatocl.ui.servicios.data.ValidadorSolicitud;

/**
 * Lógica de la pantalla "Crear solicitud". Sobrevive a la rotación, así que los catálogos
 * no se vuelven a pedir y un envío en curso no se pierde ni se duplica.
 */
public class CrearServicioViewModel extends AndroidViewModel {

    private final ServiciosRepository repo;

    private final MutableLiveData<Recurso<List<ItemCatalogo>>> oficios = new MutableLiveData<>();
    private final MutableLiveData<Recurso<List<ItemCatalogo>>> sectores = new MutableLiveData<>();
    private final MutableLiveData<Recurso<Servicio>> envio = new MutableLiveData<>();
    private final MutableLiveData<ValidadorSolicitud.Resultado> validacion = new MutableLiveData<>();

    /** Selecciones actuales (el texto del desplegable se restaura solo; el objeto no). */
    ItemCatalogo oficioSeleccionado;
    ItemCatalogo sectorSeleccionado;

    /**
     * Misma clave mientras se reintenta un envío que pudo llegar al servidor (corte de red o 5xx):
     * así el backend no crea dos servicios. Se renueva tras un error definitivo (4xx).
     */
    private String idempotencyKey;

    public CrearServicioViewModel(@NonNull Application app) {
        super(app);
        repo = ServiciosRepoProvider.get(app);
        cargarCatalogos();
    }

    public LiveData<Recurso<List<ItemCatalogo>>> getOficios() {
        return oficios;
    }

    public LiveData<Recurso<List<ItemCatalogo>>> getSectores() {
        return sectores;
    }

    public LiveData<Recurso<Servicio>> getEnvio() {
        return envio;
    }

    public LiveData<ValidadorSolicitud.Resultado> getValidacion() {
        return validacion;
    }

    public void cargarCatalogos() {
        if (!esExito(oficios.getValue())) {
            oficios.setValue(Recurso.cargando());
            repo.listarOficios(callbackLista(oficios));
        }
        if (!esExito(sectores.getValue())) {
            sectores.setValue(Recurso.cargando());
            repo.listarSectores(callbackLista(sectores));
        }
    }

    /** Valida y, si todo está bien, envía POST /v1/servicios. */
    public void enviar(String prestadorId, String descripcion) {
        Recurso<Servicio> actual = envio.getValue();
        if (actual != null && actual.tipo == Recurso.Tipo.CARGANDO) return; // evita doble toque

        String oficioId = oficioSeleccionado != null ? oficioSeleccionado.id : null;
        String sectorId = sectorSeleccionado != null ? sectorSeleccionado.id : null;
        ValidadorSolicitud.Resultado v = ValidadorSolicitud.validar(prestadorId, oficioId, sectorId, descripcion);
        validacion.setValue(v);
        if (!v.esValido()) return;

        if (idempotencyKey == null) idempotencyKey = UUID.randomUUID().toString();
        CrearServicioRequest req = new CrearServicioRequest(
                prestadorId, oficioId, sectorId, ValidadorSolicitud.normalizar(descripcion));

        envio.setValue(Recurso.cargando());
        repo.crearServicio(req, idempotencyKey, new ResultCallback<Servicio>() {
            @Override
            public void onExito(Servicio servicio) {
                idempotencyKey = null;
                envio.setValue(Recurso.exito(servicio));
            }

            @Override
            public void onError(ApiError error) {
                boolean pudoLlegar = error.status == ApiError.SIN_RED || error.status >= 500;
                if (!pudoLlegar) idempotencyKey = null;
                envio.setValue(Recurso.error(error));
            }
        });
    }

    private static ResultCallback<List<ItemCatalogo>> callbackLista(MutableLiveData<Recurso<List<ItemCatalogo>>> destino) {
        return new ResultCallback<List<ItemCatalogo>>() {
            @Override
            public void onExito(List<ItemCatalogo> lista) {
                destino.setValue(Recurso.exito(lista));
            }

            @Override
            public void onError(ApiError error) {
                destino.setValue(Recurso.error(error));
            }
        };
    }

    private static boolean esExito(Recurso<?> r) {
        return r != null && r.tipo == Recurso.Tipo.EXITO;
    }
}
