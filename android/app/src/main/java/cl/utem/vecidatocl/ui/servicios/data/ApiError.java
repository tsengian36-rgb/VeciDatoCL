package cl.utem.vecidatocl.ui.servicios.data;

/**
 * Error normalizado que llega a la UI, venga de la API real, del mock o de la red.
 * status = código HTTP (0 si no hubo respuesta), codigo = código de negocio (p. ej. PARTES_IGUALES).
 */
public class ApiError {

    public static final int SIN_RED = 0;

    // Códigos de negocio del catálogo de errores (contrato con el backend).
    public static final String NO_AUTENTICADO = "NO_AUTENTICADO";
    public static final String PROHIBIDO = "PROHIBIDO";
    public static final String NO_ENCONTRADO = "NO_ENCONTRADO";
    public static final String PARTES_IGUALES = "PARTES_IGUALES";
    public static final String ESTADO_INVALIDO = "ESTADO_INVALIDO";
    public static final String VALIDACION = "VALIDACION";
    public static final String RED = "RED";
    public static final String DESCONOCIDO = "DESCONOCIDO";

    public final int status;
    public final String codigo;
    /** Mensaje técnico (del servidor o de la excepción); útil para el log, no siempre para el usuario. */
    public final String detalle;

    public ApiError(int status, String codigo, String detalle) {
        this.status = status;
        this.codigo = codigo != null ? codigo : DESCONOCIDO;
        this.detalle = detalle;
    }

    /** Mensaje en español, claro para el usuario final, según status y código. */
    public String mensajeUsuario() {
        if (PARTES_IGUALES.equals(codigo)) {
            return "No puedes solicitarte un servicio a ti mismo.";
        }
        switch (status) {
            case SIN_RED:
                return "No hay conexión con el servidor. Revisa que la API esté corriendo en 10.0.2.2:8000.";
            case 401:
                return "Tu sesión expiró o no es válida. Vuelve a iniciar sesión.";
            case 403:
                return "No tienes permiso para realizar esta acción.";
            case 404:
                return "El servicio no existe o ya no está disponible.";
            case 409:
                return "El servicio cambió de estado y la acción ya no es posible. Actualiza para ver su estado.";
            case 422:
                return "Hay datos inválidos en la solicitud" + (detalle != null && !detalle.isEmpty() ? ": " + detalle : ".");
            default:
                if (status >= 500) return "El servidor tuvo un problema. Intenta nuevamente en unos segundos.";
                return "Ocurrió un error inesperado (" + status + ").";
        }
    }

    @Override
    public String toString() {
        return "ApiError{" + status + ", " + codigo + ", " + detalle + "}";
    }
}
