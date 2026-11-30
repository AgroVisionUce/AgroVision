import { SignIn, useAuth } from '@clerk/react'
import { Navigate } from 'react-router-dom'
import { AuthLayout } from '../../../compartido/componentes/plantillas/AuthLayout'
import { MENSAJES } from '../../../compartido/constantes/mensajes'
import { RUTAS } from '../../../compartido/constantes/rutas'

export function IniciarSesion() {
  const { isSignedIn } = useAuth()
  if (isSignedIn) return <Navigate to={RUTAS.SELECCIONAR_PERFIL} replace />

  return (
    <AuthLayout etiquetaFormulario={MENSAJES.AUTH.ETIQUETA_INICIO}>
      <SignIn routing="path" path={RUTAS.INICIAR_SESION} />
    </AuthLayout>
  )
}