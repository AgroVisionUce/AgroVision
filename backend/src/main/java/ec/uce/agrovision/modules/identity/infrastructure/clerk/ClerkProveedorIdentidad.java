package ec.uce.agrovision.modules.identity.infrastructure.clerk;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

import com.fasterxml.jackson.databind.JsonNode;
import ec.uce.agrovision.modules.identity.application.port.out.ProveedorIdentidadPort;
import ec.uce.agrovision.modules.identity.domain.model.Perfil;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

public final class ClerkProveedorIdentidad implements ProveedorIdentidadPort {

    private final RestClient cliente;

    public ClerkProveedorIdentidad(String clave) {
        this("https://api.clerk.com/v1", clave);
    }

    ClerkProveedorIdentidad(String url, String clave) {
        var httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        var factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(10));
        cliente = RestClient.builder()
                .requestFactory(factory)
                .baseUrl(url)
                .defaultHeaders(headers -> headers.setBearerAuth(clave))
                .build();
    }

    @Override
    public Optional<Perfil> buscar(String usuario) {
        try {
            var datos = cliente.get().uri("/users/{usuario}", usuario).retrieve().body(JsonNode.class);
            if (datos == null) {
                throw new NoDisponible();
            }

            var perfil = datos.path("public_metadata").path("perfil");
            return perfil.isMissingNode() || perfil.isNull()
                    ? Optional.empty()
                    : Optional.of(Perfil.valueOf(perfil.asText()));
        } catch (RestClientException | IllegalArgumentException error) {
            throw new NoDisponible();
        }
    }

    @Override
    public void guardar(String usuario, Perfil perfil) {
        try {
            cliente.patch().uri("/users/{usuario}/metadata", usuario)
                    .body(Map.of("public_metadata", Map.of("perfil", perfil.name(), "rol", perfil.rol().name())))
                    .retrieve().toBodilessEntity();
        } catch (RestClientException error) {
            throw new NoDisponible();
        }
    }
}
