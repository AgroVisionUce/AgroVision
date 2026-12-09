import { PublicHeader } from '../organismos/PublicHeader'
import { PublicFooter } from '../organismos/PublicFooter'

// Plantilla de las páginas públicas y paneles: cabecera, contenido y pie
export function PublicLayout({ acciones, mostrarNavegacion = false, children }) {
  return (
    <>
      <PublicHeader acciones={acciones} mostrarNavegacion={mostrarNavegacion} />
      {children}
      <PublicFooter />
    </>
  )
}