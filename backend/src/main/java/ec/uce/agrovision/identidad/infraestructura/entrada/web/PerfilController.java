package ec.uce.agrovision.identidad.infraestructura.entrada.web;

import ec.uce.agrovision.identidad.aplicacion.SeleccionarPerfil;
import ec.uce.agrovision.identidad.dominio.Perfil;
import ec.uce.agrovision.identidad.aplicacion.puerto.salida.AlmacenPerfiles;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class PerfilController {
    private final SeleccionarPerfil seleccionarPerfil;

    PerfilController(SeleccionarPerfil seleccionarPerfil) {
        this.seleccionarPerfil = seleccionarPerfil;
    }

    record SolicitudPerfil(Perfil perfil) {}

    @PutMapping("/api/identidad/perfil")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void seleccionar(@AuthenticationPrincipal Jwt jwt, @RequestBody SolicitudPerfil solicitud) {
        if (solicitud.perfil() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        var resultado = seleccionarPerfil.ejecutar(jwt.getSubject(), solicitud.perfil());
        if (resultado == SeleccionarPerfil.Resultado.YA_ASIGNADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    @ExceptionHandler(AlmacenPerfiles.NoDisponible.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    void servicioNoDisponible() {}
}
