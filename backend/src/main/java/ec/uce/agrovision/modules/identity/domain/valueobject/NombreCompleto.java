package ec.uce.agrovision.modules.identity.domain.valueobject;

public record NombreCompleto(String valor) {
    public NombreCompleto {
        if (valor == null || valor.isBlank() || valor.length() > 150) throw new IllegalArgumentException("Nombre y cantón válidos requeridos");
    }
}
