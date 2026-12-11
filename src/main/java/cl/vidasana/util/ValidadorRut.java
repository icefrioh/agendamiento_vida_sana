package cl.vidasana.util;

public final class ValidadorRut {

    private ValidadorRut() {
    }

    public static String normalizar(String rut) {
        if (rut == null) {
            return "";
        }
        return rut.replace(".", "").replace(" ", "").trim().toUpperCase();
    }

    public static boolean esValido(String rut) {
        String limpio = normalizar(rut);
        if (!limpio.matches("\\d{7,8}-[\\dK]")) {
            return false;
        }
        String[] partes = limpio.split("-");
        int numero = Integer.parseInt(partes[0]);
        char digitoIngresado = partes[1].charAt(0);
        return calcularDigitoVerificador(numero) == digitoIngresado;
    }

    public static char calcularDigitoVerificador(int numero) {
        int suma = 0;
        int multiplicador = 2;
        while (numero > 0) {
            int digito = numero % 10;
            suma += digito * multiplicador;
            numero = numero / 10;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return '0';
        }
        if (resultado == 10) {
            return 'K';
        }
        return (char) ('0' + resultado);
    }
}
