import { useState } from 'react'
import { SignOutButton, useAuth, useUser } from '@clerk/react'
import { Navigate, useNavigate } from 'react-router-dom'
import { AuthLayout } from '../plantillas/AuthLayout'
import { Button } from '../../../compartido/componentes/atomos/Button'
import { FormField } from '../../../compartido/componentes/moleculas/FormField'
import { Spinner } from '../../../compartido/componentes/atomos/Spinner'
import { CANTONES } from '../../../compartido/constantes/catalogos'
import { EXPRESIONES, LIMITES } from '../../../compartido/constantes/expresiones'
import { MENSAJES } from '../../../compartido/constantes/mensajes'
import { RUTAS } from '../../../compartido/constantes/rutas'
import { guardarPerfil } from '../api/perfiles'
import { OpcionPerfil } from '../componentes/OpcionPerfil'
import { destinoSesion, useSesion } from '../hooks/useSesion'
import { ESTADOS_CUENTA, PERFIL, perfilesPublicos, TIPOS_AGRICULTOR } from '../perfiles'


// Mismas reglas que RegistroPerfilRequest del backend
function validar(datos, perfil) {
  const errores = {}
  const nombre = datos.nombre?.trim() ?? ''
  if (!nombre) errores.nombre = MENSAJES.VALIDACION.REQUERIDO
  else if (nombre.length > LIMITES.NOMBRE_MAX) errores.nombre = MENSAJES.VALIDACION.NOMBRE_LARGO
  if (!EXPRESIONES.TELEFONO.test(datos.telefono ?? '')) errores.telefono = MENSAJES.VALIDACION.TELEFONO
  if (!datos.canton) errores.canton = MENSAJES.VALIDACION.REQUERIDO
  if (perfil === PERFIL.COMERCIANTE_MAYORISTA && !EXPRESIONES.RUC.test(datos.ruc ?? '')) errores.ruc = MENSAJES.VALIDACION.RUC
  return errores
}

