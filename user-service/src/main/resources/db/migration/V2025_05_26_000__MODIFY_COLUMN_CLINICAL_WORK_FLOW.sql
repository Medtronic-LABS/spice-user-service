alter table clinical_workflow rename column is_default to is_read_only;
alter table clinical_workflow add column has_initial_value BOOLEAN DEFAULT true;

insert into public.category (id, name, created_by, updated_by, is_deleted, is_active, display_order)
values (5, 'HIV',1,1, false, true,5);