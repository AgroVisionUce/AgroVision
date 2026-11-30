import { SignUp, useAuth } from '@clerk/react'
import { Navigate } from 'react-router-dom'
import { AuthLayout } from '../../../compartido/componentes/plantillas/AuthLayout'
import { MENSAJES } from '../../../compartido/constantes/mensajes'
import { RUTAS } from '../../../compartido/constantes/rutas'

export function CrearCuenta() {
  const { isSignedIn } = useAuth()
  if (isSignedIn) return <Navigate to={RUTAS.SELECCIONAR_PERFIL} replace />

  return (
    <AuthLayout etiquetaFormulario={MENSAJES.AUTH.ETIQUETA_REGISTRO}>
      <SignUp routing="path" path={RUTAS.CREAR_CUENTA} />
    </AuthLayout>
  )
}