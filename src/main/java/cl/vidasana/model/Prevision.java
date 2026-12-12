package cl.vidasana.model;
/**
 * Enum con las previsiones de salud que puede tener un paciente.
 * Solo acepta Fonasa, Isapre o Particular: si se escribe un valor que no
 * está en la lista, el programa no compila, así se evitan errores de tipeo.
 */
public enum Prevision {

    // Cada valor tiene: id (igual al de la tabla prevision en MySQL), nombre para mostrar en pantalla
    // y descuento (0.20 = 20%). Solo Fonasa tiene descuento.

    FONASA(1, "Fonasa", 0.20),
    ISAPRE(2, "Isapre", 0.0),
    PARTICULAR(3, "Particular", 0.0);

    private final int id;
    private final String nombre;
    private final double descuento;

    Prevision(int id, String nombre, double descuento) {
        this.id = id;
        this.nombre = nombre;
        this.descuento = descuento;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public double getDescuento() {
        return descuento;
    }

    // Convierte el número que viene de la base de datos (id_prevision) en el valor del enum.

    public static Prevision desdeId(int id) {
        for (Prevision p : values()) {
            if (p.id == id) {
                return p;
            }
        }
        throw new IllegalArgumentException("Previsión desconocida: " + id);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
