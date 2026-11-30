package ec.uce.agrovision.modules.identity.infrastructure.http.dto;
import ec.uce.agrovision.shared.constants.Expresiones;
import jakarta.validation.constraints.*;
public record RegistroPerfilRequest(@NotNull String perfil, @NotBlank @Size(max = 150) String nombre,
        @NotBlank @Pattern(regexp = Expresiones.TELEFONO) String telefono,
        @NotNull String canton, String tipo, @Pattern(regexp = Expresiones.RUC) String ruc) {}
