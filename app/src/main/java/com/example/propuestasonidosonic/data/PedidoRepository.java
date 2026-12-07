package com.example.propuestasonidosonic.data;

import androidx.lifecycle.LiveData;
import com.example.propuestasonidosonic.domain.ResultadoDisponibilidad;
import com.example.propuestasonidosonic.domain.SolicitudReserva;
import com.example.propuestasonidosonic.model.Pedido;
import com.example.propuestasonidosonic.model.Usuario;

import java.util.List;

public interface PedidoRepository {
    LiveData<List<Pedido>> getPedidos();
    Pedido getPedidoPorId(String id);
    List<Pedido> obtenerTodos();

    /** Desde la app queda "Por aprobar"; registrado por un socio queda "Confirmado". */
    void crearReserva(SolicitudReserva solicitud, Callback<Pedido> callback);
    /** Un socio aprueba una solicitud de la app; queda registrado como quien atendió el pedido. */
    void aprobarPedido(String pedidoId, String socioId, String socioNombre, Callback<Pedido> callback);

    default void aprobarPedido(String pedidoId, Callback<Pedido> callback) {
        aprobarPedido(pedidoId, null, null, callback);
    }
    void rechazarPedido(String pedidoId, String motivo, Callback<Pedido> callback);
    void cancelarReserva(String pedidoId, String canceladoPor, String motivo, Callback<Pedido> callback);
    void reprogramarReserva(String pedidoId, long nuevoInicioMillis, Callback<Pedido> callback);

    /** Un socio confirma que ya recibió el pago del cliente (efectivo o transferencia). */
    void confirmarPago(String pedidoId, String metodo, String socioId, String socioNombre,
                       String encargadoId, Callback<Pedido> callback);

    default void confirmarPago(String pedidoId, String metodo, String socioId, String socioNombre, Callback<Pedido> callback) {
        confirmarPago(pedidoId, metodo, socioId, socioNombre, null, callback);
    }

    /**
     * Elige al agente encargado de la fiesta entre los operadores asignados que están disponibles
     * ese día (ver domain/EncargadoUtils). Se puede cambiar mientras el pedido siga vigente.
     */
    void asignarEncargado(String pedidoId, String encargadoId, Callback<Pedido> callback);

    /** Operadores del pedido que pueden ser encargados (activos y disponibles el día del evento). */
    List<Usuario> candidatosEncargado(String pedidoId);

    /** Vence solicitudes no aprobadas y cierra los eventos que ya terminaron. */
    int actualizarEstadosPorTiempo();

    List<Pedido> obtenerReservasActivasDeOperador(String operadorId, long desdeMillis, long hastaMillis);

    // Consultas síncronas para la interfaz
    ResultadoDisponibilidad evaluarDisponibilidad(String paqueteId, long inicioMillis, int duracionMin, String ignorarPedidoId);
    List<Long> consultarHorarios(String paqueteId, long unMomentoDelDia, int duracionMin, String ignorarPedidoId);
    List<Long> consultarAlternativas(String paqueteId, long desdeMillis, int duracionMin, int max);
    void reasignarUnidades(Callback<Void> callback);
}
