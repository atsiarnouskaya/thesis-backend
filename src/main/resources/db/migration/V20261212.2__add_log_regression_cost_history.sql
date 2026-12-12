ALTER TABLE logistic_regression_weights
    ADD COLUMN cost_history DOUBLE PRECISION[] NOT NULL DEFAULT '{}';
