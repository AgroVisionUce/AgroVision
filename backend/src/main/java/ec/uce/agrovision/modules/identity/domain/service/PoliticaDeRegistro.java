package ec.uce.agrovision.modules.identity.domain.service;
import ec.uce.agrovision.modules.identity.domain.model.Perfil;
import ec.uce.agrovision.modules.identity.domain.exception.PerfilNoPermitido;
public final class PoliticaDeRegistro {
    private PoliticaDeRegistro() {}
    public static void exigirPerfilPublico(Perfil perfil) {
        if (perfil != Perfil.AGRICULTOR && perfil != Perfil.COMERCIANTE_MAYORISTA) {
            throw new PerfilNoPermitido();
        }
    }
}
