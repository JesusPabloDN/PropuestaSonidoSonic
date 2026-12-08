package com.example.propuestasonidosonic;

import com.example.propuestasonidosonic.data.PedidoRepository;
import com.example.propuestasonidosonic.model.Usuario;

import java.util.List;

/** Ayuda de pruebas: desde la Fase 17, confirmar el pago antes de la fiesta pide al agente encargado. */
final class PruebasEncargado {
    private PruebasEncargado() {}

    /** Primer operador que puede ser encargado de ese pedido, o null si no hay. */
    static String primero(PedidoRepository repo, String pedidoId) {
        List<Usuario> candidatos = repo.candidatosEncargado(pedidoId);
        return candidatos.isEmpty() ? null : candidatos.get(0).getId();
    }
}
