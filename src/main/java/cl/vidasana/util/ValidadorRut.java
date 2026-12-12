package cl.vidasana.util;

public final class ValidadorRut {

    private ValidadorRut() {
    }

    // Deja el RUT en un formato único: sin puntos ni espacios y con la K en mayúscula.
    // Ej: "12.345.678-k" -> "12345678-K".

    public static String normalizar(String rut) {
        if (rut == null) {
            return "";
        }
        return rut.replace(".", "").replace(" ", "").trim().toUpperCase();
    }

    // Revisa si un RUT es válido: primero el formato (7 u 8 números, guion y número o K)
    // y después que el dígito verificador coincida con el calculado.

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

    // Calcula el dígito verificador con el algoritmo módulo 11.
    // Toma los dígitos desde el último (% 10), los multiplica por la serie 2..7, los suma
    // y hace 11 - (suma % 11). Si da 11 devuelve '0' y si da 10 devuelve 'K'.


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
