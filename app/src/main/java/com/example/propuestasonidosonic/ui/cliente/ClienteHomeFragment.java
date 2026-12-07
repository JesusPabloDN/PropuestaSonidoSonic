package com.example.propuestasonidosonic.ui.cliente;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import com.example.propuestasonidosonic.R;
import com.example.propuestasonidosonic.SonidoSonicApp;
import com.example.propuestasonidosonic.adapter.PaqueteClienteAdapter;
import com.example.propuestasonidosonic.data.PaqueteRepository;
import com.example.propuestasonidosonic.data.SessionManager;
import com.example.propuestasonidosonic.domain.FiltrosBusqueda;
import com.example.propuestasonidosonic.domain.ReservaClienteUtils;
import com.example.propuestasonidosonic.model.Paquete;
import com.example.propuestasonidosonic.model.Usuario;

import java.util.ArrayList;
import java.util.List;

public class ClienteHomeFragment extends Fragment {

    private TextView tvSaludoCliente;
    private RecyclerView rvPaquetesCliente;
    private View layoutEmptyCatalogo;
    private TextView tvEmptyCatalogo;
    private EditText etBuscarPaqueteCliente;
    private List<Paquete> visibles = new ArrayList<>();
    private String busqueda = "";
    private PaqueteClienteAdapter adapter;

    private PaqueteRepository paqueteRepository;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cliente_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        paqueteRepository = SonidoSonicApp.getApp(requireContext()).getAppContainer().getPaqueteRepository();
        sessionManager = SonidoSonicApp.getApp(requireContext()).getAppContainer().getSessionManager();

        tvSaludoCliente = view.findViewById(R.id.tvSaludoCliente);
        rvPaquetesCliente = view.findViewById(R.id.rvPaquetesCliente);
        layoutEmptyCatalogo = view.findViewById(R.id.layoutEmptyCatalogo);
        tvEmptyCatalogo = view.findViewById(R.id.tvEmptyCatalogo);
        etBuscarPaqueteCliente = view.findViewById(R.id.etBuscarPaqueteCliente);
        if (savedInstanceState != null) {
            busqueda = savedInstanceState.getString("busqueda", "");
        }
        etBuscarPaqueteCliente.setText(busqueda);
        etBuscarPaqueteCliente.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                busqueda = s != null ? s.toString() : "";
                mostrarPaquetes();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Saludo personalizado
        Usuario usuario = sessionManager.getUsuarioActual();
        String nombre = (usuario != null && usuario.getNombre() != null) ? usuario.getNombre() : "Cliente";
        tvSaludoCliente.setText(getString(R.string.saludo_cliente, nombre));

        adapter = new PaqueteClienteAdapter(this::abrirDetallePaquete);
        rvPaquetesCliente.setAdapter(adapter);

        cargarPaquetes();
    }

    private void cargarPaquetes() {
        if (paqueteRepository != null) {
            paqueteRepository.getPaquetes().observe(getViewLifecycleOwner(), paquetes -> {
                visibles = ReservaClienteUtils.paquetesVisibles(paquetes);
                mostrarPaquetes();
            });
        }
    }

    /** Aplica la búsqueda (nombre del paquete o pieza) y muestra la lista o el estado vacío. */
    private void mostrarPaquetes() {
        if (!isAdded() || adapter == null) return;
        boolean hayBusqueda = !busqueda.trim().isEmpty();
        List<Paquete> lista = hayBusqueda
                ? FiltrosBusqueda.filtrarPaquetes(visibles, busqueda, FiltrosBusqueda.PAQUETES_TODOS)
                : visibles;
        adapter.setPaquetes(lista);
        boolean vacio = lista.isEmpty();
        layoutEmptyCatalogo.setVisibility(vacio ? View.VISIBLE : View.GONE);
        rvPaquetesCliente.setVisibility(vacio ? View.GONE : View.VISIBLE);
        tvEmptyCatalogo.setText(hayBusqueda ? R.string.empty_paquetes_sin_resultados : R.string.empty_catalogo);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("busqueda", busqueda);
    }

    private void abrirDetallePaquete(Paquete paquete) {
        if (paquete == null) return;
        Bundle args = new Bundle();
        args.putString("paqueteId", paquete.getId());
        Navigation.findNavController(requireView()).navigate(R.id.action_clienteHome_to_paqueteDetalle, args);
    }
}
