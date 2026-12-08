package com.example.propuestasonidosonic.domain;

import com.example.propuestasonidosonic.model.DiaOperativo;
import com.example.propuestasonidosonic.model.Pedido;
import com.example.propuestasonidosonic.model.Usuario;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Agente encargado de cada fiesta. Se elige entre los operadores que la app ya asignó al pedido
 * (socios y asistentes), y solo si siguen activos y disponibles el día del evento:
 * un socio no debe estar marcado como "no disponible" y un asistente debe haber marcado ese día.
 */
public final class EncargadoUtils {

    private EncargadoUtils() {}

    /** El encargado se puede elegir o cambiar mientras el pedido esté confirmado o por cobrar. */
    public static boolean puedeElegir(Pedido p) {
        if (p == null) return false;
        return Pedido.ESTADO_CONFIRMADO.equals(p.getEstado())
                || Pedido.ESTADO_POR_COBRAR.equals(p.getEstado());
    }

    /** Falta elegirlo y la fiesta todavía no termina: la app lo pide al confirmar el pago y lo avisa. */
    public static boolean faltaEncargado(Pedido p, long ahora) {
        return p != null && Pedido.ESTADO_CONFIRMADO.equals(p.getEstado())
                && vacio(p.getEncargadoId()) && p.getFinMillis() > ahora;
    }

    public static boolean tieneEncargado(Pedido p) {
        return p != null && !vacio(p.getEncargadoId());
    }

    /**
     * Operadores del pedido que pueden quedar como encargados, en el orden en que la app los asignó.
     *
     * @param usuariosPorId todos los usuarios conocidos (socios y asistentes) por id
     * @param dia día operativo de la fecha del evento; null si nadie lo ha configurado
     */
    public static List<Usuario> candidatos(Pedido p, Map<String, Usuario> usuariosPorId, DiaOperativo dia) {
        if (p == null || p.getOperadorIds() == null || usuariosPorId == null) return Collections.emptyList();
        List<String> sociosNoDisponibles = dia != null && dia.getSociosNoDisponiblesIds() != null
                ? dia.getSociosNoDisponiblesIds() : Collections.<String>emptyList();
        List<String> asistentesDisponibles = dia != null && dia.getAsistentesDisponiblesIds() != null
                ? dia.getAsistentesDisponiblesIds() : Collections.<String>emptyList();

        List<Usuario> lista = new ArrayList<>();
        for (String id : p.getOperadorIds()) {
            Usuario u = id != null ? usuariosPorId.get(id) : null;
            if (u == null || !u.isCuentaActiva() || contieneId(lista, id)) continue;
            if (Usuario.ROL_SOCIO.equals(u.getRol())) {
                if (!sociosNoDisponibles.contains(id)) lista.add(u);
            } else if (Usuario.ROL_ASISTENTE.equals(u.getRol())) {
                if (asistentesDisponibles.contains(id)) lista.add(u);
            }
        }
        return lista;
    }

    /** Candidato con ese id, o null si no puede ser encargado. */
    public static Usuario buscar(List<Usuario> candidatos, String id) {
        if (candidatos == null || id == null) return null;
        for (Usuario u : candidatos) {
            if (id.equals(u.getId())) return u;
        }
        return null;
    }

    /** Si el encargado ya no está entre los operadores del pedido (p. ej. al reprogramar), se quita. */
    public static boolean limpiarSiYaNoEsOperador(Pedido p) {
        if (p == null || vacio(p.getEncargadoId())) return false;
        if (p.getOperadorIds() != null && p.getOperadorIds().contains(p.getEncargadoId())) return false;
        p.setEncargadoId(null);
        p.setEncargadoNombre(null);
        return true;
    }

    private static boolean contieneId(List<Usuario> lista, String id) {
        for (Usuario u : lista) {
            if (id.equals(u.getId())) return true;
        }
        return false;
    }

    private static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }
}
