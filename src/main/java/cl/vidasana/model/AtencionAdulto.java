package cl.vidasana.model;

import java.time.LocalDateTime;

// Atención para pacientes de 15 años o más. Base $30.000; examen +$20.000; urgencia +40% de la base.

public class AtencionAdulto extends Atencion {

    public static final String TIPO = "Adulto";
    public static final int ID_TIPO = 2;
    private static final double PRECIO_BASE = 30000;
    private static final double RECARGO_EXAMEN = 20000;
    private static final double RECARGO_URGENCIA = 0.40;

    private boolean requiereExamen;
    private boolean urgencia;

    public AtencionAdulto(Paciente paciente, Medico medico, LocalDateTime fechaHora, String motivo,
                          boolean requiereExamen, boolean urgencia) {
        super(paciente, medico, fechaHora, motivo);
        this.requiereExamen = requiereExamen;
        this.urgencia = urgencia;
    }

    public boolean isRequiereExamen() {
        return requiereExamen;
    }

    public void setRequiereExamen(boolean requiereExamen) {
        this.requiereExamen = requiereExamen;
    }

    public boolean isUrgencia() {
        return urgencia;
    }

    public void setUrgencia(boolean urgencia) {
        this.urgencia = urgencia;
    }

    @Override
    public boolean esPediatrica() {
        return false;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int getIdTipo() {
        return ID_TIPO;
    }

    @Override
    public String getDetalle() {
        StringBuilder detalle = new StringBuilder();
        if (requiereExamen) {
            detalle.append("Examen");
        }
        if (urgencia) {
            if (detalle.length() > 0) {
                detalle.append(", ");
            }
            detalle.append("Urgencia");
        }
        return detalle.length() == 0 ? "-" : detalle.toString();
    }

    @Override
    protected double calcularSubtotal() {
        double subtotal = PRECIO_BASE;
        if (requiereExamen) {
            subtotal += RECARGO_EXAMEN;
        }
        if (urgencia) {
            subtotal += PRECIO_BASE * RECARGO_URGENCIA;
        }
        return subtotal;
    }
}
