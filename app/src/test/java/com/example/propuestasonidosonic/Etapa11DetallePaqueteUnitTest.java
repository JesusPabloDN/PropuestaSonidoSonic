package com.example.propuestasonidosonic;

import com.example.propuestasonidosonic.domain.TicketPago;
import com.example.propuestasonidosonic.model.ComponentePaquete;
import com.example.propuestasonidosonic.model.Paquete;
import com.example.propuestasonidosonic.model.Pedido;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Ticket de detalle del paquete: lo que incluye, horario y precios, para entregarlo antes de pagar. */
public class Etapa11DetallePaqueteUnitTest {

    private static long millis(int anio, int mes, int dia, int hora, int minuto) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("America/Mexico_City"));
        c.clear();
        c.set(anio, mes - 1, dia, hora, minuto, 0);
        return c.getTimeInMillis();
    }

    private static Paquete paquete() {
        Paquete p = new Paquete();
        p.setId("paq1");
        p.setNombre("Paquete Fiesta");
        p.setPrecio(3000.0);
        p.setDuracionBaseHoras(5);
        p.setPrecioHoraExtra(500.0);
        return p;
    }

    /** Pedido por aprobar de 18:00 a 01:00 (7 h: 5 base + 2 extra = $4,000). */
    private static Pedido pedido() {
        Pedido p = new Pedido();
        p.setId("ped1");
        p.setNumero(42);
        p.setPaqueteId("paq1");
        p.setPaqueteNombre("Paquete Fiesta");
        p.setClienteNombre("Ana López");
        p.setNombreEvento("XV años");
        p.setDireccion("Col. Centro, Chilpancingo");
        p.setInicioMillis(millis(2026, 12, 20, 18, 0));
        p.setFinMillis(millis(2026, 12, 21, 1, 0));
        p.setOperadoresRequeridos(2);
        p.setComponentes(new ArrayList<>(Arrays.asList(
                new ComponentePaquete("bocina", "Bocina JBL 15\"", "Audio", 4),
                new ComponentePaquete("mezcladora", "Mezcladora Yamaha", "Audio", 1))));
        p.setTotal(4000.0);
        p.setEstado(Pedido.ESTADO_POR_APROBAR);
        return p;
    }

    private static TicketPago.Linea buscar(List<TicketPago.Linea> lineas, String izquierda) {
        for (TicketPago.Linea l : lineas) {
            if (l.izquierda.equals(izquierda)) return l;
        }
        return null;
    }

    private static boolean contiene(List<TicketPago.Linea> lineas, String texto) {
        for (TicketPago.Linea l : lineas) {
            if (l.izquierda.contains(texto) || l.derecha.contains(texto)) return true;
        }
        return false;
    }

    @Test
    public void test01_desgloseBaseMasHorasExtra() {
        TicketPago.Desglose d = TicketPago.desglose(pedido(), paquete());
        assertNotNull(d);
        assertEquals(5, d.horasBase);
        assertEquals(2, d.horasExtra);
        assertEquals(3000.0, d.precioBase, 0.001);
        assertEquals(1000.0, d.importeExtra(), 0.001);
    }

    @Test
    public void test02_sinDesgloseSiElPrecioDelPaqueteCambio() {
        Paquete cambiado = paquete();
        cambiado.setPrecio(3500.0);
        assertNull(TicketPago.desglose(pedido(), cambiado));
        assertNull(TicketPago.desglose(pedido(), null));
    }

    @Test
    public void test03_detalleIncluyeEquipoHorarioYPrecios() {
        List<TicketPago.Linea> l = TicketPago.construirDetalle(pedido(), paquete(), millis(2026, 12, 2, 13, 50));
        assertTrue(contiene(l, "DETALLE DEL PAQUETE"));
        assertEquals("000042", buscar(l, "Folio:").derecha);
        assertEquals("Por aprobar", buscar(l, "Estado:").derecha);
        assertEquals("Fecha: 02/12/2026", l.get(8).izquierda);

        assertEquals("20/12/2026", buscar(l, "Fecha del evento:").derecha);
        assertEquals("18:00 a 01:00 (21/12)", buscar(l, "Horario:").derecha);
        assertEquals("7 h", buscar(l, "Duración:").derecha);

        assertEquals("4", buscar(l, "Bocina JBL 15\"").derecha);
        assertEquals("1", buscar(l, "Mezcladora Yamaha").derecha);
        assertEquals("2", buscar(l, "Operadores").derecha);

        assertEquals(TicketPago.moneda(3000), buscar(l, "Paquete (5 h)").derecha);
        assertEquals(TicketPago.moneda(1000), buscar(l, "2 h extra x " + TicketPago.moneda(500)).derecha);
        TicketPago.Linea total = buscar(l, "TOTAL A PAGAR");
        assertEquals(TicketPago.TIPO_TOTAL, total.tipo);
        assertEquals(TicketPago.moneda(4000), total.derecha);
        assertEquals("Pendiente", buscar(l, "Pago:").derecha);
        assertTrue(contiene(l, "Sujeto a la aprobación"));
        assertTrue(contiene(l, "no es un comprobante de pago"));
    }

    @Test
    public void test04_sinPaqueteMuestraSoloElTotalDelPedido() {
        List<TicketPago.Linea> l = TicketPago.construirDetalle(pedido(), null, 0L);
        assertEquals(TicketPago.moneda(4000), buscar(l, "Paquete (7 h)").derecha);
        assertFalse(contiene(l, "h extra"));
    }

    @Test
    public void test05_pagadoYDescartado() {
        Pedido pagado = pedido();
        pagado.setEstado(Pedido.ESTADO_CONFIRMADO);
        pagado.setPagoConfirmado(true);
        pagado.setMetodoPago(Pedido.METODO_TRANSFERENCIA);
        List<TicketPago.Linea> l = TicketPago.construirDetalle(pagado, paquete(), 0L);
        assertNotNull(buscar(l, "TOTAL"));
        assertNull(buscar(l, "TOTAL A PAGAR"));
        assertEquals("Recibido (Transferencia)", buscar(l, "Pago:").derecha);
        assertFalse(contiene(l, "Sujeto a la aprobación"));

        Pedido rechazado = pedido();
        rechazado.setEstado(Pedido.ESTADO_RECHAZADO);
        l = TicketPago.construirDetalle(rechazado, paquete(), 0L);
        assertEquals("Rechazado", buscar(l, "Estado:").derecha);
        assertNull(buscar(l, "Pago:"));
    }

    @Test
    public void test06_mismoDiaYSinEquipo() {
        Pedido p = pedido();
        p.setFinMillis(millis(2026, 12, 20, 22, 30));
        p.setComponentes(null);
        p.setOperadoresRequeridos(1);
        List<TicketPago.Linea> l = TicketPago.construirDetalle(p, null, 0L);
        assertEquals("18:00 a 22:30", buscar(l, "Horario:").derecha);
        assertEquals("4 h 30 min", buscar(l, "Duración:").derecha);
        assertNotNull(buscar(l, "Sin equipo registrado"));
        assertEquals("1", buscar(l, "Operador").derecha);
        assertEquals("detalle_000042.pdf", TicketPago.nombreArchivoDetalle(p));
    }
}
