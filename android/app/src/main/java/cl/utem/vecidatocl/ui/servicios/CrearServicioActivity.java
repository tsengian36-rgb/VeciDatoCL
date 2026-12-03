package cl.utem.vecidatocl.ui.servicios;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import java.util.List;
import java.util.Locale;

import cl.utem.vecidatocl.databinding.ActivityCrearServicioBinding;
import cl.utem.vecidatocl.ui.servicios.data.DatosDemo;
import cl.utem.vecidatocl.ui.servicios.data.ItemCatalogo;
import cl.utem.vecidatocl.ui.servicios.data.Servicio;
import cl.utem.vecidatocl.ui.servicios.data.ServiciosLocales;
import cl.utem.vecidatocl.ui.servicios.data.ServiciosRepoProvider;
import cl.utem.vecidatocl.ui.servicios.data.ValidadorSolicitud;

/**
 * C1 · Crear solicitud de servicio.
 *
 * CONTRATO CONGELADO (Navegación Android): el botón «Solicitar servicio» del Perfil (Walter)
 * abre esta Activity con dos extras String:
 *   EXTRA_PRESTADOR_ID     -> UUID del prestador
 *   EXTRA_PRESTADOR_NOMBRE -> nombre para mostrar
 * Si se abre sin extras (pruebas del carril 3), usa Prestador B de demo.
 */
public class CrearServicioActivity extends AppCompatActivity {

    /** El valor es igual al nombre: funciona con la constante o con el texto literal. */
    public static final String EXTRA_PRESTADOR_ID = "EXTRA_PRESTADOR_ID";
    public static final String EXTRA_PRESTADOR_NOMBRE = "EXTRA_PRESTADOR_NOMBRE";

    /** Atajo para Walter: startActivity(CrearServicioActivity.crearIntent(this, id, nombre)). */
    public static Intent crearIntent(Context context, String prestadorId, String prestadorNombre) {
        return new Intent(context, CrearServicioActivity.class)
                .putExtra(EXTRA_PRESTADOR_ID, prestadorId)
                .putExtra(EXTRA_PRESTADOR_NOMBRE, prestadorNombre);
    }

    private ActivityCrearServicioBinding b;
    private CrearServicioViewModel vm;
    private String prestadorId;
    private String prestadorNombre;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityCrearServicioBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        setSupportActionBar(b.toolbar);
        b.toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        leerExtras();
        vm = new ViewModelProvider(this).get(CrearServicioViewModel.class);

