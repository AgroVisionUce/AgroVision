package ec.uce.agrovision.modules.identity.support;

import ec.uce.agrovision.modules.identity.application.port.out.CoordinacionPerfilPort;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
import ec.uce.agrovision.modules.identity.infrastructure.persistence.memory.UsuarioRepositoryMemoria;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@TestConfiguration(proxyBeanMethods = false)
public class IdentityMemoryTestConfig {
    @Bean UsuarioRepository usuariosMemoria() { return new UsuarioRepositoryMemoria(); }
    @Bean CoordinacionPerfilPort coordinacionMemoria() { return new CoordinacionPerfilMemoria(); }
}
