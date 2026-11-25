export const perfiles = [
  {
    codigo: 'AGRICULTOR',
    nombre: 'Agricultor',
    descripcion: 'Gestiona tus lotes y consulta información fitosanitaria de tus cultivos.',
    ruta: '/panel/agricultor',
  },
  {
    codigo: 'COMERCIANTE_MAYORISTA',
    nombre: 'Comerciante Mayorista',
    descripcion: 'Consulta la oferta regional y las tendencias del mercado de papa.',
    ruta: '/panel/comerciante',
  },
  {
    codigo: 'TECNICO_AGRICOLA',
    nombre: 'Técnico Agrícola',
    descripcion: 'Consulta el espacio de trabajo para la validación técnica de diagnósticos.',
    ruta: '/panel/tecnico',
  },
]

export function buscarPerfil(codigo) {
  return perfiles.find((perfil) => perfil.codigo === codigo)
}
