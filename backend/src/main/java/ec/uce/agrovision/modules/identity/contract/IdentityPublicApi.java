package ec.uce.agrovision.modules.identity.contract;

import java.util.Optional;

public interface IdentityPublicApi {
    Optional<SesionActual> resolverSesion(String clerkId);
}
