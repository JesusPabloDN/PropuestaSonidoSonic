package com.example.propuestasonidosonic.ui.socio;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.propuestasonidosonic.R;
import com.example.propuestasonidosonic.ui.comun.SelectorHorarioHelper;
import com.example.propuestasonidosonic.SonidoSonicApp;
import com.example.propuestasonidosonic.data.Callback;
import com.example.propuestasonidosonic.data.EquipoRepository;
import com.example.propuestasonidosonic.data.PaqueteRepository;
import com.example.propuestasonidosonic.data.PedidoRepository;
import com.example.propuestasonidosonic.data.SessionManager;
import com.example.propuestasonidosonic.data.UsuarioRepository;
import com.example.propuestasonidosonic.domain.ClienteUtils;
import com.example.propuestasonidosonic.domain.EncargadoUtils;
import com.example.propuestasonidosonic.domain.EstadosPedido;
import com.example.propuestasonidosonic.domain.TicketPago;
import com.example.propuestasonidosonic.model.Paquete;
import com.example.propuestasonidosonic.model.ComponentePaquete;
import com.example.propuestasonidosonic.model.Equipo;
import com.example.propuestasonidosonic.model.Pedido;
import com.example.propuestasonidosonic.model.Usuario;
import com.example.propuestasonidosonic.util.BadgeUtils;
import com.example.propuestasonidosonic.util.CompartirRecibo;
import com.example.propuestasonidosonic.util.FormatUtils;
import com.example.propuestasonidosonic.util.TicketPdf;
import com.example.propuestasonidosonic.util.TicketRender;
import com.example.propuestasonidosonic.impresion.ImpresoraBle;
import com.example.propuestasonidosonic.impresion.PreferenciasImpresora;
import com.example.propuestasonidosonic.impresion.RequisitosBluetooth;
import android.graphics.Bitmap;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import android.widget.Button;
import android.widget.RadioGroup;
import com.google.android.material.radiobutton.MaterialRadioButton;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.example.propuestasonidosonic.data.EventoRepository;
import com.example.propuestasonidosonic.domain.AsistenteUtils;
import com.example.propuestasonidosonic.model.ChecklistItem;
import com.example.propuestasonidosonic.model.Evento;

public class PedidoDetalleFragment extends Fragment {

    private String pedidoId;
    private PedidoRepository pedidoRepository;
    private UsuarioRepository usuarioRepository;
    private EquipoRepository equipoRepository;
    private SessionManager sessionManager;
    private EventoRepository eventoRepository;

    private TextView tvChecklistResumen;
    private TextView tvChecklistObservacionesTitulo;
    private TextView tvChecklistObservacionesLista;

    private MaterialCardView cardRevision;
    private TextView tvRevisionTitulo;
    private TextView tvRevisionMotivo;
    private MaterialButton btnRechazarPedido;
    private MaterialButton btnAprobarPedido;

    private TextView tvNombreEvento;
    private TextView tvFolio;
    private TextView tvEstadoBadge;
    private TextView tvLiquidadoBadge;
    private TextView tvVencimiento;

    private TextView tvClienteNombre;
    private TextView tvClienteTelefono;
    private TextView tvClienteDireccion;
    private TextView tvClienteOrigen;
    private TextView tvClienteNotas;

    private TextView tvPaqueteNombre;
    private TextView tvComponentesLista;

    private TextView tvHorarioFecha;
    private TextView tvHorarioEvento;
    private TextView tvHorarioMontaje;
    private TextView tvHorarioDesmontaje;

    private TextView tvPersonalAsignado;
    private TextView tvAtendidoPor;
    private TextView tvEncargado;
    private TextView tvAvisoEncargado;
    private MaterialButton btnElegirEncargado;

    private MaterialCardView cardEquipoAsignado;
    private TextView tvAvisoAsignacionIncompleta;
    private TextView tvEquipoAsignadoLista;

    private TextView tvTotal;
    private TextView tvEstadoPago;
    private TextView tvDetallePago;
    private MaterialButton btnVerTicket;
    private View tvTituloTicketPago;
    private View layoutBotonesTicket;
    private MaterialButton btnImprimirTicket;
    private MaterialButton btnImprimirDetalle;
    private MaterialButton btnVerDetalle;
    private PaqueteRepository paqueteRepository;
    private View progresoImpresionPedido;
    private TextView tvEstadoImpresionPedido;
    private boolean imprimiendo;
    private final RequisitosBluetooth requisitos = new RequisitosBluetooth(this);

    private MaterialCardView cardCancelacion;
    private TextView tvCancelacionTitulo;
    private TextView tvCanceladoPor;
    private TextView tvMotivoCancelacion;

    private View layoutAcciones;
    private MaterialButton btnConfirmarPago;
    private MaterialButton btnReprogramar;
    private MaterialButton btnCancelar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pedido_detalle, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        pedidoRepository = SonidoSonicApp.getApp(requireContext()).getAppContainer().getPedidoRepository();
        usuarioRepository = SonidoSonicApp.getApp(requireContext()).getAppContainer().getUsuarioRepository();
        equipoRepository = SonidoSonicApp.getApp(requireContext()).getAppContainer().getEquipoRepository();
        sessionManager = SonidoSonicApp.getApp(requireContext()).getAppContainer().getSessionManager();
        eventoRepository = SonidoSonicApp.getApp(requireContext()).getAppContainer().getEventoRepository();
        paqueteRepository = SonidoSonicApp.getApp(requireContext()).getAppContainer().getPaqueteRepository();

        if (getArguments() != null) {
            pedidoId = getArguments().getString("pedidoId");
        }

        if (pedidoId == null) {
            Navigation.findNavController(view).popBackStack();
            return;
        }

