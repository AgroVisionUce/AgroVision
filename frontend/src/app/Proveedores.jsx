import { ClerkProvider } from '@clerk/react'
import { esES } from '@clerk/localizations'
import { useNavigate } from 'react-router-dom'
import { aparienciaClerk } from '../compartido/estilos/lineaGrafica'
import { RUTAS } from '../compartido/constantes/rutas'

export const clavePublicaClerk = import.meta.env.VITE_CLERK_PUBLISHABLE_KEY

export function Proveedores({ children }) {
  const navigate = useNavigate()

  if (!clavePublicaClerk) return children

  return (
    <ClerkProvider
      publishableKey={clavePublicaClerk}
      localization={esES}
      appearance={aparienciaClerk}
      signInUrl={RUTAS.INICIAR_SESION}
      signUpUrl={RUTAS.CREAR_CUENTA}
      signInForceRedirectUrl={RUTAS.SELECCIONAR_PERFIL}
      signUpForceRedirectUrl={RUTAS.SELECCIONAR_PERFIL}
      routerPush={(destino) => navigate(destino)}
      routerReplace={(destino) => navigate(destino, { replace: true })}
    >
      {children}
    </ClerkProvider>
  )
}
