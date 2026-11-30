import { Link } from 'react-router-dom'

export function PublicHeader({ acciones, mostrarNavegacion = false }) {
  return (
    <header className="cabecera">
      <div className="contenedor cabecera-interior">
        <Link to="/" className="marca" aria-label="AgroVision, inicio">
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
              <Link className="boton boton-secundario" to="/iniciar-sesion">Iniciar sesión</Link>
              <Link className="boton" to="/crear-cuenta">Crear cuenta</Link>
            </>
          )}
        </div>
      </div>
    </header>
  )
}
