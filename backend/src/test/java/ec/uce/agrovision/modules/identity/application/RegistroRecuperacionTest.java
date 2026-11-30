package ec.uce.agrovision.modules.identity.application;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import ec.uce.agrovision.modules.identity.application.port.out.ProveedorIdentidadPort;
import ec.uce.agrovision.modules.identity.application.usecase.*;
import ec.uce.agrovision.modules.identity.domain.entity.Usuario;
import ec.uce.agrovision.modules.identity.domain.model.*;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
import ec.uce.agrovision.modules.identity.domain.valueobject.DatosPerfil;
import ec.uce.agrovision.modules.identity.infrastructure.persistence.memory.UsuarioRepositoryMemoria;
import ec.uce.agrovision.modules.identity.support.CoordinacionPerfilMemoria;
import java.util.function.UnaryOperator;
import org.junit.jupiter.api.Test;

/** Fallos simulados de orquestación; no sustituyen IdentidadPostgresIT. */
class RegistroRecuperacionTest {
    private final RepositorioConFallo repositorio = new RepositorioConFallo();
    private final ProveedorSimulado proveedor = new ProveedorSimulado();
    private final RegistrarUsuarioUseCase registro = new RegistrarUsuarioUseCase(repositorio,
            new SeleccionarPerfilPublicoUseCase(proveedor, new CoordinacionPerfilMemoria(), repositorio));
    private DatosPerfil datos() {
        return new DatosPerfil.PerfilAgricultor("Cuenta de prueba", "0991234567", Canton.TULCAN, TipoAgricultor.INDIVIDUAL);
    }
    @Test void falloRemotoNoPublicaDatosLocales() {
        proveedor.fallaAntes = true;
        assertThrows(ProveedorIdentidadPort.NoDisponible.class, () -> registro.registrar("prueba", datos()));
        assertTrue(repositorio.buscar("prueba").isEmpty());
        assertEquals(0, repositorio.callbacks);
    }
    @Test void falloLocalPosteriorNoRepiteHttpNiCallbackAutomaticamente() {
        repositorio.fallaDespues = true;
        assertThrows(IllegalStateException.class, () -> registro.registrar("prueba", datos()));
        assertEquals(1, proveedor.escrituras);
        assertEquals(1, repositorio.callbacks);
        assertTrue(repositorio.buscar("prueba").isEmpty());
        repositorio.fallaDespues = false;
        var respuesta = registro.registrar("prueba", datos());
        assertEquals("ACTIVO", respuesta.estado());
        assertEquals(1, proveedor.escrituras);
        assertEquals(2, repositorio.callbacks);
    }
    @Test void respuestaRemotaPerdidaSeRecuperaPorConsulta() {
        proveedor.pierdeRespuesta = true;
        assertThrows(ProveedorIdentidadPort.NoDisponible.class, () -> registro.registrar("prueba", datos()));
        assertTrue(repositorio.buscar("prueba").isEmpty());
        proveedor.pierdeRespuesta = false;
        assertEquals(registro.registrar("prueba", datos()), registro.registrar("prueba", datos()));
        assertEquals(1, proveedor.escrituras);
    }
    private final class ProveedorSimulado implements ProveedorIdentidadPort {
        Perfil perfil;
        boolean fallaAntes;
        boolean pierdeRespuesta;
        int escrituras;
        @Override public Optional<Perfil> buscar(String id) {
            assertFalse(repositorio.enCambio, "HTTP no debe ejecutarse dentro del callback del repositorio");
            return Optional.ofNullable(perfil);
        }
        @Override public void guardar(String id, Perfil nuevo) {
            assertFalse(repositorio.enCambio);
            if (fallaAntes) throw new NoDisponible();
            perfil = nuevo; escrituras++;
            if (pierdeRespuesta) throw new NoDisponible();
        }
    }
    private static final class RepositorioConFallo implements UsuarioRepository {
        final UsuarioRepositoryMemoria memoria = new UsuarioRepositoryMemoria();
        boolean fallaDespues;
        boolean enCambio;
        int callbacks;
        @Override public Optional<Usuario> buscar(String id) { return memoria.buscar(id); }
        @Override public Usuario modificar(String id, UnaryOperator<Usuario> cambio) {
            return memoria.modificar(id, u -> {
                enCambio = true;
                try {
                    callbacks++;
                    var nuevo = cambio.apply(u);
                    if (fallaDespues) throw new IllegalStateException("fallo local simulado");
                    return nuevo;
                } finally { enCambio = false; }
            });
        }
    }
}
