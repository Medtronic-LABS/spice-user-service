Alter table medication drop column if exists group_id;
Alter table medication drop column if exists group_name;

ALTER TABLE medication_group RENAME TO "group";

CREATE TABLE medication_group (
    medication_id BIGINT NOT NULL,
    group_id BIGINT NOT NULL,
    PRIMARY KEY (medication_id, group_id),
    CONSTRAINT fk_medication
        FOREIGN KEY (medication_id)
        REFERENCES medication (id)
        ON DELETE CASCADE,
    CONSTRAINT fk_group
        FOREIGN KEY (group_id)
        REFERENCES "group" (id)
        ON DELETE CASCADE
);
