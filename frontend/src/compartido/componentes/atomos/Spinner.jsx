export function Spinner({ texto, pequeno = false }) {
  return (
    <span className="spinner-contenedor" role={texto ? 'status' : undefined}>
      <span className={pequeno ? 'spinner spinner-pequeno' : 'spinner'} aria-hidden="true" />
      {texto && <span>{texto}</span>}
    </span>
  )
}