# Verificación de CU-ID-03 Iniciar sesión y acceder según perfil

La prueba local confirmó dos perfiles públicos activos en PostgreSQL, el rechazo sin JWT y la recuperación de la API después de detener el backend. La aceptación completa requiere demostrar el panel y los permisos de cada cuenta con una sesión real de Clerk, incluido un técnico habilitado.

**Versión probada** · `develop`, commit `f113c7b5a9c8b3d2923a34643c2f159f84bceeca`. Frontend en `localhost:5173`, backend en `localhost:8080`, Clerk Development y PostgreSQL `16.13-alpine` en Docker. La variante Alpine se usó localmente porque la imagen original devolvió `exec format error`. Esta ejecución corresponde al SHA indicado y debe repetirse si la entrega fija otro SHA.

[AGRO-28 en Jira](https://sanixpro11.atlassian.net/browse/AGRO-28) · [Commit probado](https://github.com/AgroVisionUce/AgroVision/commit/f113c7b5a9c8b3d2923a34643c2f159f84bceeca) · [CU-ID-03 en Confluence](https://agrovisionuce.atlassian.net/wiki/spaces/AgroVison/pages/10977294/9+Casos+de+uso+de+AgroVision+Carchi)

## Matriz del recorrido real

| Criterio | Prueba y resultado esperado | Evidencia local |
| --- | --- | --- |
| Agricultor | Iniciar sesión en Clerk. Comprobar panel `/panel/agricultor`, `GET /api/auth/me` con `AGRICULTOR`, `VENDEDOR`, `ACTIVO` y `GET /api/agricultor/ping` con 200. | El usuario confirmó el registro en Postman. PostgreSQL muestra un agricultor activo. Pendiente conservar la evidencia del panel, sesión y ping. |
| Comerciante | Iniciar sesión en Clerk. Comprobar panel `/panel/comerciante`, `GET /api/auth/me` con `COMERCIANTE_MAYORISTA`, `COMPRADOR`, `ACTIVO` y `GET /api/comerciante/ping` con 200. | El usuario confirmó el registro en Postman. PostgreSQL muestra un comerciante activo. Pendiente conservar la evidencia del panel, sesión y ping. |
| Técnico habilitado | Iniciar sesión con una cuenta autorizada. Comprobar panel `/panel/tecnico`, sesión `TECNICO_AGRICOLA`, `VALIDADOR`, `ACTIVO` y `GET /api/tecnico/ping` con 200. | Pendiente. La consulta local no mostró técnicos activos. El alta pública de técnicos se rechaza con 403. |
| Cuenta sin perfil | Iniciar sesión con una cuenta nueva y abrir un panel. Debe ir al selector de perfil y recibir 403 en un ping con JWT válido hasta completar el registro permitido. | Pendiente conservar evidencia del navegador y de la API. |
| 401 | Enviar un ping sin JWT y repetir con un JWT vencido. El backend debe devolver 401. En el navegador, una sesión cerrada debe redirigir al inicio de sesión al abrir un panel. | 401 sin JWT observado. Pendientes la llamada con JWT vencido y la evidencia de redirección. |
| 403 | Usar JWT vigente de agricultor en el ping comercial y JWT de comerciante en el ping agrícola. Ambos deben devolver 403. Probar también una cuenta sin autorización si el equipo dispone de ella. | Pendiente conservar las respuestas. El frontend redirige por perfil de Clerk. La comprobación del estado local en la navegación requiere validación específica porque el guard de la UI lee los metadatos de Clerk. |
| Persistencia tras reinicio | Reiniciar el backend con el mismo PostgreSQL. Volver a consultar la sesión con JWT vigente y comprobar que mantiene perfil y estado. | La consulta SQL agregada mostró antes y después un agricultor activo y un comerciante activo. Pendiente repetir las llamadas autenticadas tras el reinicio. |
| Caída del backend | Detener solo el backend y mantener frontend y PostgreSQL. Repetir una llamada por el proxy de Vite. Comprobar el error y observar si la UI refleja la indisponibilidad. Restaurar el backend y repetir la llamada con JWT vigente. | Durante la caída, la página respondió 200 y el proxy de API devolvió 502. Tras restaurar el backend, el ping sin JWT volvió a responder 401. Pendiente evidenciar la reacción del panel y la recuperación autenticada. |

## Pruebas automáticas y CI

El [CI del commit probado](https://github.com/AgroVisionUce/AgroVision/actions/runs/46486051578) terminó correctamente. Pasaron **Backend · Maven verify**, su paso **Exigir pruebas PostgreSQL ejecutadas**, y **Frontend · npm build**. En local, `mvn clean test` ejecutó 47 pruebas sin fallos y el frontend compiló.

- `AccesoPorPerfilTest` cubre autorización HTTP, perfiles habilitados y cuentas pendientes o suspendidas con el perfil de pruebas en memoria.
- `ValidacionJwtTest` comprueba firma, origen, emisor y vigencia con tokens de prueba.
- `IdentidadPostgresIT` usa PostgreSQL en Testcontainers y un doble de Clerk. Cubre la persistencia, reinicio del contexto y fallo de la base.

## Guion de demostración

1. Anotar el resultado de `git rev-parse HEAD`, el enlace al CI del mismo SHA y las versiones del entorno. Confirmar que PostgreSQL esté sano y abrir `http://localhost:5173`.
2. Usar cuentas distintas de Clerk Development. Iniciar sesión con el agricultor y el comerciante por separado. Mostrar su panel y ejecutar **Consultar sesión activa**, **Comprobar acceso a su ruta** y **Comprobar rechazo en otra ruta** de la [colección Postman](AgroVision-usuarios-prueba.postman_collection.json). Guardar solo perfil, rol, estado y códigos 200/403.
3. Repetir con un técnico habilitado por el mecanismo autorizado del equipo. Mostrar su panel y los resultados esperados de sesión y permisos. Con una cuenta nueva sin perfil, comprobar la redirección al selector y el 403 del ping.
4. Enviar la solicitud sin JWT y después con uno vencido. Registrar ambos 401. Cerrar sesión y abrir un panel para comprobar la redirección a inicio de sesión.
5. En local, registrar los estados antes de detener el backend. Con el frontend y PostgreSQL activos, repetir el ping por Vite, registrar el código del proxy y observar el panel. Volver a arrancar el backend con el mismo volumen y repetir `GET /api/auth/me` y el ping con los JWT vigentes. Comparar rol y estado con los resultados anteriores.
6. Adjuntar al ticket capturas recortadas o una tabla de resultados con fecha, SHA, URI, código HTTP, rol y estado. Excluir JWT, claves, cookies, correos, IDs de usuario y cabeceras de autorización. Pedir a otro integrante que repita el guion y registre el resultado.

## Evidencia para el cierre

- **Rama y versión** · La verificación se ejecutó sobre `develop` en el SHA indicado. La matriz y la colección se prepararon en `docs/AGRO-28-verificar-cu-id-03`.
- **Documento revisado** · CU-ID-03 del catálogo de Confluence y colección Postman de AgroVision.
- **Resultado** · Dos perfiles públicos activos confirmados en PostgreSQL, 401 sin JWT, 502 durante caída, API restaurada y persistencia de ambos estados. CI exitoso.
- **Pendientes** · Registrar las evidencias autenticadas de la matriz, disponer de un técnico habilitado y completar la revisión independiente del guion. La ejecución local es parcial.
