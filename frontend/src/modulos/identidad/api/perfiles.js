export async function guardarPerfil(token, datos) {
  const respuesta = await fetch('/api/auth/registro', {
    method: 'POST',
    headers: {
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(datos),
  })

  if (respuesta.ok) return
  if (respuesta.status === 401) throw new Error('Tu sesión expiró. Vuelve a iniciar sesión.')
  if (respuesta.status === 400) throw new Error('Revisa los datos del perfil e inténtalo de nuevo.')
  if (respuesta.status === 409) throw new Error('Tu cuenta ya tiene asignado otro perfil.')

  throw new Error('No pudimos guardar tu perfil. Inténtalo de nuevo.')
}
