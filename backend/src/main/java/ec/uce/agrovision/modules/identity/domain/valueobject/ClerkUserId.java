package ec.uce.agrovision.modules.identity.domain.valueobject;

public record ClerkUserId(String valor) {
    public ClerkUserId {
        if (valor == null || valor.isBlank()) throw new IllegalArgumentException("Identidad de Clerk requerida");
    }
}
