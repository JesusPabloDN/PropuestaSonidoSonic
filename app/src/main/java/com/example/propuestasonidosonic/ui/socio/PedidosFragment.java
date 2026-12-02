package com.example.propuestasonidosonic.ui.socio;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.propuestasonidosonic.R;
import com.example.propuestasonidosonic.SonidoSonicApp;
import com.example.propuestasonidosonic.adapter.PedidoAdapter;
import com.example.propuestasonidosonic.data.PedidoRepository;
import com.example.propuestasonidosonic.domain.EstadosPedido;
import com.example.propuestasonidosonic.domain.FiltrosBusqueda;
import com.example.propuestasonidosonic.util.DropdownUtils;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.example.propuestasonidosonic.model.Pedido;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class PedidosFragment extends Fragment implements PedidoAdapter.OnPedidoClickListener {

    private static final String KEY_SELECTED_TAB = "key_selected_tab_pedidos";
    private static final long INTERVALO_REFRESCO_MS = 30_000L;
    private static final String KEY_BUSQUEDA = "key_busqueda_pedidos";
    private static final String KEY_FILTRO_PAGO = "key_filtro_pago_pedidos";

    private TabLayout tabsPedidos;
    private RecyclerView rvPedidos;
    private LinearLayout layoutEmptyPedidos;
    private TextView tvEmptyMensaje;
    private FloatingActionButton fabNuevoPedido;
    private EditText etBuscarPedido;
    private MaterialAutoCompleteTextView spFiltroPagoPedidos;

    private String busqueda = "";
    private int filtroPago = FiltrosBusqueda.PEDIDOS_TODOS;

    private PedidoAdapter adapter;
    private PedidoRepository pedidoRepository;

    private int tabSeleccionada = 0;
    private final List<Pedido> todosLosPedidos = new ArrayList<>();

    private final Handler refreshHandler = new Handler(Looper.getMainLooper());
    private final Runnable refreshRunnable = new Runnable() {
        @Override
        public void run() {
            if (isAdded() && pedidoRepository != null) {
                pedidoRepository.actualizarEstadosPorTiempo();
                aplicarFiltroYActualizar();
                refreshHandler.postDelayed(this, INTERVALO_REFRESCO_MS);
            }
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pedidos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        pedidoRepository = SonidoSonicApp.getApp(requireContext()).getAppContainer().getPedidoRepository();

        if (savedInstanceState != null) {
            tabSeleccionada = savedInstanceState.getInt(KEY_SELECTED_TAB, 0);
            busqueda = savedInstanceState.getString(KEY_BUSQUEDA, "");
            filtroPago = savedInstanceState.getInt(KEY_FILTRO_PAGO, FiltrosBusqueda.PEDIDOS_TODOS);
        }

        vincularVistas(view);
        configurarTabs();
        configurarBusqueda();
        configurarRecyclerView();
        configurarFab();
        observarPedidos();
    }

    private void vincularVistas(View view) {
        tabsPedidos = view.findViewById(R.id.tabsPedidos);
        rvPedidos = view.findViewById(R.id.rvPedidos);
        layoutEmptyPedidos = view.findViewById(R.id.layoutEmptyPedidos);
        tvEmptyMensaje = view.findViewById(R.id.tvEmptyMensaje);
        fabNuevoPedido = view.findViewById(R.id.fabNuevoPedido);
        etBuscarPedido = view.findViewById(R.id.etBuscarPedido);
        spFiltroPagoPedidos = view.findViewById(R.id.spFiltroPagoPedidos);
    }

    private void configurarBusqueda() {
        List<String> opciones = new ArrayList<>();
        opciones.add(getString(R.string.filtro_pedidos_todos));
        opciones.add(getString(R.string.filtro_pedidos_pago_pendiente));
        opciones.add(getString(R.string.filtro_pedidos_pagados));
        spFiltroPagoPedidos.setAdapter(new ArrayAdapter<>(requireContext(), R.layout.item_dropdown, opciones));
        filtroPago = DropdownUtils.seleccionar(spFiltroPagoPedidos, filtroPago);
        spFiltroPagoPedidos.setOnItemClickListener((parent, v, position, id) -> {
            filtroPago = position;
            aplicarFiltroYActualizar();
        });

        etBuscarPedido.setText(busqueda);
        etBuscarPedido.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                busqueda = s != null ? s.toString() : "";
                aplicarFiltroYActualizar();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void configurarTabs() {
        tabsPedidos.removeAllTabs();
        tabsPedidos.addTab(tabsPedidos.newTab().setText(R.string.tab_pedidos_por_aprobar));
        tabsPedidos.addTab(tabsPedidos.newTab().setText(R.string.tab_pedidos_confirmados));
        tabsPedidos.addTab(tabsPedidos.newTab().setText(R.string.tab_pedidos_por_cobrar));
        tabsPedidos.addTab(tabsPedidos.newTab().setText(R.string.tab_pedidos_historial));

        TabLayout.Tab tab = tabsPedidos.getTabAt(tabSeleccionada);
        if (tab != null) {
            tab.select();
        }

        tabsPedidos.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                tabSeleccionada = tab.getPosition();
                aplicarFiltroYActualizar();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void configurarRecyclerView() {
        adapter = new PedidoAdapter(this);
        rvPedidos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvPedidos.setAdapter(adapter);
    }

    private void configurarFab() {
        fabNuevoPedido.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_pedidos_to_nuevoPedido);
        });
    }

    private void observarPedidos() {
        pedidoRepository.getPedidos().observe(getViewLifecycleOwner(), pedidos -> {
            todosLosPedidos.clear();
            if (pedidos != null) {
                todosLosPedidos.addAll(pedidos);
            }
            aplicarFiltroYActualizar();
        });
    }

    private void aplicarFiltroYActualizar() {
        if (!isAdded()) return;

        List<Pedido> filtrados = new ArrayList<>();

        if (tabSeleccionada == PedidoAdapter.TAB_POR_APROBAR) {
            tvEmptyMensaje.setText(R.string.empty_pedidos_por_aprobar);
            for (Pedido p : todosLosPedidos) {
                if (Pedido.ESTADO_POR_APROBAR.equals(p.getEstado())) {
                    filtrados.add(p);
                }
            }
            // La que vence primero (evento más próximo) arriba
            Collections.sort(filtrados, Comparator.comparingLong(Pedido::getInicioMillis));
        } else if (tabSeleccionada == PedidoAdapter.TAB_CONFIRMADOS) {
            tvEmptyMensaje.setText(R.string.empty_pedidos_confirmados);
            for (Pedido p : todosLosPedidos) {
                if (Pedido.ESTADO_CONFIRMADO.equals(p.getEstado())) {
                    filtrados.add(p);
                }
            }
            // Ordenar por fecha del evento (el más próximo arriba)
            Collections.sort(filtrados, Comparator.comparingLong(Pedido::getInicioMillis));
        } else if (tabSeleccionada == PedidoAdapter.TAB_POR_COBRAR) {
            tvEmptyMensaje.setText(R.string.empty_pedidos_por_cobrar);
            for (Pedido p : todosLosPedidos) {
                if (Pedido.ESTADO_POR_COBRAR.equals(p.getEstado())) {
                    filtrados.add(p);
                }
            }
            // El cobro más antiguo arriba
            Collections.sort(filtrados, Comparator.comparingLong(Pedido::getInicioMillis));
        } else {
            tvEmptyMensaje.setText(R.string.empty_pedidos_historial);
            for (Pedido p : todosLosPedidos) {
                String st = p.getEstado();
                if (Pedido.ESTADO_FINALIZADO.equals(st) || EstadosPedido.esDescartado(st)) {
                    filtrados.add(p);
                }
            }
            // Ordenar por fecha de actualización (el más reciente arriba)
            Collections.sort(filtrados, new Comparator<Pedido>() {
                @Override
                public int compare(Pedido o1, Pedido o2) {
                    return Long.compare(o2.getFechaActualizacion(), o1.getFechaActualizacion());
                }
            });
        }

        // Búsqueda y filtro del pago sobre la pestaña actual
        boolean hayBusqueda = !busqueda.trim().isEmpty() || filtroPago != FiltrosBusqueda.PEDIDOS_TODOS;
        boolean pestanaConPedidos = !filtrados.isEmpty();
        filtrados = FiltrosBusqueda.filtrarPedidos(filtrados, busqueda, filtroPago);
        if (hayBusqueda && pestanaConPedidos && filtrados.isEmpty()) {
            tvEmptyMensaje.setText(R.string.empty_pedidos_sin_resultados);
        }

        if (filtrados.isEmpty()) {
            rvPedidos.setVisibility(View.GONE);
            layoutEmptyPedidos.setVisibility(View.VISIBLE);
        } else {
            layoutEmptyPedidos.setVisibility(View.GONE);
            rvPedidos.setVisibility(View.VISIBLE);
        }

        adapter.setDatos(filtrados, tabSeleccionada);
    }

    @Override
    public void onPedidoClick(Pedido pedido) {
        if (pedido == null || !isAdded()) return;
        Bundle args = new Bundle();
        args.putString("pedidoId", pedido.getId());
        Navigation.findNavController(requireView()).navigate(R.id.action_pedidos_to_detalle, args);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (pedidoRepository != null) {
            pedidoRepository.actualizarEstadosPorTiempo();
            aplicarFiltroYActualizar();
        }
        refreshHandler.postDelayed(refreshRunnable, INTERVALO_REFRESCO_MS);
    }

    @Override
    public void onPause() {
        super.onPause();
        refreshHandler.removeCallbacks(refreshRunnable);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        refreshHandler.removeCallbacksAndMessages(null);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_TAB, tabSeleccionada);
        outState.putString(KEY_BUSQUEDA, busqueda);
        outState.putInt(KEY_FILTRO_PAGO, filtroPago);
    }
}
