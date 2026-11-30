package ec.uce.agrovision.modules.identity.domain.valueobject;
import ec.uce.agrovision.shared.constants.Expresiones;
public record Telefono(String valor) {
    public Telefono {
        if (valor == null || !valor.matches(Expresiones.TELEFONO)) throw new IllegalArgumentException("Teléfono inválido");
    }
}
