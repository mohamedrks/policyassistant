-- Adds an optimistic-locking version column to clients so concurrent updates are detected.
ALTER TABLE clients ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
