package com.example.propuestasonidosonic.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.propuestasonidosonic.R;
import com.example.propuestasonidosonic.domain.AsistenteUtils;
import com.example.propuestasonidosonic.model.Evento;
import com.example.propuestasonidosonic.model.Pedido;
import com.example.propuestasonidosonic.util.BadgeUtils;
import com.example.propuestasonidosonic.util.FormatUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Tarjetas de los eventos del asistente, con la misma forma que las de Pedidos del socio. */
public class EventoAsistenteAdapter extends RecyclerView.Adapter<EventoAsistenteAdapter.EventoViewHolder> {

    public interface OnEventoClickListener {
        void onEventoClick(Pedido pedido);
    }

    private final List<Pedido> pedidos = new ArrayList<>();
    private final Map<String, Evento> eventosPorId = new HashMap<>();
    private long ahora;
    private boolean esPestanaPasados;
    private String asistenteId;
    private final OnEventoClickListener listener;

    public EventoAsistenteAdapter(OnEventoClickListener listener) {
        this.listener = listener;
    }

    public void setDatos(List<Pedido> nuevosPedidos, Map<String, Evento> eventos, long ahora,
                         boolean esPestanaPasados, String asistenteId) {
        this.pedidos.clear();
        if (nuevosPedidos != null) {
            this.pedidos.addAll(nuevosPedidos);
        }
        this.eventosPorId.clear();
        if (eventos != null) {
            this.eventosPorId.putAll(eventos);
        }
        this.ahora = ahora;
        this.esPestanaPasados = esPestanaPasados;
        this.asistenteId = asistenteId;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_evento_asistente, parent, false);
        return new EventoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventoViewHolder holder, int position) {
        Pedido pedido = pedidos.get(position);
        Evento evento = (pedido.getEventoId() != null) ? eventosPorId.get(pedido.getEventoId()) : null;
        holder.bind(pedido, evento, ahora, esPestanaPasados, asistenteId, listener);
    }

    @Override
    public int getItemCount() {
        return pedidos.size();
    }

    static class EventoViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvFolio;
        private final TextView tvCliente;
        private final TextView tvNombreEvento;
        private final TextView tvBadgeHoy;
        private final TextView tvBadgeChecklist;
        private final TextView tvFechaEvento;
        private final TextView tvHorariosEvento;
        private final TextView tvDireccionEvento;
        private final TextView tvPaqueteEvento;
        private final TextView tvEncargadoEvento;
        private final TextView tvBadgeEncargado;

        EventoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFolio = itemView.findViewById(R.id.tvFolio);
            tvCliente = itemView.findViewById(R.id.tvCliente);
            tvNombreEvento = itemView.findViewById(R.id.tvNombreEvento);
            tvBadgeHoy = itemView.findViewById(R.id.tvBadgeHoy);
            tvBadgeChecklist = itemView.findViewById(R.id.tvBadgeChecklist);
            tvFechaEvento = itemView.findViewById(R.id.tvFechaEvento);
            tvHorariosEvento = itemView.findViewById(R.id.tvHorariosEvento);
            tvDireccionEvento = itemView.findViewById(R.id.tvDireccionEvento);
            tvPaqueteEvento = itemView.findViewById(R.id.tvPaqueteEvento);
            tvEncargadoEvento = itemView.findViewById(R.id.tvEncargadoEvento);
            tvBadgeEncargado = itemView.findViewById(R.id.tvBadgeEncargado);
        }

        void bind(Pedido p, Evento ev, long ahora, boolean esPestanaPasados, String asistenteId,
                  OnEventoClickListener listener) {
            Context ctx = itemView.getContext();
            tvFolio.setText(ctx.getString(R.string.folio_formato, p.getNumero()));
            tvCliente.setText(ctx.getString(R.string.pedido_cliente_separador,
                    p.getClienteNombre() != null ? p.getClienteNombre() : ""));
            tvNombreEvento.setText(p.getNombreEvento());
            tvFechaEvento.setText(FormatUtils.fechaLarga(p.getInicioMillis()));

            String horaLlegada = FormatUtils.hora(AsistenteUtils.llegadaMillis(p));
            String horaIni = FormatUtils.hora(p.getInicioMillis());
            String horaFin = FormatUtils.hora(p.getFinMillis());
            tvHorariosEvento.setText(ctx.getString(R.string.horario_asistente_formato,
                    horaLlegada, horaIni, horaFin));

            tvDireccionEvento.setText(p.getDireccion());
            tvPaqueteEvento.setText(p.getPaqueteNombre());

            // Encargado de la fiesta
            boolean soyEncargado = asistenteId != null && asistenteId.equals(p.getEncargadoId());
            String encargado = p.getEncargadoNombre();
            tvEncargadoEvento.setText(encargado != null && !encargado.trim().isEmpty()
                    ? ctx.getString(R.string.encargado_formato, encargado.trim())
                    : ctx.getString(R.string.encargado_formato, ctx.getString(R.string.encargado_sin_elegir)));
            tvBadgeEncargado.setVisibility(soyEncargado ? View.VISIBLE : View.GONE);
            if (soyEncargado) {
                BadgeUtils.pintar(tvBadgeEncargado,
                        BadgeUtils.colorAtributo(ctx, com.google.android.material.R.attr.colorOnPrimaryContainer),
                        BadgeUtils.colorAtributo(ctx, com.google.android.material.R.attr.colorPrimaryContainer));
            }

            // Insignia "Hoy"
            if (AsistenteUtils.esHoy(p, ahora)) {
                tvBadgeHoy.setVisibility(View.VISIBLE);
                BadgeUtils.pintar(tvBadgeHoy,
                        BadgeUtils.colorAtributo(ctx, R.attr.colorOnEstadoDisponibleContainer),
                        BadgeUtils.colorAtributo(ctx, R.attr.colorEstadoDisponibleContainer));
            } else {
                tvBadgeHoy.setVisibility(View.GONE);
            }

            // Insignia de checklist (para pasados o si ya tiene checklist)
            boolean tieneChecklist = (ev != null && ev.getChecklist() != null && !ev.getChecklist().isEmpty());
            if (esPestanaPasados || tieneChecklist) {
                String estado = AsistenteUtils.estadoChecklist(ev != null ? ev.getChecklist() : null);
                int colorTxt, colorBg;
                if ("Completo".equals(estado)) {
                    colorTxt = BadgeUtils.colorAtributo(ctx, R.attr.colorOnEstadoDisponibleContainer);
                    colorBg = BadgeUtils.colorAtributo(ctx, R.attr.colorEstadoDisponibleContainer);
                } else if ("En evento".equals(estado)) {
                    colorTxt = BadgeUtils.colorAtributo(ctx, R.attr.colorOnEstadoRentadoContainer);
                    colorBg = BadgeUtils.colorAtributo(ctx, R.attr.colorEstadoRentadoContainer);
                } else if ("Pendiente".equals(estado)) {
                    colorTxt = BadgeUtils.colorAtributo(ctx, R.attr.colorOnEstadoPendienteContainer);
                    colorBg = BadgeUtils.colorAtributo(ctx, R.attr.colorEstadoPendienteContainer);
                } else {
                    colorTxt = BadgeUtils.colorAtributo(ctx, com.google.android.material.R.attr.colorOnSurfaceVariant);
                    colorBg = BadgeUtils.colorAtributo(ctx, com.google.android.material.R.attr.colorSurfaceContainerHighest);
                }
                tvBadgeChecklist.setVisibility(View.VISIBLE);
                tvBadgeChecklist.setText(estado);
                BadgeUtils.pintar(tvBadgeChecklist, colorTxt, colorBg);
            } else {
                tvBadgeChecklist.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEventoClick(p);
                }
            });
        }
    }
}
