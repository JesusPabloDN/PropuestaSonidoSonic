package com.example.propuestasonidosonic.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Guarda las contraseñas como hash PBKDF2-HMAC-SHA256 con sal aleatoria, nunca en texto plano.
 *
 * Formato guardado en Firestore (campo usuarios.contrasenaHash):
 *   pbkdf2-sha256$ITERACIONES$SAL_HEX$HASH_HEX
 *
 * PBKDF2 se implementa aquí con Mac "HmacSHA256" porque la fábrica PBKDF2WithHmacSHA256 solo
 * existe desde Android 8 (API 26) y la app soporta desde Android 7 (API 24).
 */
public final class ContrasenaHash {

    public static final String PREFIJO = "pbkdf2-sha256";
    public static final int ITERACIONES = 30000;
    private static final int BYTES_SAL = 16;
    private static final int BYTES_HASH = 32;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private ContrasenaHash() {
    }

    /** Genera el hash con una sal nueva. */
    public static String generar(String contrasena) {
        if (contrasena == null) throw new IllegalArgumentException("Contraseña nula");
        byte[] sal = new byte[BYTES_SAL];
        ALEATORIO.nextBytes(sal);
        byte[] hash = pbkdf2(contrasena, sal, ITERACIONES);
        return PREFIJO + "$" + ITERACIONES + "$" + aHex(sal) + "$" + aHex(hash);
    }

    /** Compara la contraseña escrita con el hash guardado (en tiempo constante). */
    public static boolean verificar(String contrasena, String guardado) {
        if (contrasena == null || !esHash(guardado)) return false;
        String[] partes = guardado.split("\\$");
        int iteraciones = Integer.parseInt(partes[1]);
        byte[] sal = deHex(partes[2]);
        byte[] esperado = deHex(partes[3]);
        byte[] calculado = pbkdf2(contrasena, sal, iteraciones);
        return MessageDigest.isEqual(esperado, calculado);
    }

    /** true si el texto tiene el formato de un hash generado por esta clase. */
    public static boolean esHash(String valor) {
        if (valor == null) return false;
        String[] partes = valor.split("\\$");
        if (partes.length != 4 || !PREFIJO.equals(partes[0])) return false;
        try {
            int iteraciones = Integer.parseInt(partes[1]);
            return iteraciones > 0 && partes[2].matches("[0-9a-f]+") && partes[3].matches("[0-9a-f]{64}");
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** PBKDF2 (RFC 8018) con HMAC-SHA256; un solo bloque porque la salida es de 32 bytes. */
    static byte[] pbkdf2(String contrasena, byte[] sal, int iteraciones) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(contrasena.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            mac.update(sal);
            byte[] u = mac.doFinal(new byte[]{0, 0, 0, 1});
            byte[] resultado = u.clone();
            for (int i = 1; i < iteraciones; i++) {
                u = mac.doFinal(u);
                for (int j = 0; j < resultado.length; j++) {
                    resultado[j] ^= u[j];
                }
            }
            byte[] salida = new byte[BYTES_HASH];
            System.arraycopy(resultado, 0, salida, 0, BYTES_HASH);
            return salida;
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo calcular el hash de la contraseña", e);
        }
    }

    private static String aHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }

    private static byte[] deHex(String hex) {
        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        return bytes;
    }
}
