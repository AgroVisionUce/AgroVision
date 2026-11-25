import { useState } from 'react'
import { SignOutButton, useAuth, useUser } from '@clerk/react'
import { Navigate } from 'react-router-dom'
import { PublicHeader } from '../../../compartido/componentes/PublicHeader'
import { guardarPerfil } from '../api/perfiles'
import { OpcionPerfil } from '../componentes/OpcionPerfil'
import { buscarPerfil, perfiles } from '../perfiles'

export function SeleccionPerfil() {
  const { getToken } = useAuth()
  const { isLoaded, isSignedIn, user } = useUser()
  const [seleccion, setSeleccion] = useState('')
  const [guardando, setGuardando] = useState(false)
  const [error, setError] = useState('')
  const perfil = buscarPerfil(user?.publicMetadata.perfil)

  if (!isLoaded) return <p className="contenedor seccion" role="status">Cargando sesión…</p>
  if (!isSignedIn) return <Navigate to="/iniciar-sesion" replace />
  if (perfil && !guardando) return <Navigate to={perfil.ruta} replace />

  async function seleccionar(evento) {
    evento.preventDefault()
    if (!seleccion || guardando) return

    setGuardando(true)
    setError('')
    try {
      const token = await getToken()
      if (!token) throw new Error('Tu sesión expiró. Vuelve a iniciar sesión.')
      await guardarPerfil(token, seleccion)
      const usuarioActualizado = await user.reload()
      await getToken({ skipCache: true })
      if (!buscarPerfil(usuarioActualizado.publicMetadata.perfil)) {
        setError('Aún no pudimos confirmar tu perfil. Inténtalo de nuevo.')
      }
    } catch (fallo) {
      setError(fallo.message || 'No pudimos confirmar tu perfil. Inténtalo de nuevo.')
    } finally {
      setGuardando(false)
    }
  }

  return (
    <>
      <PublicHeader acciones={<SignOutButton redirectUrl="/"><button className="boton boton-secundario">Cerrar sesión</button></SignOutButton>} />
      <main className="contenedor seccion">
        <h1>Selecciona tu perfil</h1>
        <p className="bajada">Elige el perfil que describe tu trabajo en la cadena de valor de la papa.</p>
        <form onSubmit={seleccionar}>
          <fieldset disabled={guardando} className="cuadricula-perfiles">
            <legend className="solo-lectores">Perfiles disponibles</legend>
            {perfiles.map((opcion) => (
              <OpcionPerfil key={opcion.codigo} perfil={opcion} seleccionado={seleccion === opcion.codigo} onChange={setSeleccion} />
            ))}
          </fieldset>
          {error && <p role="alert" className="error">{error}</p>}
          <button type="submit" className="boton" disabled={!seleccion || guardando}>
            {guardando ? 'Guardando…' : 'Continuar al panel'}
          </button>
        </form>
      </main>
    </>
  )
}
