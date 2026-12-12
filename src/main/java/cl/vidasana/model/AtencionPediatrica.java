package cl.vidasana.model;

import java.time.LocalDateTime;

// Atención para pacientes menores de 15 años. Base $35.000; control de niño sano +$5.000; vacuna +$8.000.

public class AtencionPediatrica extends Atencion {

    public static final String TIPO = "Pediátrica";
    public static final int ID_TIPO = 1;
    private static final double PRECIO_BASE = 35000;
    private static final double RECARGO_CONTROL_NINO_SANO = 5000;
    private static final double RECARGO_VACUNA = 8000;

    private boolean controlNinoSano;
    private boolean requiereVacuna;

    public AtencionPediatrica(Paciente paciente, Medico medico, LocalDateTime fechaHora, String motivo,
                              boolean controlNinoSano, boolean requiereVacuna) {
        super(paciente, medico, fechaHora, motivo);
        this.controlNinoSano = controlNinoSano;
        this.requiereVacuna = requiereVacuna;
    }

    public boolean isControlNinoSano() {
        return controlNinoSano;
    }

    public void setControlNinoSano(boolean controlNinoSano) {
        this.controlNinoSano = controlNinoSano;
    }

    public boolean isRequiereVacuna() {
        return requiereVacuna;
    }

    public void setRequiereVacuna(boolean requiereVacuna) {
        this.requiereVacuna = requiereVacuna;
    }

    @Override
    public boolean esPediatrica() {
        return true;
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
        if (controlNinoSano) {
            detalle.append("Control niño sano");
        }
        if (requiereVacuna) {
            if (detalle.length() > 0) {
                detalle.append(", ");
            }
            detalle.append("Vacuna");
        }
        return detalle.length() == 0 ? "-" : detalle.toString();
    }

    @Override
    protected double calcularSubtotal() {
        double subtotal = PRECIO_BASE;
        if (controlNinoSano) {
            subtotal += RECARGO_CONTROL_NINO_SANO;
        }
        if (requiereVacuna) {
            subtotal += RECARGO_VACUNA;
        }
        return subtotal;
    }
}
