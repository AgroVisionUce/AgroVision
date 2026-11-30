import { Navigate } from 'react-router-dom'
import { AuthLayout } from '../../../compartido/componentes/plantillas/AuthLayout'
import { Button } from '../../../compartido/componentes/atomos/Button'
import { Spinner } from '../../../compartido/componentes/atomos/Spinner'
import { MENSAJES } from '../../../compartido/constantes/mensajes'
import { RUTAS } from '../../../compartido/constantes/rutas'
import { destinoSesion, useSesion } from '../hooks/useSesion'

// El acceso lo decide el backend (GET /api/auth/me), no la URL ni Clerk
export function RutaPorPerfil({ requerido, children }) {
  const { isSignedIn, cargando, sesion, error, recargar } = useSesion()

  if (cargando) return <p className="contenedor seccion"><Spinner texto={MENSAJES.CARGANDO_SESION} /></p>
  if (!isSignedIn || error?.estado === 401) return <Navigate to={RUTAS.INICIAR_SESION} replace />
  if (error) {
    return (
      <AuthLayout etiquetaFormulario={MENSAJES.AUTH.ETIQUETA_INICIO}>
        <div>
          <p role="alert" className="error">{error.message}</p>
          <Button onClick={recargar}>{MENSAJES.REINTENTAR}</Button>
        </div>
      </AuthLayout>
    )
  }

  const destino = destinoSesion(sesion)
  if (!destino) return <Navigate to={RUTAS.SELECCIONAR_PERFIL} replace />
  if (sesion.perfil !== requerido) return <Navigate to={destino} replace />

  return children
}