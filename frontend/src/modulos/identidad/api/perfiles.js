export async function guardarPerfil(token, perfil) {
  const respuesta = await fetch('/api/identidad/perfil', {
    method: 'PUT',
    headers: {
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ perfil }),
  })

  if (respuesta.ok || respuesta.status === 409) return
  if (respuesta.status === 401) throw new Error('Tu sesión expiró. Vuelve a iniciar sesión.')

  throw new Error('No pudimos guardar tu perfil. Inténtalo de nuevo.')
}
