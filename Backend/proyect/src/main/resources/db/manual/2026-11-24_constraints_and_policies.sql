-- ============================================================================
-- Constraints, indices y politicas de borrado
-- Proyecto: ManageWithEase / appdb (PostgreSQL 17)
-- Fecha: 2026-11-24
--
-- Script idempotente. Se aplica manualmente mientras el proyecto no use
-- Flyway/Liquibase. Ejecutar con:
--   docker cp <archivo> postgres:/tmp/constraints.sql
--   docker exec postgres psql -U postgres -d appdb -v ON_ERROR_STOP=1 -f /tmp/constraints.sql
-- ============================================================================

BEGIN;

-- 1. Claves de negocio -------------------------------------------------------
CREATE UNIQUE INDEX IF NOT EXISTS ux_iniciativa_planview ON iniciativa (planview);
CREATE UNIQUE INDEX IF NOT EXISTS ux_tribu_codigo        ON tribu (codigo);
CREATE UNIQUE INDEX IF NOT EXISTS ux_especialidad_nombre ON especialidad (nombre);

-- usuario es global a proposito: un usuario desactivado (soft delete) no se
-- reutiliza, para no mezclar el historial de dos personas distintas.
-- Hibernate lo creo con un nombre generado; lo renombramos al nombre estable.
DO $$
DECLARE
  c record;
BEGIN
  FOR c IN
    SELECT conname FROM pg_constraint
    WHERE conrelid = 'talentos'::regclass
      AND contype = 'u'
      AND conkey = ARRAY[
        (SELECT attnum FROM pg_attribute
         WHERE attrelid = 'talentos'::regclass AND attname = 'usuario')
      ]
      AND conname <> 'ux_talentos_usuario'
  LOOP
    EXECUTE format('ALTER TABLE talentos RENAME CONSTRAINT %I TO ux_talentos_usuario', c.conname);
  END LOOP;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS ux_talentos_usuario ON talentos (usuario);

-- 2. Tablas puente: evitar duplicados por concurrencia -----------------------
CREATE UNIQUE INDEX IF NOT EXISTS ux_talento_celula       ON talento_celula (id_celula, id_talento);
CREATE UNIQUE INDEX IF NOT EXISTS ux_celula_estratega     ON celula_estrategas (id_celula, id_estratega);
CREATE UNIQUE INDEX IF NOT EXISTS ux_tribu_facilitador    ON tribu_facilitadores (id_tribu, id_estratega);
CREATE UNIQUE INDEX IF NOT EXISTS ux_talento_especialidad ON talento_especialidad (id_talento, id_especialidad);
CREATE UNIQUE INDEX IF NOT EXISTS ux_detalle_iniciativa   ON detalle_iniciativa (id_iniciativa, id_talento);

-- 3. Reglas de dominio -------------------------------------------------------
ALTER TABLE detalle_iniciativa DROP CONSTRAINT IF EXISTS ck_detalle_pct;
ALTER TABLE detalle_iniciativa
  ADD CONSTRAINT ck_detalle_pct CHECK (porcentaje_participacion BETWEEN 0 AND 100);

ALTER TABLE iniciativa DROP CONSTRAINT IF EXISTS ck_iniciativa_fechas;
ALTER TABLE iniciativa DROP CONSTRAINT IF EXISTS ck_iniciativa_personas;
ALTER TABLE iniciativa DROP CONSTRAINT IF EXISTS ck_iniciativa_capacidad;
ALTER TABLE iniciativa
  ADD CONSTRAINT ck_iniciativa_fechas CHECK (fecha_fin IS NULL OR fecha_inicio IS NULL OR fecha_fin >= fecha_inicio),
  ADD CONSTRAINT ck_iniciativa_personas CHECK (personas >= 0),
  ADD CONSTRAINT ck_iniciativa_capacidad CHECK (capacidad >= 0);

ALTER TABLE celula DROP CONSTRAINT IF EXISTS ck_celula_requerido;
ALTER TABLE celula
  ADD CONSTRAINT ck_celula_requerido CHECK (talento_requerido >= 0);

-- 4. NOT NULL y defaults alineados con los DTO -------------------------------
ALTER TABLE talentos ALTER COLUMN nombre SET NOT NULL, ALTER COLUMN usuario SET NOT NULL;
ALTER TABLE tribu    ALTER COLUMN nombre SET NOT NULL, ALTER COLUMN codigo SET NOT NULL;
ALTER TABLE celula   ALTER COLUMN nombre SET NOT NULL;
ALTER TABLE iniciativa
  ALTER COLUMN nombre SET NOT NULL,
  ALTER COLUMN estado SET NOT NULL,
  ALTER COLUMN planview SET NOT NULL,
  ALTER COLUMN fecha_inicio SET NOT NULL,
  ALTER COLUMN fecha_fin SET NOT NULL;

