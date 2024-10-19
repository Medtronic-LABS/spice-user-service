DROP PROCEDURE IF EXISTS getHouseholdSequenceByVillageId;

CREATE PROCEDURE getHouseholdSequenceByVillageId(IN villageId BIGINT, OUT sequence BIGINT)
LANGUAGE plpgsql
AS $$
BEGIN
    -- Update the sequence count for the given household
    UPDATE village
    SET household_sequence = household_sequence + 1
    WHERE id = villageId;

    -- Retrieve the updated sequence count into the OUT parameter
    SELECT household_sequence
    INTO sequence
    FROM village
    WHERE id = villageId;
END;
$$;

Alter table village add column household_sequence BIGINT DEFAULT 0;