package ec.uce.agrovision.modules.identity.infrastructure.configuration;
import ec.uce.agrovision.modules.identity.application.usecase.*;
import ec.uce.agrovision.modules.identity.application.port.out.ProveedorIdentidadPort;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
import ec.uce.agrovision.modules.identity.application.port.out.CoordinacionPerfilPort;
import ec.uce.agrovision.modules.identity.infrastructure.persistence.postgres.*;
import ec.uce.agrovision.modules.identity.infrastructure.persistence.postgres.repository.UsuarioJpaRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.context.annotation.Profile;
import ec.uce.agrovision.modules.identity.infrastructure.clerk.ClerkProveedorIdentidad;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class IdentityConfig {
    @Bean @Profile("!identity-memory-test")
    UsuarioRepository usuarioRepository(UsuarioJpaRepository jpa, JdbcTemplate jdbc, PlatformTransactionManager tx) {
        return new UsuarioRepositoryPostgres(jpa, jdbc, tx);
    }
    @Bean @Profile("!identity-memory-test")
    CoordinacionPerfilPort coordinacionPerfil(JdbcTemplate jdbc, PlatformTransactionManager tx, UsuarioRepository usuarios) {
        return new CoordinacionPerfilPostgres(jdbc, tx, usuarios);
    }
    @Bean ProveedorIdentidadPort proveedorIdentidad(@Value("${CLERK_SECRET_KEY}") String clave) { return new ClerkProveedorIdentidad(clave); }
    @Bean SeleccionarPerfilPublicoUseCase seleccionarPerfil(ProveedorIdentidadPort proveedor, CoordinacionPerfilPort coordinacion, UsuarioRepository usuarios) { return new SeleccionarPerfilPublicoUseCase(proveedor, coordinacion, usuarios); }
    @Bean RegistrarUsuarioUseCase registrarUsuario(UsuarioRepository usuarios, SeleccionarPerfilPublicoUseCase seleccion) { return new RegistrarUsuarioUseCase(usuarios, seleccion); }
    @Bean ResolverSesionUseCase resolverSesion(UsuarioRepository usuarios) { return new ResolverSesionUseCase(usuarios); }
    @Bean ObtenerPerfilActualUseCase obtenerPerfil(UsuarioRepository usuarios) { return new ObtenerPerfilActualUseCase(usuarios); }
    @Bean ActualizarPerfilUseCase actualizarPerfil(UsuarioRepository usuarios) { return new ActualizarPerfilUseCase(usuarios); }
    @Bean SincronizarUsuarioClerkUseCase sincronizarUsuario(UsuarioRepository usuarios) { return new SincronizarUsuarioClerkUseCase(usuarios); }
    @Bean CambiarEstadoUsuarioUseCase cambiarEstado(UsuarioRepository usuarios) { return new CambiarEstadoUsuarioUseCase(usuarios); }
}
