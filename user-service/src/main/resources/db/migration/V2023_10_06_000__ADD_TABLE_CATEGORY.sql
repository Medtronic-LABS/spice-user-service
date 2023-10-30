CREATE TABLE public.category (
    id serial4 NOT NULL,
    "name" varchar NULL,
    display_order int4 NULL,
    created_by int8 NOT NULL,
    updated_by int8 NOT NULL,
    created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted bool NULL DEFAULT false,
    is_active bool NULL,
    CONSTRAINT category_id PRIMARY KEY (id)
);

insert into public.category (id, name, created_by, updated_by, is_deleted, is_active, display_order)
values (1, 'HTN',1,1, false, true, 2);
insert into public.category (id, name, created_by, updated_by, is_deleted, is_active, display_order)
values (2, 'DM',1,1, false, true, 1);
insert into public.category (id, name, created_by, updated_by, is_deleted, is_active, display_order)
values (3, 'Other',1,1, false, true,3);