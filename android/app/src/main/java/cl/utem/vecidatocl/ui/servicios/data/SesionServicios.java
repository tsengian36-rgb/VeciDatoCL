package cl.utem.vecidatocl.ui.servicios.data;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Punto ÚNICO donde el módulo de servicios lee la sesión creada por el Login (carril de Walter).
 *
 * Acuerdo para el ensamble del 10 dic.: el Login guarda el access_token de Supabase en
 * SharedPreferences "vecidato_sesion", clave "access_token". Si Walter usa otro nombre,
 * basta con cambiar las dos constantes de abajo (o delegar en su SessionManager) y nada más.
 */
public final class SesionServicios {

    public static final String PREFS = "vecidato_sesion";
    public static final String CLAVE_TOKEN = "access_token";

    private SesionServicios() {
    }

    /** JWT del usuario actual o null si no hay sesión. */
    public static String obtenerToken(Context context) {
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String token = prefs.getString(CLAVE_TOKEN, null);
        return (token == null || token.trim().isEmpty()) ? null : token.trim();
    }

    /**
     * Solo para pruebas en modo real SIN la pantalla de Login: permite pegar un token
     * obtenido desde Postman (request "Login Cliente A") en la pantalla de laboratorio.
     */
    public static void guardarTokenManual(Context context, String token) {
        context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(CLAVE_TOKEN, token == null ? null : token.trim())
                .apply();
    }
}
