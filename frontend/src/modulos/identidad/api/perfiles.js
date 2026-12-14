import { MENSAJES } from '../../../compartido/constantes/mensajes'

// Error con el código HTTP para que la interfaz decida qué mostrar
export class ErrorApi extends Error {
  constructor(estado) {
    super(MENSAJES.ERRORES_HTTP[estado] ?? MENSAJES.ERRORES_HTTP.DEFECTO)
    this.estado = estado
  }
}

async function solicitar(ruta, token, opciones = {}) {
  if (!token) throw new ErrorApi(401)

  let respuesta
  try {
    respuesta = await fetch(ruta, {
      ...opciones,
      headers: {
        Authorization: `Bearer ${token}`,
        'Content-Type': 'application/json',
        ...opciones.headers,
      },
    })
  } catch {
    throw new ErrorApi('RED')
  }

  // Vite devuelve 500/502/504 cuando el backend está apagado
  if (!respuesta.ok) throw new ErrorApi(respuesta.status >= 500 && respuesta.status !== 502 ? 'RED' : respuesta.status)
  return respuesta.status === 204 ? null : respuesta.json()
}

// GET /api/auth/me → { usuario, correo, rol, perfil, estado }
export function obtenerSesion(token) {
  return solicitar('/api/auth/me', token)
}

// POST /api/auth/registro → devuelve la sesión ya ACTIVA
export function guardarPerfil(token, datos) {
  return solicitar('/api/auth/registro', token, {
    method: 'POST',
    body: JSON.stringify(datos),
  })
}