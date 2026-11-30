package ec.uce.agrovision.modules.identity.application;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import ec.uce.agrovision.modules.identity.application.port.out.ProveedorIdentidadPort;
import ec.uce.agrovision.modules.identity.domain.valueobject.DatosPerfil;
import ec.uce.agrovision.modules.identity.domain.model.Perfil;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
import ec.uce.agrovision.modules.identity.domain.service.PoliticaDeRegistro;
import org.junit.jupiter.api.Test;
import ec.uce.agrovision.modules.identity.application.usecase.*;
import ec.uce.agrovision.modules.identity.domain.model.Canton;
import ec.uce.agrovision.modules.identity.domain.exception.PerfilNoPermitido;
import ec.uce.agrovision.modules.identity.support.CoordinacionPerfilMemoria;

class RegistroPublicoTest {
    @Test
    void registroRechazaTecnicoAntesDeModificarRepositorioOProveedor() {
        var usuarios = mock(UsuarioRepository.class);
        var perfiles = mock(ProveedorIdentidadPort.class);
        var gestion = new RegistrarUsuarioUseCase(usuarios, new SeleccionarPerfilPublicoUseCase(perfiles, new CoordinacionPerfilMemoria(), usuarios));
        var tecnico = new DatosPerfil.PerfilTecnico(
                "Técnico de prueba", "0991234567", Canton.TULCAN);

        assertThrows(PerfilNoPermitido.class,
                () -> gestion.registrar("cuenta_sin_perfil", tecnico));

        verifyNoInteractions(usuarios, perfiles);
    }

    @Test
    void seleccionRechazaTecnicoAntesDeConsultarOEscribirProveedor() {
        var perfiles = mock(ProveedorIdentidadPort.class);
        var seleccion = new SeleccionarPerfilPublicoUseCase(perfiles, new CoordinacionPerfilMemoria(), mock(UsuarioRepository.class));

        assertThrows(PerfilNoPermitido.class,
                () -> seleccion.ejecutar("cuenta_sin_perfil", Perfil.TECNICO_AGRICOLA));

        verifyNoInteractions(perfiles);
    }
}
