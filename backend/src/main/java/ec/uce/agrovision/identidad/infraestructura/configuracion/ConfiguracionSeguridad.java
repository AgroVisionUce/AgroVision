package ec.uce.agrovision.identidad.infraestructura.configuracion;

import static ec.uce.agrovision.identidad.dominio.Perfil.AGRICULTOR;
import static ec.uce.agrovision.identidad.dominio.Perfil.COMERCIANTE_MAYORISTA;
import static ec.uce.agrovision.identidad.dominio.Perfil.TECNICO_AGRICOLA;

import java.util.Arrays;

import ec.uce.agrovision.identidad.dominio.Perfil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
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
    SecurityFilterChain rutas(HttpSecurity http) throws Exception {
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> Arrays.stream(Perfil.values())
                .filter(perfil -> perfil.name().equals(jwt.getClaims().get("perfil")))
                .<GrantedAuthority>map(perfil -> new SimpleGrantedAuthority(perfil.name()))
                .toList());

        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.PUT, "/api/identidad/perfil").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/agricultor/ping").hasAuthority(AGRICULTOR.name())
                        .requestMatchers(HttpMethod.GET, "/api/comerciante/ping").hasAuthority(COMERCIANTE_MAYORISTA.name())
                        .requestMatchers(HttpMethod.GET, "/api/tecnico/ping").hasAuthority(TECNICO_AGRICOLA.name())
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
