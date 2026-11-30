import { SignOutButton, useUser } from '@clerk/react'
import { PublicHeader } from '../../../compartido/componentes/PublicHeader'

export function PanelPerfil({ perfil }) {
  const { user } = useUser()
  const nombre = user?.firstName || user?.primaryEmailAddress?.emailAddress

  return (
    <>
      <PublicHeader acciones={<SignOutButton redirectUrl="/"><button className="boton boton-secundario">Cerrar sesión</button></SignOutButton>} />
      <main className="contenedor seccion">
        <p className="perfil-actual">{perfil.nombre}</p>
        <h1>{nombre ? `Bienvenido, ${nombre}` : 'Bienvenido a AgroVision'}</h1>
      </main>
    </>
  )
}
