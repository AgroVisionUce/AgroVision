import { Link } from 'react-router-dom'
import { RUTAS } from '../../constantes/rutas'
export function PublicFooter() {
  return (
    <footer className="pie">
      <div className="contenedor pie-interior">
        <Link className="marca" to={RUTAS.INICIO}>AgroVision</Link>
        <p>Inteligencia para el cultivo y el mercado de papa en Ecuador.</p>
      </div>
    </footer>
  )
}
