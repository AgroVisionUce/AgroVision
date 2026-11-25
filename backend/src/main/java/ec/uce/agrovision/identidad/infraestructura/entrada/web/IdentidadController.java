package ec.uce.agrovision.identidad.infraestructura.entrada.web;

import ec.uce.agrovision.identidad.aplicacion.GestionUsuarios;
import ec.uce.agrovision.identidad.aplicacion.puerto.salida.AlmacenPerfiles;
import ec.uce.agrovision.identidad.contract.SesionActual;
import ec.uce.agrovision.identidad.dominio.DatosPerfil;
import ec.uce.agrovision.identidad.dominio.DatosPerfil.Canton;
import ec.uce.agrovision.identidad.dominio.DatosPerfil.TipoAgricultor;
import ec.uce.agrovision.identidad.dominio.Perfil;
import ec.uce.agrovision.shared.constants.Expresiones;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping({"/auth", "/api/auth"})
class IdentidadController {
    private final GestionUsuarios usuarios;

    IdentidadController(GestionUsuarios usuarios) {
        this.usuarios = usuarios;
    }

    record Registro(@NotNull Perfil perfil, @NotBlank @Size(max = 150) String nombre,
                    @NotBlank @Pattern(regexp = Expresiones.TELEFONO) String telefono,
                    @NotNull Canton canton, TipoAgricultor tipo,
                    @Pattern(regexp = Expresiones.RUC) String ruc) {
        DatosPerfil datos() {
            return switch (perfil) {
                case AGRICULTOR -> new DatosPerfil.PerfilAgricultor(nombre, telefono, canton, tipo);
                case COMERCIANTE_MAYORISTA -> new DatosPerfil.PerfilComerciante(nombre, telefono, canton, ruc);
                case TECNICO_AGRICOLA -> new DatosPerfil.PerfilTecnico(nombre, telefono, canton);
            };
        }
    }

    @PostMapping("/registro")
    SesionActual registrar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Registro registro) {
        return usuarios.registrar(jwt.getSubject(), registro.datos());
    }

    @GetMapping("/me")
    SesionActual me(@AuthenticationPrincipal Jwt jwt) {
        var sesion = usuarios.resolverSesion(jwt.getSubject());
        if (sesion.isPresent() && sesion.get().perfil() != null) return sesion.get();
        var perfil = Perfil.desdeClaim(jwt.getClaims().get("perfil"));
        return new SesionActual(jwt.getSubject(), sesion.map(SesionActual::correo).orElse(null),
                perfil == null ? null : perfil.rol(), perfil == null ? null : perfil.name(),
                "PENDIENTE");
    }

    @PutMapping("/perfil")
    SesionActual actualizar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Registro registro) {
        return usuarios.actualizarPerfil(jwt.getSubject(), registro.datos());
    }

    @GetMapping("/perfil")
    DatosPerfil obtenerPerfil(@AuthenticationPrincipal Jwt jwt) {
        return usuarios.obtenerPerfilActual(jwt.getSubject())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    void solicitudInvalida(IllegalArgumentException error) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, error.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    void conflicto() {}

    @ExceptionHandler(AlmacenPerfiles.NoDisponible.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    void clerkNoDisponible() {}
}
