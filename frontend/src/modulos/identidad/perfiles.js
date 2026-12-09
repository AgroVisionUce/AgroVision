// Catálogo de Identidad: mismos códigos que el backend (enum Perfil, EstadoUsuario, TipoAgricultor)
export const PERFIL = {
  AGRICULTOR: 'AGRICULTOR',
  COMERCIANTE_MAYORISTA: 'COMERCIANTE_MAYORISTA',
  TECNICO_AGRICOLA: 'TECNICO_AGRICOLA',
}

export const ESTADOS_CUENTA = {
  PENDIENTE: 'PENDIENTE',
  ACTIVO: 'ACTIVO',
  SUSPENDIDO: 'SUSPENDIDO',
}

export const TIPOS_AGRICULTOR = [
  { codigo: 'INDIVIDUAL', nombre: 'Individual' },
  { codigo: 'COOPERATIVA', nombre: 'Cooperativa' },
]

export const perfiles = [
  {
    codigo: PERFIL.AGRICULTOR,
    nombre: 'Agricultor',
    descripcion: 'Gestiona tus lotes y consulta información fitosanitaria de tus cultivos.',
    ruta: '/panel/agricultor',
    publico: true,
  },
  {
    codigo: PERFIL.COMERCIANTE_MAYORISTA,
    nombre: 'Comerciante Mayorista',
    descripcion: 'Consulta la oferta regional y las tendencias del mercado de papa.',
    ruta: '/panel/comerciante',
    publico: true,
  },
  {
    codigo: PERFIL.TECNICO_AGRICOLA,
    nombre: 'Técnico Agrícola',
    descripcion: 'Consulta el espacio de trabajo para la validación técnica de diagnósticos.',
    ruta: '/panel/tecnico',
    publico: false, // RF-020: lo habilita un responsable autorizado, no el registro público
  },
]

// Registro público: igual que PoliticaDeRegistro del backend
export const perfilesPublicos = perfiles.filter((perfil) => perfil.publico)

export function buscarPerfil(codigo) {
  return perfiles.find((perfil) => perfil.codigo === codigo)
}