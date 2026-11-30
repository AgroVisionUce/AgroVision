import { useUser } from '@clerk/react'
import { Navigate } from 'react-router-dom'
import { buscarPerfil } from '../perfiles'

export function RutaPorPerfil({ requerido, children }) {
  const { isLoaded, isSignedIn, user } = useUser()

  if (!isLoaded) return <p className="contenedor seccion" role="status">Cargando sesión…</p>
  if (!isSignedIn) return <Navigate to="/iniciar-sesion" replace />

  const perfil = buscarPerfil(user.publicMetadata.perfil)
  if (!perfil) return <Navigate to="/seleccionar-perfil" replace />
  if (perfil.codigo !== requerido) return <Navigate to={perfil.ruta} replace />

  return children
}
