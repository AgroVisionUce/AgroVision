import { SignUp, useAuth } from '@clerk/react'
import { Navigate } from 'react-router-dom'
import { PublicHeader } from '../../../compartido/componentes/PublicHeader'

export function CrearCuenta() {
  const { isSignedIn } = useAuth()
  if (isSignedIn) return <Navigate to="/seleccionar-perfil" replace />

  return (
    <>
      <PublicHeader />
      <main className="contenedor seccion alta">
        <div>
          <h1>Crea tu cuenta en AgroVision</h1>
          <p className="bajada">Una vez registrada, tu cuenta podrá acceder al panel del perfil que elijas.</p>
        </div>
        <SignUp routing="path" path="/crear-cuenta" />
      </main>
    </>
  )
}
