package ec.uce.agrovision.identidad.infraestructura.salida.clerk.acl;

import com.fasterxml.jackson.databind.JsonNode;

public final class ClerkUserMapper {
    public record UsuarioClerk(String id, String correo, long version) {}

    public UsuarioClerk mapear(JsonNode usuario) {
        var id = usuario.path("id").asText();
        var version = usuario.path("updated_at").asLong(usuario.path("created_at").asLong(0));
        var principal = usuario.path("primary_email_address_id").asText();
        for (var direccion : usuario.path("email_addresses")) {
            if (principal.equals(direccion.path("id").asText()) && !principal.isBlank()) {
                return new UsuarioClerk(id, direccion.path("email_address").asText(null), version);
            }
        }
        return new UsuarioClerk(id, null, version);
    }
}
