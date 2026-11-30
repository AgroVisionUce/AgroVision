package ec.uce.agrovision.modules.identity.domain.valueobject;
import ec.uce.agrovision.shared.constants.Expresiones;
public record Ruc(String valor) {
    public Ruc {
        if (valor == null || !valor.matches(Expresiones.RUC)) throw new IllegalArgumentException("RUC inválido");
    }
}
