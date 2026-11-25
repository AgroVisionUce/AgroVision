package ec.uce.agrovision.identidad.infraestructura.configuracion;

import ec.uce.agrovision.identidad.aplicacion.SeleccionarPerfil;
import ec.uce.agrovision.identidad.aplicacion.GestionUsuarios;
import ec.uce.agrovision.identidad.dominio.UsuarioRepository;
import ec.uce.agrovision.identidad.infraestructura.salida.persistencia.UsuarioRepositoryMemoria;
import ec.uce.agrovision.identidad.aplicacion.puerto.salida.AlmacenPerfiles;
import ec.uce.agrovision.identidad.infraestructura.salida.clerk.AlmacenPerfilesClerk;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ConfiguracionIdentidad {
    @Bean
    UsuarioRepository usuarioRepository() {
        return new UsuarioRepositoryMemoria();
    }

    @Bean
    GestionUsuarios gestionUsuarios(UsuarioRepository usuarios, SeleccionarPerfil seleccionarPerfil) {
        return new GestionUsuarios(usuarios, seleccionarPerfil);
    }

    @Bean
    AlmacenPerfiles almacenPerfiles(@Value("${CLERK_SECRET_KEY}") String clave) {
        return new AlmacenPerfilesClerk(clave);
    }

    @Bean
    SeleccionarPerfil seleccionarPerfil(AlmacenPerfiles perfiles) {
        return new SeleccionarPerfil(perfiles);
    }
}
