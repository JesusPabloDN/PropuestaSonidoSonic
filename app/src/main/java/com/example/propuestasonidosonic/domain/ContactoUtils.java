package com.example.propuestasonidosonic.domain;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public final class ContactoUtils {

    private ContactoUtils() {}

    public static String urlWhatsApp(String telefono, String mensaje) {
        String t10 = ClienteUtils.telefono10(telefono);
        if (t10.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder("https://wa.me/52").append(t10);
        if (mensaje != null && !mensaje.isEmpty()) {
            try {
                String encoded = URLEncoder.encode(mensaje, "UTF-8").replace("+", "%20");
                sb.append("?text=").append(encoded);
            } catch (UnsupportedEncodingException e) {
                // No debería ocurrir con UTF-8
            }
        }
        return sb.toString();
    }

    public static String mensajeCambioFecha(long numeroPedido, String nombreEvento) {
        String evento = nombreEvento != null ? nombreEvento : "";
        return "Hola, quiero cambiar la fecha de mi pedido #" + numeroPedido + " (" + evento + ").";
    }

    public static String mensajeCambioFecha(int numeroPedido, String nombreEvento) {
        return mensajeCambioFecha((long) numeroPedido, nombreEvento);
    }

    public static String mensajeConsulta(long numeroPedido, String nombreEvento) {
        String evento = nombreEvento != null ? nombreEvento : "";
        return "Hola, tengo una duda sobre mi pedido #" + numeroPedido + " (" + evento + ").";
    }

    public static String mensajeConsulta(int numeroPedido, String nombreEvento) {
        return mensajeConsulta((long) numeroPedido, nombreEvento);
    }

    /** Mensaje del cliente al negocio cuando olvidó su contraseña. */
    public static String mensajeOlvideContrasena(String correo) {
        String base = "Hola, olvidé mi contraseña de la app Sonido Sonic.";
        if (correo == null || correo.trim().isEmpty()) {
            return base + " Mi correo es: ";
        }
        return base + " Mi correo es: " + correo.trim();
    }

    /** Mensaje del socio al cliente con su contraseña temporal. */
    public static String mensajeContrasenaTemporal(String nombreCliente, String contrasenaTemporal) {
        String saludo = (nombreCliente == null || nombreCliente.trim().isEmpty())
                ? "Hola" : "Hola " + nombreCliente.trim();
        return saludo + ", tu contraseña temporal de la app Sonido Sonic es: " + contrasenaTemporal
                + "\nAl iniciar sesión te pedirá que elijas una nueva.";
    }
}
