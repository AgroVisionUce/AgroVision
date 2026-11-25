package ec.uce.agrovision.identidad.infraestructura.entrada.web;

import java.io.IOException;
import java.time.Clock;

import com.fasterxml.jackson.databind.ObjectMapper;
import ec.uce.agrovision.identidad.aplicacion.GestionUsuarios;
import ec.uce.agrovision.identidad.infraestructura.salida.clerk.acl.ClerkUserMapper;
import ec.uce.agrovision.identidad.infraestructura.salida.clerk.acl.ClerkWebhookVerifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
class ClerkWebhookController {
    private final GestionUsuarios usuarios;
    private final ObjectMapper json;
    private final ClerkWebhookVerifier verificador;
    private final ClerkUserMapper mapper = new ClerkUserMapper();

    ClerkWebhookController(GestionUsuarios usuarios, ObjectMapper json,
                            @Value("${CLERK_WEBHOOK_SECRET:}") String secreto) {
        this.usuarios = usuarios;
        this.json = json;
        this.verificador = new ClerkWebhookVerifier(secreto, Clock.systemUTC());
    }

    @PostMapping("/api/webhooks/clerk")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void recibir(@RequestHeader(value = "svix-id", required = false) String id,
                 @RequestHeader(value = "svix-timestamp", required = false) String tiempo,
                 @RequestHeader(value = "svix-signature", required = false) String firmas,
                 @RequestBody byte[] cuerpo) {
        if (!verificador.disponible()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        if (!verificador.verificar(id, tiempo, firmas, cuerpo)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        try {
            var evento = json.readTree(cuerpo);
            if (evento == null || !evento.isObject()) throw new IllegalArgumentException();
            switch (evento.path("type").asText()) {
                case "user.created", "user.updated" -> {
                    var usuario = mapper.mapear(evento.path("data"));
                    usuarios.sincronizar(usuario.id(), usuario.correo(), usuario.version());
                }
                default -> { }
            }
        } catch (IOException | IllegalArgumentException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }
}
