package ec.uce.agrovision.modules.identity.infrastructure.http.controller;

import ec.uce.agrovision.modules.identity.application.usecase.*;
import ec.uce.agrovision.modules.identity.infrastructure.http.dto.*;
import ec.uce.agrovision.modules.identity.application.port.out.ProveedorIdentidadPort;
import ec.uce.agrovision.modules.identity.contract.SesionActual;
import ec.uce.agrovision.modules.identity.domain.model.Canton;
import ec.uce.agrovision.modules.identity.domain.model.TipoAgricultor;
import ec.uce.agrovision.modules.identity.domain.service.PoliticaAutorizacionIdentidad.CuentaSuspendida;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping({"/auth", "/api/auth"})
public class IdentidadController {
    private final RegistrarUsuarioUseCase registrarUsuario;
    private final ResolverSesionUseCase resolverSesion;
    private final ActualizarPerfilUseCase actualizarPerfil;
    private final ObtenerPerfilActualUseCase obtenerPerfil;

    IdentidadController(RegistrarUsuarioUseCase registrarUsuario, ResolverSesionUseCase resolverSesion,
            ActualizarPerfilUseCase actualizarPerfil, ObtenerPerfilActualUseCase obtenerPerfil) {
        this.registrarUsuario = registrarUsuario;
        this.resolverSesion = resolverSesion;
        this.actualizarPerfil = actualizarPerfil;
        this.obtenerPerfil = obtenerPerfil;
    }

    @PostMapping("/registro")
    SesionActual registrar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RegistroPerfilRequest registro) {
        return registrarUsuario.registrar(jwt.getSubject(), PerfilHttpMapper.desde(registro));
    }

    @GetMapping("/me")
    SesionActual me(@AuthenticationPrincipal Jwt jwt) {
        var sesion = resolverSesion.resolverSesion(jwt.getSubject());
        return sesion.orElseGet(() -> new SesionActual(jwt.getSubject(), null, null, null, "PENDIENTE"));
    }

    @PutMapping("/perfil")
    SesionActual actualizar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RegistroPerfilRequest registro) {
        return actualizarPerfil.actualizarPerfil(jwt.getSubject(), PerfilHttpMapper.desde(registro));
    }

    @GetMapping("/perfil")
    PerfilResponse obtenerPerfil(@AuthenticationPrincipal Jwt jwt) {
        return obtenerPerfil.obtenerPerfilActual(jwt.getSubject()).map(PerfilHttpMapper::desde)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    void solicitudInvalida(IllegalArgumentException error) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, error.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    void conflicto() {}

    @ExceptionHandler(ProveedorIdentidadPort.NoDisponible.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    void clerkNoDisponible() {}

    @ExceptionHandler(CuentaSuspendida.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    void cuentaSuspendida() {}
}
