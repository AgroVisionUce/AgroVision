import { ClerkProvider } from '@clerk/react'
import { esES } from '@clerk/localizations'
import { useNavigate } from 'react-router-dom'
import { aparienciaClerk } from '../compartido/estilos/lineaGrafica'

export const clavePublicaClerk = import.meta.env.VITE_CLERK_PUBLISHABLE_KEY

export function Proveedores({ children }) {
  const navigate = useNavigate()

  if (!clavePublicaClerk) return children

  return (
    <ClerkProvider
      publishableKey={clavePublicaClerk}
      localization={esES}
      appearance={aparienciaClerk}
      signInUrl="/iniciar-sesion"
      signUpUrl="/crear-cuenta"
      signInForceRedirectUrl="/seleccionar-perfil"
      signUpForceRedirectUrl="/seleccionar-perfil"
      routerPush={(destino) => navigate(destino)}
      routerReplace={(destino) => navigate(destino, { replace: true })}
    >
      {children}
    </ClerkProvider>
  )
}
