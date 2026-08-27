CREATE TABLE roles (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    role            VARCHAR(255) NOT NULL
);

ALTER TABLE users
    ADD COLUMN role_id UUID NOT NULL;

ALTER TABLE users
    ADD CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES roles(id);
