package ec.uce.agrovision.modules.identity.domain.valueobject;
import ec.uce.agrovision.shared.constants.Expresiones;
public record Correo(String valor) {
    public Correo {
        if (valor == null || !valor.matches(Expresiones.CORREO)) throw new IllegalArgumentException("Correo inválido");
    }
}
