-- Ensure Bangladesh timezone exists, similar to the existing India timezone seed.
INSERT INTO timezone (description, "offset", abbreviation)
SELECT
    'Bangladesh Time',
    '+06:00',
    'BST'
WHERE NOT EXISTS (
    SELECT 1
    FROM timezone t
    WHERE lower(trim(t.description)) = lower('Bangladesh Time')
       OR (
            trim(t."offset") = '+06:00'
        AND upper(trim(t.abbreviation)) = 'BST'
       )
);