        vincularVistas(view);
        cargarPedido();
        observarCambios();
    }

    private void vincularVistas(View view) {
        tvNombreEvento = view.findViewById(R.id.tvNombreEvento);
        tvFolio = view.findViewById(R.id.tvFolio);
        tvEstadoBadge = view.findViewById(R.id.tvEstadoBadge);
        tvLiquidadoBadge = view.findViewById(R.id.tvLiquidadoBadge);
        tvVencimiento = view.findViewById(R.id.tvVencimiento);

        tvClienteNombre = view.findViewById(R.id.tvClienteNombre);
        tvClienteTelefono = view.findViewById(R.id.tvClienteTelefono);
        tvClienteDireccion = view.findViewById(R.id.tvClienteDireccion);
        tvClienteOrigen = view.findViewById(R.id.tvClienteOrigen);
        tvClienteNotas = view.findViewById(R.id.tvClienteNotas);

        tvPaqueteNombre = view.findViewById(R.id.tvPaqueteNombre);
        tvComponentesLista = view.findViewById(R.id.tvComponentesLista);

        tvHorarioFecha = view.findViewById(R.id.tvHorarioFecha);
        tvHorarioEvento = view.findViewById(R.id.tvHorarioEvento);
        tvHorarioMontaje = view.findViewById(R.id.tvHorarioMontaje);
        tvHorarioDesmontaje = view.findViewById(R.id.tvHorarioDesmontaje);

        tvPersonalAsignado = view.findViewById(R.id.tvPersonalAsignado);
        tvAtendidoPor = view.findViewById(R.id.tvAtendidoPor);
        tvEncargado = view.findViewById(R.id.tvEncargado);
        tvAvisoEncargado = view.findViewById(R.id.tvAvisoEncargado);
        btnElegirEncargado = view.findViewById(R.id.btnElegirEncargado);

        cardEquipoAsignado = view.findViewById(R.id.cardEquipoAsignado);
        tvAvisoAsignacionIncompleta = view.findViewById(R.id.tvAvisoAsignacionIncompleta);
        tvEquipoAsignadoLista = view.findViewById(R.id.tvEquipoAsignadoLista);
        tvChecklistResumen = view.findViewById(R.id.tvChecklistResumen);
        tvChecklistObservacionesTitulo = view.findViewById(R.id.tvChecklistObservacionesTitulo);
        tvChecklistObservacionesLista = view.findViewById(R.id.tvChecklistObservacionesLista);

        tvTotal = view.findViewById(R.id.tvTotal);
        tvEstadoPago = view.findViewById(R.id.tvEstadoPago);
        tvDetallePago = view.findViewById(R.id.tvDetallePago);
        btnVerTicket = view.findViewById(R.id.btnVerTicket);
        layoutBotonesTicket = view.findViewById(R.id.layoutBotonesTicket);
        btnImprimirTicket = view.findViewById(R.id.btnImprimirTicket);
        tvTituloTicketPago = view.findViewById(R.id.tvTituloTicketPago);
        btnImprimirDetalle = view.findViewById(R.id.btnImprimirDetalle);
        btnVerDetalle = view.findViewById(R.id.btnVerDetalle);
        progresoImpresionPedido = view.findViewById(R.id.progresoImpresionPedido);
        tvEstadoImpresionPedido = view.findViewById(R.id.tvEstadoImpresionPedido);

        cardRevision = view.findViewById(R.id.cardRevision);
        tvRevisionTitulo = view.findViewById(R.id.tvRevisionTitulo);
        tvRevisionMotivo = view.findViewById(R.id.tvRevisionMotivo);
        btnRechazarPedido = view.findViewById(R.id.btnRechazarPedido);
        btnAprobarPedido = view.findViewById(R.id.btnAprobarPedido);

        cardCancelacion = view.findViewById(R.id.cardCancelacion);
        tvCancelacionTitulo = view.findViewById(R.id.tvCancelacionTitulo);
        tvCanceladoPor = view.findViewById(R.id.tvCanceladoPor);
        tvMotivoCancelacion = view.findViewById(R.id.tvMotivoCancelacion);

        layoutAcciones = view.findViewById(R.id.layoutAcciones);
        btnConfirmarPago = view.findViewById(R.id.btnConfirmarPago);
        btnReprogramar = view.findViewById(R.id.btnReprogramar);
        btnCancelar = view.findViewById(R.id.btnCancelar);
    }

    private void observarCambios() {
        pedidoRepository.getPedidos().observe(getViewLifecycleOwner(), pedidos -> {
            cargarPedido();
        });
    }

    private void cargarPedido() {
        if (!isAdded()) return;

        Pedido pedido = pedidoRepository.getPedidoPorId(pedidoId);
        if (pedido == null) {
            Toast.makeText(requireContext(), "Pedido no encontrado", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(requireView()).popBackStack();
            return;
        }

        Context ctx = requireContext();

        // 0. Solicitud por aprobar
        if (Pedido.ESTADO_POR_APROBAR.equals(pedido.getEstado())) {
            cardRevision.setVisibility(View.VISIBLE);
            // Tarjeta neutra del tema; el acento ambar va solo en el titulo (rol de acento sobre superficie)
            tvRevisionTitulo.setTextColor(BadgeUtils.colorAtributo(ctx, R.attr.colorEstadoPendiente));

            StringBuilder motivo = new StringBuilder(getString(R.string.msg_solicitud_por_aprobar));
            if (pedido.getMotivosRevision() != null) {
                for (String m : pedido.getMotivosRevision()) {
                    motivo.append("\n• ").append(Pedido.MOTIVO_URGENTE.equals(m)
                            ? getString(R.string.motivo_revision_urgente) : m);
                }
            }
            tvRevisionMotivo.setText(motivo.toString());

            btnAprobarPedido.setOnClickListener(v -> mostrarDialogoAprobar(pedido));
            btnRechazarPedido.setOnClickListener(v -> mostrarDialogoRechazar(pedido));
        } else {
            cardRevision.setVisibility(View.GONE);
        }

        // 1. Encabezado
        tvNombreEvento.setText(pedido.getNombreEvento());
        tvFolio.setText(ctx.getString(R.string.folio_formato, pedido.getNumero()));
        BadgeUtils.pintarEstadoPedido(tvEstadoBadge, pedido.getEstado());

        if (pedido.isPagoConfirmado()) {
            tvLiquidadoBadge.setVisibility(View.VISIBLE);
            BadgeUtils.pintarPagado(tvLiquidadoBadge);
        } else {
            tvLiquidadoBadge.setVisibility(View.GONE);
        }

        if (Pedido.ESTADO_POR_APROBAR.equals(pedido.getEstado())) {
            // La solicitud vence si nadie la aprueba antes de que empiece el evento
            long restanteMs = pedido.getInicioMillis() - System.currentTimeMillis();
            tvVencimiento.setVisibility(View.VISIBLE);
            tvVencimiento.setText(ctx.getString(R.string.vence_en_formato, FormatUtils.tiempoRestante(restanteMs)));
            if (restanteMs < 24 * 3600_000L) {
                tvVencimiento.setTextColor(BadgeUtils.colorAtributo(ctx, R.attr.colorEstadoDanado));
            } else {
                tvVencimiento.setTextColor(MaterialColors.getColor(tvVencimiento,
                        com.google.android.material.R.attr.colorOnSurfaceVariant));
            }
        } else {
            tvVencimiento.setVisibility(View.GONE);
        }

        // 2. Cliente
        tvClienteNombre.setText(pedido.getClienteNombre());
        tvClienteNombre.setOnClickListener(v -> {
            if (!isAdded()) return;
            String clave = ClienteUtils.clave(pedido.getClienteId(), pedido.getClienteTelefono(), pedido.getClienteNombre());
            Bundle args = new Bundle();
            args.putString("clienteKey", clave);
            Navigation.findNavController(v).navigate(R.id.action_detalle_to_cliente, args);
        });
        tvClienteTelefono.setText("Tel: " + pedido.getClienteTelefono());
        tvClienteDireccion.setText("Dirección: " + pedido.getDireccion());
        tvClienteOrigen.setText(getString(R.string.label_origen_valor, pedido.getCanalOrigen()));

        if (pedido.getNotas() != null && !pedido.getNotas().trim().isEmpty()) {
            tvClienteNotas.setVisibility(View.VISIBLE);
            tvClienteNotas.setText("Notas: " + pedido.getNotas().trim());
        } else {
            tvClienteNotas.setVisibility(View.GONE);
        }

        // 3. Paquete y Equipo
        tvPaqueteNombre.setText(pedido.getPaqueteNombre() != null ? pedido.getPaqueteNombre() : "");
        StringBuilder sbComp = new StringBuilder();
        if (pedido.getComponentes() != null && !pedido.getComponentes().isEmpty()) {
            for (ComponentePaquete cp : pedido.getComponentes()) {
                if (sbComp.length() > 0) sbComp.append("\n");
                sbComp.append("• ").append(cp.getCantidad()).append(" × ").append(cp.getNombreModelo());
            }
        } else {
            sbComp.append("Sin componentes registrados");
        }
        tvComponentesLista.setText(sbComp.toString());

        // 4. Horario
        tvHorarioFecha.setText(FormatUtils.fechaLarga(pedido.getInicioMillis()));
        int durMin = (int) ((pedido.getFinMillis() - pedido.getInicioMillis()) / 60_000L);
        int durHoras = durMin / 60;
        int durResto = durMin % 60;
        String durTexto = durResto > 0 ? durHoras + " h " + durResto + " min" : durHoras + " h";
        tvHorarioEvento.setText(getString(R.string.label_horario_evento,
                FormatUtils.rangoHorario(pedido.getInicioMillis(), pedido.getFinMillis()), durTexto));

        long bloqIni = pedido.getBloqueoInicioMillis() > 0 ? pedido.getBloqueoInicioMillis() : pedido.getInicioMillis();
        long bloqFin = pedido.getBloqueoFinMillis() > 0 ? pedido.getBloqueoFinMillis() : pedido.getFinMillis();
        tvHorarioMontaje.setText(getString(R.string.label_resumen_montaje,
                FormatUtils.rangoHorario(bloqIni, pedido.getInicioMillis()).split("–")[0]));
        tvHorarioDesmontaje.setText(getString(R.string.label_resumen_desmontaje,
                FormatUtils.rangoHorario(pedido.getFinMillis(), bloqFin).split("–")[1]));

        // 5. Personal Asignado (el encargado de la fiesta va marcado)
        StringBuilder sbOp = new StringBuilder();
        if (pedido.getOperadorIds() != null && !pedido.getOperadorIds().isEmpty()) {
            for (String opId : pedido.getOperadorIds()) {
                Usuario u = usuarioRepository.getUsuarioPorId(opId);
                if (u != null) {
                    if (sbOp.length() > 0) sbOp.append("\n");
                    String rolLabel = getString(Usuario.ROL_SOCIO.equals(u.getRol())
                            ? R.string.rol_socio : R.string.rol_asistente_etiqueta);
                    boolean esEncargado = opId.equals(pedido.getEncargadoId());
                    sbOp.append(getString(esEncargado ? R.string.operador_encargado : R.string.operador_con_rol,
                            u.getNombre(), rolLabel));
                }
            }
        }
        tvPersonalAsignado.setText(sbOp.length() > 0 ? sbOp.toString() : getString(R.string.personal_ninguno));
        mostrarAtendidoYEncargado(pedido);

        // 5b. Equipo Asignado
        boolean tieneEvento = pedido.getEventoId() != null
                || EstadosPedido.ocupaRecursos(pedido.getEstado())
                || EstadosPedido.esRealizado(pedido.getEstado());

        if (!tieneEvento) {
            cardEquipoAsignado.setVisibility(View.GONE);
        } else {
            cardEquipoAsignado.setVisibility(View.VISIBLE);
            tvAvisoAsignacionIncompleta.setVisibility(pedido.isAsignacionIncompleta() ? View.VISIBLE : View.GONE);

            Map<String, Equipo> equiposMap = new HashMap<>();
            if (equipoRepository != null) {
                for (Equipo eq : equipoRepository.listarTodos()) {
                    if (eq != null) equiposMap.put(eq.getId(), eq);
                }
            }

            Map<String, List<Integer>> porModelo = new LinkedHashMap<>();
            int eliminadas = 0;
            if (pedido.getEquipoIds() != null) {
                for (String eqId : pedido.getEquipoIds()) {
                    Equipo eq = equiposMap.get(eqId);
                    if (eq != null) {
                        String nombre = eq.getNombre() != null ? eq.getNombre().trim() : "Equipo";
                        if (!porModelo.containsKey(nombre)) {
                            porModelo.put(nombre, new ArrayList<>());
                        }
                        porModelo.get(nombre).add(eq.getNumeroUnidad());
                    } else {
                        eliminadas++;
                    }
                }
            }

            StringBuilder sbEquipo = new StringBuilder();
            for (Map.Entry<String, List<Integer>> entry : porModelo.entrySet()) {
                List<Integer> nums = entry.getValue();
                Collections.sort(nums);
                StringBuilder numsSb = new StringBuilder();
                for (int i = 0; i < nums.size(); i++) {
                    if (i > 0) numsSb.append(", ");
                    numsSb.append(nums.get(i));
                }
                if (sbEquipo.length() > 0) sbEquipo.append("\n");
                String formato = nums.size() == 1
                        ? ctx.getString(R.string.formato_modelo_unidad_singular, entry.getKey(), numsSb.toString())
                        : ctx.getString(R.string.formato_modelo_unidades, entry.getKey(), numsSb.toString());
                sbEquipo.append("• ").append(formato);
            }

            for (int i = 0; i < eliminadas; i++) {
                if (sbEquipo.length() > 0) sbEquipo.append("\n");
                sbEquipo.append("• ").append(ctx.getString(R.string.unidad_eliminada));
            }

            if (sbEquipo.length() == 0) {
                sbEquipo.append("Sin equipo asignado");
            }
            tvEquipoAsignadoLista.setText(sbEquipo.toString());

            if (pedido.getEventoId() != null && eventoRepository != null) {
                eventoRepository.getEventoPorId(pedido.getEventoId(), new Callback<Evento>() {
                    @Override
                    public void onSuccess(Evento evento) {
                        if (!isAdded() || evento == null) return;
                        List<ChecklistItem> cl = evento.getChecklist();
                        if (cl != null && !cl.isEmpty()) {
                            int[] res = AsistenteUtils.resumenChecklist(cl);
                            tvChecklistResumen.setText(getString(R.string.checklist_resumen_socio_formato,
                                    res[1], res[0], res[2], res[0]));
                            tvChecklistResumen.setVisibility(View.VISIBLE);

                            if (res[3] > 0) {
                                StringBuilder sbObs = new StringBuilder();
                                for (ChecklistItem it : cl) {
                                    if (it != null && it.getObservacion() != null && !it.getObservacion().trim().isEmpty()) {
                                        if (sbObs.length() > 0) sbObs.append("\n");
                                        sbObs.append("• ").append(it.getNombre()).append(": ").append(it.getObservacion().trim());
                                    }
                                }
                                tvChecklistObservacionesLista.setText(sbObs.toString());
                                tvChecklistObservacionesTitulo.setVisibility(View.VISIBLE);
                                tvChecklistObservacionesLista.setVisibility(View.VISIBLE);
                            } else {
                                tvChecklistObservacionesTitulo.setVisibility(View.GONE);
                                tvChecklistObservacionesLista.setVisibility(View.GONE);
                            }
                        } else {
                            tvChecklistResumen.setVisibility(View.GONE);
                            tvChecklistObservacionesTitulo.setVisibility(View.GONE);
                            tvChecklistObservacionesLista.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        tvChecklistResumen.setVisibility(View.GONE);
                        tvChecklistObservacionesTitulo.setVisibility(View.GONE);
                        tvChecklistObservacionesLista.setVisibility(View.GONE);
                    }
                });
            } else {
                tvChecklistResumen.setVisibility(View.GONE);
                tvChecklistObservacionesTitulo.setVisibility(View.GONE);
                tvChecklistObservacionesLista.setVisibility(View.GONE);
            }
        }

        // 6. Dinero: lo que el cliente debe pagar y si un socio ya confirmó el pago
        tvTotal.setText(getString(R.string.label_monto_a_pagar, FormatUtils.formatoMoneda(pedido.getTotal())));

        // Detalle del paquete: se puede imprimir o compartir en cualquier estado, antes de pagar
        btnImprimirDetalle.setEnabled(!imprimiendo);
        btnImprimirDetalle.setOnClickListener(v -> imprimirDetalle(pedidoRepository.getPedidoPorId(pedidoId)));
        btnVerDetalle.setOnClickListener(v -> compartirDetalle(pedidoRepository.getPedidoPorId(pedidoId)));

        if (pedido.isPagoConfirmado()) {
            tvEstadoPago.setText(R.string.estado_pago_recibido);
            tvEstadoPago.setTextColor(BadgeUtils.colorAtributo(ctx, R.attr.colorEstadoDisponible));
            String quien = pedido.getPagoConfirmadoPorNombre() != null && !pedido.getPagoConfirmadoPorNombre().isEmpty()
                    ? pedido.getPagoConfirmadoPorNombre() : getString(R.string.rol_socio);
            tvDetallePago.setText(getString(R.string.detalle_pago_confirmado,
                    EstadosPedido.etiquetaMetodo(pedido.getMetodoPago()),
                    FormatUtils.fechaHoraCorta(pedido.getFechaPagoMillis()),
                    quien));
            tvDetallePago.setVisibility(View.VISIBLE);
            tvTituloTicketPago.setVisibility(View.VISIBLE);
            layoutBotonesTicket.setVisibility(View.VISIBLE);
            btnVerTicket.setOnClickListener(v -> compartirTicket(pedidoRepository.getPedidoPorId(pedidoId)));
            btnImprimirTicket.setEnabled(!imprimiendo);
            btnImprimirTicket.setOnClickListener(v -> imprimirTicket(pedidoRepository.getPedidoPorId(pedidoId)));
        } else {
            tvTituloTicketPago.setVisibility(View.GONE);
            layoutBotonesTicket.setVisibility(View.GONE);
            if (EstadosPedido.esAceptado(pedido.getEstado())) {
                tvEstadoPago.setText(R.string.estado_pago_pendiente);
                tvEstadoPago.setTextColor(Pedido.ESTADO_POR_COBRAR.equals(pedido.getEstado())
                        ? BadgeUtils.colorError(ctx)
                        : MaterialColors.getColor(tvEstadoPago, com.google.android.material.R.attr.colorOnSurface));
                tvDetallePago.setText(Pedido.ESTADO_POR_COBRAR.equals(pedido.getEstado())
                        ? R.string.detalle_pago_por_cobrar : R.string.detalle_pago_pendiente);
                tvDetallePago.setVisibility(View.VISIBLE);
            } else if (Pedido.ESTADO_POR_APROBAR.equals(pedido.getEstado())) {
                tvEstadoPago.setText(R.string.estado_pago_sin_aprobar);
                tvEstadoPago.setTextColor(MaterialColors.getColor(tvEstadoPago, com.google.android.material.R.attr.colorOnSurfaceVariant));
                tvDetallePago.setVisibility(View.GONE);
            } else {
                tvEstadoPago.setText(R.string.estado_pago_no_aplica);
                tvEstadoPago.setTextColor(MaterialColors.getColor(tvEstadoPago, com.google.android.material.R.attr.colorOnSurfaceVariant));
                tvDetallePago.setVisibility(View.GONE);
            }
        }

        // 7. Cancelación y Rechazo
        if (Pedido.ESTADO_CANCELADO.equals(pedido.getEstado())) {
            cardCancelacion.setVisibility(View.VISIBLE);
            if (tvCancelacionTitulo != null) tvCancelacionTitulo.setText(R.string.seccion_cancelacion);
            tvCanceladoPor.setVisibility(View.VISIBLE);
            tvCanceladoPor.setText(getString(R.string.label_cancelado_por,
                    pedido.getCanceladoPor() != null ? pedido.getCanceladoPor() : "Socio"));
            tvMotivoCancelacion.setText(getString(R.string.label_motivo,
                    pedido.getMotivoCancelacion() != null && !pedido.getMotivoCancelacion().isEmpty()
                            ? pedido.getMotivoCancelacion() : "Sin motivo registrado"));
        } else if (Pedido.ESTADO_RECHAZADO.equals(pedido.getEstado())) {
            cardCancelacion.setVisibility(View.VISIBLE);
            if (tvCancelacionTitulo != null) tvCancelacionTitulo.setText("Rechazo");
            tvCanceladoPor.setVisibility(View.GONE);
            tvMotivoCancelacion.setText(getString(R.string.label_motivo,
                    pedido.getMotivoRechazo() != null && !pedido.getMotivoRechazo().isEmpty()
                            ? pedido.getMotivoRechazo() : "Sin motivo registrado"));
        } else {
            cardCancelacion.setVisibility(View.GONE);
        }

        // 8. Botones según estado
        configurarBotonesAccion(pedido);
    }

    private void mostrarDialogoAprobar(Pedido pedido) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_aprobar_pedido_titulo)
                .setMessage(R.string.dialog_aprobar_pedido_mensaje)
                .setNegativeButton(R.string.dialog_cancelar, null)
                .setPositiveButton(R.string.btn_aprobar, (dialog, which) -> {
                    Usuario socio = sessionManager != null ? sessionManager.getUsuarioActual() : null;
                    pedidoRepository.aprobarPedido(pedido.getId(),
                            socio != null ? socio.getId() : null,
                            socio != null ? socio.getNombre() : null, new Callback<Pedido>() {
                        @Override
                        public void onSuccess(Pedido result) {
                            if (!isAdded()) return;
                            Snackbar.make(requireView(), R.string.snackbar_pedido_aprobado, Snackbar.LENGTH_SHORT).show();
                            cargarPedido();
                        }

                        @Override
                        public void onError(String error) {
                            if (!isAdded()) return;
                            Snackbar.make(requireView(), error, Snackbar.LENGTH_LONG).show();
                        }
                    });
                })
                .show();
    }

    private void mostrarDialogoRechazar(Pedido pedido) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_rechazar_pedido, null);
        TextInputLayout tilMotivo = dialogView.findViewById(R.id.tilMotivoRechazo);
        TextInputEditText etMotivo = dialogView.findViewById(R.id.etMotivoRechazo);

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_rechazar_pedido_titulo)
                .setView(dialogView)
                .setNegativeButton(R.string.dialog_cancelar, null)
                .setPositiveButton(R.string.btn_rechazar, null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnConfirmar = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnConfirmar.setOnClickListener(v -> {
                String motivo = etMotivo.getText() != null ? etMotivo.getText().toString().trim() : "";
                if (motivo.length() < 3) {
                    tilMotivo.setError(getString(R.string.err_motivo_minimo_3));
                    return;
                }
                tilMotivo.setError(null);
                dialog.dismiss();

                pedidoRepository.rechazarPedido(pedido.getId(), motivo, new Callback<Pedido>() {
                    @Override
                    public void onSuccess(Pedido result) {
                        if (!isAdded()) return;
                        Snackbar.make(requireView(), R.string.snackbar_pedido_rechazado, Snackbar.LENGTH_SHORT).show();
                        cargarPedido();
                    }

                    @Override
                    public void onError(String error) {
                        if (!isAdded()) return;
                        Snackbar.make(requireView(), error, Snackbar.LENGTH_LONG).show();
                    }
                });
            });
        });
        dialog.show();
    }

    private void configurarBotonesAccion(Pedido pedido) {
        long ahora = System.currentTimeMillis();
        boolean confirmarPago = EstadosPedido.puedeConfirmarPago(pedido);
        boolean reprogramar = EstadosPedido.puedeReprogramarse(pedido, ahora);
        // Una solicitud por aprobar se rechaza desde su tarjeta; cancelar aplica a pedidos confirmados
        boolean cancelar = Pedido.ESTADO_CONFIRMADO.equals(pedido.getEstado())
                && EstadosPedido.puedeCancelarse(pedido, ahora);

        btnConfirmarPago.setVisibility(confirmarPago ? View.VISIBLE : View.GONE);
        btnReprogramar.setVisibility(reprogramar ? View.VISIBLE : View.GONE);
        btnCancelar.setVisibility(cancelar ? View.VISIBLE : View.GONE);
        layoutAcciones.setVisibility(confirmarPago || reprogramar || cancelar ? View.VISIBLE : View.GONE);

        if (confirmarPago) {
            btnConfirmarPago.setOnClickListener(v -> mostrarDialogoConfirmarPago(pedido));
        }
        if (reprogramar) {
            btnReprogramar.setOnClickListener(v -> mostrarDialogoReprogramar(pedido));
        }
        if (cancelar) {
            btnCancelar.setText(R.string.btn_cancelar_pedido);
            btnCancelar.setOnClickListener(v -> mostrarDialogoCancelar(pedido));
        }
    }

    private void mostrarDialogoConfirmarPago(Pedido pedido) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_confirmar_pago, null);
        TextView tvMonto = dialogView.findViewById(R.id.tvMontoConfirmar);
        TextView tvConcepto = dialogView.findViewById(R.id.tvConceptoConfirmar);
        TextView tvError = dialogView.findViewById(R.id.tvErrorMetodo);
        MaterialButtonToggleGroup toggleMetodo = dialogView.findViewById(R.id.toggleMetodoPago);

        tvMonto.setText(FormatUtils.formatoMoneda(pedido.getTotal()));
        String paquete = pedido.getPaqueteNombre() != null ? pedido.getPaqueteNombre() : "";
        String evento = pedido.getNombreEvento() != null ? pedido.getNombreEvento() : "";
        tvConcepto.setText(paquete.isEmpty() ? evento : paquete + " · " + evento);
        toggleMetodo.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) tvError.setVisibility(View.GONE);
        });

        // Encargado de la fiesta: se pide mientras la fiesta no haya terminado
        View layoutEncargado = dialogView.findViewById(R.id.layoutEncargadoPago);
        RadioGroup rgEncargado = dialogView.findViewById(R.id.rgEncargado);
        TextView tvSinEncargados = dialogView.findViewById(R.id.tvSinEncargados);
        List<Usuario> candidatos = pedido.getFinMillis() > System.currentTimeMillis()
                ? pedidoRepository.candidatosEncargado(pedido.getId())
                : new ArrayList<Usuario>();
        boolean pedirEncargado = pedido.getFinMillis() > System.currentTimeMillis();
        layoutEncargado.setVisibility(pedirEncargado ? View.VISIBLE : View.GONE);
        tvSinEncargados.setVisibility(pedirEncargado && candidatos.isEmpty() ? View.VISIBLE : View.GONE);
        for (int i = 0; i < candidatos.size(); i++) {
            Usuario c = candidatos.get(i);
            MaterialRadioButton rb = new MaterialRadioButton(requireContext());
            rb.setId(View.generateViewId());
            rb.setTag(c.getId());
            rb.setText(textoOperador(c));
            rgEncargado.addView(rb);
            // Se conserva el encargado elegido antes; si solo hay uno, queda elegido
            if (c.getId().equals(pedido.getEncargadoId()) || (candidatos.size() == 1 && pedido.getEncargadoId() == null)) {
                rb.setChecked(true);
            }
        }
        rgEncargado.setOnCheckedChangeListener((group, checkedId) -> tvError.setVisibility(View.GONE));

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_confirmar_pago_titulo)
                .setView(dialogView)
                .setNegativeButton(R.string.dialog_cancelar, null)
                .setPositiveButton(R.string.btn_confirmar_pago_corto, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int checkedId = toggleMetodo.getCheckedButtonId();
            String metodo;
            if (checkedId == R.id.btnMetodoEfectivo) {
                metodo = Pedido.METODO_EFECTIVO;
            } else if (checkedId == R.id.btnMetodoTransferencia) {
                metodo = Pedido.METODO_TRANSFERENCIA;
            } else {
                tvError.setText(R.string.err_metodo_pago);
                tvError.setVisibility(View.VISIBLE);
                return;
            }

            String encargadoId = null;
            View marcado = rgEncargado.findViewById(rgEncargado.getCheckedRadioButtonId());
            if (marcado != null && marcado.getTag() != null) {
                encargadoId = marcado.getTag().toString();
            } else if (!candidatos.isEmpty()) {
                tvError.setText(R.string.err_elegir_encargado);
                tvError.setVisibility(View.VISIBLE);
                return;
            }

            Usuario socio = sessionManager != null ? sessionManager.getUsuarioActual() : null;
            String socioId = socio != null ? socio.getId() : null;
            String socioNombre = socio != null ? socio.getNombre() : null;

            pedidoRepository.confirmarPago(pedido.getId(), metodo, socioId, socioNombre, encargadoId, new Callback<Pedido>() {
                @Override
                public void onSuccess(Pedido result) {
                    if (!isAdded()) return;
                    dialog.dismiss();
                    cargarPedido();
                    // Si este teléfono ya tiene impresora, la acción rápida es imprimir el ticket
                    boolean hayImpresora = new PreferenciasImpresora(requireContext()).hayImpresora();
                    Snackbar.make(requireView(), R.string.msg_pago_confirmado, Snackbar.LENGTH_LONG)
                            .setAction(hayImpresora ? R.string.btn_imprimir : R.string.btn_ticket, snackView -> {
                                if (hayImpresora) {
                                    imprimirTicket(result);
                                } else {
                                    compartirTicket(result);
                                }
                            })
                            .show();
                }

                @Override
                public void onError(String error) {
                    if (!isAdded()) return;
                    tvError.setText(error != null ? error : getString(R.string.err_confirmar_pago));
                    tvError.setVisibility(View.VISIBLE);
                }
            });
        }));

        dialog.show();
    }

    /** "Atendió" (socio que registró o aprobó) y el agente encargado de la fiesta, con su botón. */
    private void mostrarAtendidoYEncargado(Pedido pedido) {
        String atendio = pedido.getAtendidoPorNombre();
        if (atendio != null && !atendio.trim().isEmpty()) {
            tvAtendidoPor.setText(getString(R.string.label_atendido_por, atendio.trim()));
            tvAtendidoPor.setVisibility(View.VISIBLE);
        } else {
            tvAtendidoPor.setVisibility(View.GONE);
        }

        boolean tiene = EncargadoUtils.tieneEncargado(pedido);
        tvEncargado.setText(tiene && pedido.getEncargadoNombre() != null
                ? pedido.getEncargadoNombre() : getString(R.string.encargado_sin_elegir));
        tvEncargado.setTextColor(MaterialColors.getColor(tvEncargado, tiene
                ? com.google.android.material.R.attr.colorOnSurface
                : com.google.android.material.R.attr.colorOnSurfaceVariant));

        boolean puedeElegir = EncargadoUtils.puedeElegir(pedido) && pedido.getFinMillis() > System.currentTimeMillis();
        btnElegirEncargado.setVisibility(puedeElegir ? View.VISIBLE : View.GONE);
        btnElegirEncargado.setText(tiene ? R.string.btn_cambiar_encargado : R.string.btn_elegir_encargado);
        btnElegirEncargado.setOnClickListener(v -> mostrarDialogoEncargado(pedidoRepository.getPedidoPorId(pedidoId)));

        if (EncargadoUtils.faltaEncargado(pedido, System.currentTimeMillis())) {
            boolean hayCandidatos = !pedidoRepository.candidatosEncargado(pedido.getId()).isEmpty();
            tvAvisoEncargado.setText(hayCandidatos ? R.string.aviso_falta_encargado : R.string.aviso_sin_encargados);
            tvAvisoEncargado.setVisibility(View.VISIBLE);
        } else {
            tvAvisoEncargado.setVisibility(View.GONE);
        }
    }

    /** Elegir o cambiar al encargado antes de confirmar el pago (o si la fiesta se acerca sin pago). */
    private void mostrarDialogoEncargado(Pedido pedido) {
        if (!isAdded() || pedido == null) return;
        List<Usuario> candidatos = pedidoRepository.candidatosEncargado(pedido.getId());
        if (candidatos.isEmpty()) {
            Snackbar.make(requireView(), R.string.aviso_sin_encargados, Snackbar.LENGTH_LONG).show();
            return;
        }
        String[] opciones = new String[candidatos.size()];
        int marcado = -1;
        for (int i = 0; i < candidatos.size(); i++) {
            opciones[i] = textoOperador(candidatos.get(i));
            if (candidatos.get(i).getId().equals(pedido.getEncargadoId())) marcado = i;
        }
        final int[] elegido = {marcado};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_elegir_encargado_titulo)
                .setSingleChoiceItems(opciones, marcado, (d, which) -> elegido[0] = which)
                .setNegativeButton(R.string.dialog_cancelar, null)
                .setPositiveButton(R.string.btn_guardar, (d, w) -> {
                    if (elegido[0] < 0) return;
                    Usuario u = candidatos.get(elegido[0]);
                    pedidoRepository.asignarEncargado(pedido.getId(), u.getId(), new Callback<Pedido>() {
                        @Override
                        public void onSuccess(Pedido result) {
                            if (!isAdded()) return;
                            cargarPedido();
                            Snackbar.make(requireView(), getString(R.string.msg_encargado_asignado,
                                    result.getEncargadoNombre()), Snackbar.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(String error) {
                            if (!isAdded()) return;
                            Snackbar.make(requireView(), error, Snackbar.LENGTH_LONG).show();
                        }
                    });
                })
                .show();
    }

    private String textoOperador(Usuario u) {
        String rol = getString(Usuario.ROL_SOCIO.equals(u.getRol()) ? R.string.rol_socio : R.string.rol_asistente_etiqueta);
        return getString(R.string.operador_con_rol, u.getNombre(), rol);
    }

    /** Imprime el ticket del pago en la impresora térmica guardada en este teléfono. */
    private void imprimirTicket(Pedido pedido) {
        if (pedido == null) return;
        imprimirLineas(TicketPago.construir(pedido));
    }

    /** Imprime el detalle del paquete (equipo, horario y precios) para entregarlo antes de pagar. */
    private void imprimirDetalle(Pedido pedido) {
        if (pedido == null) return;
        imprimirLineas(TicketPago.construirDetalle(pedido, paqueteDe(pedido), System.currentTimeMillis()));
    }

    /** Paquete actual del pedido, para desglosar precio base y horas extra (puede ser null). */
    private Paquete paqueteDe(Pedido pedido) {
        if (paqueteRepository == null || pedido == null || pedido.getPaqueteId() == null) return null;
        try {
            return paqueteRepository.getPaquetePorId(pedido.getPaqueteId());
        } catch (Exception e) {
            return null;
        }
    }

    private void imprimirLineas(List<TicketPago.Linea> lineas) {
        if (!isAdded() || imprimiendo || lineas == null || lineas.isEmpty()) return;
        PreferenciasImpresora preferencias = new PreferenciasImpresora(requireContext());
        if (!preferencias.hayImpresora()) {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.impresora_no_configurada_titulo)
                    .setMessage(R.string.impresora_no_configurada_mensaje)
                    .setNegativeButton(R.string.dialog_cancelar, null)
                    .setPositiveButton(R.string.btn_configurar_impresora, (d, w) ->
                            Navigation.findNavController(requireView()).navigate(R.id.impresoraFragment))
                    .show();
            return;
        }
        requisitos.conRequisitos(() -> enviarAImpresora(lineas, preferencias.getDireccion()));
    }

    private void enviarAImpresora(List<TicketPago.Linea> lineas, String direccion) {
        if (!isAdded() || imprimiendo) return;
        // Si el ticket pasa de 150 mm (paquetes con mucho equipo) se imprime en varias tiras
        List<Bitmap> partes = TicketRender.generarPartes(requireContext(), lineas);
        if (partes.isEmpty()) return;
        imprimiendo = true;
        habilitarBotonesImpresion(false);
        progresoImpresionPedido.setVisibility(View.VISIBLE);
        mostrarEstadoImpresion(getString(R.string.impresora_preparando), false);
        imprimirParte(partes, 0, direccion);
    }

    private void imprimirParte(List<Bitmap> partes, int indice, String direccion) {
        final int total = partes.size();
        ImpresoraBle.imprimir(requireContext(), direccion, partes.get(indice), new ImpresoraBle.Listener() {
            @Override
            public void onProgreso(String mensaje) {
                if (isAdded() && getView() != null) mostrarEstadoImpresion(conParte(mensaje), false);
            }

            @Override
            public void onTerminado(boolean confirmado) {
                if (!isAdded() || getView() == null) {
                    imprimiendo = false;
                    return;
                }
                if (indice + 1 < total) {
                    // Pausa breve para que la impresora termine de avanzar el papel antes de la siguiente tira
                    getView().postDelayed(() -> {
                        if (isAdded() && getView() != null) {
                            imprimirParte(partes, indice + 1, direccion);
                        } else {
                            imprimiendo = false;
                        }
                    }, 1500);
                    return;
                }
                imprimiendo = false;
                String mensaje = total > 1
                        ? getString(R.string.impresora_partes_listo, total)
                        : getString(confirmado ? R.string.impresora_listo : R.string.impresora_enviado_sin_confirmar);
                terminarImpresion(mensaje, false);
            }

            @Override
            public void onError(String mensaje) {
                imprimiendo = false;
                if (!isAdded() || getView() == null) return;
                terminarImpresion(conParte(mensaje), true);
            }

            private String conParte(String mensaje) {
                return total > 1 ? getString(R.string.impresora_parte, indice + 1, total, mensaje) : mensaje;
            }
        });
    }

    private void habilitarBotonesImpresion(boolean habilitar) {
        btnImprimirTicket.setEnabled(habilitar);
        btnImprimirDetalle.setEnabled(habilitar);
    }

    private void terminarImpresion(String mensaje, boolean error) {
        progresoImpresionPedido.setVisibility(View.GONE);
        habilitarBotonesImpresion(true);
        mostrarEstadoImpresion(mensaje, error);
    }

    private void mostrarEstadoImpresion(String mensaje, boolean error) {
        tvEstadoImpresionPedido.setVisibility(View.VISIBLE);
        tvEstadoImpresionPedido.setText(mensaje);
        tvEstadoImpresionPedido.setTextColor(error
                ? BadgeUtils.colorError(requireContext())
                : MaterialColors.getColor(tvEstadoImpresionPedido, com.google.android.material.R.attr.colorOnSurface));
    }

    private void compartirTicket(Pedido pedido) {
        if (!isAdded() || pedido == null) return;
        try {
            File pdf = TicketPdf.generar(requireContext(), pedido);
            CompartirRecibo.compartir(requireContext(), pdf, getString(R.string.titulo_compartir_ticket));
        } catch (Exception e) {
            Snackbar.make(requireView(), R.string.err_generar_recibo, Snackbar.LENGTH_SHORT).show();
        }
    }

    /** PDF del detalle del paquete, para mandarlo por WhatsApp o imprimirlo desde otra app. */
    private void compartirDetalle(Pedido pedido) {
        if (!isAdded() || pedido == null) return;
        try {
            File pdf = TicketPdf.generarDetalle(requireContext(), pedido, paqueteDe(pedido));
            CompartirRecibo.compartir(requireContext(), pdf, getString(R.string.titulo_compartir_detalle));
        } catch (Exception e) {
            Snackbar.make(requireView(), R.string.err_generar_recibo, Snackbar.LENGTH_SHORT).show();
        }
    }

    private void mostrarDialogoReprogramar(Pedido pedido) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_reprogramar_pedido, null);
        MaterialButton btnFecha = dialogView.findViewById(R.id.btnSeleccionarFechaReprog);
        ChipGroup chipHorarios = dialogView.findViewById(R.id.chipGroupHorariosReprog);
        View sinHorarios = dialogView.findViewById(R.id.layoutSinHorariosReprog);
        ChipGroup chipAlternativas = dialogView.findViewById(R.id.chipGroupAlternativasReprog);

        final Long[] nuevoInicioHolder = new Long[]{null};

        SelectorHorarioHelper helper = new SelectorHorarioHelper(
                requireContext(),
                getParentFragmentManager(),
                pedidoRepository,
                btnFecha,
                chipHorarios,
                sinHorarios,
                chipAlternativas,
                new SelectorHorarioHelper.OnHorarioSeleccionadoListener() {
                    @Override
                    public void onHorarioSeleccionado(long inicioMillis) {
                        nuevoInicioHolder[0] = inicioMillis;
                    }

                    @Override
                    public void onHorarioLimpiado() {
                        nuevoInicioHolder[0] = null;
                    }
                }
        );

        int durMin = (int) ((pedido.getFinMillis() - pedido.getInicioMillis()) / 60_000L);
        helper.setConfiguracion(pedido.getPaqueteId(), durMin, pedido.getId());
        helper.setFechaSeleccionada(pedido.getInicioMillis(), null);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_reprogramar_titulo)
                .setView(dialogView)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton(R.string.btn_confirmar_reprogramacion, (dialog, which) -> {
                    if (nuevoInicioHolder[0] == null) {
                        Toast.makeText(requireContext(), R.string.err_horario_no_seleccionado, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    pedidoRepository.reprogramarReserva(pedido.getId(), nuevoInicioHolder[0], new Callback<Pedido>() {
                        @Override
                        public void onSuccess(Pedido result) {
                            if (!isAdded()) return;
                            Toast.makeText(requireContext(), R.string.toast_reprogramado_exito, Toast.LENGTH_SHORT).show();
                            cargarPedido();
                        }

                        @Override
                        public void onError(String error) {
                            if (!isAdded()) return;
                            new MaterialAlertDialogBuilder(requireContext())
                                    .setTitle("No se pudo reprogramar")
                                    .setMessage(error)
                                    .setPositiveButton("Aceptar", null)
                                    .show();
                        }
                    });
                })
                .show();
    }

    private void mostrarDialogoCancelar(Pedido pedido) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_cancelar_pedido, null);
        MaterialButtonToggleGroup toggleQuien = dialogView.findViewById(R.id.toggleQuienCancela);
        TextInputEditText etMotivo = dialogView.findViewById(R.id.etMotivoCancelacion);

        final String[] quienCancelaHolder = new String[]{Pedido.CANCELA_CLIENTE};

        toggleQuien.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnCancelaSocios) {
                quienCancelaHolder[0] = Pedido.CANCELA_SOCIO;
            } else {
                quienCancelaHolder[0] = Pedido.CANCELA_CLIENTE;
            }
        });

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_cancelar_titulo)
                .setView(dialogView)
                .setNegativeButton("No cancelar", null)
                .setPositiveButton(R.string.btn_confirmar_cancelacion, (dialog, which) -> {
                    String motivo = (etMotivo.getText() != null) ? etMotivo.getText().toString().trim() : "";
                    pedidoRepository.cancelarReserva(pedido.getId(), quienCancelaHolder[0], motivo, new Callback<Pedido>() {
                        @Override
                        public void onSuccess(Pedido result) {
                            if (!isAdded()) return;
                            Toast.makeText(requireContext(), R.string.toast_cancelado_exito, Toast.LENGTH_SHORT).show();
                            cargarPedido();
                        }

                        @Override
                        public void onError(String error) {
                            if (!isAdded()) return;
                            new MaterialAlertDialogBuilder(requireContext())
                                    .setTitle("Error al cancelar")
                                    .setMessage(error)
                                    .setPositiveButton("Aceptar", null)
                                    .show();
                        }
                    });
                })
                .show();
    }
}
