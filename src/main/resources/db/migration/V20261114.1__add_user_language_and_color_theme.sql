ALTER TABLE users
    ADD COLUMN language    VARCHAR(2) CHECK (language IN ('PL', 'RU')) DEFAULT 'PL',
    ADD COLUMN color_theme VARCHAR(16) NOT NULL DEFAULT 'GREEN'
        CHECK (color_theme IN ('RED', 'ORANGE', 'YELLOW', 'GREEN', 'BLUE', 'INDIGO', 'VIOLET'));
