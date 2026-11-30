package ec.uce.agrovision.modules.identity.infrastructure.persistence.postgres;

import java.util.function.BooleanSupplier;
import ec.uce.agrovision.modules.identity.application.port.out.CoordinacionPerfilPort;
import ec.uce.agrovision.modules.identity.domain.model.Perfil;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
import ec.uce.agrovision.modules.identity.domain.valueobject.ClerkUserId;
import ec.uce.agrovision.modules.identity.domain.service.PoliticaAutorizacionIdentidad;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

public final class CoordinacionPerfilPostgres implements CoordinacionPerfilPort {
    private final JdbcTemplate jdbc;
    private final UsuarioRepository usuarios;
    private final TransactionTemplate exclusion;
    private final TransactionTemplate durable;
    public CoordinacionPerfilPostgres(JdbcTemplate jdbc, PlatformTransactionManager tx, UsuarioRepository usuarios) {
        this.jdbc = jdbc;
        this.usuarios = usuarios;
        exclusion = new TransactionTemplate(tx);
        exclusion.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        exclusion.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
        exclusion.setTimeout(45);
        durable = new TransactionTemplate(tx);
        durable.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        durable.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
        durable.setTimeout(10);
    }
    @Override public boolean ejecutar(String clerkId, Perfil perfil, BooleanSupplier efecto) {
        new ClerkUserId(clerkId);
        return Boolean.TRUE.equals(exclusion.execute(status -> {
            jdbc.queryForList("select pg_advisory_xact_lock(hashtextextended(?, 0))", "perfil:" + clerkId);
            var local = usuarios.buscar(clerkId);
            local.ifPresent(PoliticaAutorizacionIdentidad::exigirCuentaNoSuspendida);
            if (local.isPresent() && local.get().datos() != null && local.get().datos().perfil() != perfil) return false;
            var reservado = durable.execute(s -> {
                jdbc.update("insert into identidad.sincronizacion_perfil (clerk_id, perfil) values (?, ?) on conflict (clerk_id) do nothing",
                        clerkId, perfil.name());
                return jdbc.queryForObject("select perfil from identidad.sincronizacion_perfil where clerk_id = ?", String.class, clerkId);
            });
            if (!perfil.name().equals(reservado)) return false;
            // No hay retry automático. La reserva anterior ya está confirmada aunque esto falle.
            boolean confirmado = efecto.getAsBoolean();
            durable.executeWithoutResult(s -> jdbc.update(
                    "update identidad.sincronizacion_perfil set estado_sync = ?, actualizado_en = current_timestamp where clerk_id = ?",
                    confirmado ? "CONFIRMADO" : "CONFLICTO", clerkId));
            return confirmado;
        }));
    }
}
