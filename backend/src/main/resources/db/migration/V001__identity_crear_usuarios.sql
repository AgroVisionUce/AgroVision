CREATE SCHEMA IF NOT EXISTS identidad;

CREATE TABLE identidad.usuarios (
    clerk_id text PRIMARY KEY CHECK (length(btrim(clerk_id)) > 0),
    correo text,
    version_clerk bigint NOT NULL DEFAULT -1,
    version_local bigint NOT NULL DEFAULT 0 CHECK (version_local >= 0),
    estado text NOT NULL CHECK (estado IN ('PENDIENTE', 'ACTIVO', 'SUSPENDIDO')),
    perfil text,
    nombre text,
    telefono text,
    canton text,
    tipo_agricultor text,
    ruc text,
    CONSTRAINT usuarios_datos_perfil CHECK (
        (perfil IS NULL AND nombre IS NULL AND telefono IS NULL AND canton IS NULL AND tipo_agricultor IS NULL AND ruc IS NULL)
        OR
        (perfil IS NOT NULL AND nombre IS NOT NULL AND telefono IS NOT NULL AND canton IS NOT NULL
         AND canton IN ('TULCAN', 'MONTUFAR', 'BOLIVAR', 'ESPEJO', 'MIRA', 'SAN_PEDRO_DE_HUACA')
         AND ((perfil = 'AGRICULTOR' AND tipo_agricultor IS NOT NULL AND tipo_agricultor IN ('INDIVIDUAL', 'COOPERATIVA') AND ruc IS NULL)
           OR (perfil = 'COMERCIANTE_MAYORISTA' AND tipo_agricultor IS NULL AND ruc IS NOT NULL)
           OR (perfil = 'TECNICO_AGRICOLA' AND tipo_agricultor IS NULL AND ruc IS NULL)))
    )
);

-- Sin FK intencional: la reserva debe existir antes de crear el agregado de negocio.
CREATE TABLE identidad.sincronizacion_perfil (
    clerk_id text PRIMARY KEY CHECK (length(btrim(clerk_id)) > 0),
    perfil text NOT NULL CHECK (perfil IN ('AGRICULTOR', 'COMERCIANTE_MAYORISTA')),
    estado_sync text NOT NULL DEFAULT 'RESERVADO' CHECK (estado_sync IN ('RESERVADO', 'CONFIRMADO', 'CONFLICTO')),
    actualizado_en timestamptz NOT NULL DEFAULT current_timestamp
);
CREATE INDEX sincronizacion_perfil_pendiente_idx ON identidad.sincronizacion_perfil (actualizado_en)
    WHERE estado_sync <> 'CONFIRMADO';
