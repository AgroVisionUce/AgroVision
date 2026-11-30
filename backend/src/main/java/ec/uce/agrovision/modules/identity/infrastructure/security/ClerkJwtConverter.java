package ec.uce.agrovision.modules.identity.infrastructure.security;
import java.util.Collection;
import java.util.List;
import ec.uce.agrovision.modules.identity.domain.service.PoliticaAutorizacionIdentidad;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
public final class ClerkJwtConverter implements Converter<Jwt, Collection<GrantedAuthority>> {
    private final UsuarioRepository usuarios;
    public ClerkJwtConverter(UsuarioRepository usuarios) { this.usuarios = usuarios; }
    @Override public Collection<GrantedAuthority> convert(Jwt jwt) {
        var rol = usuarios.buscar(jwt.getSubject()).map(PoliticaAutorizacionIdentidad::rolDeNegocio).orElse(null);
        return rol == null ? List.of() : List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }
}
