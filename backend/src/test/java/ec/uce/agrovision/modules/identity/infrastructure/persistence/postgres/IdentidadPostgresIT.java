package ec.uce.agrovision.modules.identity.infrastructure.persistence.postgres;

import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import ec.uce.agrovision.modules.identity.application.port.out.ProveedorIdentidadPort;
import ec.uce.agrovision.modules.identity.application.usecase.*;
import ec.uce.agrovision.modules.identity.domain.entity.Usuario;
import ec.uce.agrovision.modules.identity.domain.model.*;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
import ec.uce.agrovision.modules.identity.domain.valueobject.DatosPerfil;
import ec.uce.agrovision.modules.identity.infrastructure.persistence.postgres.entity.UsuarioJpaEntity;
import ec.uce.agrovision.modules.identity.infrastructure.persistence.postgres.repository.UsuarioJpaRepository;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.dao.DataAccessException;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.CannotCreateTransactionException;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Solo PostgreSQL real. Sin Docker se omite explícitamente y Failsafe lo informa. */
@Testcontainers(disabledWithoutDocker = true)
class IdentidadPostgresIT {
    @Container static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16.13");
    private ConfigurableApplicationContext contexto;
    private UsuarioRepositoryPostgres usuarios;
    private JdbcTemplate jdbc;

