INSERT INTO mercury.items (
    name,
    sku,
    description,
    category,
    available_qty,
    created_at,
    modified_at
)
SELECT
    'Item ' || g,
    'SKU-' || g,
    'Seeded item number ' || g,
    CASE
        WHEN g % 3 = 0 THEN 'FOOTWEAR'
        WHEN g % 3 = 1 THEN 'CLOTHING'
        ELSE 'ACCESSORIES'
    END,
    (random() * 500)::int,
    now(),
    now()
FROM generate_series(3, 1002) AS g;