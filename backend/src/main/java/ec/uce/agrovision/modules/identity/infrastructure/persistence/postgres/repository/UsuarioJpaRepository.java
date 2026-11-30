package ec.uce.agrovision.modules.identity.infrastructure.persistence.postgres.repository;

import ec.uce.agrovision.modules.identity.infrastructure.persistence.postgres.entity.UsuarioJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioJpaRepository extends JpaRepository<UsuarioJpaEntity, String> {}
