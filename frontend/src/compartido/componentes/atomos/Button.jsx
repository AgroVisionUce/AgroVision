import { Spinner } from './Spinner'

const VARIANTES = {
  primario: 'boton',
  secundario: 'boton boton-secundario',
  claro: 'boton boton-claro',
}

export function Button({ variante = 'primario', cargando = false, textoCargando, className = '', disabled, children, ...props }) {
  return (
    <button
      className={`${VARIANTES[variante]} ${className}`.trim()}
      disabled={disabled || cargando}
      aria-busy={cargando}
      {...props}
    >
      {cargando ? <><Spinner pequeno /> {textoCargando ?? children}</> : children}
    </button>
  )
}