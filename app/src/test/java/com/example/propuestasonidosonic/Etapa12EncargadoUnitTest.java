package com.example.propuestasonidosonic;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.propuestasonidosonic.data.Callback;
import com.example.propuestasonidosonic.data.memory.InMemoryDiaOperativoRepository;
import com.example.propuestasonidosonic.data.memory.InMemoryEquipoRepository;
import com.example.propuestasonidosonic.data.memory.InMemoryEventoRepository;
import com.example.propuestasonidosonic.data.memory.InMemoryPaqueteRepository;
import com.example.propuestasonidosonic.data.memory.InMemoryPedidoRepository;
import com.example.propuestasonidosonic.data.memory.InMemoryUsuarioRepository;
import com.example.propuestasonidosonic.domain.EncargadoUtils;
import com.example.propuestasonidosonic.domain.FiltrosBusqueda;
import com.example.propuestasonidosonic.domain.SolicitudReserva;
import com.example.propuestasonidosonic.domain.TicketPago;
import com.example.propuestasonidosonic.model.CategoriaEquipo;
import com.example.propuestasonidosonic.model.ComponentePaquete;
import com.example.propuestasonidosonic.model.DiaOperativo;
import com.example.propuestasonidosonic.model.Equipo;
import com.example.propuestasonidosonic.model.Paquete;
import com.example.propuestasonidosonic.model.Pedido;
import com.example.propuestasonidosonic.model.Usuario;
import com.example.propuestasonidosonic.util.ModeloUtils;
import com.example.propuestasonidosonic.util.Reloj;
import com.example.propuestasonidosonic.util.TiempoUtils;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Fase 17: quién atendió el pedido (socio que lo registró o aprobó) y el agente encargado de la fiesta.
 * Los tickets usan el nombre de los datos personales, nunca el rol.
 */
