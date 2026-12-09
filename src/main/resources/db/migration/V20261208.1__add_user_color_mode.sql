ALTER TABLE users
    ADD COLUMN color_mode VARCHAR(8) NOT NULL DEFAULT 'SYSTEM'
        CHECK (color_mode IN ('SYSTEM', 'LIGHT', 'DARK'));
