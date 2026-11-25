import { Navigate } from 'react-router-dom'
import { clavePublicaClerk } from './Proveedores'
import Landing from '../modulos/inicio/paginas/Landing'
import { IniciarSesion } from '../modulos/identidad/paginas/IniciarSesion'
import { CrearCuenta } from '../modulos/identidad/paginas/CrearCuenta'
import { SeleccionPerfil } from '../modulos/identidad/paginas/SeleccionPerfil'
import { RutaPorPerfil } from '../modulos/identidad/rutas/RutaPorPerfil'
import { perfiles } from '../modulos/identidad/perfiles'
import { PanelPerfil } from '../modulos/paneles/paginas/PanelPerfil'
import { PublicHeader } from '../compartido/componentes/PublicHeader'

function AccesoDisponible({ children }) {
  if (clavePublicaClerk) return children

  return (
    <>
      <PublicHeader />
      <main className="contenedor seccion">
        <h1>Acceso pendiente de configuración</h1>
        <p>Configura la clave pública de Clerk para activar el registro y el inicio de sesión.</p>
      </main>
    </>
  )
}

export const rutas = [
  { path: '/', element: <Landing /> },
  { path: '/iniciar-sesion/*', element: <AccesoDisponible><IniciarSesion /></AccesoDisponible> },
  { path: '/crear-cuenta/*', element: <AccesoDisponible><CrearCuenta /></AccesoDisponible> },
  { path: '/seleccionar-perfil', element: <AccesoDisponible><SeleccionPerfil /></AccesoDisponible> },
  ...perfiles.map((perfil) => ({
    path: perfil.ruta,
    element: (
      <AccesoDisponible>
        <RutaPorPerfil requerido={perfil.codigo}><PanelPerfil perfil={perfil} /></RutaPorPerfil>
      </AccesoDisponible>
    ),
  })),
  { path: '*', element: <Navigate to="/" replace /> },
]
