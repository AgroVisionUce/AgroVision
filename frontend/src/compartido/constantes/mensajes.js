export const MENSAJES = {
  CARGANDO_SESION: 'Cargando sesión…',
  GUARDANDO: 'Guardando…',
  CERRAR_SESION: 'Cerrar sesión',
  CONTINUAR_PANEL: 'Continuar al panel',
  REINTENTAR: 'Reintentar',
    PANEL: {
    BIENVENIDA: 'Bienvenido',
    BIENVENIDA_GENERICA: 'Bienvenido a AgroVision',
  },

  AUTH: {
    MARCA: 'AgroVision',
    TITULO: 'Decisiones respaldadas por inteligencia artificial y datos del campo',
    BAJADA: 'Un portal para agricultores y comerciantes mayoristas de papa del Carchi.',
    REGION: 'Carchi · Sierra ecuatoriana',
    ETIQUETA_INICIO: 'Inicio de sesión',
    ETIQUETA_REGISTRO: 'Crear cuenta',
    ETIQUETA_PERFIL: 'Completar perfil',
  },

  PERFIL: {
    TITULO: 'Completa tu perfil',
    BAJADA: 'Elige el perfil que describe tu trabajo en la cadena de valor de la papa.',
    LEYENDA_OPCIONES: 'Perfiles disponibles',
    LEYENDA_DATOS: 'Datos del perfil',
    AVISO_TECNICO: '¿Eres Técnico Agrícola? Tu acceso lo habilita un responsable autorizado de AgroVision.',
  },

  CAMPOS: {
    NOMBRE: 'Nombre completo o razón social',
    TELEFONO: 'Teléfono',
    TELEFONO_AYUDA: 'Entre 7 y 15 dígitos, con prefijo + opcional',
    CANTON: 'Cantón',
    CANTON_PLACEHOLDER: 'Selecciona un cantón',
    TIPO: 'Tipo de agricultor',
    RUC: 'RUC',
    RUC_AYUDA: '13 dígitos',
  },

  VALIDACION: {
    REQUERIDO: 'Este campo es obligatorio.',
    NOMBRE_LARGO: 'Máximo 150 caracteres.',
    TELEFONO: 'Ingresa entre 7 y 15 dígitos, con prefijo + opcional.',
    RUC: 'El RUC debe tener 13 dígitos.',
  },

  ESTADO_CUENTA: {
    SUSPENDIDO_TITULO: 'Cuenta suspendida',
    SUSPENDIDO_TEXTO: 'Tu cuenta está suspendida. Comunícate con el administrador de AgroVision.',
  },

  // Errores según el código HTTP de /api/auth/registro y /api/auth/me
  ERRORES_HTTP: {
    400: 'Revisa los datos del perfil e inténtalo de nuevo.',
    401: 'Tu sesión expiró. Vuelve a iniciar sesión.',
    403: 'No tienes permiso para esta acción o tu cuenta está suspendida.',
    409: 'Tu cuenta ya tiene asignado otro perfil.',
    502: 'El servicio de identidad no está disponible. Inténtalo más tarde.',
    RED: 'No pudimos conectar con el servidor. Verifica tu conexión.',
    DEFECTO: 'Ocurrió un error inesperado. Inténtalo de nuevo.',
  },
}