public class Etapa12EncargadoUnitTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private static class RelojFalso implements Reloj {
        long tiempo;
        RelojFalso(long tiempo) { this.tiempo = tiempo; }
        @Override public long ahora() { return tiempo; }
    }

    private static final Callback NOOP = new Callback() {
        @Override public void onSuccess(Object result) {}
        @Override public void onError(String mensaje) {}
    };

    @SuppressWarnings("unchecked")
    private static <T> Callback<T> noop() {
        return (Callback<T>) NOOP;
    }

    private static final long HORA = 3600_000L;

    private RelojFalso reloj;
    private InMemoryUsuarioRepository usuarioRepo;
    private InMemoryPedidoRepository pedidoRepo;
    private Paquete paquete;
    private long ahoraFijo;

    @Before
    public void setUp() {
        // Viernes 20 de noviembre de 2026, 08:00
        ahoraFijo = TiempoUtils.construir(2026, Calendar.NOVEMBER, 20, 8 * 60);
        reloj = new RelojFalso(ahoraFijo);

        InMemoryEquipoRepository equipoRepo = new InMemoryEquipoRepository();
        InMemoryPaqueteRepository paqueteRepo = new InMemoryPaqueteRepository(equipoRepo);
        usuarioRepo = new InMemoryUsuarioRepository(null);
        InMemoryDiaOperativoRepository diaRepo = new InMemoryDiaOperativoRepository();
        InMemoryEventoRepository eventoRepo = new InMemoryEventoRepository();
        equipoRepo.setEventoRepository(eventoRepo);
        pedidoRepo = new InMemoryPedidoRepository(equipoRepo, paqueteRepo, usuarioRepo, diaRepo, eventoRepo, reloj);
        equipoRepo.setOnInventarioCambio(() -> pedidoRepo.reasignarUnidades(null));

        for (int i = 1; i <= 2; i++) {
            equipoRepo.agregarEquipo(new Equipo("boc-" + i, "Bocina 15", CategoriaEquipo.BOCINAS,
                    i, Equipo.ESTADO_DISPONIBLE, 500.0), noop());
        }

        usuarioRepo.crearPersonal(new Usuario("u-socio", "Carlos Pérez", "carlos@sonic.com", "7471234567",
                Usuario.ROL_SOCIO, "Admin#2026", true, ahoraFijo), "Admin#2026", noop());
        usuarioRepo.crearPersonal(new Usuario("u-asistente", "Luis Hernández", "luis@sonic.com", "7471234568",
                Usuario.ROL_ASISTENTE, "Admin#2026", true, ahoraFijo), "Admin#2026", noop());
        usuarioRepo.registrarUsuario(new Usuario("u-cliente", "Ana López", "ana@correo.com", "7471112233",
                Usuario.ROL_CLIENTE, "Cliente#2026", true, ahoraFijo), noop());

        diaRepo.guardarDia(new DiaOperativo(TiempoUtils.claveDia(ahoraFijo),
                Collections.singletonList("u-asistente"), Collections.<String>emptyList()), noop());

        paquete = new Paquete();
        paquete.setId("paq-1");
        paquete.setNombre("Paquete Fiesta");
        paquete.setPrecio(1000.0);
        paquete.setDuracionBaseHoras(4);
        paquete.setBufferMontajeMin(60);
        paquete.setBufferDesmontajeMin(60);
        paquete.setOperadoresRequeridos(2);
        paquete.setActivo(true);
        paquete.setComponentes(Collections.singletonList(new ComponentePaquete(
                ModeloUtils.clave(CategoriaEquipo.BOCINAS, "Bocina 15"), "Bocina 15", CategoriaEquipo.BOCINAS, 1)));
        paqueteRepo.guardarPaquete(paquete, noop());
    }

    private SolicitudReserva solicitud(String origen) {
        SolicitudReserva sol = new SolicitudReserva();
        sol.setPaqueteId(paquete.getId());
        sol.setInicioMillis(TiempoUtils.construir(2026, Calendar.NOVEMBER, 20, 16 * 60));
        sol.setDuracionMin(240);
        sol.setNombreEvento("XV años");
        sol.setClienteNombre("Ana López");
        sol.setClienteTelefono("7471112233");
        sol.setDireccion("Col. Centro, Chilpancingo");
        sol.setOrigen(origen);
        if (Pedido.ORIGEN_APP.equals(origen)) sol.setClienteId("u-cliente");
        return sol;
    }

    private Pedido crear(SolicitudReserva sol) {
        AtomicReference<Pedido> ref = new AtomicReference<>();
        AtomicReference<String> err = new AtomicReference<>();
        pedidoRepo.crearReserva(sol, new Callback<Pedido>() {
            @Override public void onSuccess(Pedido result) { ref.set(result); }
            @Override public void onError(String error) { err.set(error); }
        });
        assertNull(err.get(), err.get());
        return ref.get();
    }

    private String confirmarPago(String pedidoId, String encargadoId) {
        AtomicReference<String> err = new AtomicReference<>();
        pedidoRepo.confirmarPago(pedidoId, Pedido.METODO_EFECTIVO, "u-socio", "SOCIO", encargadoId, new Callback<Pedido>() {
            @Override public void onSuccess(Pedido result) {}
            @Override public void onError(String error) { err.set(error); }
        });
        return err.get();
    }

    private String asignar(String pedidoId, String encargadoId) {
        AtomicReference<String> err = new AtomicReference<>();
        pedidoRepo.asignarEncargado(pedidoId, encargadoId, new Callback<Pedido>() {
            @Override public void onSuccess(Pedido result) {}
            @Override public void onError(String error) { err.set(error); }
        });
        return err.get();
    }

    private static boolean contiene(List<TicketPago.Linea> lineas, String texto) {
        for (TicketPago.Linea l : lineas) {
            if (l.izquierda.contains(texto) || l.derecha.contains(texto)) return true;
        }
        return false;
    }

    @Test
    public void test01_pedidoDelSocio_atendioConNombreDeSusDatos() {
        SolicitudReserva sol = solicitud(Pedido.ORIGEN_LLAMADA);
        sol.setAtendidoPorId("u-socio");
        sol.setAtendidoPorNombre("SOCIO"); // aunque llegue el rol, se guarda el nombre registrado
        Pedido p = crear(sol);
        assertEquals("u-socio", p.getAtendidoPorId());
        assertEquals("Carlos Pérez", p.getAtendidoPorNombre());
    }

    @Test
    public void test02_solicitudDeLaApp_atendioEsQuienAprueba() {
        Pedido p = crear(solicitud(Pedido.ORIGEN_APP));
        assertEquals(Pedido.ESTADO_POR_APROBAR, p.getEstado());
        assertNull(p.getAtendidoPorNombre());

        pedidoRepo.aprobarPedido(p.getId(), "u-socio", "Socio", noop());
        Pedido aprobado = pedidoRepo.getPedidoPorId(p.getId());
        assertEquals(Pedido.ESTADO_CONFIRMADO, aprobado.getEstado());
        assertEquals("Carlos Pérez", aprobado.getAtendidoPorNombre());
    }

    @Test
    public void test03_candidatos_soloOperadoresActivosYDisponibles() {
        Pedido p = new Pedido();
        p.setOperadorIds(new ArrayList<>(Arrays.asList("s1", "s2", "a1", "a2", "s3")));
        Map<String, Usuario> usuarios = new HashMap<>();
        usuarios.put("s1", new Usuario("s1", "Socio Uno", "s1@x.com", "1", Usuario.ROL_SOCIO, "", true, 0));
        usuarios.put("s2", new Usuario("s2", "Socio Dos", "s2@x.com", "2", Usuario.ROL_SOCIO, "", true, 0));
        usuarios.put("a1", new Usuario("a1", "Asist Uno", "a1@x.com", "3", Usuario.ROL_ASISTENTE, "", true, 0));
        usuarios.put("a2", new Usuario("a2", "Asist Dos", "a2@x.com", "4", Usuario.ROL_ASISTENTE, "", true, 0));
        usuarios.put("s3", new Usuario("s3", "Socio Inactivo", "s3@x.com", "5", Usuario.ROL_SOCIO, "", false, 0));
        // s2 no está disponible ese día; solo a1 marcó el día
        DiaOperativo dia = new DiaOperativo("2026-11-20", Collections.singletonList("a1"), Collections.singletonList("s2"));

        List<Usuario> c = EncargadoUtils.candidatos(p, usuarios, dia);
        assertEquals(2, c.size());
        assertEquals("s1", c.get(0).getId());
        assertEquals("a1", c.get(1).getId());
        assertNull(EncargadoUtils.buscar(c, "s2"));
        assertNotNull(EncargadoUtils.buscar(c, "a1"));
    }

    @Test
    public void test04_confirmarPagoAntesDeLaFiesta_pideEncargado() {
        Pedido p = crear(solicitud(Pedido.ORIGEN_LLAMADA));
        List<Usuario> candidatos = pedidoRepo.candidatosEncargado(p.getId());
        assertFalse("Debe haber operadores asignados que puedan ser encargados", candidatos.isEmpty());
        assertTrue(EncargadoUtils.faltaEncargado(p, ahoraFijo));

        assertNotNull("Sin encargado no se confirma", confirmarPago(p.getId(), null));
        assertNotNull("Un cliente no puede ser encargado", confirmarPago(p.getId(), "u-cliente"));
        assertFalse(pedidoRepo.getPedidoPorId(p.getId()).isPagoConfirmado());

        String elegido = candidatos.get(candidatos.size() - 1).getId();
        assertNull(confirmarPago(p.getId(), elegido));
        Pedido pagado = pedidoRepo.getPedidoPorId(p.getId());
        assertTrue(pagado.isPagoConfirmado());
        assertEquals(elegido, pagado.getEncargadoId());
        assertEquals(candidatos.get(candidatos.size() - 1).getNombre(), pagado.getEncargadoNombre());
        assertEquals("Recibió con el nombre registrado, no el rol", "Carlos Pérez", pagado.getPagoConfirmadoPorNombre());
        assertFalse(EncargadoUtils.faltaEncargado(pagado, ahoraFijo));
    }

    @Test
    public void test05_fiestaTerminada_elPagoNoPideEncargado() {
        Pedido p = crear(solicitud(Pedido.ORIGEN_LLAMADA));
        reloj.tiempo = p.getFinMillis() + 5 * HORA;
        pedidoRepo.actualizarEstadosPorTiempo();
        assertEquals(Pedido.ESTADO_POR_COBRAR, pedidoRepo.getPedidoPorId(p.getId()).getEstado());
        assertNull(confirmarPago(p.getId(), null));
        assertEquals(Pedido.ESTADO_FINALIZADO, pedidoRepo.getPedidoPorId(p.getId()).getEstado());
    }

    @Test
    public void test06_asignarEncargadoAntesDelPago() {
        Pedido solicitudApp = crear(solicitud(Pedido.ORIGEN_APP));
        assertNotNull("Por aprobar no tiene encargado", asignar(solicitudApp.getId(), "u-socio"));

        pedidoRepo.aprobarPedido(solicitudApp.getId(), "u-socio", null, noop());
        List<Usuario> candidatos = pedidoRepo.candidatosEncargado(solicitudApp.getId());
        assertNotNull(asignar(solicitudApp.getId(), "u-cliente"));
        assertNull(asignar(solicitudApp.getId(), candidatos.get(0).getId()));
        Pedido p = pedidoRepo.getPedidoPorId(solicitudApp.getId());
        assertEquals(candidatos.get(0).getNombre(), p.getEncargadoNombre());

        // Ya elegido, al confirmar el pago se conserva sin volver a mandarlo
        assertNull(confirmarPago(p.getId(), null));
        assertEquals(candidatos.get(0).getId(), pedidoRepo.getPedidoPorId(p.getId()).getEncargadoId());
    }

    @Test
    public void test07_tickets_atendioYRecibio() {
        SolicitudReserva sol = solicitud(Pedido.ORIGEN_LLAMADA);
        sol.setAtendidoPorId("u-socio");
        Pedido p = crear(sol);

        List<TicketPago.Linea> detalle = TicketPago.construirDetalle(p, paquete, ahoraFijo);
        assertTrue(contiene(detalle, "Atendió: Carlos Pérez"));
        assertFalse("Sin pago no hay Recibió", contiene(detalle, "Recibió:"));

        assertNull(confirmarPago(p.getId(), PruebasEncargado.primero(pedidoRepo, p.getId())));
        Pedido pagado = pedidoRepo.getPedidoPorId(p.getId());
        List<TicketPago.Linea> pago = TicketPago.construir(pagado);
        assertTrue(contiene(pago, "Atendió: Carlos Pérez"));
        assertTrue(contiene(pago, "Recibió: Carlos Pérez"));
        detalle = TicketPago.construirDetalle(pagado, paquete, ahoraFijo);
        assertTrue(contiene(detalle, "Atendió: Carlos Pérez"));
        assertTrue(contiene(detalle, "Recibió: Carlos Pérez"));
        assertFalse("Nunca el rol en lugar del nombre", contiene(pago, "SOCIO") || contiene(detalle, "Socio"));

        // Pedidos de antes de este cambio: sin la línea
        Pedido viejo = new Pedido(pagado);
        viejo.setAtendidoPorNombre(null);
        assertFalse(contiene(TicketPago.construir(viejo), "Atendió:"));
    }

    @Test
    public void test08_limpiarEncargadoSiYaNoEsOperador() {
        Pedido p = new Pedido();
        p.setOperadorIds(new ArrayList<>(Arrays.asList("s1", "a1")));
        p.setEncargadoId("a1");
        p.setEncargadoNombre("Asist Uno");
        assertFalse(EncargadoUtils.limpiarSiYaNoEsOperador(p));
        p.setOperadorIds(new ArrayList<>(Collections.singletonList("s1")));
        assertTrue(EncargadoUtils.limpiarSiYaNoEsOperador(p));
        assertNull(p.getEncargadoId());
        assertNull(p.getEncargadoNombre());
    }

    @Test
    public void test09_buscadorDeEventosYPedidosDelCliente() {
        Pedido a = new Pedido();
        a.setNumero(1005);
        a.setNombreEvento("XV años de Ana");
        a.setPaqueteNombre("Paquete Fiesta");
        a.setDireccion("Col. Centro, Chilpancingo");
        Pedido b = new Pedido();
        b.setNumero(1010);
        b.setNombreEvento("Boda");
        b.setPaqueteNombre("Paquete Boda");
        b.setDireccion("Ixtapa");
        List<Pedido> lista = Arrays.asList(a, b);

        assertEquals(2, FiltrosBusqueda.filtrarEventos(lista, "").size());
        assertEquals(Collections.singletonList(a), FiltrosBusqueda.filtrarEventos(lista, "chilpancingo"));
        assertEquals(Collections.singletonList(b), FiltrosBusqueda.filtrarEventos(lista, "#1010"));
        assertEquals(Collections.singletonList(a), FiltrosBusqueda.filtrarEventos(lista, "anos"));
        assertTrue(FiltrosBusqueda.filtrarEventos(lista, "zzz").isEmpty());
    }
}
