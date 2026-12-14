import { SignOutButton, useUser } from '@clerk/react'
import { PublicLayout } from '../../../compartido/componentes/plantillas/PublicLayout'
import { Button } from '../../../compartido/componentes/atomos/Button'
import { MENSAJES } from '../../../compartido/constantes/mensajes'
import { RUTAS } from '../../../compartido/constantes/rutas'

export function PanelPerfil({ perfil }) {
  const { user } = useUser()
  const nombre = user?.firstName || user?.primaryEmailAddress?.emailAddress

    return (
    <PublicLayout
      acciones={
        <SignOutButton redirectUrl={RUTAS.INICIO}>
          <Button variante="secundario">{MENSAJES.CERRAR_SESION}</Button>
        </SignOutButton>
      }
    >
      <main className="contenedor seccion">
        <p className="perfil-actual">{perfil.nombre}</p>
        <h1>{nombre ? `${MENSAJES.PANEL.BIENVENIDA}, ${nombre}` : MENSAJES.PANEL.BIENVENIDA_GENERICA}</h1>
      </main>
    </PublicLayout>
  )
}