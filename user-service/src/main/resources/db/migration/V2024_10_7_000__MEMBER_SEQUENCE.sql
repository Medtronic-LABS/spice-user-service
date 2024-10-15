DROP PROCEDURE IF EXISTS getMemberSequenceByVillageId;

CREATE PROCEDURE getMemberSequenceByVillageId(IN villageId BIGINT, OUT sequence BIGINT)
LANGUAGE plpgsql
AS $$
BEGIN
    -- Update the sequence count for the given village
    UPDATE village
    SET member_sequence = member_sequence + 1
    WHERE id = villageId;

    -- Retrieve the updated sequence count into the OUT parameter
    SELECT member_sequence
    INTO sequence
    FROM village
    WHERE id = villageId;
END;
$$;

Alter table Village add column member_sequence BIGINT DEFAULT 0;
