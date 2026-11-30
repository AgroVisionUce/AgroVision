package ec.uce.agrovision.modules.identity.domain;

import static org.junit.jupiter.api.Assertions.*;

import ec.uce.agrovision.modules.identity.domain.valueobject.*;
import org.junit.jupiter.api.Test;

class ObjetosValorTest {
    @Test
    void conservaValidacionesSinNormalizarLaRepresentacion() {
        assertEquals("+593991234567", new Telefono("+593991234567").valor());
        assertEquals("1791234567001", new Ruc("1791234567001").valor());
        assertEquals(" finca ", new NombreCompleto(" finca ").valor());
        assertEquals("correo@example.com", new Correo("correo@example.com").valor());
        assertEquals("user_prueba", new ClerkUserId("user_prueba").valor());
        assertThrows(IllegalArgumentException.class, () -> new Telefono("123456"));
        assertThrows(IllegalArgumentException.class, () -> new Telefono("1234567890123456"));
        assertThrows(IllegalArgumentException.class, () -> new Ruc("123456789012"));
        assertThrows(IllegalArgumentException.class, () -> new Correo("sin-arroba"));
        assertThrows(IllegalArgumentException.class, () -> new NombreCompleto(" "));
        assertThrows(IllegalArgumentException.class, () -> new NombreCompleto("x".repeat(151)));
        assertThrows(IllegalArgumentException.class, () -> new ClerkUserId(" "));
    }
}