        configurarFormulario();
        observar();
    }

    private void leerExtras() {
        Intent i = getIntent();
        prestadorId = i.getStringExtra(EXTRA_PRESTADOR_ID);
        prestadorNombre = i.getStringExtra(EXTRA_PRESTADOR_NOMBRE);
        boolean usaDefaults = prestadorId == null || prestadorId.trim().isEmpty();
        if (usaDefaults) {
            prestadorId = DatosDemo.PRESTADOR_POR_DEFECTO_ID;
            prestadorNombre = DatosDemo.PRESTADOR_POR_DEFECTO_NOMBRE;
        }
        if (prestadorNombre == null || prestadorNombre.trim().isEmpty()) prestadorNombre = "Prestador";

        b.txtPrestadorNombre.setText(prestadorNombre);
        b.txtPrestadorInicial.setText(prestadorNombre.substring(0, 1).toUpperCase(Locale.ROOT));
        b.bannerDemo.setVisibility(usaDefaults || ServiciosRepoProvider.esMock() ? View.VISIBLE : View.GONE);
        b.bannerDemo.setText(usaDefaults
                ? "Modo prueba: se abrió sin datos del Perfil, se usa Prestador B de demo."
                : "Modo simulado (USE_MOCK = true): la solicitud no llega al servidor.");
    }

    private void configurarFormulario() {
        b.dropOficio.setOnItemClickListener((parent, view, pos, id) -> {
            vm.oficioSeleccionado = (ItemCatalogo) parent.getItemAtPosition(pos);
            b.layoutOficio.setError(null);
        });
        b.dropSector.setOnItemClickListener((parent, view, pos, id) -> {
            vm.sectorSeleccionado = (ItemCatalogo) parent.getItemAtPosition(pos);
            b.layoutSector.setError(null);
        });
        b.layoutDescripcion.setCounterMaxLength(ValidadorSolicitud.DESCRIPCION_MAX);
        b.inputDescripcion.setOnFocusChangeListener((v, tieneFoco) -> {
            // Valida al salir del campo, no mientras el usuario escribe.
            if (!tieneFoco && texto().length() > 0) {
                b.layoutDescripcion.setError(ValidadorSolicitud.validarDescripcion(texto()));
            }
        });
        b.btnReintentarCatalogos.setOnClickListener(v -> vm.cargarCatalogos());
        b.btnEnviar.setOnClickListener(v -> {
            b.txtErrorEnvio.setVisibility(View.GONE);
            vm.enviar(prestadorId, texto());
        });
    }

    private void observar() {
        vm.getOficios().observe(this, r -> pintarCatalogo(r, b.dropOficio, true));
        vm.getSectores().observe(this, r -> pintarCatalogo(r, b.dropSector, false));

        vm.getValidacion().observe(this, v -> {
            b.layoutOficio.setError(v.errorOficio);
            b.layoutSector.setError(v.errorSector);
            b.layoutDescripcion.setError(v.errorDescripcion);
            if (v.errorPrestador != null) mostrarErrorEnvio(v.errorPrestador);
        });

        vm.getEnvio().observe(this, r -> {
            boolean cargando = r.tipo == Recurso.Tipo.CARGANDO;
            b.progreso.setVisibility(cargando ? View.VISIBLE : View.GONE);
            b.btnEnviar.setEnabled(!cargando);
            b.btnEnviar.setText(cargando ? "Enviando…" : "Enviar solicitud");
            b.dropOficio.setEnabled(!cargando);
            b.dropSector.setEnabled(!cargando);
            b.inputDescripcion.setEnabled(!cargando);

            if (r.tipo == Recurso.Tipo.EXITO) {
                irAlDetalle(r.datos);
            } else if (r.tipo == Recurso.Tipo.ERROR) {
                mostrarErrorEnvio(r.error.mensajeUsuario());
            }
        });
    }

    private void pintarCatalogo(Recurso<List<ItemCatalogo>> r,
                                android.widget.AutoCompleteTextView drop, boolean esOficio) {
        boolean algunoCargando = esCargando(vm.getOficios().getValue()) || esCargando(vm.getSectores().getValue());
        boolean algunError = esError(vm.getOficios().getValue()) || esError(vm.getSectores().getValue());
        b.progresoCatalogos.setVisibility(algunoCargando ? View.VISIBLE : View.GONE);
        b.grupoErrorCatalogos.setVisibility(algunError && !algunoCargando ? View.VISIBLE : View.GONE);
        if (algunError && r.tipo == Recurso.Tipo.ERROR) {
            b.txtErrorCatalogos.setText("No se pudieron cargar oficios y sectores. " + r.error.mensajeUsuario());
        }
        if (r.tipo == Recurso.Tipo.EXITO) {
            drop.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, r.datos));
            // Restaurar la selección guardada en el ViewModel (p. ej. tras rotar).
            ItemCatalogo sel = esOficio ? vm.oficioSeleccionado : vm.sectorSeleccionado;
            if (sel != null) drop.setText(sel.toString(), false);
        }
    }

    private void irAlDetalle(@NonNull Servicio servicio) {
        ServiciosLocales.guardar(this, servicio, prestadorNombre);
        startActivity(DetalleServicioActivity.crearIntent(this, servicio.id, prestadorNombre, true));
        finish(); // "Atrás" desde el detalle vuelve al Perfil, no al formulario ya enviado.
    }

    private void mostrarErrorEnvio(String mensaje) {
        b.txtErrorEnvio.setText(mensaje);
        b.txtErrorEnvio.setVisibility(View.VISIBLE);
    }

    private String texto() {
        return b.inputDescripcion.getText() == null ? "" : b.inputDescripcion.getText().toString();
    }

    private static boolean esCargando(Recurso<?> r) {
        return r != null && r.tipo == Recurso.Tipo.CARGANDO;
    }

    private static boolean esError(Recurso<?> r) {
        return r != null && r.tipo == Recurso.Tipo.ERROR;
    }
}
