-- Apply once before starting this backend version if automatic schema updates are disabled.
-- Existing rows receive defaults; no user, membership or historical record is removed.
ALTER TABLE access_controls
    ADD COLUMN authorization_dirty BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN authorization_revision BIGINT NOT NULL DEFAULT 0;

ALTER TABLE door_user_sync_records
    ADD COLUMN sync_revision BIGINT NOT NULL DEFAULT 0;
