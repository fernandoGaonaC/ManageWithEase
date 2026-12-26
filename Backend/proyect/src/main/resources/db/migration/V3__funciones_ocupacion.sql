-- Reglas de negocio de iniciativas y ocupación en SQL, con la fecha de
-- referencia parametrizada desde Java para reproducir el cálculo de
-- IniciativaService y DetalleService con total paridad.

CREATE OR REPLACE FUNCTION public.fn_es_completada(p_valor text)
RETURNS boolean
LANGUAGE sql
IMMUTABLE
PARALLEL SAFE
AS $$
    SELECT p_valor IS NOT NULL
       AND lower(btrim(p_valor)) IN ('completada', 'completado');
$$;

CREATE OR REPLACE FUNCTION public.fn_avance_iniciativa(
    p_inicio date,
    p_fin date,
    p_hoy date
)
RETURNS double precision
LANGUAGE sql
IMMUTABLE
PARALLEL SAFE
AS $$
    SELECT CASE
        WHEN p_inicio IS NULL OR p_fin IS NULL THEN 0.0::double precision
        WHEN (p_fin - p_inicio) <= 0 THEN
            CASE WHEN (p_hoy - p_inicio) >= 0 THEN 1.0::double precision
                 ELSE 0.0::double precision END
        ELSE GREATEST(
            0.0::double precision,
            LEAST(
                1.0::double precision,
                (p_hoy - p_inicio)::double precision / (p_fin - p_inicio)::double precision
            )
        )
    END;
$$;

CREATE OR REPLACE FUNCTION public.fn_esta_culminada(
    p_estado text,
    p_seguimiento text,
    p_fecha_inicio date,
    p_fecha_fin date,
    p_hoy date
)
RETURNS boolean
LANGUAGE sql
IMMUTABLE
PARALLEL SAFE
AS $$
    SELECT public.fn_avance_iniciativa(p_fecha_inicio, p_fecha_fin, p_hoy) >= 1.0
        OR public.fn_es_completada(p_estado)
        OR public.fn_es_completada(p_seguimiento);
$$;

-- Las iniciativas desactivadas (soft delete) no aportan ocupación.
CREATE OR REPLACE FUNCTION public.fn_ocupacion_talento(
    p_id_talento bigint,
    p_hoy date
)
RETURNS double precision
LANGUAGE sql
STABLE
PARALLEL SAFE
AS $$
    SELECT COALESCE(
        SUM(
            CASE
                WHEN public.fn_esta_culminada(
                    i.estado, i.seguimiento, i.fecha_inicio, i.fecha_fin, p_hoy
                ) THEN 0.0::double precision
                ELSE d.porcentaje_participacion
                     * (1.0::double precision - public.fn_avance_iniciativa(
                         i.fecha_inicio, i.fecha_fin, p_hoy
                     ))
            END
        ),
        0.0::double precision
    )
    FROM detalle_iniciativa d
    JOIN iniciativa i ON i.id = d.id_iniciativa
    WHERE d.id_talento = p_id_talento
      AND i.activo = true;
$$;
