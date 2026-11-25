package ec.uce.agrovision.identidad.infraestructura.configuracion;

import ec.uce.agrovision.identidad.aplicacion.SeleccionarPerfil;
import ec.uce.agrovision.identidad.aplicacion.puerto.salida.AlmacenPerfiles;
import ec.uce.agrovision.identidad.infraestructura.salida.clerk.AlmacenPerfilesClerk;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ConfiguracionIdentidad {
    @Bean
    AlmacenPerfiles almacenPerfiles(@Value("${CLERK_SECRET_KEY}") String clave) {
        return new AlmacenPerfilesClerk(clave);
    }

    @Bean
    SeleccionarPerfil seleccionarPerfil(AlmacenPerfiles perfiles) {
        return new SeleccionarPerfil(perfiles);
    }
}
