import { Link } from 'react-router-dom'
import { MENSAJES } from '../../../compartido/constantes/mensajes'
import { RUTAS } from '../../../compartido/constantes/rutas'

export function AuthLayout({ etiquetaFormulario, children }) {
  return (
    <main className="acceso">
      <section className="acceso-presentacion">
        <Link to={RUTAS.INICIO} className="marca">{MENSAJES.AUTH.MARCA}</Link>
        <div>
          <h1>{MENSAJES.AUTH.TITULO}</h1>
          <p>{MENSAJES.AUTH.BAJADA}</p>
        </div>
        <p className="acceso-region">{MENSAJES.AUTH.REGION}</p>
      </section>
      <section className="acceso-formulario" aria-label={etiquetaFormulario}>
        {children}
      </section>
    </main>
  )
}