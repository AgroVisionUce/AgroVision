# PostgreSQL de Identidad

Etapa 04, 2026-11-30. JDK 21, Spring Boot 3.5.14, PostgreSQL 16. Los valores siguientes son ficticios; no representan cuentas ni secretos reales. Spring Boot no carga automáticamente un archivo `.env` del backend: exportar las variables o configurarlas en el IDE. No se necesita recrear `backend/.env.example`.

## Variables

| Variable | Uso / ejemplo ficticio |
| --- | --- |
| `IDENTITY_DB_URL` | JDBC normal; predeterminado `jdbc:postgresql://localhost:5432/agrovision`. Para conexión remota usar las opciones TLS requeridas por ese servidor. |
| `IDENTITY_DB_USER` | Predeterminado `agrovision`. Usuario propietario del esquema local. |
| `IDENTITY_DB_PASSWORD` | Obligatoria, sin valor predeterminado. Ejemplo local desechable `solo-desarrollo-cambiar`. Compose usa la misma variable al inicializar el volumen. |
| `IDENTITY_DB_PORT` | Solo Compose, predeterminado `5432`; si se cambia, ajustar también `IDENTITY_DB_URL`. |
| `IDENTITY_FLYWAY_LOCATIONS` | Predeterminado `classpath:db/migration`. No alterar en operación normal ni apuntar a migraciones distintas de las revisadas. |
| `CLERK_SECRET_KEY` | Clave de servidor de la instancia autorizada; ejemplo `sk_test_ficticia`. |
| `CLERK_ISSUER_URI` | Emisor de Clerk, ejemplo `https://instancia-ficticia.clerk.accounts.dev`. |
| `CLERK_AUTHORIZED_PARTY` | Origen exacto de frontend, ejemplo `http://localhost:5173`. |
| `CLERK_WEBHOOK_SECRET` | Secreto Svix de la instancia autorizada; ejemplo ficticio `whsec_ZmljdGljaW8=`. |

## Ejecución local

