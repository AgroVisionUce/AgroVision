export function OpcionPerfil({ perfil, seleccionado, onChange }) {
  return (
    <label className="opcion-perfil">
      <input
        type="radio"
        name="perfil"
        value={perfil.codigo}
        checked={seleccionado}
        onChange={() => onChange(perfil.codigo)}
      />
      <strong>{perfil.nombre}</strong>
      <span>{perfil.descripcion}</span>
    </label>
  )
}
