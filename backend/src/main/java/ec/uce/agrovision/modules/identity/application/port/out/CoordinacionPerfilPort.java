package ec.uce.agrovision.modules.identity.application.port.out;

import java.util.function.BooleanSupplier;
import ec.uce.agrovision.modules.identity.domain.model.Perfil;

/** Reserva durable de perfil y exclusión entre solicitudes de AgroVision.
 * El efecto externo se invoca una vez como máximo por ejecución, nunca por reintento SQL.
 * false expresa un perfil incompatible; una excepción conserva la reserva para recuperación.
 */
public interface CoordinacionPerfilPort {
    boolean ejecutar(String clerkId, Perfil perfil, BooleanSupplier efecto);
}
