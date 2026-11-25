package ec.uce.agrovision.identidad.infraestructura.configuracion;

import static ec.uce.agrovision.identidad.dominio.Perfil.AGRICULTOR;
import static ec.uce.agrovision.identidad.dominio.Perfil.COMERCIANTE_MAYORISTA;
import static ec.uce.agrovision.identidad.dominio.Perfil.TECNICO_AGRICOLA;

import java.util.List;

import ec.uce.agrovision.identidad.dominio.Perfil;
import ec.uce.agrovision.identidad.dominio.EstadoUsuario;
import ec.uce.agrovision.identidad.dominio.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class ConfiguracionSeguridad {
    @Bean
    SecurityFilterChain rutas(HttpSecurity http, UsuarioRepository usuarios) throws Exception {
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            var perfil = Perfil.desdeClaim(jwt.getClaims().get("perfil"));
            var suspendido = usuarios.buscar(jwt.getSubject())
                    .filter(usuario -> usuario.estado() == EstadoUsuario.SUSPENDIDO).isPresent();
            return perfil == null || suspendido
                    ? List.of() : List.of(new SimpleGrantedAuthority("ROLE_" + perfil.rol().name()));
        });

        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/webhooks/clerk").permitAll()
                        .requestMatchers("/auth/**", "/api/auth/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/identidad/perfil").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/agricultor/ping").hasRole(AGRICULTOR.rol().name())
                        .requestMatchers(HttpMethod.GET, "/api/comerciante/ping").hasRole(COMERCIANTE_MAYORISTA.rol().name())
                        .requestMatchers(HttpMethod.GET, "/api/tecnico/ping").hasRole(TECNICO_AGRICOLA.rol().name())
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)))
                .build();
    }

    @Bean
    JwtDecoder jwtDecoder(
            @Value("${CLERK_ISSUER_URI}") String issuer,
            @Value("${CLERK_AUTHORIZED_PARTY}") String authorizedParty) {
        var decoder = NimbusJwtDecoder.withJwkSetUri(issuer + "/.well-known/jwks.json").build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuer),
                new JwtClaimValidator<>("sub", (String sujeto) -> sujeto != null && !sujeto.isBlank()),
                new JwtClaimValidator<>("exp", java.util.Objects::nonNull),
                new JwtClaimValidator<>("azp", authorizedParty::equals)));
        return decoder;
    }
}
