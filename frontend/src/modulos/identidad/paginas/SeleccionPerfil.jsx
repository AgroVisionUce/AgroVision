import { useState } from 'react'
import { SignOutButton, useAuth, useUser } from '@clerk/react'
import { Navigate } from 'react-router-dom'
import { PublicHeader } from '../../../compartido/componentes/PublicHeader'
import { guardarPerfil } from '../api/perfiles'
import { OpcionPerfil } from '../componentes/OpcionPerfil'
import { buscarPerfil, perfiles } from '../perfiles'

const cantones = {
  TULCAN: 'Tulcán',
  MONTUFAR: 'Montúfar',
  BOLIVAR: 'Bolívar',
  ESPEJO: 'Espejo',
  MIRA: 'Mira',
  SAN_PEDRO_DE_HUACA: 'San Pedro de Huaca',
}

export function SeleccionPerfil() {
  const { getToken } = useAuth()
  const { isLoaded, isSignedIn, user } = useUser()
  const [seleccion, setSeleccion] = useState('')
  const [guardando, setGuardando] = useState(false)
  const [error, setError] = useState('')
  const perfil = buscarPerfil(user?.publicMetadata.perfil)

  if (!isLoaded) return <p className="contenedor seccion" role="status">Cargando sesión…</p>
  if (!isSignedIn) return <Navigate to="/iniciar-sesion" replace />
  if (perfil && !guardando && !error) return <Navigate to={perfil.ruta} replace />

  async function seleccionar(evento) {
    evento.preventDefault()
    if (!seleccion || guardando) return

    const datos = Object.fromEntries(new FormData(evento.currentTarget))
    setGuardando(true)
    setError('')
    try {
      const token = await getToken()
      if (!token) throw new Error('Tu sesión expiró. Vuelve a iniciar sesión.')
      await guardarPerfil(token, { ...datos, perfil: seleccion })
      const tokenActualizado = await getToken({ skipCache: true })
      const usuarioActualizado = await user.reload()
      if (!tokenActualizado || !buscarPerfil(usuarioActualizado.publicMetadata.perfil)) {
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
          {seleccion && (
            <fieldset disabled={guardando} className="datos-perfil">
              <legend>Datos del perfil</legend>
              <label>
                Nombre completo o razón social
                <input name="nombre" required maxLength={150} defaultValue={user.fullName || ''} />
              </label>
              <label>
                Teléfono
                <input name="telefono" type="tel" required pattern="[+]?[0-9]{7,15}" title="Entre 7 y 15 dígitos, con prefijo + opcional" />
              </label>
              <label>
                Cantón
                <select name="canton" required defaultValue="">
                  <option value="" disabled>Selecciona un cantón</option>
                  {Object.entries(cantones).map(([codigo, nombre]) => <option key={codigo} value={codigo}>{nombre}</option>)}
                </select>
              </label>
              {seleccion === 'AGRICULTOR' && (
                <label>
                  Tipo de agricultor
                  <select name="tipo" defaultValue="INDIVIDUAL">
                    <option value="INDIVIDUAL">Individual</option>
                    <option value="COOPERATIVA">Cooperativa</option>
                  </select>
                </label>
              )}
              {seleccion === 'COMERCIANTE_MAYORISTA' && (
                <label>
                  RUC
                  <input name="ruc" required inputMode="numeric" pattern="[0-9]{13}" maxLength={13} title="13 dígitos" />
                </label>
              )}
            </fieldset>
          )}
          {error && <p role="alert" className="error">{error}</p>}
          <button type="submit" className="boton" disabled={!seleccion || guardando}>
            {guardando ? 'Guardando…' : 'Continuar al panel'}
          </button>
        </form>
      </main>
    </>
  )
}
