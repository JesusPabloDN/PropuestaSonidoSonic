package com.example.propuestasonidosonic.impresion;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.core.location.LocationManagerCompat;
import androidx.fragment.app.Fragment;

import com.example.propuestasonidosonic.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Antes de buscar o imprimir revisa, en orden: Bluetooth de bajo consumo disponible, permisos
 * ("Dispositivos cercanos" en Android 12+ o ubicación en Android 11-), Bluetooth encendido y,
 * en Android 11 o anterior, la ubicación activada. Si todo está listo ejecuta la acción.
 *
 * Debe crearse como campo del Fragment (antes de onCreate) porque registra los launchers.
 */
public final class RequisitosBluetooth {

    private final Fragment fragment;
    private final ActivityResultLauncher<String[]> permisosLauncher;
    private final ActivityResultLauncher<Intent> activarBluetoothLauncher;
    private Runnable accionPendiente;

    public RequisitosBluetooth(Fragment fragment) {
        this.fragment = fragment;
        this.permisosLauncher = fragment.registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(), resultado -> {
                    if (!fragment.isAdded()) return;
                    if (tienePermisos()) {
                        continuar();
                    } else {
                        accionPendiente = null;
                        aviso(R.string.impresora_sin_permiso_titulo, R.string.impresora_sin_permiso_mensaje, true);
                    }
                });
        this.activarBluetoothLauncher = fragment.registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), r -> {
                    if (!fragment.isAdded()) return;
                    BluetoothAdapter adaptador = adaptador();
                    if (adaptador != null && adaptador.isEnabled()) {
                        continuar();
                    } else {
                        accionPendiente = null;
                        aviso(R.string.impresora_bluetooth_apagado_titulo, R.string.impresora_bluetooth_apagado_mensaje, false);
                    }
                });
    }

    /** Ejecuta la acción cuando el teléfono está listo para usar la impresora. */
    public void conRequisitos(Runnable accion) {
        Context ctx = fragment.requireContext();
        if (!ctx.getPackageManager().hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE) || adaptador() == null) {
            aviso(R.string.impresora_sin_ble_titulo, R.string.impresora_sin_ble_mensaje, false);
            return;
        }
        accionPendiente = accion;
        continuar();
    }

    public BluetoothAdapter adaptador() {
        BluetoothManager manager = (BluetoothManager) fragment.requireContext().getSystemService(Context.BLUETOOTH_SERVICE);
        return manager != null ? manager.getAdapter() : null;
    }

    private static String[] permisosNecesarios() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return new String[]{Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT};
        }
        return new String[]{Manifest.permission.ACCESS_FINE_LOCATION};
    }

    private boolean tienePermisos() {
        for (String p : permisosNecesarios()) {
            if (ContextCompat.checkSelfPermission(fragment.requireContext(), p) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private void continuar() {
        Runnable accion = accionPendiente;
        if (accion == null) return;
        if (!tienePermisos()) {
            permisosLauncher.launch(permisosNecesarios());
            return;
        }
        BluetoothAdapter adaptador = adaptador();
        if (adaptador == null || !adaptador.isEnabled()) {
            activarBluetoothLauncher.launch(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE));
            return;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S && !ubicacionActiva()) {
            // En Android 11 o anterior el teléfono no encuentra dispositivos BLE con la ubicación apagada
            accionPendiente = null;
            new MaterialAlertDialogBuilder(fragment.requireContext())
                    .setTitle(R.string.impresora_ubicacion_titulo)
                    .setMessage(R.string.impresora_ubicacion_mensaje)
                    .setNegativeButton(R.string.dialog_cancelar, null)
                    .setPositiveButton(R.string.impresora_abrir_ajustes, (d, w) ->
                            fragment.startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)))
                    .show();
            return;
        }
        accionPendiente = null;
        accion.run();
    }

    private boolean ubicacionActiva() {
        LocationManager lm = (LocationManager) fragment.requireContext().getSystemService(Context.LOCATION_SERVICE);
        return lm != null && LocationManagerCompat.isLocationEnabled(lm);
    }

    public void aviso(int titulo, int mensaje, boolean ofrecerAjustesApp) {
        MaterialAlertDialogBuilder b = new MaterialAlertDialogBuilder(fragment.requireContext())
                .setTitle(titulo)
                .setMessage(mensaje)
                .setPositiveButton(R.string.dialog_aceptar_impresora, null);
        if (ofrecerAjustesApp) {
            b.setNeutralButton(R.string.impresora_abrir_ajustes, (d, w) -> {
                Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                i.setData(Uri.fromParts("package", fragment.requireContext().getPackageName(), null));
                fragment.startActivity(i);
            });
        }
        b.show();
    }
}
