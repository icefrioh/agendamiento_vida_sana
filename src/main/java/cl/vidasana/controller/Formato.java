package cl.vidasana.controller;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Clase de apoyo para mostrar fechas y precios con formato chileno en las pantallas.
// Es final y sin public porque solo la usan los controladores de este paquete.
final class Formato {

    // Formatos de fecha que se muestran en las tablas y mensajes.
    static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    // Formato de números chileno: usa punto para los miles (ej: 38.400).
    private static final NumberFormat PESOS = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));

    // Constructor privado: no se crean objetos, solo se usan sus métodos estáticos.
    private Formato() {
    }

    // Convierte un precio a texto en pesos, ej: 38400 -> "$38.400".
    static String pesos(double valor) {
        return "$" + PESOS.format(Math.round(valor));
    }
}