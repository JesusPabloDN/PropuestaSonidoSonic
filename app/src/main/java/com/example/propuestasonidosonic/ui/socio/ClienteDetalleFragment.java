package com.example.propuestasonidosonic.ui.socio;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.propuestasonidosonic.R;
import com.example.propuestasonidosonic.SonidoSonicApp;
import com.example.propuestasonidosonic.adapter.PedidoAdapter;
import com.example.propuestasonidosonic.data.AppContainer;
import com.example.propuestasonidosonic.data.PedidoRepository;
import com.example.propuestasonidosonic.data.UsuarioRepository;
import com.example.propuestasonidosonic.data.Callback;
import com.example.propuestasonidosonic.data.SessionManager;
import com.example.propuestasonidosonic.domain.ClienteUtils;
import com.example.propuestasonidosonic.domain.ContactoUtils;
import com.example.propuestasonidosonic.model.Pedido;
import com.example.propuestasonidosonic.model.Usuario;
import com.example.propuestasonidosonic.util.FormatUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class ClienteDetalleFragment extends Fragment {

    private String clienteKey = "";

    private TextView tvClienteDetalleNombre;
    private TextView tvClienteDetalleTelefono;
    private TextView tvClienteDetalleCorreo;
    private MaterialButton btnLlamarCliente;
    private MaterialButton btnWhatsAppCliente;
    private MaterialButton btnRestablecerContrasena;
    private SessionManager sessionManager;

    private TextView tvKpiPedidos;
    private TextView tvKpiPagado;
    private TextView tvKpiSaldo;

    private TextView tvSinPedidosCliente;
    private RecyclerView rvPedidosCliente;
    private PedidoAdapter pedidoAdapter;

    private PedidoRepository pedidoRepository;
    private UsuarioRepository usuarioRepository;

    private List<Pedido> todosLosPedidos = new ArrayList<>();
    private List<Usuario> todosLosUsuarios = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cliente_detalle, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            clienteKey = getArguments().getString("clienteKey", "");
        }

        AppContainer appContainer = SonidoSonicApp.getApp(requireContext()).getAppContainer();
        pedidoRepository = appContainer.getPedidoRepository();
        usuarioRepository = appContainer.getUsuarioRepository();
        sessionManager = appContainer.getSessionManager();

        tvClienteDetalleNombre = view.findViewById(R.id.tvClienteDetalleNombre);
        tvClienteDetalleTelefono = view.findViewById(R.id.tvClienteDetalleTelefono);
        tvClienteDetalleCorreo = view.findViewById(R.id.tvClienteDetalleCorreo);
        btnLlamarCliente = view.findViewById(R.id.btnLlamarCliente);
        btnWhatsAppCliente = view.findViewById(R.id.btnWhatsAppCliente);
        btnRestablecerContrasena = view.findViewById(R.id.btnRestablecerContrasena);

        tvKpiPedidos = view.findViewById(R.id.tvKpiPedidos);
        tvKpiPagado = view.findViewById(R.id.tvKpiPagado);
        tvKpiSaldo = view.findViewById(R.id.tvKpiSaldo);

        tvSinPedidosCliente = view.findViewById(R.id.tvSinPedidosCliente);
        rvPedidosCliente = view.findViewById(R.id.rvPedidosCliente);

        rvPedidosCliente.setLayoutManager(new LinearLayoutManager(requireContext()));
        pedidoAdapter = new PedidoAdapter(pedido -> {
            if (!isAdded()) return;
            Bundle args = new Bundle();
            args.putString("pedidoId", pedido.getId());
            NavHostFragment.findNavController(this).navigate(R.id.action_cliente_to_pedido, args);
        });
        rvPedidosCliente.setAdapter(pedidoAdapter);

        observarDatos();
    }

    private void observarDatos() {
        if (pedidoRepository != null) {
            pedidoRepository.getPedidos().observe(getViewLifecycleOwner(), pedidos -> {
                todosLosPedidos = pedidos != null ? new ArrayList<>(pedidos) : new ArrayList<>();
                actualizarUI();
            });
        }

        if (usuarioRepository != null) {
            usuarioRepository.getUsuarios().observe(getViewLifecycleOwner(), usuarios -> {
                todosLosUsuarios = usuarios != null ? new ArrayList<>(usuarios) : new ArrayList<>();
                actualizarUI();
            });
        }
    }

    private void actualizarUI() {
        if (!isAdded()) return;

        List<ClienteUtils.ResumenCliente> resumenes = ClienteUtils.resumenes(todosLosPedidos, todosLosUsuarios);
        ClienteUtils.ResumenCliente cliente = null;
        for (ClienteUtils.ResumenCliente r : resumenes) {
            if (r.getClave().equals(clienteKey)) {
                cliente = r;
                break;
            }
        }

        List<Pedido> pedidosCliente = ClienteUtils.pedidosDelCliente(todosLosPedidos, clienteKey);

        if (cliente != null) {
            tvClienteDetalleNombre.setText(cliente.getNombre());
            // El ícono de teléfono ya indica qué es; sin el prefijo "Tel:"
            tvClienteDetalleTelefono.setText(ClienteUtils.formatoTelefono(cliente.getTelefono()));

            if (cliente.getCorreo() != null && !cliente.getCorreo().trim().isEmpty()) {
                tvClienteDetalleCorreo.setVisibility(View.VISIBLE);
                tvClienteDetalleCorreo.setText(cliente.getCorreo().trim());
            } else {
                tvClienteDetalleCorreo.setVisibility(View.GONE);
            }

            final String t10 = ClienteUtils.telefono10(cliente.getTelefono());
            if (!t10.isEmpty()) {
                btnLlamarCliente.setEnabled(true);
                btnLlamarCliente.setOnClickListener(v -> {
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + t10));
                    try {
                        startActivity(intent);
                    } catch (ActivityNotFoundException | SecurityException e) {
                        Snackbar.make(requireView(), R.string.msg_no_app, Snackbar.LENGTH_SHORT).show();
                    }
                });

                btnWhatsAppCliente.setEnabled(true);
                btnWhatsAppCliente.setOnClickListener(v -> {
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse("https://wa.me/52" + t10));
                    try {
                        startActivity(intent);
                    } catch (ActivityNotFoundException | SecurityException e) {
                        Snackbar.make(requireView(), R.string.msg_no_app, Snackbar.LENGTH_SHORT).show();
                    }
                });
            } else {
                btnLlamarCliente.setEnabled(false);
                btnWhatsAppCliente.setEnabled(false);
            }

            // Restablecer contraseña: solo para clientes con cuenta registrada en la app
            Usuario cuentaCliente = buscarCuentaCliente(cliente.getClienteId());
            if (cuentaCliente != null) {
                btnRestablecerContrasena.setVisibility(View.VISIBLE);
                btnRestablecerContrasena.setOnClickListener(v -> confirmarRestablecerContrasena(cuentaCliente));
            } else {
                btnRestablecerContrasena.setVisibility(View.GONE);
            }

            tvKpiPedidos.setText(String.valueOf(cliente.getPedidosValidos()));
            tvKpiPagado.setText(FormatUtils.formatoMoneda(cliente.getTotalPagadoNeto()));
            tvKpiSaldo.setText(FormatUtils.formatoMoneda(cliente.getSaldoPendiente()));
        }

        if (pedidosCliente.isEmpty()) {
            tvSinPedidosCliente.setVisibility(View.VISIBLE);
            rvPedidosCliente.setVisibility(View.GONE);
        } else {
            tvSinPedidosCliente.setVisibility(View.GONE);
            rvPedidosCliente.setVisibility(View.VISIBLE);
            pedidoAdapter.setDatos(pedidosCliente, PedidoAdapter.TAB_HISTORIAL);
        }
    }

    private Usuario buscarCuentaCliente(String clienteId) {
        if (clienteId == null || clienteId.trim().isEmpty()) return null;
        for (Usuario u : todosLosUsuarios) {
            if (clienteId.equals(u.getId()) && Usuario.ROL_CLIENTE.equals(u.getRol())) {
                return u;
            }
        }
        return null;
    }

    private void confirmarRestablecerContrasena(Usuario cuentaCliente) {
        if (!isAdded()) return;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_restablecer_titulo)
                .setMessage(getString(R.string.dialog_restablecer_mensaje, cuentaCliente.getNombre()))
                .setNegativeButton(R.string.dialog_cancelar, null)
                .setPositiveButton(R.string.btn_restablecer, (d, w) -> restablecerContrasena(cuentaCliente))
                .show();
    }

    private void restablecerContrasena(Usuario cuentaCliente) {
        Usuario socio = sessionManager != null ? sessionManager.getUsuarioActual() : null;
        String socioId = socio != null ? socio.getId() : null;
        usuarioRepository.restablecerContrasenaTemporal(socioId, cuentaCliente.getId(), new Callback<String>() {
            @Override
            public void onSuccess(String temporal) {
                if (!isAdded()) return;
                mostrarContrasenaTemporal(cuentaCliente, temporal);
            }

            @Override
            public void onError(String mensaje) {
                if (!isAdded()) return;
                Snackbar.make(requireView(), mensaje, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    /** Muestra la contraseña temporal con opciones para enviarla por WhatsApp o copiarla. */
    private void mostrarContrasenaTemporal(Usuario cuentaCliente, String temporal) {
        String mensaje = ContactoUtils.mensajeContrasenaTemporal(cuentaCliente.getNombre(), temporal);
        String url = ContactoUtils.urlWhatsApp(cuentaCliente.getTelefono(), mensaje);
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_temporal_titulo)
                .setMessage(getString(R.string.dialog_temporal_mensaje, temporal))
                .setNeutralButton(R.string.btn_copiar, (d, w) -> {
                    ClipboardManager portapapeles = (ClipboardManager) requireContext()
                            .getSystemService(Context.CLIPBOARD_SERVICE);
                    if (portapapeles != null) {
                        portapapeles.setPrimaryClip(ClipData.newPlainText(
                                getString(R.string.dialog_temporal_titulo), temporal));
                        Snackbar.make(requireView(), R.string.snackbar_contrasena_copiada, Snackbar.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.btn_cerrar, null);
        if (!url.isEmpty()) {
            builder.setPositiveButton(R.string.btn_enviar_whatsapp, (d, w) -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                } catch (ActivityNotFoundException | SecurityException e) {
                    Snackbar.make(requireView(), R.string.msg_no_app, Snackbar.LENGTH_SHORT).show();
                }
            });
        }
        builder.setCancelable(false).show();
    }
}
