package com.example.propuestasonidosonic.domain;

import com.example.propuestasonidosonic.model.ComponentePaquete;
import com.example.propuestasonidosonic.model.Paquete;
import com.example.propuestasonidosonic.model.Pedido;
import com.example.propuestasonidosonic.util.Config;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Contenido de los tickets de la impresora térmica. No depende de Android para poder probarse;
 * el dibujo lo hace util.TicketRender (impresión) y util.TicketPdf (PDF).
 * <ul>
 *   <li>{@link #construir(Pedido)}: ticket de pago, cuando un socio ya confirmó el pago.</li>
 *   <li>{@link #construirDetalle(Pedido, Paquete, long)}: detalle del paquete, para entregarlo
 *   ANTES de pagar: qué incluye el paquete, horario y precios. Sirve en cualquier estado.</li>
 * </ul>
 */
public final class TicketPago {

    public static final int TIPO_TITULO = 0;      // centrado, negritas, más grande
    public static final int TIPO_CENTRADO = 1;    // centrado
    public static final int TIPO_TEXTO = 2;       // alineado a la izquierda, con salto de línea
    public static final int TIPO_COLUMNAS = 3;    // texto a la izquierda, importe a la derecha
    public static final int TIPO_TOTAL = 4;       // columnas en negritas y más grande
    public static final int TIPO_SEPARADOR = 5;   // línea punteada
    public static final int TIPO_NOTA = 6;        // centrado, letra pequeña

    private static final Locale LOCALE_MX = new Locale("es", "MX");

    public static final class Linea {
        public final int tipo;
        public final String izquierda;
        public final String derecha;
        public final boolean negritas;

        Linea(int tipo, String izquierda, String derecha, boolean negritas) {
            this.tipo = tipo;
            this.izquierda = izquierda != null ? izquierda : "";
            this.derecha = derecha != null ? derecha : "";
            this.negritas = negritas;
        }
    }

    private TicketPago() {}

    /** Folio de 6 dígitos a partir del número consecutivo del pedido. */
    public static String folio(Pedido p) {
        return String.format(Locale.ROOT, "%06d", p != null ? p.getNumero() : 0L);
    }

    public static String nombreArchivo(Pedido p) {
        return "ticket_" + folio(p) + ".pdf";
    }

    public static String nombreArchivoDetalle(Pedido p) {
        return "detalle_" + folio(p) + ".pdf";
    }

    /** Importe sin IVA. Con IVA de 0 % coincide con el total. */
    public static double subtotal(double total) {
        return MoneyUtils.redondear2(total / (1.0 + Config.IVA_PORCENTAJE));
    }

    public static double iva(double total) {
        return MoneyUtils.redondear2(total - subtotal(total));
    }

    public static List<Linea> construir(Pedido p) {
        List<Linea> lineas = new ArrayList<>();
        if (p == null) return lineas;

        double total = MoneyUtils.redondear2(p.getTotal());
        long fechaPago = p.getFechaPagoMillis() > 0 ? p.getFechaPagoMillis() : p.getFechaActualizacion();
        int ivaPct = (int) Math.round(Config.IVA_PORCENTAJE * 100);

        // Encabezado (el logo lo dibuja el renderizador antes de estas líneas)
        agregarEncabezado(lineas);

        // Datos de la operación: fecha y hora en que se confirmó el pago en la app
        lineas.add(new Linea(TIPO_CENTRADO, "TICKET DE PAGO", null, true));
        lineas.add(new Linea(TIPO_COLUMNAS, "Folio:", folio(p), false));
        lineas.add(new Linea(TIPO_COLUMNAS, "Fecha: " + formatear("dd/MM/yyyy", fechaPago),
                "Hora: " + formatear("HH:mm", fechaPago), false));
        lineas.add(separador());

        lineas.add(new Linea(TIPO_TEXTO, "Cliente: " + texto(p.getClienteNombre()), null, false));
        lineas.add(new Linea(TIPO_TEXTO, "Evento: " + texto(p.getNombreEvento()), null, false));
        lineas.add(new Linea(TIPO_TEXTO, "Lugar: " + texto(p.getDireccion()), null, false));
        if (p.getInicioMillis() > 0) {
            lineas.add(new Linea(TIPO_COLUMNAS, "Fecha del evento:",
                    formatear("dd/MM/yyyy", p.getInicioMillis()), false));
            lineas.add(new Linea(TIPO_COLUMNAS, "Hora de inicio:",
                    formatear("HH:mm", p.getInicioMillis()), false));
        }
        lineas.add(separador());

        // Concepto
        lineas.add(new Linea(TIPO_COLUMNAS, "CANT DESCRIPCIÓN", "IMPORTE", true));
        lineas.add(new Linea(TIPO_TEXTO, "1  " + texto(p.getPaqueteNombre()), null, false));
        lineas.add(new Linea(TIPO_COLUMNAS, "   " + duracion(p), moneda(subtotal(total)), false));
        lineas.add(separador());

        // Totales
        lineas.add(new Linea(TIPO_COLUMNAS, "SUBTOTAL", moneda(subtotal(total)), false));
        lineas.add(new Linea(TIPO_COLUMNAS, "IVA (" + ivaPct + "%)", moneda(iva(total)), false));
        lineas.add(new Linea(TIPO_TOTAL, "TOTAL", moneda(total), true));
        lineas.add(separador());

        // Forma de pago, quién atendió el pedido y quién recibió el pago (nombres de sus datos personales)
        lineas.add(new Linea(TIPO_COLUMNAS, "Forma de pago:", EstadosPedido.etiquetaMetodo(p.getMetodoPago()), false));
        lineas.add(new Linea(TIPO_COLUMNAS, "Pagado:", moneda(total), false));
        agregarPersonal(lineas, p, true);
        lineas.add(separador());

        // Pie
        lineas.add(new Linea(TIPO_CENTRADO, "¡Gracias por su preferencia!", null, true));
        lineas.add(new Linea(TIPO_NOTA, "Este ticket no es un comprobante fiscal.", null, false));
        return lineas;
    }

    // ------------------------------------------------------------------
    // Ticket de detalle del paquete (antes de pagar)
    // ------------------------------------------------------------------

    /**
     * Desglose del precio: precio base del paquete más horas extra. Solo se usa si, con los
     * precios actuales del paquete, da exactamente el total guardado en el pedido; si el socio
     * cambió los precios después, el ticket muestra únicamente el total del pedido.
     */
    public static final class Desglose {
        public final double precioBase;
        public final int horasBase;
        public final int horasExtra;
        public final double precioHoraExtra;

        Desglose(double precioBase, int horasBase, int horasExtra, double precioHoraExtra) {
            this.precioBase = precioBase;
            this.horasBase = horasBase;
            this.horasExtra = horasExtra;
            this.precioHoraExtra = precioHoraExtra;
        }

        public double importeExtra() {
            return MoneyUtils.redondear2(horasExtra * precioHoraExtra);
        }
    }

    /** Desglose base + horas extra, o null si no se puede calcular o no coincide con el total. */
    public static Desglose desglose(Pedido p, Paquete paquete) {
        if (p == null || paquete == null) return null;
        int duracionMin = (int) Math.max(0L, (p.getFinMillis() - p.getInicioMillis()) / 60_000L);
        if (duracionMin <= 0) return null;
        int horasExtra = Math.max(0, (int) Math.ceil((duracionMin - paquete.getDuracionBaseHoras() * 60) / 60.0));
        double calculado = MotorDisponibilidad.calcularTotal(paquete, duracionMin);
        if (Math.abs(MoneyUtils.redondear2(calculado) - MoneyUtils.redondear2(p.getTotal())) > 0.009) {
            return null;
        }
        return new Desglose(MoneyUtils.redondear2(paquete.getPrecio()), paquete.getDuracionBaseHoras(),
                horasExtra, MoneyUtils.redondear2(paquete.getPrecioHoraExtra()));
    }

    /**
     * Ticket con la descripción del paquete para que el cliente lo revise antes de pagar:
     * datos del evento, horario, equipo incluido, personal y precios.
     *
     * @param paquete paquete actual (para desglosar base + horas extra); puede ser null.
     * @param ahoraMillis fecha y hora en que se imprime.
     */
    public static List<Linea> construirDetalle(Pedido p, Paquete paquete, long ahoraMillis) {
        List<Linea> lineas = new ArrayList<>();
        if (p == null) return lineas;

        double total = MoneyUtils.redondear2(p.getTotal());
        boolean pagado = p.isPagoConfirmado();
        boolean descartado = EstadosPedido.esDescartado(p.getEstado());

        agregarEncabezado(lineas);

        // Datos del documento: cuándo se imprimió y en qué estado está el pedido
        lineas.add(new Linea(TIPO_CENTRADO, "DETALLE DEL PAQUETE", null, true));
        lineas.add(new Linea(TIPO_COLUMNAS, "Folio:", folio(p), false));
        lineas.add(new Linea(TIPO_COLUMNAS, "Fecha: " + formatear("dd/MM/yyyy", ahoraMillis),
                "Hora: " + formatear("HH:mm", ahoraMillis), false));
        lineas.add(new Linea(TIPO_COLUMNAS, "Estado:", EstadosPedido.etiqueta(p.getEstado()), false));
        agregarPersonal(lineas, p, pagado);
        lineas.add(separador());

        // Cliente y evento
        lineas.add(new Linea(TIPO_TEXTO, "Cliente: " + texto(p.getClienteNombre()), null, false));
        lineas.add(new Linea(TIPO_TEXTO, "Evento: " + texto(p.getNombreEvento()), null, false));
        lineas.add(new Linea(TIPO_TEXTO, "Lugar: " + texto(p.getDireccion()), null, false));
        lineas.add(separador());

        // Horario
        if (p.getInicioMillis() > 0) {
            lineas.add(new Linea(TIPO_COLUMNAS, "Fecha del evento:",
                    formatear("dd/MM/yyyy", p.getInicioMillis()), false));
            if (p.getFinMillis() > p.getInicioMillis()) {
                boolean mismoDia = formatear("yyyyMMdd", p.getInicioMillis())
                        .equals(formatear("yyyyMMdd", p.getFinMillis()));
                String fin = mismoDia ? formatear("HH:mm", p.getFinMillis())
                        : formatear("HH:mm", p.getFinMillis()) + " (" + formatear("dd/MM", p.getFinMillis()) + ")";
                lineas.add(new Linea(TIPO_COLUMNAS, "Horario:",
                        formatear("HH:mm", p.getInicioMillis()) + " a " + fin, false));
                lineas.add(new Linea(TIPO_COLUMNAS, "Duración:", horas(p), false));
            } else {
                lineas.add(new Linea(TIPO_COLUMNAS, "Hora de inicio:", formatear("HH:mm", p.getInicioMillis()), false));
            }
            lineas.add(separador());
        }

        // Paquete y lo que incluye (copia guardada en el pedido, no el paquete actual)
        lineas.add(new Linea(TIPO_TEXTO, "PAQUETE: " + texto(p.getPaqueteNombre()), null, true));
        lineas.add(new Linea(TIPO_COLUMNAS, "INCLUYE", "CANT", true));
        List<ComponentePaquete> componentes = p.getComponentes();
        boolean hayComponentes = false;
        if (componentes != null) {
            for (ComponentePaquete c : componentes) {
                if (c == null || c.getCantidad() <= 0) continue;
                lineas.add(new Linea(TIPO_COLUMNAS, texto(c.getNombreModelo()), String.valueOf(c.getCantidad()), false));
                hayComponentes = true;
            }
        }
        if (!hayComponentes) {
            lineas.add(new Linea(TIPO_TEXTO, "Sin equipo registrado", null, false));
        }
        if (p.getOperadoresRequeridos() > 0) {
            lineas.add(new Linea(TIPO_COLUMNAS, p.getOperadoresRequeridos() == 1 ? "Operador" : "Operadores",
                    String.valueOf(p.getOperadoresRequeridos()), false));
        }
        lineas.add(separador());

        // Precios
        lineas.add(new Linea(TIPO_COLUMNAS, "CONCEPTO", "IMPORTE", true));
        Desglose d = desglose(p, paquete);
        if (d != null) {
            lineas.add(new Linea(TIPO_COLUMNAS, "Paquete (" + d.horasBase + " h)", moneda(d.precioBase), false));
            if (d.horasExtra > 0) {
                lineas.add(new Linea(TIPO_COLUMNAS, d.horasExtra + " h extra x " + moneda(d.precioHoraExtra),
                        moneda(d.importeExtra()), false));
            }
        } else {
            lineas.add(new Linea(TIPO_COLUMNAS, "Paquete (" + horas(p) + ")", moneda(total), false));
        }
        if (Config.IVA_PORCENTAJE > 0) {
            int ivaPct = (int) Math.round(Config.IVA_PORCENTAJE * 100);
            lineas.add(new Linea(TIPO_COLUMNAS, "SUBTOTAL", moneda(subtotal(total)), false));
            lineas.add(new Linea(TIPO_COLUMNAS, "IVA (" + ivaPct + "%)", moneda(iva(total)), false));
        }
        lineas.add(new Linea(TIPO_TOTAL, pagado || descartado ? "TOTAL" : "TOTAL A PAGAR", moneda(total), true));
        if (pagado) {
            lineas.add(new Linea(TIPO_COLUMNAS, "Pago:", "Recibido (" + EstadosPedido.etiquetaMetodo(p.getMetodoPago()) + ")", false));
        } else if (!descartado) {
            lineas.add(new Linea(TIPO_COLUMNAS, "Pago:", "Pendiente", false));
        }
        lineas.add(separador());

        // Pie
        if (EstadosPedido.esPorAprobar(p.getEstado())) {
            lineas.add(new Linea(TIPO_NOTA, "Sujeto a la aprobación de la solicitud.", null, false));
        }
        lineas.add(new Linea(TIPO_NOTA, "Este ticket no es un comprobante de pago.", null, false));
        lineas.add(new Linea(TIPO_CENTRADO, "¡Gracias por su preferencia!", null, true));
        return lineas;
    }

    /**
     * "Atendió": socio que registró el pedido o aprobó la solicitud. "Recibió": socio que confirmó
     * el pago. Se imprime el nombre de sus datos personales; los pedidos anteriores a este cambio
     * no guardaron quién los atendió y esa línea no aparece.
     */
    private static void agregarPersonal(List<Linea> lineas, Pedido p, boolean incluirRecibio) {
        if (!vacio(p.getAtendidoPorNombre())) {
            lineas.add(new Linea(TIPO_TEXTO, "Atendió: " + p.getAtendidoPorNombre().trim(), null, false));
        }
        if (incluirRecibio && !vacio(p.getPagoConfirmadoPorNombre())) {
            lineas.add(new Linea(TIPO_TEXTO, "Recibió: " + p.getPagoConfirmadoPorNombre().trim(), null, false));
        }
    }

    private static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static void agregarEncabezado(List<Linea> lineas) {
        lineas.add(new Linea(TIPO_TITULO, Config.NEGOCIO_NOMBRE.toUpperCase(LOCALE_MX), null, true));
        lineas.add(new Linea(TIPO_CENTRADO, Config.NEGOCIO_GIRO, null, false));
        lineas.add(new Linea(TIPO_CENTRADO, Config.NEGOCIO_DIRECCION_LINEA_1, null, false));
        lineas.add(new Linea(TIPO_CENTRADO, Config.NEGOCIO_DIRECCION_LINEA_2, null, false));
        lineas.add(new Linea(TIPO_CENTRADO, "Tel. " + Config.NEGOCIO_TELEFONO_VISIBLE, null, false));
        lineas.add(separador());
    }

    /** Duración del evento como "5 h" o "4 h 30 min". */
    private static String horas(Pedido p) {
        long min = Math.max(0L, (p.getFinMillis() - p.getInicioMillis()) / 60_000L);
        if (min <= 0) return "servicio";
        long h = min / 60;
        long resto = min % 60;
        if (h == 0) return resto + " min";
        return resto > 0 ? h + " h " + resto + " min" : h + " h";
    }

    private static Linea separador() {
        return new Linea(TIPO_SEPARADOR, null, null, false);
    }

    private static String texto(String valor) {
        return valor != null && !valor.trim().isEmpty() ? valor.trim() : "-";
    }

    private static String duracion(Pedido p) {
        long min = Math.max(0L, (p.getFinMillis() - p.getInicioMillis()) / 60_000L);
        if (min <= 0) return "Servicio";
        long h = min / 60;
        long resto = min % 60;
        return resto > 0 ? h + " h " + resto + " min" : h + " h de servicio";
    }

    public static String moneda(double monto) {
        return NumberFormat.getCurrencyInstance(LOCALE_MX).format(monto);
    }

    private static String formatear(String patron, long millis) {
        SimpleDateFormat sdf = new SimpleDateFormat(patron, LOCALE_MX);
        sdf.setTimeZone(TimeZone.getTimeZone(Config.ZONA_HORARIA));
        return sdf.format(new Date(millis));
    }
}
