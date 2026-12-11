package cl.vidasana.model;

public enum PublicoMedico {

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
