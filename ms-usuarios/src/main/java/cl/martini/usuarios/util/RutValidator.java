package cl.martini.usuarios.util;

/** Digito verificador del RUT (modulo 11). Puerto de Validadores.kt. */
public final class RutValidator {

    private RutValidator() {}

    public static boolean esValido(String rut) {
        if (rut == null) return false;
        String limpio = rut.replace(".", "").replace("-", "").trim().toUpperCase();
        if (limpio.length() < 8 || limpio.length() > 9) return false;
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        if (!cuerpo.matches("\\d+")) return false;
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int r = 11 - (suma % 11);
        char esperado = (r == 11) ? '0' : (r == 10) ? 'K' : (char) ('0' + r);
        return limpio.charAt(limpio.length() - 1) == esperado;
    }
}