    @TestConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackageClasses = UsuarioJpaEntity.class)
    @EnableJpaRepositories(basePackageClasses = UsuarioJpaRepository.class)
    static class PersistenciaApp {}

    @BeforeAll static void identificarPostgresReal() throws Exception {
        try (var conexion = java.sql.DriverManager.getConnection(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
             var consulta = conexion.createStatement(); var resultado = consulta.executeQuery("select version()")) {
            assertTrue(resultado.next());
            System.out.println("EVIDENCIA POSTGRESQL REAL: " + resultado.getString(1));
        }
    }

    private void abrir() { abrir(POSTGRES.getJdbcUrl()); }
    private void abrir(String url) {
        contexto = crearContexto(url);
        jdbc = contexto.getBean(JdbcTemplate.class);
        usuarios = new UsuarioRepositoryPostgres(contexto.getBean(UsuarioJpaRepository.class), jdbc,
                contexto.getBean(PlatformTransactionManager.class));
    }
    private static ConfigurableApplicationContext crearContexto(String url) {
        return new SpringApplicationBuilder(PersistenciaApp.class).web(WebApplicationType.NONE)
                .run("--spring.datasource.url=" + url, "--spring.datasource.username=" + POSTGRES.getUsername(),
                        "--spring.datasource.password=" + POSTGRES.getPassword(), "--spring.datasource.hikari.connection-timeout=1000",
                        "--spring.main.banner-mode=off", "--logging.level.root=WARN");
    }
    private CoordinacionPerfilPostgres coordinacion() {
        return new CoordinacionPerfilPostgres(jdbc, contexto.getBean(PlatformTransactionManager.class), usuarios);
    }
    private RegistrarUsuarioUseCase registro(ProveedorIdentidadPort proveedor, UsuarioRepository repositorio) {
        return new RegistrarUsuarioUseCase(repositorio, new SeleccionarPerfilPublicoUseCase(proveedor, coordinacion(), repositorio));
    }
    private DatosPerfil agricultor() {
        return new DatosPerfil.PerfilAgricultor("Cuenta de prueba", "0991234567", Canton.SAN_PEDRO_DE_HUACA, TipoAgricultor.COOPERATIVA);
    }
    @BeforeEach void preparar() {
        abrir();
        jdbc.execute("truncate identidad.usuarios, identidad.sincronizacion_perfil");
    }
    @AfterEach void cerrar() { if (contexto != null) contexto.close(); }

    @Test void variantesEstadoYVersionSobrevivenReinicioCompletoDelContexto() {
        var variantes = List.of(agricultor(),
                new DatosPerfil.PerfilComerciante("Comerciante", "0991234567", Canton.MIRA, "1791234567001"),
                new DatosPerfil.PerfilTecnico("Tecnico preautorizado", "0991234567", Canton.TULCAN));
        var esperados = new HashMap<String, Usuario>();
        for (int i = 0; i < variantes.size(); i++) {
            var datos = variantes.get(i);
            String id = "reinicio_" + i;
            esperados.put(id, usuarios.modificar(id, u -> u.registrar(datos).sincronizarCorreo("prueba@example.com", 42)
                    .cambiarEstado(EstadoUsuario.ACTIVO).cambiarEstado(EstadoUsuario.SUSPENDIDO)));
        }
        var contextoAnterior = contexto;
        var factoryAnterior = contexto.getBean(jakarta.persistence.EntityManagerFactory.class);
        var poolAnterior = contexto.getBean(com.zaxxer.hikari.HikariDataSource.class);
        var migracionAnterior = jdbc.queryForMap("select installed_rank, version, checksum, installed_on from identidad.flyway_schema_history where script = 'V001__identity_crear_usuarios.sql'");
        contexto.close();
        assertFalse(contextoAnterior.isActive());
        assertFalse(factoryAnterior.isOpen());
        assertTrue(poolAnterior.isClosed());
        abrir();
        assertNotSame(contextoAnterior, contexto);
        assertNotSame(factoryAnterior, contexto.getBean(jakarta.persistence.EntityManagerFactory.class));
        assertNotSame(poolAnterior, contexto.getBean(com.zaxxer.hikari.HikariDataSource.class));
        assertEquals(migracionAnterior, jdbc.queryForMap("select installed_rank, version, checksum, installed_on from identidad.flyway_schema_history where script = 'V001__identity_crear_usuarios.sql'"));
        esperados.forEach((id, esperado) -> assertEquals(esperado, usuarios.buscar(id).orElseThrow()));
        assertEquals(42, usuarios.buscar("reinicio_0").orElseThrow().versionClerk());
        assertEquals(EstadoUsuario.SUSPENDIDO, usuarios.buscar("reinicio_2").orElseThrow().estado());
        System.out.println("EVIDENCIA REINICIO: contexto/pool/JPA cerrados y recreados; 3 variantes, correo, versionClerk=42 y SUSPENDIDO recuperados de PostgreSQL");
    }

    @Test void registroPublicoActivoYSuspensionSobrevivenReinicioSinReactivacion() {
        var proveedor = new ProveedorFake();
        var registrado = registro(proveedor, usuarios).registrar("publico_activo", agricultor());
        assertEquals("ACTIVO", registrado.estado());
        usuarios.modificar("publico_activo", u -> u.cambiarEstado(EstadoUsuario.SUSPENDIDO));
        contexto.close();
        abrir();
        assertEquals(EstadoUsuario.SUSPENDIDO, usuarios.buscar("publico_activo").orElseThrow().estado());
        int escriturasPrevias = proveedor.escrituras.get();
        assertThrows(ec.uce.agrovision.modules.identity.domain.service.PoliticaAutorizacionIdentidad.CuentaSuspendida.class,
                () -> registro(proveedor, usuarios).registrar("publico_activo", agricultor()));
        assertEquals(escriturasPrevias, proveedor.escrituras.get());
        assertEquals(EstadoUsuario.SUSPENDIDO, usuarios.buscar("publico_activo").orElseThrow().estado());
    }

    @Test void migracionNuevaYArranquePosteriorNoReaplicanV001() {
        var flyway = contexto.getBean(Flyway.class);
        assertEquals(1, Arrays.stream(flyway.info().applied()).filter(m -> m.getVersion() != null).count());
        int reaplicadas = flyway.migrate().migrationsExecuted;
        assertEquals(0, reaplicadas);
        assertEquals(1, jdbc.queryForObject("select count(*) from identidad.flyway_schema_history where success and script = 'V001__identity_crear_usuarios.sql'", Integer.class));
        assertThrows(DataAccessException.class, () -> jdbc.update("insert into identidad.usuarios(clerk_id,estado,perfil) values ('invalido','PENDIENTE','TECNICO_AGRICOLA')"));
        System.out.println("EVIDENCIA MIGRACION: V001 aplicada una vez; segundo migrate ejecuta " + reaplicadas + " migraciones; CHECK rechaza variante incompleta");
    }

    @Test void primeraCreacionConcurrenteEsUnicaYSinPerdidaDeVersion() throws Exception {
        try (var pool = Executors.newFixedThreadPool(6)) {
            var inicio = new CountDownLatch(1);
            var tareas = new ArrayList<Future<?>>();
            for (int i = 0; i < 12; i++) {
                final int version = i;
                tareas.add(pool.submit(() -> { inicio.await(); return usuarios.modificar("concurrente", u -> u.sincronizarCorreo("prueba@example.com", version)); }));
            }
            inicio.countDown();
            for (var t : tareas) t.get(30, TimeUnit.SECONDS);
        }
        assertEquals(1, jdbc.queryForObject("select count(*) from identidad.usuarios where clerk_id='concurrente'", Integer.class));
        assertEquals(11, usuarios.buscar("concurrente").orElseThrow().versionClerk());
        assertThrows(DataAccessException.class, () -> jdbc.update("insert into identidad.usuarios(clerk_id,estado) values ('concurrente','PENDIENTE')"));
        System.out.println("EVIDENCIA CONCURRENCIA: 12 operaciones, 1 usuario, versionClerk=11 y PK rechaza duplicado");
    }

    @Test void conflictoOptimistaRechazaVersionObsoletaYReintentoEsIdempotente() {
        usuarios.modificar("version", u -> u.registrar(agricultor()));
        var jpa = contexto.getBean(UsuarioJpaRepository.class);
        var obsoleto = jpa.findById("version").orElseThrow();
        long anterior = obsoleto.versionLocal;
        usuarios.modificar("version", u -> u.sincronizarCorreo("nuevo@example.com", 101));
        obsoleto.correo = "obsoleto@example.com";
        assertThrows(org.springframework.orm.ObjectOptimisticLockingFailureException.class, () -> jpa.saveAndFlush(obsoleto));
        usuarios.modificar("version", u -> u.sincronizarCorreo("nuevo@example.com", 101));
        assertEquals(anterior + 1, jpa.findById("version").orElseThrow().versionLocal);
        assertEquals(101, usuarios.buscar("version").orElseThrow().versionClerk());
        System.out.println("EVIDENCIA VERSION: escritura obsoleta rechazada; versionLocal=" + (anterior + 1) + ", reintento sin incremento y versionClerk=101");
    }

    @Test void callbackFallidoNoPublicaCreacionNiSeReintenta() {
        var llamadas = new AtomicInteger();
        assertThrows(IllegalArgumentException.class, () -> usuarios.modificar("rollback", u -> {
            llamadas.incrementAndGet(); throw new IllegalArgumentException("fallo puro");
        }));
        assertEquals(1, llamadas.get());
        assertTrue(usuarios.buscar("rollback").isEmpty());
    }

    @Test void proveedorFallaAntesDeEscribirYReservaSobreviveReinicio() {
        var proveedor = new ProveedorFake();
        proveedor.falloAntes = true;
        assertThrows(ProveedorIdentidadPort.NoDisponible.class, () -> registro(proveedor, usuarios).registrar("fallo_clerk", agricultor()));
        assertTrue(usuarios.buscar("fallo_clerk").isEmpty());
        contexto.close(); abrir();
        var seleccion = new SeleccionarPerfilPublicoUseCase(proveedor, coordinacion(), usuarios);
        assertEquals(SeleccionarPerfilPublicoUseCase.Resultado.YA_ASIGNADO,
                seleccion.ejecutar("fallo_clerk", Perfil.COMERCIANTE_MAYORISTA));
        proveedor.falloAntes = false;
        registro(proveedor, usuarios).registrar("fallo_clerk", agricultor());
        assertEquals(EstadoUsuario.ACTIVO, usuarios.buscar("fallo_clerk").orElseThrow().estado());
        assertEquals(1, proveedor.escrituras.get());
    }

    @Test void respuestaPerdidaDeClerkSeRecuperaSinReescritura() {
        var proveedor = new ProveedorFake();
        proveedor.respuestaPerdida = true;
        assertThrows(ProveedorIdentidadPort.NoDisponible.class, () -> registro(proveedor, usuarios).registrar("incierto", agricultor()));
        assertTrue(usuarios.buscar("incierto").isEmpty());
        proveedor.respuestaPerdida = false;
        registro(proveedor, usuarios).registrar("incierto", agricultor());
        registro(proveedor, usuarios).registrar("incierto", agricultor());
        assertEquals(1, proveedor.escrituras.get());
        assertEquals(1, jdbc.queryForObject("select count(*) from identidad.usuarios where clerk_id='incierto'", Integer.class));
    }

    @Test void falloSqlPosteriorAClerkRecuperaSinDuplicarNiConcederTecnico() {
        var proveedor = new ProveedorFake();
        jdbc.execute("create function identidad.fallo_prueba() returns trigger language plpgsql as $$ begin raise exception 'fallo SQL inducido'; end $$");
        jdbc.execute("create trigger fallo_prueba before insert on identidad.usuarios for each row execute function identidad.fallo_prueba()");
        try {
            assertThrows(DataAccessException.class, () -> registro(proveedor, usuarios).registrar("fallo_sql", agricultor()));
            assertTrue(usuarios.buscar("fallo_sql").isEmpty());
            assertEquals("CONFIRMADO", jdbc.queryForObject("select estado_sync from identidad.sincronizacion_perfil where clerk_id='fallo_sql'", String.class));
        } finally {
            jdbc.execute("drop trigger fallo_prueba on identidad.usuarios");
            jdbc.execute("drop function identidad.fallo_prueba()");
        }
        contexto.close(); abrir();
        registro(proveedor, usuarios).registrar("fallo_sql", agricultor());
        assertEquals(1, proveedor.escrituras.get());
        assertEquals(Perfil.AGRICULTOR, usuarios.buscar("fallo_sql").orElseThrow().datos().perfil());
        assertThrows(ec.uce.agrovision.modules.identity.domain.exception.PerfilNoPermitido.class,
                () -> registro(proveedor, usuarios).registrar("tecnico_publico", new DatosPerfil.PerfilTecnico("Tecnico", "0991234567", Canton.TULCAN)));
        assertTrue(usuarios.buscar("tecnico_publico").isEmpty());
    }

    @Test void dosInstanciasNoAsignanPerfilesIncompatibles() throws Exception {
        var proveedor = new ProveedorFake();
        var primera = new SeleccionarPerfilPublicoUseCase(proveedor, coordinacion(), usuarios);
        try (var otroContexto = crearContexto(POSTGRES.getJdbcUrl()); var pool = Executors.newFixedThreadPool(2)) {
            assertNotSame(contexto.getBean(javax.sql.DataSource.class), otroContexto.getBean(javax.sql.DataSource.class));
            assertNotSame(contexto.getBean(jakarta.persistence.EntityManagerFactory.class), otroContexto.getBean(jakarta.persistence.EntityManagerFactory.class));
            var otroJdbc = otroContexto.getBean(JdbcTemplate.class);
            var otroTx = otroContexto.getBean(PlatformTransactionManager.class);
            var otroRepositorio = new UsuarioRepositoryPostgres(otroContexto.getBean(UsuarioJpaRepository.class), otroJdbc, otroTx);
            var segunda = new SeleccionarPerfilPublicoUseCase(proveedor, new CoordinacionPerfilPostgres(otroJdbc, otroTx, otroRepositorio), otroRepositorio);
            var inicio = new CountDownLatch(1);
            var a = pool.submit(() -> { inicio.await(); return primera.ejecutar("dos_instancias", Perfil.AGRICULTOR); });
            var b = pool.submit(() -> { inicio.await(); return segunda.ejecutar("dos_instancias", Perfil.COMERCIANTE_MAYORISTA); });
            inicio.countDown();
            assertEquals(Set.of(SeleccionarPerfilPublicoUseCase.Resultado.GUARDADO, SeleccionarPerfilPublicoUseCase.Resultado.YA_ASIGNADO), Set.of(a.get(30, TimeUnit.SECONDS), b.get(30, TimeUnit.SECONDS)));
        }
        assertEquals(1, proveedor.escrituras.get());
        System.out.println("EVIDENCIA EXCLUSION: 2 contextos/pools/factories independientes, 1 seleccion guardada, 1 conflicto, 1 escritura al proveedor simulado");
    }

    @Test void perfilExternoIncompatibleNuncaSeSobrescribe() {
        var proveedor = new ProveedorFake();
        proveedor.perfiles.put("externo", Perfil.TECNICO_AGRICOLA);
        assertThrows(IllegalStateException.class, () -> registro(proveedor, usuarios).registrar("externo", agricultor()));
        assertEquals(0, proveedor.escrituras.get());
        assertTrue(usuarios.buscar("externo").isEmpty());
        assertEquals("CONFLICTO", jdbc.queryForObject("select estado_sync from identidad.sincronizacion_perfil where clerk_id='externo'", String.class));
    }

    @Test void basePerdidaFallaExplicitamenteSinMemoria() {
        // Base desechable independiente: nunca detener la base del desarrollador.
        try (var temporal = new PostgreSQLContainer<>("postgres:16.13")) {
            temporal.start();
            String url = temporal.getJdbcUrl() + "?connectTimeout=1&socketTimeout=1";
            String usuarioSql = temporal.getUsername();
            String claveSql = temporal.getPassword();
            contexto.close();
            abrir(url);
            usuarios.modificar("perdida", u -> u.registrar(agricultor()));
            assertTrue(usuarios.buscar("perdida").isPresent());
            var pool = contexto.getBean(com.zaxxer.hikari.HikariDataSource.class);
            temporal.stop();

            // Verificar la causa fisica sin depender de las excepciones que Hikari conserva.
            var conexion = assertThrows(java.sql.SQLException.class, () -> {
                try (var ignorada = java.sql.DriverManager.getConnection(url, usuarioSql, claveSql)) {
                    fail("PostgreSQL detenido no debe aceptar conexiones nuevas");
                }
            });
            assertNotNull(conexion.getSQLState(), "El driver PostgreSQL debe informar SQLSTATE");
            assertTrue(conexion.getSQLState().startsWith("08"),
                    () -> "Se esperaba SQLSTATE de conexion, recibido: " + conexion.getSQLState());
            assertTrue(contexto.isActive());
            assertFalse(pool.isClosed(), "El fallo no debe deberse a un pool cerrado por la prueba");

            // Con conexiones existentes, el corte puede detectarse al adquirir, consultar o hacer rollback.
            exigirFalloDePersistencia(() -> usuarios.buscar("perdida"));
            exigirFalloDePersistencia(() -> usuarios.modificar("sin_fallback", u -> u));
            // Sin conexiones reutilizables tampoco debe aparecer exito ni fallback a memoria.
            // Hikari puede agotar su espera sin conservar una causa ConnectException en la cadena.
            pool.getHikariPoolMXBean().softEvictConnections();
            assertThrows(CannotCreateTransactionException.class, () -> usuarios.buscar("perdida"));
            assertThrows(CannotCreateTransactionException.class, () -> usuarios.modificar("sin_fallback", u -> u));
            contexto.close(); contexto = null;
            assertThrows(org.springframework.beans.factory.BeanCreationException.class, () -> abrir("jdbc:postgresql://127.0.0.1:1/inexistente?connectTimeout=1"));
            System.out.println("EVIDENCIA BASE PERDIDA: contenedor desechable detenido; JDBC rechaza conexion con SQLSTATE 08; lectura/escritura fallan antes y despues de desalojar el pool; arranque sin base falla; sin fallback");
        }
    }

    private static void exigirFalloDePersistencia(Runnable operacion) {
        var error = assertThrows(org.springframework.core.NestedRuntimeException.class, operacion::run);
        assertTrue(error instanceof CannotCreateTransactionException || error instanceof DataAccessException,
                () -> "Excepcion ajena a transaccion/persistencia: " + error);
    }

    private static final class ProveedorFake implements ProveedorIdentidadPort {
        final ConcurrentHashMap<String, Perfil> perfiles = new ConcurrentHashMap<>();
        final AtomicInteger escrituras = new AtomicInteger();
        boolean falloAntes;
        boolean respuestaPerdida;
        @Override public Optional<Perfil> buscar(String id) { return Optional.ofNullable(perfiles.get(id)); }
        @Override public void guardar(String id, Perfil perfil) {
            if (falloAntes) throw new NoDisponible();
            perfiles.put(id, perfil); escrituras.incrementAndGet();
            if (respuestaPerdida) throw new NoDisponible();
        }
    }
}
