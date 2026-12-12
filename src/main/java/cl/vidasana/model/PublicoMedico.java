package cl.vidasana.model;

public enum PublicoMedico {

    // Cada valor tiene: id (igual al de la tabla publico_medico en MySQL), nombre para mostrar en pantalla

    ADULTOS(1, "Adultos"),
    PEDIATRIA(2, "Pediatría"),
    AMBOS(3, "Ambos");

    private final int id;
    private final String nombre;

    PublicoMedico(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    // Convierte el número que viene de la base de datos (id_publico) en el valor del enum.

    public static PublicoMedico desdeId(int id) {
        for (PublicoMedico p : values()) {
            if (p.id == id) {
                return p;
            }
        }
        throw new IllegalArgumentException("Público de médico desconocido: " + id);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
