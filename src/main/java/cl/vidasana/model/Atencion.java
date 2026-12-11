package cl.vidasana.model;

import java.time.LocalDateTime;

public abstract class Atencion {

    public static final int EDAD_LIMITE_PEDIATRIA = 15;

    private int id;
    private final Paciente paciente;
    private final Medico medico;
    private final LocalDateTime fechaHora;
    private final String motivo;
    private EstadoAtencion estado;

    protected Atencion(Paciente paciente, Medico medico, LocalDateTime fechaHora, String motivo) {
        if (paciente == null) {
            throw new IllegalArgumentException("Debe seleccionar un paciente.");
        }
        if (medico == null) {
            throw new IllegalArgumentException("Debe seleccionar un médico.");
        }
        if (fechaHora == null) {
            throw new IllegalArgumentException("Debe indicar la fecha y hora de la atención.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo de consulta no puede estar vacío.");
        }
        this.paciente = paciente;
        this.medico = medico;
        this.fechaHora = fechaHora;
        this.motivo = motivo.trim();
        this.estado = EstadoAtencion.AGENDADA;
        validarPaciente();
        validarMedico();
    }

    private void validarPaciente() {
        int edad = paciente.calcularEdad(fechaHora.toLocalDate());
        if (esPediatrica() && edad >= EDAD_LIMITE_PEDIATRIA) {
            throw new IllegalArgumentException("La atención pediátrica es solo para menores de "
                    + EDAD_LIMITE_PEDIATRIA + " años (el paciente tiene " + edad + ").");
        }
        if (!esPediatrica() && edad < EDAD_LIMITE_PEDIATRIA) {
            throw new IllegalArgumentException("La atención de adulto es para pacientes de "
                    + EDAD_LIMITE_PEDIATRIA + " años o más (el paciente tiene " + edad + ").");
        }
    }

    private void validarMedico() {
        if (esPediatrica() && !medico.atiendePediatria()) {
            throw new IllegalArgumentException(medico.getNombre() + " no atiende pacientes pediátricos.");
        }
        if (!esPediatrica() && !medico.atiendeAdultos()) {
            throw new IllegalArgumentException(medico.getNombre() + " no atiende pacientes adultos.");
        }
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

    public Paciente getPaciente() {
        return paciente;
    }

    public Medico getMedico() {
        return medico;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public String getMotivo() {
        return motivo;
    }

    public EstadoAtencion getEstado() {
        return estado;
    }

    public void setEstado(EstadoAtencion estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }

    public double calcularPrecio() {
        double subtotal = calcularSubtotal();
        double descuento = subtotal * paciente.getPrevision().getDescuento();
        return Math.round(subtotal - descuento);
    }

    public abstract boolean esPediatrica();

    public abstract String getTipo();

    public abstract int getIdTipo();

    public abstract String getDetalle();

    protected abstract double calcularSubtotal();
}
