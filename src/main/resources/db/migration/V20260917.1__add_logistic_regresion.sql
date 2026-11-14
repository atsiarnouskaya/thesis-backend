CREATE TABLE logistic_regression_weights (
    id INT PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    weight_routine float NOT NULL,
    weight_urgency float NOT NULL,
    weight_exp_date float NOT NULL,
    weight_efficiency float NOT NULL,
    unique (user_id)
);
