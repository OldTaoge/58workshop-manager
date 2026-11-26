-- Apply only missing objects/columns when Hibernate schema update is disabled.
-- Back up first. Do not directly DELETE access_control_users here: application
-- cleanup must preserve device revocation targets in the same transaction.
CREATE TABLE door_personal_grants (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    access_control_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    valid_from DATETIME(6) NULL,
    valid_until DATETIME(6) NULL,
    revoked_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL,
    granted_by BIGINT NULL,
    reason VARCHAR(500) NULL,
    INDEX idx_personal_grant_device (access_control_id),
    INDEX idx_personal_grant_user (user_id),
    CONSTRAINT fk_personal_grant_device FOREIGN KEY (access_control_id) REFERENCES access_controls(id),
    CONSTRAINT fk_personal_grant_user FOREIGN KEY (user_id) REFERENCES users(id)
);
ALTER TABLE access_controls ADD COLUMN authorization_model_version INTEGER NOT NULL DEFAULT 0;
ALTER TABLE door_user_sync_records
    ADD COLUMN authorization_key VARCHAR(64) NULL,
    ADD COLUMN authorization_start DATETIME(6) NULL,
    ADD COLUMN authorization_end DATETIME(6) NULL;
-- Application startup clears ambiguous access_control_users associations after
-- recording device sync targets. The worker repeats this idempotently and
-- retains independent department/workstation/reservation/personal access.
