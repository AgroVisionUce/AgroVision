package ec.uce.agrovision.modules.identity.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ec.uce.agrovision.modules.identity.domain.model.Canton;
import ec.uce.agrovision.modules.identity.domain.valueobject.DatosPerfil.PerfilAgricultor;
import ec.uce.agrovision.modules.identity.domain.valueobject.DatosPerfil.PerfilTecnico;
import ec.uce.agrovision.modules.identity.domain.model.TipoAgricultor;
import org.junit.jupiter.api.Test;
import ec.uce.agrovision.modules.identity.domain.entity.Usuario;
import ec.uce.agrovision.modules.identity.domain.model.EstadoUsuario;

class UsuarioTest {
    private static final String IDENTIDAD = "user_prueba";
    private static final PerfilAgricultor AGRICULTOR = new PerfilAgricultor(
            "Finca del Carchi", "0991234567", Canton.TULCAN, TipoAgricultor.INDIVIDUAL);
    private static final PerfilTecnico TECNICO = new PerfilTecnico(
            "Técnico de prueba", "0991234567", Canton.TULCAN);

    @Test
    void requiereUnPerfilParaActivarLaCuenta() {
        var pendiente = Usuario.pendiente(IDENTIDAD);

        assertThrows(IllegalStateException.class, () -> pendiente.cambiarEstado(EstadoUsuario.ACTIVO));

        var activo = pendiente.registrar(AGRICULTOR).cambiarEstado(EstadoUsuario.ACTIVO);
        assertEquals(EstadoUsuario.ACTIVO, activo.estado());
        assertEquals(AGRICULTOR, activo.datos());
    }

    @Test
    void reintentarElRegistroConservaElPerfilAsignado() {
        var usuario = Usuario.pendiente(IDENTIDAD).registrar(AGRICULTOR);

        assertEquals(usuario, usuario.registrar(AGRICULTOR));
        assertThrows(IllegalStateException.class, () -> usuario.registrar(TECNICO));
    }

    @Test
    void actualizaDatosManteniendoElTipoDePerfil() {
        var usuario = Usuario.pendiente(IDENTIDAD).registrar(AGRICULTOR);
        var datosActualizados = new PerfilAgricultor(
                "Finca del Carchi", "0981234567", Canton.MONTUFAR, TipoAgricultor.INDIVIDUAL);

        assertEquals(datosActualizados, usuario.actualizar(datosActualizados).datos());
        assertThrows(IllegalArgumentException.class, () -> usuario.actualizar(TECNICO));
    }

    @Test
    void conservaElCorreoMasRecienteAnteUnaSincronizacionAnterior() {
        var usuario = Usuario.pendiente(IDENTIDAD).registrar(AGRICULTOR)
                .sincronizarCorreo("nuevo@example.com", 20);

        var despuesDelReintento = usuario.sincronizarCorreo("anterior@example.com", 19);

        assertEquals(usuario, despuesDelReintento);
        assertEquals("nuevo@example.com", despuesDelReintento.correo().valor());
        assertEquals(AGRICULTOR, despuesDelReintento.datos());
    }
}
