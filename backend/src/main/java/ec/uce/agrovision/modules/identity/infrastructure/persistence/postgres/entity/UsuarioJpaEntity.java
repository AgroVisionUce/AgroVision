package ec.uce.agrovision.modules.identity.infrastructure.persistence.postgres.entity;

import jakarta.persistence.*;

/** Representación de almacenamiento; nunca se publica en HTTP. */
@Entity
@Table(name = "usuarios", schema = "identidad")
@Access(AccessType.FIELD)
public class UsuarioJpaEntity {
    @Id @Column(name = "clerk_id", columnDefinition = "text") public String clerkId;
    @Column(columnDefinition = "text") public String correo;
    @Column(name = "version_clerk", nullable = false) public long versionClerk;
    @Version @Column(name = "version_local", nullable = false) public Long versionLocal;
    @Column(nullable = false, columnDefinition = "text") public String estado;
    @Column(columnDefinition = "text") public String perfil;
    @Column(columnDefinition = "text") public String nombre;
    @Column(columnDefinition = "text") public String telefono;
    @Column(columnDefinition = "text") public String canton;
    @Column(name = "tipo_agricultor", columnDefinition = "text") public String tipoAgricultor;
    @Column(columnDefinition = "text") public String ruc;
    public UsuarioJpaEntity() {}
}
