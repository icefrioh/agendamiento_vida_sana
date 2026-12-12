package cl.vidasana.model;

import java.time.LocalDateTime;

// Clase base de las atenciones (pediátrica o adulto). Valida al crearse que el paciente y el
// médico correspondan al tipo de atención, y calcula el precio con el descuento de la previsión.

public abstract class Atencion {

    // Edad desde la que un paciente deja de ser pediátrico. Si cambia, se modifica solo aquí.

    public static final int EDAD_LIMITE_PEDIATRIA = 15;

    private int id;

    // Paciente, médico, fecha y motivo son final: no cambian después de crear la atención,
    // así nadie puede saltarse las validaciones. Para editar se crea una atención nueva con el mismo id.

    private final Paciente paciente;
    private final Medico medico;
    private final LocalDateTime fechaHora;
    private final String motivo;
    private EstadoAtencion estado;

    // Revisa que no falten datos, deja la atención en estado Agendada y valida paciente y médico.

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

    // Valida que la edad del paciente el día de la atención corresponda al tipo:
    // pediátrica solo para menores de 15 años, adulto para 15 o más. Si no, lanza un error.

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

    // Valida que el médico atienda el público de esta atención (usa atiendePediatria / atiendeAdultos de Medico).
    // Si no corresponde, lanza un error.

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

    // Precio final: subtotal (lo calcula cada subtipo) menos el descuento de la previsión del paciente.

    public double calcularPrecio() {
        double subtotal = calcularSubtotal();
        double descuento = subtotal * paciente.getPrevision().getDescuento();
        return Math.round(subtotal - descuento);
    }

    // Métodos que cada subtipo (AtencionPediatrica / AtencionAdulto) debe implementar a su manera.

    public abstract boolean esPediatrica();

    public abstract String getTipo();

    public abstract int getIdTipo();

    public abstract String getDetalle();

    protected abstract double calcularSubtotal();
}