ALTER TABLE tribu      ALTER COLUMN activo SET DEFAULT true;
ALTER TABLE celula     ALTER COLUMN activo SET DEFAULT true;
ALTER TABLE iniciativa ALTER COLUMN activo SET DEFAULT true;
ALTER TABLE talentos   ALTER COLUMN activo SET DEFAULT true;

-- 5. Soft delete: auditoria e indices ---------------------------------------
ALTER TABLE tribu      ADD COLUMN IF NOT EXISTS deleted_at timestamptz;
ALTER TABLE celula     ADD COLUMN IF NOT EXISTS deleted_at timestamptz;
ALTER TABLE iniciativa ADD COLUMN IF NOT EXISTS deleted_at timestamptz;
ALTER TABLE talentos   ADD COLUMN IF NOT EXISTS deleted_at timestamptz;

CREATE INDEX IF NOT EXISTS ix_tribu_activo      ON tribu (activo) WHERE activo;
CREATE INDEX IF NOT EXISTS ix_celula_activo     ON celula (activo) WHERE activo;
CREATE INDEX IF NOT EXISTS ix_iniciativa_activo ON iniciativa (activo) WHERE activo;
CREATE INDEX IF NOT EXISTS ix_talentos_activo   ON talentos (activo) WHERE activo;

-- 6. Politica de borrado en FKs ---------------------------------------------
-- RESTRICT en relaciones criticas; CASCADE solo en tablas puente.
-- El bloque busca y elimina la FK existente por tabla/columna, de modo que
-- tambien funciona si Hibernate genero nombres distintos.
DO $$
DECLARE
  s record;
  fk record;
BEGIN
  FOR s IN
    SELECT * FROM (VALUES
      ('iniciativa', 'id_celula', 'fk_iniciativa_celula', 'celula', 'id_celula', 'RESTRICT'),
      ('iniciativa', 'id_talento', 'fk_iniciativa_talento', 'talentos', 'id', 'RESTRICT'),
      ('celula', 'id_lider', 'fk_celula_lider', 'talentos', 'id', 'RESTRICT'),
      ('celula', 'id_tribu', 'fk_celula_tribu', 'tribu', 'id_tribu', 'RESTRICT'),
      ('tribu', 'id_lider', 'fk_tribu_lider', 'talentos', 'id', 'RESTRICT'),
      ('soporte', 'id_talento', 'fk_soporte_talento', 'talentos', 'id', 'RESTRICT'),
      ('detalle_iniciativa', 'id_iniciativa', 'fk_detalle_iniciativa', 'iniciativa', 'id', 'CASCADE'),
      ('detalle_iniciativa', 'id_talento', 'fk_detalle_talento', 'talentos', 'id', 'CASCADE'),
      ('talento_celula', 'id_celula', 'fk_talento_celula_celula', 'celula', 'id_celula', 'CASCADE'),
      ('talento_celula', 'id_talento', 'fk_talento_celula_talento', 'talentos', 'id', 'CASCADE'),
      ('celula_estrategas', 'id_celula', 'fk_celula_estratega_celula', 'celula', 'id_celula', 'CASCADE'),
      ('celula_estrategas', 'id_estratega', 'fk_celula_estratega_talento', 'talentos', 'id', 'CASCADE'),
      ('tribu_facilitadores', 'id_tribu', 'fk_tribu_facilitador_tribu', 'tribu', 'id_tribu', 'CASCADE'),
      ('tribu_facilitadores', 'id_estratega', 'fk_tribu_facilitador_talento', 'talentos', 'id', 'CASCADE'),
      ('talento_especialidad', 'id_talento', 'fk_talento_especialidad_talento', 'talentos', 'id', 'CASCADE'),
      ('talento_especialidad', 'id_especialidad', 'fk_talento_especialidad_especialidad', 'especialidad', 'id', 'CASCADE')
    ) AS v(tbl, col, cname, reftbl, refcol, action)
  LOOP
    FOR fk IN
      SELECT conname
      FROM pg_constraint
      WHERE conrelid = s.tbl::regclass
        AND contype = 'f'
        AND conkey = ARRAY[
          (SELECT attnum FROM pg_attribute
           WHERE attrelid = s.tbl::regclass AND attname = s.col)
        ]
    LOOP
      EXECUTE format('ALTER TABLE %I DROP CONSTRAINT %I', s.tbl, fk.conname);
    END LOOP;

    EXECUTE format(
      'ALTER TABLE %I ADD CONSTRAINT %I FOREIGN KEY (%I) REFERENCES %I(%I) ON DELETE %s',
      s.tbl, s.cname, s.col, s.reftbl, s.refcol, s.action
    );
  END LOOP;
END $$;

COMMIT;
