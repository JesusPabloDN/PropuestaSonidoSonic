package com.example.propuestasonidosonic.domain;

import com.example.propuestasonidosonic.model.ComponentePaquete;
import com.example.propuestasonidosonic.model.Paquete;
import com.example.propuestasonidosonic.model.Pedido;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Búsqueda y filtros de las listas del socio (Paquetes y Pedidos).
 * Sin dependencias de Android para poder probarla con pruebas unitarias.
 */
public final class FiltrosBusqueda {

    // Filtro de la pestaña Paquetes (posición en el menú "Todos / Activos / Inactivos")
    public static final int PAQUETES_TODOS = 0;
    public static final int PAQUETES_ACTIVOS = 1;
    public static final int PAQUETES_INACTIVOS = 2;

    // Filtro de la lista de Pedidos (posición en el menú "Todos / Pago pendiente / Pagados")
    public static final int PEDIDOS_TODOS = 0;
    public static final int PEDIDOS_PAGO_PENDIENTE = 1;
    public static final int PEDIDOS_PAGADOS = 2;

    private static final Locale LOCALE_MX = new Locale("es", "MX");

    private FiltrosBusqueda() {}

    /** Minúsculas, sin acentos y sin espacios a los lados ("Micrófono " → "microfono"). */
    public static String normalizar(String texto) {
        if (texto == null) return "";
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase(LOCALE_MX).trim();
    }

    /**
     * Paquetes que coinciden con el texto (por nombre del paquete o por el nombre de alguna de sus piezas)
     * y con el filtro de estado; ordenados por nombre.
     */
    public static List<Paquete> filtrarPaquetes(List<Paquete> paquetes, String texto, int filtroEstado) {
        List<Paquete> resultado = new ArrayList<>();
        if (paquetes == null) return resultado;
        String consulta = normalizar(texto);
        for (Paquete p : paquetes) {
            if (p == null) continue;
            if (filtroEstado == PAQUETES_ACTIVOS && !p.isActivo()) continue;
            if (filtroEstado == PAQUETES_INACTIVOS && p.isActivo()) continue;
            if (!consulta.isEmpty() && !paqueteCoincide(p, consulta)) continue;
            resultado.add(p);
        }
        resultado.sort((a, b) -> normalizar(a.getNombre()).compareTo(normalizar(b.getNombre())));
        return resultado;
    }

    private static boolean paqueteCoincide(Paquete p, String consulta) {
        if (normalizar(p.getNombre()).contains(consulta)) return true;
        if (p.getComponentes() != null) {
            for (ComponentePaquete c : p.getComponentes()) {
                if (c != null && normalizar(c.getNombreModelo()).contains(consulta)) return true;
            }
        }
        return false;
    }

    /**
     * Pedidos que coinciden con el texto (folio, nombre del cliente, nombre del evento o paquete)
     * y con el filtro de pago. Conserva el orden de la lista original.
     * El folio acepta "1005" o "#1005".
     */
    public static List<Pedido> filtrarPedidos(List<Pedido> pedidos, String texto, int filtroPago) {
        List<Pedido> resultado = new ArrayList<>();
        if (pedidos == null) return resultado;
        String consulta = normalizar(texto);
        if (consulta.startsWith("#")) consulta = consulta.substring(1).trim();
        for (Pedido p : pedidos) {
            if (p == null) continue;
            if (filtroPago == PEDIDOS_PAGADOS && !p.isPagoConfirmado()) continue;
            if (filtroPago == PEDIDOS_PAGO_PENDIENTE && p.isPagoConfirmado()) continue;
            if (!consulta.isEmpty() && !pedidoCoincide(p, consulta)) continue;
            resultado.add(p);
        }
        return resultado;
    }

    private static boolean pedidoCoincide(Pedido p, String consulta) {
        if (String.valueOf(p.getNumero()).contains(consulta)) return true;
        return normalizar(p.getClienteNombre()).contains(consulta)
                || normalizar(p.getNombreEvento()).contains(consulta)
                || normalizar(p.getPaqueteNombre()).contains(consulta);
    }

    /**
     * Eventos del asistente o pedidos del cliente que coinciden con el texto: folio, nombre del evento,
     * paquete, cliente o lugar. Conserva el orden de la lista original.
     */
    public static List<Pedido> filtrarEventos(List<Pedido> pedidos, String texto) {
        List<Pedido> resultado = new ArrayList<>();
        if (pedidos == null) return resultado;
        String consulta = normalizar(texto);
        if (consulta.startsWith("#")) consulta = consulta.substring(1).trim();
        for (Pedido p : pedidos) {
            if (p == null) continue;
            if (!consulta.isEmpty() && !pedidoCoincide(p, consulta)
                    && !normalizar(p.getDireccion()).contains(consulta)) continue;
            resultado.add(p);
        }
        return resultado;
    }
}
