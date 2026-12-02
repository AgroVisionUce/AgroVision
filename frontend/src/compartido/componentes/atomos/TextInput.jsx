// Con "opciones" se dibuja un select (cantón, tipo de agricultor)
export function TextInput({ opciones, placeholder, invalido = false, ...props }) {
  if (opciones) {
    return (
      <select aria-invalid={invalido} {...props}>
        {placeholder && <option value="" disabled>{placeholder}</option>}
        {opciones.map(({ codigo, nombre }) => <option key={codigo} value={codigo}>{nombre}</option>)}
      </select>
    )
  }
  return <input aria-invalid={invalido} placeholder={placeholder} {...props} />
}