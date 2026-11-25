package ec.uce.agrovision.identidad.contract;

import java.util.Optional;

public interface IdentityPublicApi {
    Optional<SesionActual> resolverSesion(String clerkId);
}
