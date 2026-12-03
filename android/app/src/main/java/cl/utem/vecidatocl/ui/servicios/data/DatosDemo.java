package cl.utem.vecidatocl.ui.servicios.data;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Datos fijos del modo simulado (USE_MOCK = true), alineados con el seed_demo del backend:
 * 4 oficios, sectores de Puente Alto y las cuentas Cliente A, Prestador B y Tercero C.
 * Los UUID son ficticios: en modo real los IDs vienen siempre de la API y del JWT.
 */
public final class DatosDemo {

    private DatosDemo() {
    }

    public static final String CLIENTE_A_ID = "aaaaaaaa-0000-4000-8000-00000000000a";
    public static final String PRESTADOR_B_ID = "bbbbbbbb-0000-4000-8000-00000000000b";
    public static final String TERCERO_C_ID = "cccccccc-0000-4000-8000-00000000000c";

    public static final String PRESTADOR_B_NOMBRE = "Prestador B (demo)";

    /** Se usan cuando CrearServicioActivity se abre sola, sin los extras del Perfil de Walter. */
    public static final String PRESTADOR_POR_DEFECTO_ID = PRESTADOR_B_ID;
    public static final String PRESTADOR_POR_DEFECTO_NOMBRE = PRESTADOR_B_NOMBRE;

    public static final List<ItemCatalogo> OFICIOS = Collections.unmodifiableList(Arrays.asList(
            new ItemCatalogo("1", "Gasfitería"),
            new ItemCatalogo("2", "Electricidad"),
            new ItemCatalogo("3", "Carpintería"),
            new ItemCatalogo("4", "Pintura")
    ));

    public static final List<ItemCatalogo> SECTORES = Collections.unmodifiableList(Arrays.asList(
            new ItemCatalogo("1", "Puente Alto Centro"),
            new ItemCatalogo("2", "Bajos de Mena"),
            new ItemCatalogo("3", "Casas Viejas"),
            new ItemCatalogo("4", "El Peñón"),
            new ItemCatalogo("5", "Las Vizcachas")
    ));

    public static String nombreDe(List<ItemCatalogo> lista, String id) {
        for (ItemCatalogo i : lista) {
            if (i.id.equals(id)) return i.nombre;
        }
        return null;
    }
}
