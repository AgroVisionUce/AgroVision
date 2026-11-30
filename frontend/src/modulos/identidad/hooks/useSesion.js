import { useCallback, useEffect, useRef, useState } from 'react'
import { useAuth } from '@clerk/react'
import { obtenerSesion } from '../api/perfiles'
import { buscarPerfil } from '../perfiles'
import { ESTADOS_CUENTA } from '../../../compartido/constantes/catalogos'
import { RUTAS } from '../../../compartido/constantes/rutas'

// Consulta GET /api/auth/me: el backend decide perfil y estado, no el frontend
export function useSesion() {
  const { isLoaded, isSignedIn, getToken } = useAuth()
  const tokenRef = useRef(getToken)
  tokenRef.current = getToken
  const [estado, setEstado] = useState({ cargando: true, sesion: null, error: null })

  const recargar = useCallback(async () => {
    setEstado({ cargando: true, sesion: null, error: null })
    try {
      const sesion = await obtenerSesion(await tokenRef.current())
      setEstado({ cargando: false, sesion, error: null })
    } catch (error) {
      setEstado({ cargando: false, sesion: null, error })
    }
  }, [])

  useEffect(() => {
    if (isLoaded && isSignedIn) recargar()
  }, [isLoaded, isSignedIn, recargar])

  return { isLoaded, isSignedIn, ...estado, cargando: !isLoaded || (isSignedIn && estado.cargando), recargar }
}

// A dónde debe ir el usuario según su sesión (null = mostrar mensaje de suspendida)
export function destinoSesion(sesion) {
  if (!sesion?.perfil) return RUTAS.SELECCIONAR_PERFIL
  if (sesion.estado === ESTADOS_CUENTA.SUSPENDIDO) return null
  return buscarPerfil(sesion.perfil)?.ruta ?? RUTAS.SELECCIONAR_PERFIL
}