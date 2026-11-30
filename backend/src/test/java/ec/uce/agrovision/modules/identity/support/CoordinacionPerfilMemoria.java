package ec.uce.agrovision.modules.identity.support;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;
import ec.uce.agrovision.modules.identity.application.port.out.CoordinacionPerfilPort;
import ec.uce.agrovision.modules.identity.domain.model.Perfil;

/** Doble explícito: no acredita coordinación ni durabilidad PostgreSQL. */
public final class CoordinacionPerfilMemoria implements CoordinacionPerfilPort {
    private final ConcurrentHashMap<String, Object> locks = new ConcurrentHashMap<>();
    @Override public boolean ejecutar(String id, Perfil perfil, BooleanSupplier efecto) {
        synchronized (locks.computeIfAbsent(id, key -> new Object())) { return efecto.getAsBoolean(); }
    }
}
