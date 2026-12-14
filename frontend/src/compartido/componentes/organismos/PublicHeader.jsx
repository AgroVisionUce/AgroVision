import { Link } from 'react-router-dom'
import { RUTAS } from '../../constantes/rutas'
export function PublicHeader({ acciones, mostrarNavegacion = false }) {
  return (
    <header className="cabecera">
      <div className="contenedor cabecera-interior">
        <Link to={RUTAS.INICIO} className="marca" aria-label="AgroVision, inicio">
          AgroVision <small>Sierra Ecuador</small>
        </Link>
        {mostrarNavegacion && (
          <nav aria-label="Navegación principal">
            <a href="#soluciones">Soluciones</a>
            <a href="#mercado">Inteligencia de mercado</a>
            <a href="#cobertura">Cobertura regional</a>
          </nav>
        )}
        <div className="acciones">
          {acciones ?? (
            <>
              <Link className="boton boton-secundario" to={RUTAS.INICIAR_SESION}>Iniciar sesión</Link>
              <Link className="boton" to={RUTAS.CREAR_CUENTA}>Crear cuenta</Link>
            </>
          )}
        </div>
      </div>
    </header>
  )
}
