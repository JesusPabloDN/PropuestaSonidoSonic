package com.example.propuestasonidosonic;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.propuestasonidosonic.data.AppContainer;
import com.example.propuestasonidosonic.data.SessionManager;
import com.example.propuestasonidosonic.domain.PerfilUtils;
import com.example.propuestasonidosonic.model.Usuario;
import com.example.propuestasonidosonic.util.ThemeHelper;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;

import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private MaterialToolbar toolbar;
    private BottomNavigationView bottomNavigationView;
    private NavController navController;
    private AppBarConfiguration appBarConfiguration;

    private LinearLayout drawerHeader;
    private TextView tvDrawerInitials;
    private TextView tvDrawerUserName;
    private TextView tvDrawerUserRole;
    private TextView tvDrawerUserEmail;
    private TextView tvDrawerSeccionGestion;
    private LinearLayout drawerItemEquipo;
    private LinearLayout drawerItemClientes;
    private TextView tvDrawerSeccionCuentaNegocio;
    private LinearLayout drawerItemPerfil;
    private LinearLayout drawerItemPoliticas;
    private LinearLayout drawerItemImpresora;
    private TextView tvDrawerSeccionInformacion;
    private LinearLayout drawerItemAyuda;
    private LinearLayout drawerItemAcercaDe;
    private LinearLayout drawerItemTheme;
    private ImageView ivDrawerThemeIcon;
    private TextView tvDrawerThemeLabel;
    private MaterialSwitch switchDrawerTema;
    private View dividerDrawerGestion;
    private LinearLayout drawerItemLogout;
    private TextView tvDrawerVersion;
    private TextView tvChipRol;
    private View dividerToolbar;

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawerLayout), (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            findViewById(R.id.main_content).setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            View barraInferior = findViewById(R.id.bottomNavigationView);
            android.view.ViewGroup.MarginLayoutParams margenesBarra = (android.view.ViewGroup.MarginLayoutParams) barraInferior.getLayoutParams();
            margenesBarra.bottomMargin = systemBars.bottom + getResources().getDimensionPixelSize(R.dimen.spacing_small);
            barraInferior.setLayoutParams(margenesBarra);

            // Bajar el encabezado del drawer para que no quede pegado a la barra de estado
            int extraTopSpacing = getResources().getDimensionPixelSize(R.dimen.spacing_xlarge);
            int extraBottomSpacing = getResources().getDimensionPixelSize(R.dimen.spacing_medium);
            findViewById(R.id.drawerView).setPadding(0, systemBars.top + extraTopSpacing, 0, systemBars.bottom + extraBottomSpacing);
            return windowInsets;
        });

        AppContainer appContainer = SonidoSonicApp.getApp(this).getAppContainer();
        sessionManager = appContainer.getSessionManager();

        drawerLayout = findViewById(R.id.drawerLayout);
        toolbar = findViewById(R.id.toolbar);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        tvDrawerUserName = findViewById(R.id.tvDrawerUserName);
        tvDrawerUserRole = findViewById(R.id.tvDrawerUserRole);
        drawerHeader = findViewById(R.id.drawerHeader);
        tvDrawerInitials = findViewById(R.id.tvDrawerInitials);
        tvDrawerUserEmail = findViewById(R.id.tvDrawerUserEmail);
        tvDrawerSeccionGestion = findViewById(R.id.tvDrawerSeccionGestion);
        drawerItemEquipo = findViewById(R.id.drawerItemEquipo);
        drawerItemClientes = findViewById(R.id.drawerItemClientes);
        tvDrawerSeccionCuentaNegocio = findViewById(R.id.tvDrawerSeccionCuentaNegocio);
        drawerItemPerfil = findViewById(R.id.drawerItemPerfil);
        drawerItemPoliticas = findViewById(R.id.drawerItemPoliticas);
        drawerItemImpresora = findViewById(R.id.drawerItemImpresora);
        tvDrawerSeccionInformacion = findViewById(R.id.tvDrawerSeccionInformacion);
        drawerItemAyuda = findViewById(R.id.drawerItemAyuda);
        drawerItemAcercaDe = findViewById(R.id.drawerItemAcercaDe);
        drawerItemTheme = findViewById(R.id.drawerItemTheme);
        ivDrawerThemeIcon = findViewById(R.id.ivDrawerThemeIcon);
        tvDrawerThemeLabel = findViewById(R.id.tvDrawerThemeLabel);
        switchDrawerTema = findViewById(R.id.switchDrawerTema);
        dividerDrawerGestion = findViewById(R.id.dividerDrawerGestion);
        drawerItemLogout = findViewById(R.id.drawerItemLogout);
        tvDrawerVersion = findViewById(R.id.tvDrawerVersion);
        tvChipRol = findViewById(R.id.tvChipRol);
        dividerToolbar = findViewById(R.id.dividerToolbar);

        setSupportActionBar(toolbar);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
        }

        // Definir destinos de nivel superior (con ícono hamburguesa que abre el drawer)
        Set<Integer> topLevelDestinations = new HashSet<>();
        topLevelDestinations.add(R.id.nav_dashboard);
        topLevelDestinations.add(R.id.nav_inventario);
        topLevelDestinations.add(R.id.nav_agenda);
        topLevelDestinations.add(R.id.nav_pedidos);
        topLevelDestinations.add(R.id.nav_finanzas);
        topLevelDestinations.add(R.id.clienteHomeFragment);
        topLevelDestinations.add(R.id.nav_cliente_pedidos);
        topLevelDestinations.add(R.id.asistenteHomeFragment);
        topLevelDestinations.add(R.id.nav_asistente_disponibilidad);

        appBarConfiguration = new AppBarConfiguration.Builder(topLevelDestinations)
                .setOpenableLayout(drawerLayout)
                .build();

        NavigationUI.setupWithNavController(toolbar, navController, appBarConfiguration);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (navController == null) {
                return false;
            }
            int currentId = navController.getCurrentDestination() != null
                    ? navController.getCurrentDestination().getId() : 0;
            if (currentId == itemId) {
                return true;
            }

            Usuario usuario = sessionManager.getUsuarioActual();
            String rol = usuario != null ? usuario.getRol() : null;

            if (Usuario.ROL_CLIENTE.equals(rol)) {
                if (itemId == R.id.clienteHomeFragment) {
                    navController.popBackStack(R.id.clienteHomeFragment, false);
                    return true;
                }
                NavOptions navOptions = new NavOptions.Builder()
                        .setLaunchSingleTop(true)
                        .setPopUpTo(R.id.clienteHomeFragment, false)
                        .build();
                navController.navigate(itemId, null, navOptions);
                return true;
            } else if (Usuario.ROL_ASISTENTE.equals(rol)) {
                if (itemId == R.id.asistenteHomeFragment) {
                    navController.popBackStack(R.id.asistenteHomeFragment, false);
                    return true;
                }
                NavOptions navOptions = new NavOptions.Builder()
                        .setLaunchSingleTop(true)
                        .setPopUpTo(R.id.asistenteHomeFragment, false)
                        .build();
                navController.navigate(itemId, null, navOptions);
                return true;
            } else {
                if (itemId == R.id.nav_dashboard) {
                    navController.popBackStack(R.id.nav_dashboard, false);
                    return true;
                }
                NavOptions navOptions = new NavOptions.Builder()
                        .setLaunchSingleTop(true)
                        .setPopUpTo(R.id.nav_dashboard, false)
                        .build();
                navController.navigate(itemId, null, navOptions);
                return true;
            }
        });

        bottomNavigationView.setOnItemReselectedListener(item -> {
            // No hacer nada al reseleccionar la pestaña activa
        });

        configurarNavegacionVisibilidad();
        configurarDrawer();
        configurarBackPressed();

        // Si la sesión quedó guardada, se entra directo a la sección del rol
        if (savedInstanceState == null) {
            restaurarSesionGuardada();
        }
    }

    /** Si hay una sesión guardada, abre la sección de su rol en lugar del login. */
    private void restaurarSesionGuardada() {
        Usuario usuario = sessionManager.getUsuarioActual();
        if (usuario == null || navController == null || navController.getCurrentDestination() == null
                || navController.getCurrentDestination().getId() != R.id.loginFragment) {
            return;
        }
        if (Usuario.ROL_SOCIO.equals(usuario.getRol())) {
            navController.navigate(R.id.action_login_to_socio_graph);
        } else if (Usuario.ROL_CLIENTE.equals(usuario.getRol())) {
            navController.navigate(R.id.action_login_to_cliente_graph);
        } else if (Usuario.ROL_ASISTENTE.equals(usuario.getRol())) {
            navController.navigate(R.id.action_login_to_asistente_graph);
        }
    }

    /** Regresa al login cuando la sesión se cierra, desde el menú o porque la cuenta fue deshabilitada. */
    private void irAlLoginSiNoHaySesion() {
        if (navController == null || navController.getCurrentDestination() == null) return;
        int actual = navController.getCurrentDestination().getId();
        if (actual == R.id.loginFragment || actual == R.id.registerFragment) return;
        NavOptions navOptions = new NavOptions.Builder()
                .setPopUpTo(R.id.nav_graph, true)
                .build();
        navController.navigate(R.id.loginFragment, null, navOptions);
    }

    private void configurarNavegacionVisibilidad() {
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            actualizarVisibilidadNavegacion(destination.getId());
        });
    }

    private void actualizarVisibilidadNavegacion(int destinationId) {
        if (destinationId == R.id.loginFragment) {
            toolbar.setVisibility(View.GONE);
            dividerToolbar.setVisibility(View.GONE);
            tvChipRol.setVisibility(View.GONE);
            bottomNavigationView.setVisibility(View.GONE);
            drawerLayout.closeDrawer(GravityCompat.START);
            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
            actualizarResaltadoDrawer(destinationId);
            return;
        } else if (destinationId == R.id.registerFragment) {
            toolbar.setVisibility(View.VISIBLE);
            dividerToolbar.setVisibility(View.VISIBLE);
            tvChipRol.setVisibility(View.GONE);
            bottomNavigationView.setVisibility(View.GONE);
            drawerLayout.closeDrawer(GravityCompat.START);
            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
            actualizarResaltadoDrawer(destinationId);
            return;
        }

        toolbar.setVisibility(View.VISIBLE);
        dividerToolbar.setVisibility(View.VISIBLE);
        drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
        actualizarResaltadoDrawer(destinationId);
        // El chip del rol solo aparece en las pantallas principales (las que abren el menú lateral)
        boolean esPantallaPrincipal = appBarConfiguration != null
                && appBarConfiguration.getTopLevelDestinations().contains(destinationId);
        tvChipRol.setVisibility(esPantallaPrincipal && sessionManager.getUsuarioActual() != null
                ? View.VISIBLE : View.GONE);

        // Pantallas compartidas y secundarias: ocultar bottom navigation
        if (destinationId == R.id.perfilFragment || destinationId == R.id.ayudaFragment ||
            destinationId == R.id.acercaDeFragment || destinationId == R.id.politicasFragment ||
            destinationId == R.id.impresoraFragment ||
            destinationId == R.id.usuariosFragment || destinationId == R.id.clientesFragment) {
            bottomNavigationView.setVisibility(View.GONE);
            return;
        }

        Usuario usuario = sessionManager.getUsuarioActual();
        String rol = usuario != null ? usuario.getRol() : null;

        if (Usuario.ROL_SOCIO.equals(rol)) {
            if (destinationId == R.id.nav_dashboard || destinationId == R.id.nav_inventario ||
                destinationId == R.id.nav_agenda || destinationId == R.id.nav_pedidos ||
                destinationId == R.id.nav_finanzas) {
                bottomNavigationView.setVisibility(View.VISIBLE);
                android.view.MenuItem menuItem = bottomNavigationView.getMenu().findItem(destinationId);
                if (menuItem != null) {
                    menuItem.setChecked(true);
                }
            } else {
                bottomNavigationView.setVisibility(View.GONE);
            }
        } else if (Usuario.ROL_CLIENTE.equals(rol)) {
            if (destinationId == R.id.clienteHomeFragment || destinationId == R.id.nav_cliente_pedidos) {
                bottomNavigationView.setVisibility(View.VISIBLE);
                android.view.MenuItem menuItem = bottomNavigationView.getMenu().findItem(destinationId);
                if (menuItem != null) {
                    menuItem.setChecked(true);
                }
            } else {
                bottomNavigationView.setVisibility(View.GONE);
            }
        } else if (Usuario.ROL_ASISTENTE.equals(rol)) {
            if (destinationId == R.id.asistenteHomeFragment || destinationId == R.id.nav_asistente_disponibilidad) {
                bottomNavigationView.setVisibility(View.VISIBLE);
                android.view.MenuItem menuItem = bottomNavigationView.getMenu().findItem(destinationId);
                if (menuItem != null) {
                    menuItem.setChecked(true);
                }
            } else {
                bottomNavigationView.setVisibility(View.GONE);
            }
        } else {
            bottomNavigationView.setVisibility(View.GONE);
        }
    }

    private void actualizarResaltadoDrawer(int destinationId) {
        resaltarItem(drawerItemEquipo, destinationId == R.id.usuariosFragment);
        resaltarItem(drawerItemClientes, destinationId == R.id.clientesFragment);
        resaltarItem(drawerItemPerfil, destinationId == R.id.perfilFragment);
        resaltarItem(drawerItemPoliticas, destinationId == R.id.politicasFragment);
        resaltarItem(drawerItemImpresora, destinationId == R.id.impresoraFragment);
        resaltarItem(drawerItemAyuda, destinationId == R.id.ayudaFragment);
        resaltarItem(drawerItemAcercaDe, destinationId == R.id.acercaDeFragment);
    }

    private void resaltarItem(LinearLayout item, boolean seleccionado) {
        if (item == null) return;
        item.setBackgroundResource(seleccionado ? R.drawable.bg_drawer_item_activo : R.drawable.bg_drawer_item);
        // Sin seleccionar: texto OnSurface; íconos Primary en Gestión y OnSurfaceVariant en lo demás
        boolean esGestion = item == drawerItemEquipo || item == drawerItemClientes;
        int colorTexto = MaterialColors.getColor(item, seleccionado
                ? com.google.android.material.R.attr.colorOnSecondaryContainer
                : com.google.android.material.R.attr.colorOnSurface);
        int colorIcono = MaterialColors.getColor(item, seleccionado
                ? com.google.android.material.R.attr.colorOnSecondaryContainer
                : esGestion ? androidx.appcompat.R.attr.colorPrimary
                : com.google.android.material.R.attr.colorOnSurfaceVariant);
        for (int i = 0; i < item.getChildCount(); i++) {
            View hijo = item.getChildAt(i);
            if (hijo instanceof ImageView) {
                ImageViewCompat.setImageTintList((ImageView) hijo, ColorStateList.valueOf(colorIcono));
            } else if (hijo instanceof TextView) {
                ((TextView) hijo).setTextColor(colorTexto);
            }
        }
    }

    private void navegarDesdeDrawer(int destinationId) {
        drawerLayout.closeDrawer(GravityCompat.START);
        if (navController != null) {
            int currentId = navController.getCurrentDestination() != null
                    ? navController.getCurrentDestination().getId() : 0;
            if (currentId != destinationId) {
                NavOptions navOptions = new NavOptions.Builder()
                        .setLaunchSingleTop(true)
                        .build();
                navController.navigate(destinationId, null, navOptions);
            }
        }
    }

    private void configurarDrawer() {
        // Observar sesión para datos del usuario en encabezado del drawer y menú por rol
        sessionManager.getUsuarioActualLiveData().observe(this, usuario -> {
            if (usuario != null) {
                tvDrawerInitials.setText(PerfilUtils.iniciales(usuario.getNombre()));
                tvDrawerUserName.setText(usuario.getNombre());
                tvDrawerUserEmail.setText(usuario.getCorreo());
                String rolTexto;
                if (Usuario.ROL_SOCIO.equals(usuario.getRol())) {
                    rolTexto = getString(R.string.drawer_header_rol_socio);
                } else if (Usuario.ROL_CLIENTE.equals(usuario.getRol())) {
                    rolTexto = getString(R.string.drawer_header_rol_cliente);
                } else if (Usuario.ROL_ASISTENTE.equals(usuario.getRol())) {
                    rolTexto = getString(R.string.drawer_header_rol_asistente);
                } else {
                    rolTexto = usuario.getRol();
                }
                tvDrawerUserRole.setText(rolTexto);
                if (Usuario.ROL_SOCIO.equals(usuario.getRol())) {
                    tvChipRol.setText(R.string.tab_socio);
                } else if (Usuario.ROL_CLIENTE.equals(usuario.getRol())) {
                    tvChipRol.setText(R.string.tab_cliente);
                } else if (Usuario.ROL_ASISTENTE.equals(usuario.getRol())) {
                    tvChipRol.setText(R.string.tab_asistente);
                } else {
                    tvChipRol.setText(rolTexto);
                }

                boolean esSocio = Usuario.ROL_SOCIO.equals(usuario.getRol());
                tvDrawerSeccionGestion.setVisibility(esSocio ? View.VISIBLE : View.GONE);
                drawerItemEquipo.setVisibility(esSocio ? View.VISIBLE : View.GONE);
                drawerItemClientes.setVisibility(esSocio ? View.VISIBLE : View.GONE);
                tvDrawerSeccionCuentaNegocio.setVisibility(esSocio ? View.VISIBLE : View.GONE);
                dividerDrawerGestion.setVisibility(esSocio ? View.VISIBLE : View.GONE);
                drawerItemPerfil.setVisibility(View.VISIBLE);
                drawerItemPoliticas.setVisibility(esSocio ? View.VISIBLE : View.GONE);
                drawerItemImpresora.setVisibility(esSocio ? View.VISIBLE : View.GONE);
                tvDrawerSeccionInformacion.setVisibility(View.VISIBLE);
                drawerItemAyuda.setVisibility(View.VISIBLE);
                drawerItemAcercaDe.setVisibility(View.VISIBLE);

                String version = "1.0";
                try {
                    version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
                } catch (Exception ignored) {}
                tvDrawerVersion.setText(getString(R.string.app_version_formato, version));

                bottomNavigationView.getMenu().clear();
                if (Usuario.ROL_SOCIO.equals(usuario.getRol())) {
                    bottomNavigationView.inflateMenu(R.menu.bottom_menu);
                } else if (Usuario.ROL_CLIENTE.equals(usuario.getRol())) {
                    bottomNavigationView.inflateMenu(R.menu.bottom_menu_cliente);
                } else if (Usuario.ROL_ASISTENTE.equals(usuario.getRol())) {
                    bottomNavigationView.inflateMenu(R.menu.bottom_menu_asistente);
                }
            } else {
                tvDrawerInitials.setText("?");
                tvDrawerUserName.setText("");
                tvDrawerUserRole.setText("");
                tvDrawerUserEmail.setText("");
                tvDrawerSeccionGestion.setVisibility(View.GONE);
                drawerItemEquipo.setVisibility(View.GONE);
                drawerItemClientes.setVisibility(View.GONE);
                tvDrawerSeccionCuentaNegocio.setVisibility(View.GONE);
                dividerDrawerGestion.setVisibility(View.GONE);
                drawerItemPerfil.setVisibility(View.GONE);
                drawerItemPoliticas.setVisibility(View.GONE);
                drawerItemImpresora.setVisibility(View.GONE);
                bottomNavigationView.getMenu().clear();
                irAlLoginSiNoHaySesion();
            }

            if (navController != null && navController.getCurrentDestination() != null) {
                actualizarVisibilidadNavegacion(navController.getCurrentDestination().getId());
            }
        });

        drawerHeader.setOnClickListener(v -> navegarDesdeDrawer(R.id.perfilFragment));
        drawerItemEquipo.setOnClickListener(v -> navegarDesdeDrawer(R.id.usuariosFragment));
        drawerItemClientes.setOnClickListener(v -> navegarDesdeDrawer(R.id.clientesFragment));
        drawerItemPerfil.setOnClickListener(v -> navegarDesdeDrawer(R.id.perfilFragment));
        drawerItemPoliticas.setOnClickListener(v -> navegarDesdeDrawer(R.id.politicasFragment));
        drawerItemImpresora.setOnClickListener(v -> navegarDesdeDrawer(R.id.impresoraFragment));
        drawerItemAyuda.setOnClickListener(v -> navegarDesdeDrawer(R.id.ayudaFragment));
        drawerItemAcercaDe.setOnClickListener(v -> navegarDesdeDrawer(R.id.acercaDeFragment));

        // Configurar estado actual de tema en el drawer
        actualizarVistaTema();

        drawerItemTheme.setOnClickListener(v -> {
            boolean darkModeActual = ThemeHelper.isDarkMode(this);
            // El interruptor se mueve antes de que la actividad se recree con el nuevo tema
            switchDrawerTema.setChecked(!darkModeActual);
            ThemeHelper.setDarkMode(this, !darkModeActual);
        });

        drawerItemLogout.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.dialog_cerrar_sesion_titulo)
                    .setMessage(R.string.dialog_cerrar_sesion_mensaje)
                    .setNegativeButton(R.string.dialog_cancelar, null)
                    .setPositiveButton(R.string.dialog_confirmar, (dialog, which) -> {
                        drawerLayout.closeDrawer(GravityCompat.START);
                        // Borra la sesión guardada; el observador de la sesión regresa al login
                        sessionManager.cerrarSesion();
                    })
                    .show();
        });
    }

    /** "Modo oscuro" con interruptor: encendido cuando el tema oscuro está activo. */
    private void actualizarVistaTema() {
        boolean darkMode = ThemeHelper.isDarkMode(this);
        ivDrawerThemeIcon.setImageResource(R.drawable.ic_dark_mode_24);
        tvDrawerThemeLabel.setText(R.string.menu_modo_oscuro);
        switchDrawerTema.setChecked(darkMode);
        drawerItemTheme.setContentDescription(getString(darkMode
                ? R.string.desc_tema_desactivar_oscuro : R.string.desc_tema_activar_oscuro));
    }

    private void configurarBackPressed() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                    return;
                }
                if (navController != null) {
                    int currentId = navController.getCurrentDestination() != null
                            ? navController.getCurrentDestination().getId() : 0;

                    // Si estamos en una de las pantallas secundarias/compartidas, volver atrás
                    if (currentId == R.id.perfilFragment ||
                        currentId == R.id.ayudaFragment ||
                        currentId == R.id.acercaDeFragment ||
                        currentId == R.id.politicasFragment ||
                        currentId == R.id.impresoraFragment) {
                        if (navController.popBackStack()) {
                            return;
                        }
                    }

                    Usuario usuario = sessionManager.getUsuarioActual();
                    String rol = usuario != null ? usuario.getRol() : null;

                    if (Usuario.ROL_CLIENTE.equals(rol)) {
                        if (currentId == R.id.clienteHomeFragment) {
                            moveTaskToBack(true);
                            return;
                        }
                        if (currentId == R.id.nav_cliente_pedidos) {
                            navController.popBackStack(R.id.clienteHomeFragment, false);
                            return;
                        }
                        if (navController.popBackStack()) {
                            return;
                        }
                        moveTaskToBack(true);
                        return;
                    }

                    if (Usuario.ROL_ASISTENTE.equals(rol)) {
                        if (currentId == R.id.asistenteHomeFragment) {
                            moveTaskToBack(true);
                            return;
                        }
                        if (currentId == R.id.nav_asistente_disponibilidad) {
                            navController.popBackStack(R.id.asistenteHomeFragment, false);
                            return;
                        }
                        if (navController.popBackStack()) {
                            return;
                        }
                        moveTaskToBack(true);
                        return;
                    }

                    if (currentId == R.id.nav_dashboard ||
                        currentId == R.id.clienteHomeFragment ||
                        currentId == R.id.asistenteHomeFragment) {
                        moveTaskToBack(true);
                        return;
                    }
                    if (currentId == R.id.nav_inventario ||
                        currentId == R.id.nav_agenda ||
                        currentId == R.id.nav_pedidos ||
                        currentId == R.id.nav_finanzas) {
                        navController.popBackStack(R.id.nav_dashboard, false);
                        return;
                    }
                    if (navController.popBackStack()) {
                        return;
                    }
                }
                moveTaskToBack(true);
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }
}
