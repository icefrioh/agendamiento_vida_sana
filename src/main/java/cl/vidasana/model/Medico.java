package cl.vidasana.model;

// Médico de la clínica. Su público indica si atiende adultos, pediatría o ambos.
// Si se intenta agendar una atención que no corresponde a su público, Atencion lo rechaza con un error.


public class Medico {

    private int id;
    private String nombre;
    private String especialidad;
    private PublicoMedico publico;

    public Medico(String nombre, String especialidad, PublicoMedico publico) {
        setNombre(nombre);
        setEspecialidad(especialidad);
        setPublico(publico);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del médico no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        if (especialidad == null || especialidad.isBlank()) {
            throw new IllegalArgumentException("La especialidad no puede estar vacía.");
        }
        this.especialidad = especialidad.trim();
    }

    public PublicoMedico getPublico() {
        return publico;
    }

    public void setPublico(PublicoMedico publico) {
        if (publico == null) {
            throw new IllegalArgumentException("Debe indicar a qué público atiende el médico.");
        }
        this.publico = publico;
    }

    // Indica si el médico puede atender pacientes pediátricos (público PEDIATRIA o AMBOS).
    // Lo usa Atencion para validar que el médico corresponda al tipo de atención.

    public boolean atiendePediatria() {
        return publico == PublicoMedico.PEDIATRIA || publico == PublicoMedico.AMBOS;
    }

    // Indica si el médico puede atender pacientes adultos (público ADULTOS o AMBOS).

    public boolean atiendeAdultos() {
        return publico == PublicoMedico.ADULTOS || publico == PublicoMedico.AMBOS;
    }

    @Override
    public String toString() {
        return nombre + " - " + especialidad;
    }
}
