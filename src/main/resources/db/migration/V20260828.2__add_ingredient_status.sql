ALTER TABLE ingredients
    DROP COLUMN consumed_date,
    DROP COLUMN thrown_away_date;

ALTER TABLE ingredients
    ADD COLUMN status VARCHAR(20),
    ADD COLUMN status_changed_date DATE;