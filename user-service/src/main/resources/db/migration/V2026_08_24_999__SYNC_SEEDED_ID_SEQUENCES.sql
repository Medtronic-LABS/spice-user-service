-- Explicit IDs are seeded by earlier migrations. Align the sequences before
-- later migrations rely on their defaults so clean installs do not reuse
-- existing primary keys.
SELECT setval(
    pg_get_serial_sequence('public.clinical_workflow', 'id'),
    GREATEST(
        (SELECT COALESCE(MAX(id), 0) FROM public.clinical_workflow),
        (SELECT last_value FROM public.clinical_workflow_id_seq)
    ),
    true
);

SELECT setval(
    pg_get_serial_sequence('public.form_meta', 'id'),
    GREATEST(
        (SELECT COALESCE(MAX(id), 0) FROM public.form_meta),
        (SELECT last_value FROM public.form_meta_id_seq)
    ),
    true
);
