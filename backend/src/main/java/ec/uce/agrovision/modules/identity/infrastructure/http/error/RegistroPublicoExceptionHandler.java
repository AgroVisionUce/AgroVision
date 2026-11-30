package ec.uce.agrovision.modules.identity.infrastructure.http.error;
import ec.uce.agrovision.modules.identity.domain.exception.PerfilNoPermitido;
import ec.uce.agrovision.modules.identity.infrastructure.http.controller.IdentidadController;
import ec.uce.agrovision.modules.identity.infrastructure.http.controller.PerfilController;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice(assignableTypes = {IdentidadController.class, PerfilController.class})
class RegistroPublicoExceptionHandler {
    @ExceptionHandler(PerfilNoPermitido.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    void perfilNoPermitido() {}

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    void solicitudInvalida() {}
}
