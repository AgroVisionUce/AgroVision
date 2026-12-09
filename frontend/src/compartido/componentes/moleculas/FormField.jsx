import { useId } from 'react'
import { TextInput } from '../atomos/TextInput'

export function FormField({ etiqueta, ayuda, error, ...inputProps }) {
  const id = useId()
  const idMensaje = `${id}-mensaje`
  const mensaje = error || ayuda

  return (
    <label htmlFor={id}>
      {etiqueta}
      <TextInput id={id} invalido={Boolean(error)} aria-describedby={mensaje ? idMensaje : undefined} {...inputProps} />
      {mensaje && (
        <small id={idMensaje} className={error ? 'error' : 'campo-ayuda'}>{mensaje}</small>
      )}
    </label>
  )
}