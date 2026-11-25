# Arquitectura

El backend es un monolito modular organizado por contexto acotado. Identidad y Acceso es el primero. Los siguientes contextos incorporarán sus propios paquetes al lado de `identidad`.

- `shared` contiene las expresiones comunes y el enum `Rol` que pueden consumir otros módulos.
- `identidad/dominio` contiene el agregado `Usuario`, los tipos de perfil, las transiciones de estado y la interfaz `UsuarioRepository`.
- `identidad/aplicacion` agrupa los casos de registro, sincronización, consulta, actualización y cambio de estado en `GestionUsuarios`. `SeleccionarPerfil` usa el puerto `AlmacenPerfiles` para asignar el perfil en Clerk.
- `identidad/contract` expone `IdentityPublicApi` y `SesionActual` a los demás módulos.
- `identidad/infraestructura` conecta HTTP, JWT y webhooks con la aplicación. El adaptador de Clerk guarda el perfil y el rol en los metadatos públicos que escribe el servidor. El repositorio local conserva los datos del perfil y el estado en memoria.

El controlador toma el identificador del usuario de `sub` en el token. El frontend usa los metadatos para orientar la navegación. Spring Security autoriza cada ruta de la API a partir del token firmado.

El primer despliegue del backend está previsto para una instancia. Dentro de esa instancia se serializan las solicitudes de asignación por usuario. Si se replica el backend, esta operación necesita un almacén con asignación condicional atómica que pueda compartirse entre instancias.

React organiza las pantallas por módulo. Los paneles de rol funcionan como entradas a las capacidades que se incorporarán en los módulos de negocio.
