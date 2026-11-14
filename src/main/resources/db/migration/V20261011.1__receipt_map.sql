CREATE TABLE receipt_map (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id),
    product_name_from_receipt VARCHAR(200),
    product_provided_by_user VARCHAR(200)
);

CREATE INDEX receipt_map_idx ON receipt_map (user_id, product_name_from_receipt);
