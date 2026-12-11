package cl.vidasana.controller;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class Formato {

    static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private static final NumberFormat PESOS = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));

    private Formato() {
    }

    static String pesos(double valor) {
        return "$" + PESOS.format(Math.round(valor));
    }
}
