import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import '@fontsource-variable/inter'
import '@fontsource-variable/plus-jakarta-sans'
import App from './app/App'
import { Proveedores } from './app/Proveedores'
import './compartido/estilos/global.css'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <BrowserRouter>
      <Proveedores><App /></Proveedores>
    </BrowserRouter>
  </StrictMode>,
)
