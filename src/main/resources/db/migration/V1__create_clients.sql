-- Creates the client table for the single-broker learning demo.
CREATE TABLE clients (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL,
    phone VARCHAR(32),
    CONSTRAINT chk_clients_name_not_blank CHECK (btrim(name) <> ''),
    CONSTRAINT chk_clients_email_not_blank CHECK (btrim(email) <> '')
);
