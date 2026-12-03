package cl.utem.vecidatocl.ui.servicios.data;

import com.google.gson.annotations.SerializedName;

/** Elemento de GET /v1/oficios o GET /v1/sectores: solo id + nombre. */
public class ItemCatalogo {

    @SerializedName("id")
    public String id;

    @SerializedName(value = "nombre", alternate = {"name", "descripcion"})
    public String nombre;

    public ItemCatalogo() {
    }

    public ItemCatalogo(String id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    /** El desplegable (AutoCompleteTextView) muestra este texto. */
    @Override
    public String toString() {
        return nombre != null ? nombre : String.valueOf(id);
    }
}
