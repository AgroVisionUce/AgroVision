import { Navigate } from 'react-router-dom'
import { clavePublicaClerk } from './Proveedores'
import Landing from '../modulos/inicio/paginas/Landing'
import { IniciarSesion } from '../modulos/identidad/paginas/IniciarSesion'
import { CrearCuenta } from '../modulos/identidad/paginas/CrearCuenta'
import { SeleccionPerfil } from '../modulos/identidad/paginas/SeleccionPerfil'
import { RutaPorPerfil } from '../modulos/identidad/rutas/RutaPorPerfil'
import { perfiles } from '../modulos/identidad/perfiles'
import { PanelPerfil } from '../modulos/paneles/paginas/PanelPerfil'
import { PublicLayout } from '../compartido/componentes/plantillas/PublicLayout'
import { RUTAS } from '../compartido/constantes/rutas'

function AccesoDisponible({ children }) {
  if (clavePublicaClerk) return children

    return (
    <PublicLayout>
      <main className="contenedor seccion">
        <h1>Acceso pendiente de configuración</h1>
        <p>Configura la clave pública de Clerk para activar el registro y el inicio de sesión.</p>
      </main>
    </PublicLayout>
  )
}

export const rutas = [
   { path: RUTAS.INICIO, element: <Landing /> },
  { path: `${RUTAS.INICIAR_SESION}/*`, element: <AccesoDisponible><IniciarSesion /></AccesoDisponible> },
  { path: `${RUTAS.CREAR_CUENTA}/*`, element: <AccesoDisponible><CrearCuenta /></AccesoDisponible> },
  { path: RUTAS.SELECCIONAR_PERFIL, element: <AccesoDisponible><SeleccionPerfil /></AccesoDisponible> },
  ...perfiles.map((perfil) => ({
    path: perfil.ruta,
    element: (
      <AccesoDisponible>
        <RutaPorPerfil requerido={perfil.codigo}><PanelPerfil perfil={perfil} /></RutaPorPerfil>
      </AccesoDisponible>
    ),
  })),
  { path: '*', element: <Navigate to={RUTAS.INICIO} replace /> },
]