export function SeleccionPerfil() {
  const { getToken } = useAuth()
  const { user } = useUser()
  const navigate = useNavigate()
  const { isSignedIn, cargando, sesion, error: errorSesion, recargar } = useSesion()
  const [perfilSolicitado, setPerfilSolicitado] = useState('')
  const [errores, setErrores] = useState({})
  const [guardando, setGuardando] = useState(false)
  const [error, setError] = useState('')

  if (cargando) return <AuthLayout etiquetaFormulario={MENSAJES.AUTH.ETIQUETA_PERFIL}><Spinner texto={MENSAJES.CARGANDO_SESION} /></AuthLayout>
  if (!isSignedIn) return <Navigate to={RUTAS.INICIAR_SESION} replace />
  if (errorSesion) {
    return (
      <AuthLayout etiquetaFormulario={MENSAJES.AUTH.ETIQUETA_PERFIL}>
        <div>
          <p role="alert" className="error">{errorSesion.message}</p>
          <Button onClick={recargar}>{MENSAJES.REINTENTAR}</Button>
        </div>
      </AuthLayout>
    )
  }
  if (sesion?.perfil) {
    const destino = destinoSesion(sesion)
    if (destino) return <Navigate to={destino} replace />
    return (
      <AuthLayout etiquetaFormulario={MENSAJES.AUTH.ETIQUETA_PERFIL}>
        <div role="alert">
          <h2>{MENSAJES.ESTADO_CUENTA.SUSPENDIDO_TITULO}</h2>
          <p>{MENSAJES.ESTADO_CUENTA.SUSPENDIDO_TEXTO}</p>
        </div>
      </AuthLayout>
    )
  }

  async function enviar(evento) {
    evento.preventDefault()
    if (!perfilSolicitado || guardando) return

    const datos = Object.fromEntries(new FormData(evento.currentTarget))
    const encontrados = validar(datos, perfilSolicitado)
    setErrores(encontrados)
    if (Object.keys(encontrados).length > 0) return

    setGuardando(true)
    setError('')
    try {
      const nueva = await guardarPerfil(await getToken(), {
        perfil: perfilSolicitado,
        nombre: datos.nombre.trim(),
        telefono: datos.telefono,
        canton: datos.canton,
        tipo: perfilSolicitado === PERFIL.AGRICULTOR ? datos.tipo : null,
        ruc: perfilSolicitado === PERFIL.COMERCIANTE_MAYORISTA ? datos.ruc : null,
      })
      await getToken({ skipCache: true })
      if (nueva.estado === ESTADOS_CUENTA.SUSPENDIDO) {
        recargar()
        return
      }
      navigate(destinoSesion(nueva), { replace: true })
    } catch (fallo) {
      setError(fallo.message)
    } finally {
      setGuardando(false)
    }
  }

  return (
    <AuthLayout etiquetaFormulario={MENSAJES.AUTH.ETIQUETA_PERFIL}>
      <div>
        <h2>{MENSAJES.PERFIL.TITULO}</h2>
        <p className="bajada">{MENSAJES.PERFIL.BAJADA}</p>
        <form onSubmit={enviar} noValidate>
          <fieldset disabled={guardando} className="cuadricula-perfiles">
            <legend className="solo-lectores">{MENSAJES.PERFIL.LEYENDA_OPCIONES}</legend>
            {perfilesPublicos.map((opcion) => (
              <OpcionPerfil key={opcion.codigo} perfil={opcion} seleccionado={perfilSolicitado === opcion.codigo} onChange={setPerfilSolicitado} />
            ))}
          </fieldset>
          <p className="campo-ayuda">{MENSAJES.PERFIL.AVISO_TECNICO}</p>
          {perfilSolicitado && (
            <fieldset disabled={guardando} className="datos-perfil">
              <legend>{MENSAJES.PERFIL.LEYENDA_DATOS}</legend>
              <FormField etiqueta={MENSAJES.CAMPOS.NOMBRE} name="nombre" maxLength={LIMITES.NOMBRE_MAX} defaultValue={user?.fullName ?? ''} error={errores.nombre} />
              <FormField etiqueta={MENSAJES.CAMPOS.TELEFONO} name="telefono" type="tel" inputMode="tel" ayuda={MENSAJES.CAMPOS.TELEFONO_AYUDA} error={errores.telefono} />
              <FormField etiqueta={MENSAJES.CAMPOS.CANTON} name="canton" opciones={CANTONES} placeholder={MENSAJES.CAMPOS.CANTON_PLACEHOLDER} defaultValue="" error={errores.canton} />
              {perfilSolicitado === PERFIL.AGRICULTOR && (
                <FormField etiqueta={MENSAJES.CAMPOS.TIPO} name="tipo" opciones={TIPOS_AGRICULTOR} defaultValue={TIPOS_AGRICULTOR[0].codigo} />
              )}
              {perfilSolicitado === PERFIL.COMERCIANTE_MAYORISTA && (
                <FormField etiqueta={MENSAJES.CAMPOS.RUC} name="ruc" inputMode="numeric" maxLength={LIMITES.RUC_LONGITUD} ayuda={MENSAJES.CAMPOS.RUC_AYUDA} error={errores.ruc} />
              )}
            </fieldset>
          )}
          {error && <p role="alert" className="error">{error}</p>}
          <div className="acciones">
            <Button type="submit" disabled={!perfilSolicitado} cargando={guardando} textoCargando={MENSAJES.GUARDANDO}>
              {MENSAJES.CONTINUAR_PANEL}
            </Button>
            <SignOutButton redirectUrl={RUTAS.INICIO}>
              <Button type="button" variante="secundario">{MENSAJES.CERRAR_SESION}</Button>
            </SignOutButton>
          </div>
        </form>
      </div>
    </AuthLayout>
  )
}