Desde la raíz del repositorio, en PowerShell con Docker Desktop iniciado:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.12.1'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$env:IDENTITY_DB_PASSWORD = 'solo-desarrollo-cambiar'
docker compose up -d --wait postgres
docker compose ps
# Configurar además las variables Clerk de la instancia autorizada.
mvn -f backend/pom.xml spring-boot:run
```

PostgreSQL solo se publica en loopback. Compose usa volumen `identidad_postgres` (con prefijo del proyecto) y `pg_isready`; la contraseña de un volumen ya inicializado no cambia por modificar la variable. Conservar el volumen al detener/recrear el servicio. No usar `down -v` si se necesitan los datos. El healthcheck comprueba disponibilidad del servidor; el arranque del backend verifica conexión, autenticación, migraciones y mapeo.

Flyway crea el esquema propietario `identidad`, aplica V001 y conserva su historial en ese esquema. Hibernate usa `ddl-auto=validate`; nunca create/update. Los cambios futuros requieren una migración de versión nueva. El backend falla al arrancar si no puede conectar o migrar. Una pérdida posterior de base propaga una excepción de persistencia y la solicitud falla; no devuelve datos de memoria ni un éxito ficticio. La API no añade un nuevo contrato de error SQL personalizado.

En producción, aprovisionar permisos SQL mediante el flujo del operador autorizado; esta etapa no modifica cuentas o roles externos. El ejemplo local usa el propietario inicial del contenedor, no constituye una política de permisos de producción. Respaldar/restaurar el esquema y el historial junto con la base; el volumen no sustituye backups.

## Concurrencia y recuperación

`clerk_id` es PK textual única y conserva `sub` sin normalización. `version_clerk` conserva la marca externa; los eventos antiguos no retroceden correo o versión. `version_local` es `@Version` de JPA, aumenta con cambios efectivos y no se publica en los DTO. Los códigos de Perfil y Rol siguen en el dominio; Rol se deriva del Perfil y no se duplica como columna.

`UsuarioRepository.modificar` ejecuta un callback puro una vez, sobre el agregado existente o uno PENDIENTE; no acepta identidad distinta o null. Toma `pg_advisory_xact_lock(hashtextextended('usuario:' || clerkId, 0))` antes de leer para cubrir también la ausencia de fila. La transacción incluye lectura/cambio/flush/commit. Los locks se liberan en commit/rollback; una colisión de hash solo añade contención. JPA rechaza versiones locales obsoletas. No se reintenta automáticamente ni el callback ni una llamada HTTP. Un cliente puede repetir una operación idempotente tras un fallo, leyendo el estado actual. Las actualizaciones de datos conservan la semántica anterior: se serializan y la última aplicada prevalece; no se introduce un ETag HTTP.

Ambos endpoints de selección usan una exclusión PostgreSQL diferente, `perfil:`. Dentro de ella se comprueba el perfil local, se inserta una reserva con PK `clerk_id` en una transacción `REQUIRES_NEW` y se confirma **antes** de acceder a Clerk. Se conserva la reserva incluso ante fallo remoto o rollback posterior. La exclusión externa mantiene un lock SQL durante la llamada acotada de Clerk; no transforma HTTP en una operación reversible. No hay retry de transacciones. Se usan hasta dos conexiones simultáneas por coordinación (pool normal de 10); bajo saturación las operaciones pueden fallar por timeout y deben repetirse. Los timeouts SQL son 15 s para agregado, 45 s para exclusión y 10 s para escrituras técnicas; Clerk conserva conexión 5 s y lectura 10 s.

| Punto de fallo | Estado y recuperación |
| --- | --- |
| Antes de confirmar la reserva | No se llama al proveedor. Repetir solicitud. |
| Clerk no disponible o respuesta incierta | Reserva `RESERVADO`; sin nuevos datos locales. Repetir **mismo perfil**; siempre consultar Clerk antes de escribir. |
| Clerk ya contiene el mismo perfil | No PATCH adicional. Se confirma la observación y registro prosigue. |
| Clerk contiene perfil incompatible | No sobrescribir. Se registra `CONFLICTO`; se devuelve conflicto. |
| Clerk escribió y falla confirmación técnica | La reserva original sigue durable; reintento consulta el proveedor y completa confirmación. |
| Clerk confirmado, falla agregado local | Reserva `CONFIRMADO`, agregado sin ese cambio. Repetir POST con los mismos datos para completar el registro. |
| Misma solicitud repetida | Unicidad SQL; mismo perfil; `registrar` conserva datos existentes y estado. No activa ni crea duplicado. |
| Solicitud concurrente de otro perfil | Reserva incompatible devuelve conflicto antes de otra escritura remota. |

`CONFIRMADO` significa perfil observado/asignado en Clerk, **no** registro local completo. La tabla técnica no almacena el cuerpo del POST ni datos de negocio: tras un crash antes del commit local, el cliente debe reenviar esos datos. No hay worker ni recuperación autónoma de una solicitud abandonada. La tabla no tiene FK a usuarios porque puede preceder a la creación del agregado.

Una reserva no se cancela o cambia automáticamente, incluso cuando el primer fallo fue previo al PATCH o el proveedor ya tenía otro perfil. Decidir cuándo liberar/cambiar una reserva requiere un procedimiento aprobado de conciliación; se conserva evidencia de conflicto y se bloquea ese cambio. Esta etapa no inventa ese procedimiento ni concede autoridad técnica. No hay endpoint SQL o HTTP nuevo de reparación.

Todos los escritores locales deben usar el puerto y la misma base. No se garantiza exclusión frente a SQL manual ni frente a cambios de Clerk fuera de AgroVision. Clerk no ofrece aquí comparación condicional usada por el adaptador: otro escritor puede modificar metadatos entre GET y PATCH. No se afirma atomicidad distribuida. En cada repetición se consulta el perfil remoto; si cambió a uno incompatible se detiene. Si cambia después de completar, no hay reconciliador continuo; el webhook sigue sincronizando solo identidad/correo/versión. H02 debe decidir la fuente de autoridad y la política de discrepancias.

## Datos anteriores y pruebas

Los datos que solo existían en la memoria del proceso anterior no tienen una fuente durable recuperable. No se restauran ACTIVO o SUSPENDIDO desde claims, no se importan cuentas reales y no se altera Clerk automáticamente. Un despliegue sobre una base vacía parte sin esos agregados; la pérdida histórica de estado requiere revisión operativa antes de asumir continuidad. Los registros nuevos siguen PENDIENTE y las transiciones internas existentes se conservan. El JWT sigue sujeto a la política anterior hasta aprobar H02.

```powershell
mvn -B "-Dmaven.repo.local=D:\VICTOR_UNIVERSIDAD\OCTAVO\arqui\proyecto\.cache-maven" -f backend/pom.xml clean verify
```

Surefire ejecuta dominio, aplicación, arquitectura y HTTP. Los tests HTTP activan `identity-memory-test`, importan beans en `src/test` y excluyen explícitamente auto-configuración SQL/JPA/Flyway. Activar ese perfil en un artefacto normal no instala un fallback: faltarán los beans de pruebas.

Failsafe ejecuta `IdentidadPostgresIT` durante verify con `postgres:16.13` en Testcontainers. No usa H2, cuentas Clerk reales ni la base de Compose/desarrollo. El test de pérdida de base detiene únicamente un contenedor adicional desechable. El test de reinicio cierra/recrea contexto Spring, EntityManagerFactory y pool conservando la misma base. Los tests no demuestran recuperación del servidor PostgreSQL tras un desastre ni login E2E real.

Si Docker falta, JUnit informa las 11 IT omitidas; ese build local no acredita durabilidad. CI exige informe de IT y cero omisiones. `-o -DskipITs clean verify` permite comprobar explícitamente la parte sin contenedores con dependencias ya disponibles; nunca presentarlo como validación PostgreSQL. Consultar resultados reales en [informe 04](../revisiones/04-persistencia-identidad.md).

Referencias técnicas: [Spring Boot 3.5 y Flyway](https://docs.spring.io/spring-boot/3.5/how-to/data-initialization.html), [locks explícitos PostgreSQL 16](https://www.postgresql.org/docs/16/explicit-locking.html). El uso de reserva independiente y los límites de conciliación son decisiones técnicas de esta implementación.
