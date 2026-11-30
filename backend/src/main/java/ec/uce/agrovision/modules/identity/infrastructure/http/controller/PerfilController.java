package ec.uce.agrovision.modules.identity.infrastructure.http.controller;

import ec.uce.agrovision.modules.identity.application.usecase.SeleccionarPerfilPublicoUseCase;
import ec.uce.agrovision.modules.identity.domain.model.Perfil;
import ec.uce.agrovision.modules.identity.infrastructure.http.dto.SolicitudPerfil;
import ec.uce.agrovision.modules.identity.application.port.out.ProveedorIdentidadPort;
import ec.uce.agrovision.modules.identity.domain.service.PoliticaAutorizacionIdentidad.CuentaSuspendida;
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
public class PerfilController {
    private final SeleccionarPerfilPublicoUseCase seleccionarPerfil;

    PerfilController(SeleccionarPerfilPublicoUseCase seleccionarPerfil) {
        this.seleccionarPerfil = seleccionarPerfil;
    }


    @PutMapping("/api/identidad/perfil")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void seleccionar(@AuthenticationPrincipal Jwt jwt, @RequestBody SolicitudPerfil solicitud) {
        if (solicitud.perfil() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        var resultado = seleccionarPerfil.ejecutar(jwt.getSubject(), Perfil.valueOf(solicitud.perfil()));
        if (resultado == SeleccionarPerfilPublicoUseCase.Resultado.YA_ASIGNADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    @ExceptionHandler(ProveedorIdentidadPort.NoDisponible.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    void servicioNoDisponible() {}

    @ExceptionHandler(CuentaSuspendida.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    void cuentaSuspendida() {}
}
