import { Link } from 'react-router-dom'
import { PublicHeader } from '../../../compartido/componentes/organismos/PublicHeader'
import { PublicFooter } from '../../../compartido/componentes/organismos/PublicFooter'
import { perfiles } from '../../identidad/perfiles'
import { RUTAS } from '../../../compartido/constantes/rutas'

const plazas = [
  ['Carchi', 'Tulcán · Montúfar', 'Superchola', '$17,50'],
  ['Pichincha', 'Mercado Mayorista', 'Superchola', '$19,50'],
  ['Cotopaxi', 'Latacunga · Saquisilí', 'Fripapa', '$16,30'],
  ['Tungurahua', 'Mercado América', 'Capiro', '$15,70'],
  ['Imbabura', 'Ibarra · Otavalo', 'Única', '$15,00'],
]

export default function Landing() {
  return (
    <>
      <PublicHeader mostrarNavegacion />
      <main>
        <section className="portada">
          <div className="contenedor portada-interior">
            <div>
              <p className="etiqueta">Plataforma para el agro en Ecuador</p>
              <h1>Protege tu cultivo con IA, monitorea tus lotes y decide el <em>mejor momento</em> para vender o comprar.</h1>
              <p className="bajada">AgroVision conecta a productores de papa andina, comerciantes mayoristas y técnicos agrícolas de la Sierra ecuatoriana.</p>
              <div className="acciones portada-acciones">
                <Link to={RUTAS.CREAR_CUENTA} className="boton">Crear cuenta</Link>
                <Link to={RUTAS.INICIAR_SESION} className="boton boton-secundario">Iniciar sesión</Link>
              </div>
            </div>
            <aside className="vista-campo" aria-labelledby="vista-titulo">
              <div className="vista-acento">
                <p>Carchi · Sierra ecuatoriana</p>
                <h2 id="vista-titulo">Inteligencia para el cultivo de papa</h2>
              </div>
              <dl className="vista-datos">
                <div><dt>Monitoreo de campo</dt><dd>Información por lote</dd></div>
                <div><dt>Diagnóstico fitosanitario</dt><dd>Análisis de imágenes y validación técnica</dd></div>
                <div><dt>Inteligencia de mercado</dt><dd>Oferta regional y precios mayoristas</dd></div>
              </dl>
            </aside>
          </div>
        </section>
        <section id="soluciones" className="seccion soluciones">
          <div className="contenedor">
            <div className="encabezado-seccion">
              <p className="etiqueta">Ecosistema multirrol</p>
              <h2>Tecnología adaptada a la realidad del campo andino</h2>
              <p className="bajada">Conoce los espacios de trabajo previstos para cada perfil.</p>
            </div>
            <div className="cuadricula-perfiles">
              {perfiles.map((perfil) => (
                <article className="tarjeta-solucion" key={perfil.codigo}>
                  <h3>{perfil.nombre}</h3>
                  <p>{perfil.descripcion}</p>
                </article>
              ))}
            </div>
          </div>
        </section>
        <section id="mercado" className="seccion contenedor">
          <div className="mercado">
            <h2>Pulso del mercado regional</h2>
            <p className="bajada">Precios de ejemplo del prototipo, en USD por quintal.</p>
            <ul className="plazas">
              {plazas.map(([provincia, plaza, variedad, precio]) => (
                <li key={provincia}>
                  <h3>{provincia}</h3>
                  <p>{plaza}</p>
                  <span>{variedad}</span>
                  <strong>{precio}</strong>
                </li>
              ))}
            </ul>
          </div>
        </section>
        <section id="cobertura" className="contenedor cobertura">
          <div>
            <h2>Del Carchi al callejón interandino</h2>
            <p className="bajada">AgroVision Carchi está orientado a productores, comerciantes y técnicos del sector papero de la Sierra.</p>
          </div>
          <div className="cobertura-cantones">
            <h3>Región de referencia</h3>
            <ul><li>Tulcán</li><li>Montúfar</li><li>Huaca</li></ul>
          </div>
          <div className="llamada">
            <h2>Únete a AgroVision</h2>
            <p>Crea tu cuenta para acceder al panel de tu perfil.</p>
              <Link to={RUTAS.CREAR_CUENTA} className="boton boton-claro">Crear cuenta</Link>
          </div>
        </section>
      </main>
      <PublicFooter />
    </>
  )
}
