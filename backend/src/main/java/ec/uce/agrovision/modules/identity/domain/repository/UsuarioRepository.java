package ec.uce.agrovision.modules.identity.domain.repository;

import java.util.Optional;
import ec.uce.agrovision.modules.identity.domain.entity.Usuario;
import java.util.function.UnaryOperator;

public interface UsuarioRepository {
    Optional<Usuario> buscar(String clerkId);
    /** Cambio atómico por identidad, incluso en primera creación. Callback puro, sin HTTP.
     * Se ejecuta una vez por invocación; si falla no publica el cambio.
     * No cambia clerkId ni elimina el agregado. No hay retry implícito de efectos externos.
     */
    Usuario modificar(String clerkId, UnaryOperator<Usuario> cambio);
}
