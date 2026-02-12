-- Add foreign key constraint from shasthya_shebika.shasthya_kormi_id to user.id
-- This ensures that shasthya_kormi_id must reference a valid user in the user table

-- Add foreign key constraint to user table
ALTER TABLE shasthya_shebika
    ADD CONSTRAINT fk_shasthya_shebika_user 
        FOREIGN KEY (shasthya_kormi_id) 
        REFERENCES "user"(id) 
        ON DELETE RESTRICT;

-- Add comment for documentation
COMMENT ON COLUMN shasthya_shebika.shasthya_kormi_id IS 'Foreign key reference to user table - the Shasthya Kormi user this SS is assigned to';

-- Create index for better query performance on foreign key
CREATE INDEX IF NOT EXISTS idx_shasthya_shebika_sk_user_id_fk 
    ON shasthya_shebika(shasthya_kormi_id) 
    WHERE is_active = TRUE AND is_deleted = FALSE;
