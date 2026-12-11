package cl.vidasana.model;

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

    public boolean atiendePediatria() {
        return publico == PublicoMedico.PEDIATRIA || publico == PublicoMedico.AMBOS;
    }

    public boolean atiendeAdultos() {
        return publico == PublicoMedico.ADULTOS || publico == PublicoMedico.AMBOS;
    }

    @Override
    public String toString() {
        return nombre + " - " + especialidad;
    }
}
