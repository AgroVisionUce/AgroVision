package ec.uce.agrovision.modules.identity.infrastructure.http.controller;
import ec.uce.agrovision.modules.identity.domain.model.*;
import ec.uce.agrovision.modules.identity.domain.valueobject.DatosPerfil;
import ec.uce.agrovision.modules.identity.infrastructure.http.dto.*;
final class PerfilHttpMapper {
    private PerfilHttpMapper() {}
    static DatosPerfil desde(RegistroPerfilRequest registro) {
        var perfil = Perfil.valueOf(registro.perfil());
        var canton = Canton.valueOf(registro.canton());
        var tipo = registro.tipo() == null ? null : TipoAgricultor.valueOf(registro.tipo());
        return switch (perfil) {
            case AGRICULTOR -> new DatosPerfil.PerfilAgricultor(registro.nombre(), registro.telefono(), canton, tipo);
            case COMERCIANTE_MAYORISTA -> new DatosPerfil.PerfilComerciante(registro.nombre(), registro.telefono(), canton, registro.ruc());
            case TECNICO_AGRICOLA -> new DatosPerfil.PerfilTecnico(registro.nombre(), registro.telefono(), canton);
        };
    }
    static PerfilResponse desde(DatosPerfil datos) {
        return switch (datos) {
            case DatosPerfil.PerfilAgricultor agricultor -> new PerfilResponse.Agricultor(agricultor.nombre().valor(), agricultor.telefono().valor(), agricultor.canton().name(), agricultor.tipo().name());
            case DatosPerfil.PerfilComerciante comerciante -> new PerfilResponse.Comerciante(comerciante.nombre().valor(), comerciante.telefono().valor(), comerciante.canton().name(), comerciante.ruc().valor());
            case DatosPerfil.PerfilTecnico tecnico -> new PerfilResponse.Tecnico(tecnico.nombre().valor(), tecnico.telefono().valor(), tecnico.canton().name());
        };
    }
}
