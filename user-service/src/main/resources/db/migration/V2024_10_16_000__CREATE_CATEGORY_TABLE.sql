CREATE TABLE IF NOT EXISTS public.category (
    id SERIAL4 NOT NULL,
    name VARCHAR NULL,
    display_order INT4 NULL,
    created_by INT8 NOT NULL,
    updated_by INT8 NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOL NULL DEFAULT false,
    is_active BOOL NULL DEFAULT true,
    CONSTRAINT category_id PRIMARY KEY (id)
);

alter table public.medication
    add column category varchar null;