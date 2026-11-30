package ec.uce.agrovision.modules.identity.infrastructure.persistence.memory;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;

import ec.uce.agrovision.modules.identity.domain.entity.Usuario;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;

public final class UsuarioRepositoryMemoria implements UsuarioRepository {
    private final ConcurrentHashMap<String, Usuario> usuarios = new ConcurrentHashMap<>();

    @Override
    public Optional<Usuario> buscar(String clerkId) {
        return Optional.ofNullable(usuarios.get(clerkId));
    }

    @Override
    public Usuario modificar(String clerkId, UnaryOperator<Usuario> cambio) {
        return usuarios.compute(clerkId, (id, actual) ->
                cambio.apply(actual == null ? Usuario.pendiente(id) : actual));
    }
}
