package cl.vidasana.model;

public enum EstadoAtencion {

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
