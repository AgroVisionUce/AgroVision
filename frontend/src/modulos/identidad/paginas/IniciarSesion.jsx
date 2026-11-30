import { SignIn, useAuth } from '@clerk/react'
import { Link, Navigate } from 'react-router-dom'

export function IniciarSesion() {
  const { isSignedIn } = useAuth()
  if (isSignedIn) return <Navigate to="/seleccionar-perfil" replace />

  return (
    <main className="acceso">
      <section className="acceso-presentacion">
        <Link to="/" className="marca">AgroVision</Link>
        <div>
          <h1>Decisiones respaldadas por inteligencia artificial y datos del campo</h1>
          <p>Un portal para agricultores, comerciantes mayoristas y técnicos agrícolas.</p>
        </div>
        <p className="acceso-region">Carchi · Sierra ecuatoriana</p>
      </section>
      <section className="acceso-formulario" aria-label="Inicio de sesión">
        <SignIn routing="path" path="/iniciar-sesion" />
      </section>
    </main>
  )
}
