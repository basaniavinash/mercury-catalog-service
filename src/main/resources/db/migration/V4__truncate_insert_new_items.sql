DELETE FROM mercury.items;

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
        WHEN g % 100 < 40 THEN 'CLOTHING'
        WHEN g % 100 < 65 THEN 'FOOTWEAR'
        WHEN g % 100 < 80 THEN 'ELECTRONICS'
        WHEN g % 100 < 88 THEN 'HOME'
        WHEN g % 100 < 93 THEN 'SPORTS'
        WHEN g % 100 < 96 THEN 'BEAUTY'
        WHEN g % 100 < 98 THEN 'TOYS'
        WHEN g % 100 < 99 THEN 'BOOKS'
        ELSE 'OUTDOOR'
    END,
    (random() * 500)::int,
    now(),
    now()
FROM generate_series(1, 100000) AS g;