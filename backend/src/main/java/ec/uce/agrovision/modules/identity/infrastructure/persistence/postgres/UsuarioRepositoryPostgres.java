package ec.uce.agrovision.modules.identity.infrastructure.persistence.postgres;

import java.util.Optional;
import java.util.Objects;
import java.util.function.UnaryOperator;
import ec.uce.agrovision.modules.identity.domain.entity.Usuario;
import ec.uce.agrovision.modules.identity.domain.valueobject.ClerkUserId;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
import ec.uce.agrovision.modules.identity.infrastructure.persistence.postgres.entity.UsuarioJpaEntity;
import ec.uce.agrovision.modules.identity.infrastructure.persistence.postgres.mapper.UsuarioPersistenceMapper;
import ec.uce.agrovision.modules.identity.infrastructure.persistence.postgres.repository.UsuarioJpaRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

public final class UsuarioRepositoryPostgres implements UsuarioRepository {
    private final UsuarioJpaRepository jpa;
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaccion;
    public UsuarioRepositoryPostgres(UsuarioJpaRepository jpa, JdbcTemplate jdbc, PlatformTransactionManager tx) {
        this.jpa = jpa;
        this.jdbc = jdbc;
        this.transaccion = new TransactionTemplate(tx);
        transaccion.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transaccion.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
        transaccion.setTimeout(15);
    }
    @Override public Optional<Usuario> buscar(String clerkId) {
        new ClerkUserId(clerkId);
        return jpa.findById(clerkId).map(UsuarioPersistenceMapper::desde);
    }
    @Override public Usuario modificar(String clerkId, UnaryOperator<Usuario> cambio) {
        new ClerkUserId(clerkId);
        return transaccion.execute(status -> {
            // También bloquea cuando la fila aún no existe. Colisiones de hash solo serializan de más.
            jdbc.queryForList("select pg_advisory_xact_lock(hashtextextended(?, 0))", "usuario:" + clerkId);
            var entidad = jpa.findById(clerkId).orElse(null);
            var actual = entidad == null ? Usuario.pendiente(clerkId) : UsuarioPersistenceMapper.desde(entidad);
            var nuevo = Objects.requireNonNull(cambio.apply(actual));
            if (!clerkId.equals(nuevo.clerkId().valor())) throw new IllegalArgumentException("La identidad debe conservarse");
            if (entidad == null || !actual.equals(nuevo)) {
                jpa.saveAndFlush(UsuarioPersistenceMapper.copiar(nuevo, entidad == null ? new UsuarioJpaEntity() : entidad));
            }
            return nuevo;
        });
    }
}
