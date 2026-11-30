# AgroVision Carchi

Plataforma para el monitoreo, diagnóstico e inteligencia de mercado del cultivo de papa. El primer avance cubre Identidad y Acceso.

## Enlaces para la evaluación

- [Repositorio AgroVision en GitHub](https://github.com/AgroVisionUce/AgroVision)
- [Rama del avance de Identidad y Acceso](https://github.com/AgroVisionUce/AgroVision/tree/feature/identidad-acceso)
- [Inicio público de AgroVision en Confluence](https://agrovisionuce.atlassian.net/wiki/external/YTE1NzUzODFlYWU5NDE0YmFmNzBlM2U2YTA0YTAxNmE)

## Configurar Clerk

1. Crea o usa una instancia de desarrollo y habilita los métodos de registro e inicio de sesión del equipo (correo y, si corresponde, Google).
2. En la personalización del token de sesión, agrega la clave de nivel superior `perfil` con el valor `{{user.public_metadata.perfil}}`. AgroVision escribe ese valor desde el servidor.
3. Copia `frontend/.env.example` a `frontend/.env.local` y configura `VITE_CLERK_PUBLISHABLE_KEY`.
4. Configura `CLERK_SECRET_KEY`, `CLERK_ISSUER_URI`, `CLERK_AUTHORIZED_PARTY` y `CLERK_WEBHOOK_SECRET` en el entorno del backend; consulta [Configuración de Identidad](docs/configuracion/identidad-postgres.md). `CLERK_ISSUER_URI` es el emisor HTTPS de esa instancia, sin barra final. `CLERK_AUTHORIZED_PARTY` debe coincidir con el origen del frontend y con el claim `azp`. Guarda la clave secreta únicamente en el entorno del backend.
5. En Clerk, crea un endpoint de Webhooks para `user.created` y `user.updated` con la URL HTTPS pública del backend seguida de `/api/webhooks/clerk`. Configura su secreto de firma como `CLERK_WEBHOOK_SECRET`. Para entregas a un servidor local hace falta una URL pública que reenvíe las solicitudes al backend.

## Ejecutar en local

Requisitos: JDK 21, Maven, Node.js 24 y PostgreSQL 16 (Docker para la base local y las pruebas de integración).

Configura `IDENTITY_DB_PASSWORD` en el entorno de la terminal y del backend. Desde la raíz del repositorio:

```sh
docker compose up -d --wait postgres
```

La URL predeterminada es `jdbc:postgresql://localhost:5432/agrovision`, usuario `agrovision`. Flyway crea el esquema `identidad`; Hibernate valida el esquema. Hay volumen persistente y healthcheck. Consulta las [variables, recuperación e instrucciones](docs/configuracion/identidad-postgres.md).

```sh
mvn -f backend/pom.xml spring-boot:run
```

En otra terminal:

```sh
cd frontend
npm ci
npm run dev
```

Abre `http://localhost:5173`. Vite reenvía `/api` al backend local en el puerto 8080. En un despliegue, el servidor web debe dirigir `/api` al backend y servir `index.html` para las rutas de React. Configura el origen publicado como `CLERK_AUTHORIZED_PARTY`.

## Verificar

```sh
mvn -B -f backend/pom.xml verify
npm --prefix frontend ci
npm --prefix frontend run build
```

GitHub Actions ejecuta estas verificaciones en los pull requests y en los cambios
integrados a `develop` y `main`. Las pruebas automatizadas usan datos de prueba
y el build del frontend funciona sin una clave de Clerk.

`verify` ejecuta las pruebas unitarias/HTTP y `IdentidadPostgresIT` mediante Failsafe con contenedores PostgreSQL desechables. Sin motor Docker las IT se indican como omitidas; eso no acredita persistencia. CI exige que las 11 IT se ejecuten. `-DskipITs` es una comprobación local parcial explícita. Los resultados de esta etapa, incluidas las verificaciones no ejecutadas, están en el [informe 04](docs/revisiones/04-persistencia-identidad.md).

| Evidencia | Qué verifica |
| --- | --- |
| `UsuarioTest` | Reglas del agregado Usuario sin Spring: activación, idempotencia, tipo de perfil y sincronización. |
| `AccesoPorPerfilTest` | Registro, autorización de rutas. También cubre webhooks firmados de Clerk con datos de prueba. |
| `ValidacionJwtTest` | Firma, origen, emisor y vigencia del token. |
| `IdentidadPostgresIT` | Migraciones PostgreSQL, reinicio de contexto/pool, variantes, suspensión, concurrencia, versión local, fallos y recuperación. Clerk es un doble en estas pruebas. |
| `RN-01` a `RN-10` | Reglas de Mercado, Diagnóstico, Campo y Vigilancia documentadas en Confluence. La cobertura se añade al implementar cada regla. |

### Prueba manual de Identidad y Acceso

Arranca el backend y el frontend con una instancia **Development** de Clerk.

1. Registra una cuenta de prueba como Agricultor y abre el panel correspondiente.
2. Cierra sesión e inicia sesión con la misma cuenta. Comprueba que conserva el perfil.
3. Con el token de esa sesión, llama a `GET /api/agricultor/ping` y a `GET /api/comerciante/ping`. Espera `200` y `403`, respectivamente. Repite una petición sin token para comprobar `401`.
4. Intenta registrar otro perfil de alta pública para la misma cuenta mediante `PUT /api/identidad/perfil`. Espera `409` y comprueba que el perfil original se conserva. Solicitar `TECNICO_AGRICOLA` devuelve `403`. Los metadatos de perfil y rol permanecen en Clerk. Los datos adicionales usan PostgreSQL; reinicia el backend y consulta nuevamente el perfil para comprobarlos con la misma base.

Con una sesión de Clerk, `PUT /api/identidad/perfil` acepta un objeto JSON con un perfil de alta pública: `AGRICULTOR` o `COMERCIANTE_MAYORISTA`. La primera elección devuelve 204. Repetir la misma elección mantiene 204 y cambiarla por otro perfil público devuelve 409. Solicitar `TECNICO_AGRICOLA` devuelve 403 sin escrituras, incluso si la cuenta ya tiene perfil.

El formulario usa `POST /api/auth/registro` con `perfil`, `nombre`, `telefono` y `canton`. Para agricultor pide `tipo` (`INDIVIDUAL` o `COOPERATIVA`) y para comerciante pide `ruc`. `GET /api/auth/me` devuelve el usuario, perfil, rol y estado. `PUT /api/auth/perfil` actualiza los datos de un perfil existente del mismo tipo.

El registro público, incluido el alias `POST /auth/registro`, admite solo Agricultor y Comerciante Mayorista. El alta pública de Técnico Agrícola se rechaza con 403 sin escrituras. El acceso de técnicos previamente autorizados se conserva; el mecanismo de alta técnica controlada sigue pendiente de definición.

El backend asigna `VENDEDOR` al agricultor, `COMPRADOR` al comerciante y `VALIDADOR` al técnico. Clerk conserva las cuentas y los metadatos de perfil y rol. PostgreSQL almacena los datos locales, estado y `versionClerk`; `version_local` controla la concurrencia de persistencia. La transición de estado sigue siendo interna y no se autoactiva ninguna cuenta. Los datos de la memoria anterior no pueden recuperarse desde claims; no se importan cuentas reales automáticamente. H02 y CU-ID-03 siguen pendientes.

| Perfil | Ruta GET | Panel |
| --- | --- | --- |
| `AGRICULTOR` | `/api/agricultor/ping` | `/panel/agricultor` |
| `COMERCIANTE_MAYORISTA` | `/api/comerciante/ping` | `/panel/comerciante` |
| `TECNICO_AGRICOLA` | `/api/tecnico/ping` | `/panel/tecnico` |

Las rutas ping reciben `Authorization: Bearer <token>`. Devuelven 200 para el perfil correcto, 403 para otro perfil o una cuenta sin perfil y 401 para un token ausente o inválido.

## Flujo del equipo

Cada tarea se trabaja en una rama propia y se integra por pull request a
`develop` (QA). Para una entrega, se abre un pull request de `develop` a
`main`. En ambos casos, otro integrante revisa los cambios y las comprobaciones
de CI deben pasar antes de fusionar. Usamos Conventional Commits en los
cambios nuevos, por ejemplo `feat(identidad): validar el perfil asignado`
o `test(identidad): cubrir el reintento del registro`.

Para la evaluación, cada integrante vincula sus commits de contenido y
los pull requests que revisó. El historial de Git permite comprobar los aportes:

```sh
git log --first-parent --oneline main
git shortlog -sn --all -- backend/
git shortlog -sn --all -- frontend/
```

## Uso de IA

Se usó OpenAI Codex como apoyo para implementar el avance de Identidad y
Acceso, redactar documentación y preparar pruebas y automatización.
La revisión y aprobación de los cambios corresponde a los integrantes del equipo.

Consulta [Arquitectura](docs/arquitectura.md) y [Lenguaje ubicuo](docs/lenguaje-ubicuo.md).
