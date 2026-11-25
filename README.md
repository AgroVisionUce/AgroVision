# AgroVision Carchi

Plataforma para el monitoreo, diagnóstico e inteligencia de mercado del cultivo de papa. El primer avance cubre Identidad y Acceso.

## Configurar Clerk

1. Crea o usa una instancia de desarrollo y habilita los métodos de registro e inicio de sesión del equipo (correo y, si corresponde, Google).
2. En la personalización del token de sesión, agrega la clave de nivel superior `perfil` con el valor `{{user.public_metadata.perfil}}`. AgroVision escribe ese valor desde el servidor.
3. Copia `frontend/.env.example` a `frontend/.env.local` y configura `VITE_CLERK_PUBLISHABLE_KEY`.
4. Configura en el entorno del backend las variables de `backend/.env.example`. `CLERK_ISSUER_URI` es el emisor HTTPS de esa instancia, sin barra final. `CLERK_AUTHORIZED_PARTY` debe coincidir con el origen del frontend y con el claim `azp`. Guarda la clave secreta únicamente en el entorno del backend.
5. En Clerk, crea un endpoint de Webhooks para `user.created` y `user.updated` con la URL HTTPS pública del backend seguida de `/api/webhooks/clerk`. Configura su secreto de firma como `CLERK_WEBHOOK_SECRET`. Para entregas a un servidor local hace falta una URL pública que reenvíe las solicitudes al backend.

## Ejecutar en local

Requisitos: Java 21 con JDK, Maven y Node.js 22.12 o superior.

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
mvn -f backend/pom.xml verify
npm --prefix frontend run build
```

Con una sesión de Clerk, `PUT /api/identidad/perfil` acepta un objeto JSON con `perfil`. La primera elección devuelve 204. Repetir la misma elección mantiene 204 y cambiarla devuelve 409.

El formulario usa `POST /api/auth/registro` con `perfil`, `nombre`, `telefono` y `canton`. Para agricultor pide `tipo` (`INDIVIDUAL` o `COOPERATIVA`) y para comerciante pide `ruc`. `GET /api/auth/me` devuelve el usuario, perfil, rol y estado. `PUT /api/auth/perfil` actualiza los datos de un perfil existente del mismo tipo.

El backend asigna `VENDEDOR` al agricultor, `COMPRADOR` al comerciante y `VALIDADOR` al técnico. Clerk conserva las cuentas y los metadatos de perfil y rol. Los datos adicionales y el estado viven en el repositorio en memoria y se pierden al reiniciar el backend. La transición de estado es una operación interna de aplicación.

| Perfil | Ruta GET | Panel |
| --- | --- | --- |
| `AGRICULTOR` | `/api/agricultor/ping` | `/panel/agricultor` |
| `COMERCIANTE_MAYORISTA` | `/api/comerciante/ping` | `/panel/comerciante` |
| `TECNICO_AGRICOLA` | `/api/tecnico/ping` | `/panel/tecnico` |

Las rutas ping reciben `Authorization: Bearer <token>`. Devuelven 200 para el perfil correcto, 403 para otro perfil o una cuenta sin perfil y 401 para un token ausente o inválido.

`develop` integra los cambios en QA y `main` corresponde a producción. Los cambios entran a `develop` mediante pull request para revisión de otro integrante.

Consulta [Arquitectura](docs/arquitectura.md) y [Lenguaje ubicuo](docs/lenguaje-ubicuo.md).
