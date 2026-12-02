package com.example.propuestasonidosonic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.propuestasonidosonic.data.Callback;
import com.example.propuestasonidosonic.data.SessionManager;
import com.example.propuestasonidosonic.data.memory.InMemoryUsuarioRepository;
import com.example.propuestasonidosonic.domain.ContactoUtils;
import com.example.propuestasonidosonic.domain.FiltrosBusqueda;
import com.example.propuestasonidosonic.model.ComponentePaquete;
import com.example.propuestasonidosonic.model.Paquete;
import com.example.propuestasonidosonic.model.Pedido;
import com.example.propuestasonidosonic.model.Usuario;
import com.example.propuestasonidosonic.util.Config;
import com.example.propuestasonidosonic.util.ContrasenaHash;
import com.example.propuestasonidosonic.util.ContrasenaTemporal;
import com.example.propuestasonidosonic.util.PasswordValidator;

import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Etapa 10: buscador de Paquetes y Pedidos, y recuperación de contraseña del cliente. */
public class Etapa10RedisenoUnitTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    // ---------- Buscador y filtro de Paquetes ----------

    private Paquete paquete(String nombre, boolean activo, String... piezas) {
        Paquete p = new Paquete();
        p.setNombre(nombre);
        p.setActivo(activo);
        List<ComponentePaquete> comps = new ArrayList<>();
        for (String pieza : piezas) {
            comps.add(new ComponentePaquete(pieza.toLowerCase(), pieza, "Bocinas", 1));
        }
        p.setComponentes(comps);
        return p;
    }

    @Test
    public void paquetes_buscaPorNombreSinAcentosNiMayusculas() {
        List<Paquete> lista = Arrays.asList(
                paquete("Paquete Básico", true, "Bocina"),
                paquete("Boda Premium", true, "Micrófono"));
        List<Paquete> r = FiltrosBusqueda.filtrarPaquetes(lista, "  BASICO ", FiltrosBusqueda.PAQUETES_TODOS);
        assertEquals(1, r.size());
        assertEquals("Paquete Básico", r.get(0).getNombre());
    }

    @Test
    public void paquetes_buscaPorNombreDeUnaPieza() {
        List<Paquete> lista = Arrays.asList(
                paquete("2 Bocinas", true, "Bocina"),
                paquete("Paquete 01", true, "Micrófono"));
        List<Paquete> r = FiltrosBusqueda.filtrarPaquetes(lista, "microfono", FiltrosBusqueda.PAQUETES_TODOS);
        assertEquals(1, r.size());
        assertEquals("Paquete 01", r.get(0).getNombre());
    }

    @Test
    public void paquetes_filtraActivosEInactivosYOrdenaPorNombre() {
        List<Paquete> lista = Arrays.asList(
                paquete("Zeta", true),
                paquete("Alfa", true),
                paquete("Media", false));
        List<Paquete> activos = FiltrosBusqueda.filtrarPaquetes(lista, "", FiltrosBusqueda.PAQUETES_ACTIVOS);
        assertEquals(2, activos.size());
        assertEquals("Alfa", activos.get(0).getNombre());
        assertEquals("Zeta", activos.get(1).getNombre());

        List<Paquete> inactivos = FiltrosBusqueda.filtrarPaquetes(lista, null, FiltrosBusqueda.PAQUETES_INACTIVOS);
        assertEquals(1, inactivos.size());
        assertEquals("Media", inactivos.get(0).getNombre());

        assertEquals(3, FiltrosBusqueda.filtrarPaquetes(lista, "", FiltrosBusqueda.PAQUETES_TODOS).size());
        assertTrue(FiltrosBusqueda.filtrarPaquetes(null, "x", FiltrosBusqueda.PAQUETES_TODOS).isEmpty());
    }

    // ---------- Buscador y filtro de Pedidos ----------

    private Pedido pedido(long numero, String cliente, String evento, String paquete, boolean pagado) {
        Pedido p = new Pedido();
        p.setNumero(numero);
        p.setClienteNombre(cliente);
        p.setNombreEvento(evento);
        p.setPaqueteNombre(paquete);
        p.setPagoConfirmado(pagado);
        return p;
    }

    @Test
    public void pedidos_buscaPorFolioClienteEventoOPaquete() {
        List<Pedido> lista = Arrays.asList(
                pedido(1005, "José Pérez", "Evento Prueba 1", "2 Bocinas", false),
                pedido(1004, "Susana Horia", "Boda de mi prima", "Paquete 01", true));
        assertEquals(1004, FiltrosBusqueda.filtrarPedidos(lista, "#1004", FiltrosBusqueda.PEDIDOS_TODOS).get(0).getNumero());
        assertEquals(1005, FiltrosBusqueda.filtrarPedidos(lista, "jose", FiltrosBusqueda.PEDIDOS_TODOS).get(0).getNumero());
        assertEquals(1004, FiltrosBusqueda.filtrarPedidos(lista, "BODA", FiltrosBusqueda.PEDIDOS_TODOS).get(0).getNumero());
        assertEquals(1005, FiltrosBusqueda.filtrarPedidos(lista, "bocinas", FiltrosBusqueda.PEDIDOS_TODOS).get(0).getNumero());
        assertTrue(FiltrosBusqueda.filtrarPedidos(lista, "inexistente", FiltrosBusqueda.PEDIDOS_TODOS).isEmpty());
    }

    @Test
    public void pedidos_filtraPorPagoYConservaElOrden() {
        List<Pedido> lista = Arrays.asList(
                pedido(1, "A", "E1", "P", false),
                pedido(2, "B", "E2", "P", true),
                pedido(3, "C", "E3", "P", false));
        List<Pedido> pendientes = FiltrosBusqueda.filtrarPedidos(lista, "", FiltrosBusqueda.PEDIDOS_PAGO_PENDIENTE);
        assertEquals(2, pendientes.size());
        assertEquals(1, pendientes.get(0).getNumero());
        assertEquals(3, pendientes.get(1).getNumero());
        List<Pedido> pagados = FiltrosBusqueda.filtrarPedidos(lista, "", FiltrosBusqueda.PEDIDOS_PAGADOS);
        assertEquals(1, pagados.size());
        assertEquals(2, pagados.get(0).getNumero());
    }

    // ---------- Contraseña temporal ----------

    @Test
    public void contrasenaTemporal_cumpleFormatoYRequisitos() {
        for (int i = 0; i < 200; i++) {
            String t = ContrasenaTemporal.generar();
            assertEquals(8, t.length());
            assertTrue(t, t.matches("[A-HJ-NP-Z][a-km-np-z]{4}#[2-9]{2}"));
            assertTrue(t, PasswordValidator.isValid(t));
        }
        assertNotEquals(ContrasenaTemporal.generar() + ContrasenaTemporal.generar(),
                ContrasenaTemporal.generar() + ContrasenaTemporal.generar());
    }

    @Test
    public void mensajesDeWhatsApp() {
        assertTrue(ContactoUtils.mensajeOlvideContrasena("ana@correo.com").endsWith("Mi correo es: ana@correo.com"));
        assertTrue(ContactoUtils.mensajeOlvideContrasena(null).contains("olvidé mi contraseña"));
        String m = ContactoUtils.mensajeContrasenaTemporal("Ana", "Kamir#47");
        assertTrue(m.startsWith("Hola Ana,"));
        assertTrue(m.contains("Kamir#47"));
        String url = ContactoUtils.urlWhatsApp(Config.NEGOCIO_WHATSAPP, "Hola, olvidé");
        assertTrue(url.startsWith("https://wa.me/527471090459?text="));
        assertFalse(url.contains(" "));
    }

    // ---------- Restablecer contraseña en el repositorio ----------

    private static class Resultado<T> implements Callback<T> {
        T valor;
        String error;

        @Override
        public void onSuccess(T result) {
            valor = result;
        }

        @Override
        public void onError(String mensaje) {
            error = mensaje;
        }
    }

    private InMemoryUsuarioRepository repoConCliente(Usuario[] clienteOut) {
        InMemoryUsuarioRepository repo = new InMemoryUsuarioRepository(new SessionManager());
        Usuario cliente = new Usuario();
        cliente.setNombre("Ana Cliente");
        cliente.setCorreo("ana@correo.com");
        cliente.setTelefono("7471234567");
        cliente.setRol(Usuario.ROL_CLIENTE);
        cliente.setContrasenaHash("Original#1");
        Resultado<Usuario> r = new Resultado<>();
        repo.registrarUsuario(cliente, r);
        assertNull(r.error);
        clienteOut[0] = r.valor;
        return repo;
    }

    private String idSocioSemilla(InMemoryUsuarioRepository repo) {
        for (Usuario u : repo.getUsuarios().getValue()) {
            if (Usuario.ROL_SOCIO.equals(u.getRol())) return u.getId();
        }
        throw new AssertionError("Sin socio semilla");
    }

    @Test
    public void restablecer_asignaTemporalYObligaACambiarla() {
        Usuario[] cliente = new Usuario[1];
        InMemoryUsuarioRepository repo = repoConCliente(cliente);
        String socioId = idSocioSemilla(repo);

        Resultado<String> temporal = new Resultado<>();
        repo.restablecerContrasenaTemporal(socioId, cliente[0].getId(), temporal);
        assertNull(temporal.error);

        Usuario guardado = repo.getUsuarioPorId(cliente[0].getId());
        assertTrue(guardado.isDebeCambiarContrasena());
        assertTrue(ContrasenaHash.verificar(temporal.valor, guardado.getContrasenaHash()));
        assertFalse(ContrasenaHash.verificar("Original#1", guardado.getContrasenaHash()));

        // Entra con la temporal y elige una nueva: deja de pedir el cambio
        Resultado<Usuario> login = new Resultado<>();
        repo.autenticar("ana@correo.com", temporal.valor, login);
        assertNull(login.error);
        assertTrue(login.valor.isDebeCambiarContrasena());

        Resultado<Void> cambio = new Resultado<>();
        repo.cambiarContrasena(cliente[0].getId(), temporal.valor, "Nueva#2026", cambio);
        assertNull(cambio.error);
        Usuario despues = repo.getUsuarioPorId(cliente[0].getId());
        assertFalse(despues.isDebeCambiarContrasena());
        assertTrue(ContrasenaHash.verificar("Nueva#2026", despues.getContrasenaHash()));
    }

    @Test
    public void restablecer_soloUnSocioActivoYSoloAClientes() {
        Usuario[] cliente = new Usuario[1];
        InMemoryUsuarioRepository repo = repoConCliente(cliente);
        String socioId = idSocioSemilla(repo);

        // Un cliente no puede restablecer contraseñas
        Resultado<String> r1 = new Resultado<>();
        repo.restablecerContrasenaTemporal(cliente[0].getId(), cliente[0].getId(), r1);
        assertTrue(r1.error != null && r1.valor == null);

        // No se restablece la contraseña de un socio desde aquí
        Resultado<String> r2 = new Resultado<>();
        repo.restablecerContrasenaTemporal(socioId, socioId, r2);
        assertTrue(r2.error != null);

        // Cliente inexistente
        Resultado<String> r3 = new Resultado<>();
        repo.restablecerContrasenaTemporal(socioId, "no-existe", r3);
        assertTrue(r3.error != null);

        // La contraseña original sigue sirviendo
        Resultado<Usuario> login = new Resultado<>();
        repo.autenticar("ana@correo.com", "Original#1", login);
        assertNull(login.error);
        assertFalse(login.valor.isDebeCambiarContrasena());
    }

    @Test
    public void copiaDeUsuarioConservaLaMarcaDeCambio() {
        Usuario u = new Usuario();
        u.setDebeCambiarContrasena(true);
        assertTrue(new Usuario(u).isDebeCambiarContrasena());
    }
}
