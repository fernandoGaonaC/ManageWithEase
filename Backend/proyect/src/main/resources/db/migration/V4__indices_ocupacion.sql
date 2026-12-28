-- Apoya la carga masiva de ocupación por talento sin escanear la tabla completa.
CREATE INDEX IF NOT EXISTS ix_detalle_iniciativa_talento
    ON detalle_iniciativa (id_talento);
