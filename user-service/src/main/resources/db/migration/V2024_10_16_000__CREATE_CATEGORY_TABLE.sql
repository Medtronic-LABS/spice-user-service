CREATE TABLE public.category (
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

insert into public.category (id, name, created_by, updated_by, is_deleted, is_active, display_order)
values (1, 'HTN',1,1, false, true, 2);
insert into public.category (id, name, created_by, updated_by, is_deleted, is_active, display_order)
values (2, 'DM',1,1, false, true, 1);
insert into public.category (id, name, created_by, updated_by, is_deleted, is_active, display_order)
values (3, 'Other',1,1, false, true,3);

alter table public.medication
    add column category varchar null;