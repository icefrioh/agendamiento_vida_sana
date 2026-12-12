package cl.vidasana.model;

public enum EstadoAtencion {

    // Cada valor tiene: id (igual al de la tabla estado_atencion en MySQL), nombre para mostrar en pantalla

    AGENDADA(1, "Agendada"),
    REALIZADA(2, "Realizada"),
    CANCELADA(3, "Cancelada");

    private final int id;
    private final String nombre;

    EstadoAtencion(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    // Convierte el número que viene de la base de datos (id_estado) en el valor del enum.

    public static EstadoAtencion desdeId(int id) {
        for (EstadoAtencion e : values()) {
            if (e.id == id) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado de atención desconocido: " + id);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
