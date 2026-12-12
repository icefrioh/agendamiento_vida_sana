package cl.vidasana.model;

import cl.vidasana.util.ValidadorRut;

import java.time.LocalDate;
import java.time.Period;

// Paciente de la clínica. Los setters validan cada dato y lanzan IllegalArgumentException si es inválido.


public class Paciente {

    private int id;
    private String rut;
    private String nombre;
    private LocalDate fechaNacimiento;
    private Prevision prevision;
    private String telefono;

    public Paciente(String rut, String nombre, LocalDate fechaNacimiento, Prevision prevision, String telefono) {
        setRut(rut);
        setNombre(nombre);
        setFechaNacimiento(fechaNacimiento);
        setPrevision(prevision);
        setTelefono(telefono);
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

    public String getRut() {
        return rut;
    }

    // Valida el RUT con ValidadorRut y lo guarda normalizado (sin puntos y con K mayúscula).


    public void setRut(String rut) {
        if (!ValidadorRut.esValido(rut)) {
            throw new IllegalArgumentException("El RUT ingresado no es válido.");
        }
        this.rut = ValidadorRut.normalizar(rut);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria.");
        }
        if (fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        }
        this.fechaNacimiento = fechaNacimiento;
    }

    public Prevision getPrevision() {
        return prevision;
    }

    public void setPrevision(Prevision prevision) {
        if (prevision == null) {
            throw new IllegalArgumentException("Debe seleccionar una previsión.");
        }
        this.prevision = prevision;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono no puede estar vacío.");
        }
        this.telefono = telefono.trim();
    }

    // Edad en años cumplidos a una fecha dada. Se usa para validar el tipo de atención según su fecha.

    public int calcularEdad(LocalDate fecha) {
        return Period.between(fechaNacimiento, fecha).getYears();
    }

    // Edad actual (a la fecha de hoy). Se muestra en la tabla de pacientes.

    public int calcularEdad() {
        return calcularEdad(LocalDate.now());
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
