CREATE TABLE invitation (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    invite_code VARCHAR(32) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT NOW(),
    expires_at TIMESTAMP NOT NULL
);


ALTER TABLE households
    DROP COLUMN invite_code;

ALTER TABLE households
    ADD COLUMN invitation_id UUID REFERENCES invitation(id);