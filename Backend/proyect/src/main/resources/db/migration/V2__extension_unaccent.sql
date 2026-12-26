-- Búsquedas insensibles a mayúsculas y tildes (fases de filtros).
-- unaccent es una extensión marcada como trusted en PostgreSQL: el propietario
-- de la base con privilegio CREATE puede instalarla; en producción restringida
-- puede requerir que un DBA la cree previamente.

CREATE EXTENSION IF NOT EXISTS unaccent WITH SCHEMA public;

-- Envoltorio IMMUTABLE para poder usar el texto normalizado en índices de
-- expresión en las siguientes fases. El diccionario queda fijado a public.
CREATE OR REPLACE FUNCTION public.fn_normalizar_texto(p_valor text)
RETURNS text
LANGUAGE sql
IMMUTABLE
STRICT
PARALLEL SAFE
AS $$
    SELECT lower(public.unaccent('public.unaccent'::regdictionary, p_valor));
$$;
