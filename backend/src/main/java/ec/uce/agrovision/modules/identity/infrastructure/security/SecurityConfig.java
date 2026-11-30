package ec.uce.agrovision.modules.identity.infrastructure.security;

import static ec.uce.agrovision.modules.identity.domain.model.Perfil.AGRICULTOR;
import static ec.uce.agrovision.modules.identity.domain.model.Perfil.COMERCIANTE_MAYORISTA;
import static ec.uce.agrovision.modules.identity.domain.model.Perfil.TECNICO_AGRICOLA;





import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class SecurityConfig {
    @Bean
    SecurityFilterChain rutas(HttpSecurity http, UsuarioRepository usuarios) throws Exception {
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new ClerkJwtConverter(usuarios));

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
    JwtDecoder jwtDecoder(@Value("${CLERK_ISSUER_URI}") String issuer,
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
