ALTER TABLE membership_applications
ADD COLUMN is_archived BOOLEAN NOT NULL DEFAULT FALSE;

CREATE INDEX idx_membership_applications_is_archived
ON membership_applications(is_archived);