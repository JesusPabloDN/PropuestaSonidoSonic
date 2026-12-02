package com.example.propuestasonidosonic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.propuestasonidosonic.data.Callback;
import com.example.propuestasonidosonic.data.memory.InMemoryUsuarioRepository;
import com.example.propuestasonidosonic.model.Usuario;
import com.example.propuestasonidosonic.util.Config;
import com.example.propuestasonidosonic.util.ContrasenaHash;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicReference;

/** Contraseñas guardadas como hash PBKDF2 y nunca en texto plano. */
public class Etapa9SeguridadUnitTest {

    @Test
    public void testHashTieneFormatoYSalDistinta() {
        String a = ContrasenaHash.generar("Socio#2026");
        String b = ContrasenaHash.generar("Socio#2026");
        assertTrue(ContrasenaHash.esHash(a));
        assertTrue(a.startsWith("pbkdf2-sha256$" + ContrasenaHash.ITERACIONES + "$"));
        assertNotEquals("Cada hash lleva su propia sal", a, b);
        assertFalse(a.contains("Socio#2026"));
    }

    @Test
    public void testVerificar() {
        String h = ContrasenaHash.generar("Clave$Segura1");
        assertTrue(ContrasenaHash.verificar("Clave$Segura1", h));
        assertFalse(ContrasenaHash.verificar("clave$segura1", h));
        assertFalse(ContrasenaHash.verificar("Clave$Segura1", "Clave$Segura1"));
        assertFalse(ContrasenaHash.verificar(null, h));
        assertFalse(ContrasenaHash.verificar("x", null));
    }

    @Test
    public void testVectorConocidoPbkdf2() {
        // RFC 7914 §11: PBKDF2-HMAC-SHA256("passwd", "salt", 1) = 55ac046e56e3089fec1691c22544b605...
        String guardado = "pbkdf2-sha256$1$" + hex("salt".getBytes())
                + "$55ac046e56e3089fec1691c22544b605f94185216dde0465e68b9d57c20dacbc";
        assertTrue(ContrasenaHash.verificar("passwd", guardado));
    }

    @Test
    public void testSemillaGuardaHashYAutentica() {
        InMemoryUsuarioRepository repo = new InMemoryUsuarioRepository();
        Usuario socio = buscar(repo, Config.CUENTA_SOCIO_CORREO);
        assertNotNull(socio);
        assertTrue(ContrasenaHash.esHash(socio.getContrasenaHash()));
        assertNotEquals(Config.CUENTA_SOCIO_CONTRASENA, socio.getContrasenaHash());
        assertNotNull(autenticar(repo, Config.CUENTA_SOCIO_CORREO, Config.CUENTA_SOCIO_CONTRASENA));
    }

    @Test
    public void testRegistroYPersonalGuardanHash() {
        InMemoryUsuarioRepository repo = new InMemoryUsuarioRepository();

        Usuario cliente = new Usuario();
        cliente.setNombre("Cliente Hash");
        cliente.setCorreo("hash@ejemplo.com");
        cliente.setTelefono("7471234567");
        cliente.setRol(Usuario.ROL_CLIENTE);
        cliente.setContrasenaHash("Cliente#2026"); // llega en texto plano: el repositorio la convierte
        repo.registrarUsuario(cliente, null);
        Usuario guardado = buscar(repo, "hash@ejemplo.com");
        assertTrue(ContrasenaHash.esHash(guardado.getContrasenaHash()));
        assertNotNull(autenticar(repo, "hash@ejemplo.com", "Cliente#2026"));

        Usuario asistente = new Usuario();
        asistente.setNombre("Asistente Hash");
        asistente.setCorreo("asist.hash@ejemplo.com");
        asistente.setTelefono("7477654321");
        asistente.setRol(Usuario.ROL_ASISTENTE);
        repo.crearPersonal(asistente, "Asist#2026", null);
        Usuario personal = buscar(repo, "asist.hash@ejemplo.com");
        assertTrue(ContrasenaHash.esHash(personal.getContrasenaHash()));
        assertNotNull(autenticar(repo, "asist.hash@ejemplo.com", "Asist#2026"));
        assertEquals(null, autenticar(repo, "asist.hash@ejemplo.com", "Otra#2026"));
    }

    private static Usuario buscar(InMemoryUsuarioRepository repo, String correo) {
        AtomicReference<Usuario> ref = new AtomicReference<>();
        repo.getUsuarioPorCorreo(correo, new Callback<Usuario>() {
            @Override public void onSuccess(Usuario r) { ref.set(r); }
            @Override public void onError(String e) { }
        });
        return ref.get();
    }

    private static Usuario autenticar(InMemoryUsuarioRepository repo, String correo, String pass) {
        AtomicReference<Usuario> ref = new AtomicReference<>();
        repo.autenticar(correo, pass, new Callback<Usuario>() {
            @Override public void onSuccess(Usuario r) { ref.set(r); }
            @Override public void onError(String e) { }
        });
        return ref.get();
    }

    private static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format("%02x", x));
        return sb.toString();
    }
}
