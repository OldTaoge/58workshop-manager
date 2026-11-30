-- Apply once before starting this backend version if automatic schema updates are disabled.
ALTER TABLE users
    ADD COLUMN ouc_id VARCHAR(50) NULL,
    ADD CONSTRAINT uk_users_ouc_id UNIQUE (ouc_id);
