package cl.utem.vecidatocl.ui.servicios.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Convierte el cuerpo de una respuesta de error en un {@link ApiError}.
 *
 * Tolera los formatos habituales de FastAPI y de un catálogo propio:
 *   {"codigo": "PARTES_IGUALES", "mensaje": "..."}
 *   {"error": {"codigo": "...", "mensaje": "..."}}
 *   {"detail": "texto"}                         (HTTPException simple)
 *   {"detail": {"codigo": "...", "mensaje": "..."}}
 *   {"detail": [{"loc": [...], "msg": "..."}]}  (422 de validación de Pydantic)
 */
public final class ApiErrorParser {

    private ApiErrorParser() {
    }

    public static ApiError parsear(int status, String cuerpo) {
        String codigo = codigoPorDefecto(status);
        String detalle = null;
        try {
            if (cuerpo != null && !cuerpo.trim().isEmpty()) {
                JsonElement raiz = JsonParser.parseString(cuerpo);
                if (raiz.isJsonObject()) {
                    JsonObject obj = raiz.getAsJsonObject();
                    JsonObject fuente = obj;
                    if (obj.has("error") && obj.get("error").isJsonObject()) {
                        fuente = obj.getAsJsonObject("error");
                    } else if (obj.has("detail")) {
                        JsonElement d = obj.get("detail");
                        if (d.isJsonObject()) {
                            fuente = d.getAsJsonObject();
                        } else if (d.isJsonArray()) {
                            detalle = unirMensajesValidacion(d.getAsJsonArray());
                        } else if (d.isJsonPrimitive()) {
                            detalle = d.getAsString();
                        }
                    }
                    String c = texto(fuente, "codigo", "code", "error");
                    if (c != null) codigo = c;
                    String m = texto(fuente, "mensaje", "message", "msg");
                    if (m != null) detalle = m;
                } else if (raiz.isJsonPrimitive()) {
                    detalle = raiz.getAsString();
                }
            }
        } catch (RuntimeException e) {
            // Cuerpo no JSON (p. ej. HTML de un proxy): se guarda tal cual, recortado.
            detalle = cuerpo.length() > 200 ? cuerpo.substring(0, 200) : cuerpo;
        }
        return new ApiError(status, codigo, detalle);
    }

    static String codigoPorDefecto(int status) {
        switch (status) {
            case 401: return ApiError.NO_AUTENTICADO;
            case 403: return ApiError.PROHIBIDO;
            case 404: return ApiError.NO_ENCONTRADO;
            case 409: return ApiError.ESTADO_INVALIDO;
            case 422: return ApiError.VALIDACION;
            default:  return ApiError.DESCONOCIDO;
        }
    }

    private static String texto(JsonObject o, String... claves) {
        for (String k : claves) {
            if (o.has(k) && o.get(k).isJsonPrimitive()) {
                return o.get(k).getAsString();
            }
        }
        return null;
    }

    private static String unirMensajesValidacion(JsonArray errores) {
        StringBuilder sb = new StringBuilder();
        for (JsonElement e : errores) {
            if (!e.isJsonObject()) continue;
            JsonObject o = e.getAsJsonObject();
            String campo = null;
            if (o.has("loc") && o.get("loc").isJsonArray()) {
                JsonArray loc = o.getAsJsonArray("loc");
                if (loc.size() > 0) campo = loc.get(loc.size() - 1).getAsString();
            }
            String msg = o.has("msg") ? o.get("msg").getAsString() : "inválido";
            if (sb.length() > 0) sb.append("; ");
            sb.append(campo != null ? campo + ": " + msg : msg);
        }
        return sb.toString();
    }
}
