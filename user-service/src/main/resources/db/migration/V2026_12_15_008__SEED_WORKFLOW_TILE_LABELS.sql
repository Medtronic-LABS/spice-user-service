-- UHIS-3821 (Workflow Builder V1, display name): the display name may not be empty (Selva, UHIS-3821 comment 54886).
-- Seeds each workflow manifest's tile name with the text the app shows today, English and Bangla (spice_mobile
-- ui/home/WorkflowTiles.kt with its values / values-bn-rBD strings), in the shape the builder publishes
-- (UHIS-3835): tile.labels for a workflow with its own manifest, tile.subModules.<sub-module>.labels for the RMNCH tile.
-- The builder shows these as the current display name until an administrator publishes another one.
--
-- Only a tile with no labels yet is filled, so a name already published from the builder is kept; running it again
-- changes nothing. manifest_version is not moved: the text is the same as the app's own, so phones need not re-pull.
DO $$
DECLARE
    item RECORD;
    labels JSONB;
    tile JSONB;
    sub_modules JSONB;
    sub_module JSONB;
    row_id BIGINT;
BEGIN
    FOR item IN
        SELECT * FROM (VALUES
            ('pwProfile',        NULL,        'Pregnant women registration', 'গর্ভবতী রেজিস্ট্রেশন'),
            ('rmnch',            'anc',       'ANC',                         'এএনসি সেবা'),
            ('rmnch',            'pncMother', 'PNC',                         'পিএনসি সেবা'),
            ('rmnch',            'pncChild',  'Child Health',                'শিশু ফলোআপ'),
            ('pregnancyOutcome', NULL,        'Pregnancy Outcome',           'প্রসবের ফলাফল'),
            ('family_planning',  NULL,        'Family Planning',             'সক্ষম দম্পতি'),
            ('ncd',              NULL,        'NCD',                         'এনসিডি'),
            ('eye_care',         NULL,        'Eye Care',                    'চক্ষু পরীক্ষা'),
            ('cataract',         NULL,        'Cataract',                    'ক্যাটারাক্ট'),
            ('other_services',   NULL,        'Communicable Diseases',       'সংক্রামক রোগ')
        ) AS t(slug, sub_module_key, name_en, name_bn)
    LOOP
        labels := jsonb_build_object('en', item.name_en, 'bn', item.name_bn);
        IF item.sub_module_key IS NULL THEN
            UPDATE clinical_workflow_manifest
               SET manifest = manifest || jsonb_build_object('tile',
                       COALESCE(manifest -> 'tile', '{}'::jsonb) || jsonb_build_object('labels', labels)),
                   updated_at = now()
             WHERE manifest ->> 'slug' = item.slug
               AND is_deleted = false
               AND manifest #> '{tile,labels}' IS NULL;
        ELSE
            FOR row_id, tile, sub_modules, sub_module IN
                SELECT m.id,
                       COALESCE(m.manifest -> 'tile', '{}'::jsonb),
                       COALESCE(m.manifest #> '{tile,subModules}', '{}'::jsonb),
                       COALESCE(m.manifest #> ARRAY['tile', 'subModules', item.sub_module_key], '{}'::jsonb)
                  FROM clinical_workflow_manifest m
                 WHERE m.manifest ->> 'slug' = item.slug
                   AND m.is_deleted = false
                   AND m.manifest #> ARRAY['tile', 'subModules', item.sub_module_key, 'labels'] IS NULL
            LOOP
                UPDATE clinical_workflow_manifest
                   SET manifest = manifest || jsonb_build_object('tile', tile || jsonb_build_object('subModules',
                           sub_modules || jsonb_build_object(item.sub_module_key,
                               sub_module || jsonb_build_object('labels', labels)))),
                       updated_at = now()
                 WHERE id = row_id;
            END LOOP;
        END IF;
    END LOOP;
END $$;
