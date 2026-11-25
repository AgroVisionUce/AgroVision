package ec.uce.agrovision.identidad.dominio;

import java.util.Optional;
import java.util.function.UnaryOperator;

public interface UsuarioRepository {
    Optional<Usuario> buscar(String clerkId);
    Usuario modificar(String clerkId, UnaryOperator<Usuario> cambio);
}
