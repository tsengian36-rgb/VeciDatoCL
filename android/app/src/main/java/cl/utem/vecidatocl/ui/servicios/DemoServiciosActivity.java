package cl.utem.vecidatocl.ui.servicios;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import cl.utem.vecidatocl.BuildConfig;
import cl.utem.vecidatocl.databinding.ActivityDemoServiciosBinding;
import cl.utem.vecidatocl.ui.servicios.data.DatosDemo;
import cl.utem.vecidatocl.ui.servicios.data.JwtUtil;
import cl.utem.vecidatocl.ui.servicios.data.ServiciosLocales;
import cl.utem.vecidatocl.ui.servicios.data.ServiciosRepoProvider;
import cl.utem.vecidatocl.ui.servicios.data.SesionServicios;

/**
 * Laboratorio del Carril 3: permite ejecutar y probar ui/servicios/ SOLO, sin el Login ni el
 * Perfil de Walter. En el APK final no es la pantalla de inicio (lo es el Login); queda como
 * herramienta de prueba y se puede quitar del Manifest si se desea.
 */
public class DemoServiciosActivity extends AppCompatActivity {

    private ActivityDemoServiciosBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityDemoServiciosBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setSupportActionBar(b.toolbar);

        boolean mock = ServiciosRepoProvider.esMock();
        b.txtModo.setText(mock
                ? "Modo SIMULADO (USE_MOCK = true): datos locales, sin servidor."
                : "Modo REAL (USE_MOCK = false): " + BuildConfig.API_BASE_URL);
        b.cardTokenManual.setVisibility(mock ? View.GONE : View.VISIBLE);
        b.inputPrestadorId.setText(DatosDemo.PRESTADOR_B_ID);

        b.btnGuardarToken.setOnClickListener(v -> {
            String token = texto(b.inputToken);
            if (JwtUtil.extraerSub(token) == null) {
                Toast.makeText(this, "Eso no parece un JWT válido.", Toast.LENGTH_SHORT).show();
                return;
            }
            SesionServicios.guardarTokenManual(this, token);
            Toast.makeText(this, "Token guardado. Actor: " + JwtUtil.extraerSub(token), Toast.LENGTH_LONG).show();
        });

        // Flujo normal: igual a lo que hará el botón «Solicitar servicio» del Perfil.
        b.btnSolicitarB.setOnClickListener(v -> {
            String id = texto(b.inputPrestadorId);
            startActivity(CrearServicioActivity.crearIntent(this,
                    id.isEmpty() ? DatosDemo.PRESTADOR_B_ID : id, DatosDemo.PRESTADOR_B_NOMBRE));
        });

        // Sin extras: comprueba los valores por defecto del contrato.
        b.btnSinExtras.setOnClickListener(v -> startActivity(new Intent(this, CrearServicioActivity.class)));

        // E03 desde la app: el cliente se solicita a sí mismo -> 409 PARTES_IGUALES.
        b.btnProbarE03.setOnClickListener(v -> {
            String yo = mock ? DatosDemo.CLIENTE_A_ID : JwtUtil.extraerSub(SesionServicios.obtenerToken(this));
            if (yo == null) {
                Toast.makeText(this, "Primero guarda un token (modo real).", Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(CrearServicioActivity.crearIntent(this, yo, "Yo mismo (prueba E03)"));
        });

        b.btnMisServicios.setOnClickListener(v -> startActivity(new Intent(this, MisServiciosActivity.class)));
        b.btnBorrarLocales.setOnClickListener(v -> {
            ServiciosLocales.borrarTodo(this);
            Toast.makeText(this, "Lista local de «Mis servicios» vaciada.", Toast.LENGTH_SHORT).show();
        });
    }

    private static String texto(android.widget.EditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }
}
