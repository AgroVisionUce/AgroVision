# Arquitectura

El backend es un monolito modular organizado por contexto acotado. Identidad y Acceso es el primero. Los siguientes contextos incorporarán sus propios paquetes al lado de `identidad`.

- `identidad/dominio` contiene el tipo `Perfil`.
- `identidad/aplicacion` contiene `SeleccionarPerfil` y el puerto `AlmacenPerfiles`.
- `identidad/infraestructura` conecta HTTP y la validación del token con el caso de uso. El adaptador de salida guarda el perfil en los metadatos públicos de Clerk, que el cliente puede leer y el servidor puede escribir.

El controlador toma el identificador del usuario de `sub` en el token. El frontend usa los metadatos para orientar la navegación. Spring Security autoriza cada ruta de la API a partir del token firmado.

El primer despliegue del backend está previsto para una instancia. Dentro de esa instancia se serializan las solicitudes de asignación por usuario. Si se replica el backend, esta operación necesita un almacén con asignación condicional atómica que pueda compartirse entre instancias.

React organiza las pantallas por módulo. Los paneles de rol funcionan como entradas a las capacidades que se incorporarán en los módulos de negocio.
