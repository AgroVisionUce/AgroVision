package ec.uce.agrovision.identidad.infraestructura.configuracion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtException;

class ValidacionJwtTest {
    @Test
    void validaFirmaEmisorVigenciaYOrigen() throws Exception {
        var publica = new RSAKeyGenerator(2048).keyID("prueba").generate();
        var otra = new RSAKeyGenerator(2048).keyID("prueba").generate();
        var servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        byte[] jwks = new JWKSet(publica.toPublicJWK()).toString().getBytes(StandardCharsets.UTF_8);
        servidor.createContext("/.well-known/jwks.json", intercambio -> {
            try (intercambio) {
                intercambio.getResponseHeaders().set("Content-Type", "application/json");
                intercambio.sendResponseHeaders(200, jwks.length);
                intercambio.getResponseBody().write(jwks);
            }
        });
        servidor.start();

        try {
            String emisor = "http://127.0.0.1:" + servidor.getAddress().getPort();
            String origen = "http://localhost:5173";
            var decoder = new ConfiguracionSeguridad().jwtDecoder(emisor, origen);
            Instant vigente = Instant.now().plusSeconds(180);
            Instant vencido = Instant.now().minusSeconds(180);

            assertThat(decoder.decode(token(publica, emisor, origen, vigente)).getSubject())
                    .isEqualTo("user_prueba");
            assertThatThrownBy(() -> decoder.decode(token(otra, emisor, origen, vigente)))
                    .isInstanceOf(JwtException.class);
            assertThatThrownBy(() -> decoder.decode(token(publica, "https://otro.test", origen, vigente)))
                    .isInstanceOf(JwtException.class);
            assertThatThrownBy(() -> decoder.decode(token(publica, emisor, "https://otro.test", vigente)))
                    .isInstanceOf(JwtException.class);
            assertThatThrownBy(() -> decoder.decode(token(publica, emisor, origen, vencido)))
                    .isInstanceOf(JwtException.class);
        } finally {
            servidor.stop(0);
        }
    }

    private String token(RSAKey clave, String emisor, String origen, Instant vencimiento)
            throws JOSEException {
        var claims = new JWTClaimsSet.Builder()
                .issuer(emisor)
                .subject("user_prueba")
                .claim("azp", origen)
                .expirationTime(Date.from(vencimiento))
                .build();
        var jwt = new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(clave.getKeyID()).build(), claims);
        jwt.sign(new RSASSASigner(clave));
        return jwt.serialize();
    }
}
