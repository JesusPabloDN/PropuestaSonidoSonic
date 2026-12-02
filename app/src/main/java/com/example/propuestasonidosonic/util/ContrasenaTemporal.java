package com.example.propuestasonidosonic.util;

import java.security.SecureRandom;

/**
 * Contraseña temporal que un socio le envía por WhatsApp a un cliente que olvidó la suya.
 * Formato fácil de dictar o copiar: una mayúscula, cuatro minúsculas, "#" y dos dígitos (ej. "Kamir#47").
 * Sin letras que se confunden (I, O, l, o) y cumple con PasswordValidator.
 */
public final class ContrasenaTemporal {

    private static final String MAYUSCULAS = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String MINUSCULAS = "abcdefghijkmnpqrstuvwxyz";
    private static final String DIGITOS = "23456789";
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private ContrasenaTemporal() {}

    public static String generar() {
        StringBuilder sb = new StringBuilder(8);
        sb.append(MAYUSCULAS.charAt(ALEATORIO.nextInt(MAYUSCULAS.length())));
        for (int i = 0; i < 4; i++) {
            sb.append(MINUSCULAS.charAt(ALEATORIO.nextInt(MINUSCULAS.length())));
        }
        sb.append('#');
        for (int i = 0; i < 2; i++) {
            sb.append(DIGITOS.charAt(ALEATORIO.nextInt(DIGITOS.length())));
        }
        return sb.toString();
    }
}
