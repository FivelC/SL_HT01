WITH all_products AS (
    SELECT model, price FROM PC
    UNION ALL
    SELECT model, price FROM Laptop
    UNION ALL
    SELECT model, price FROM Printer
)
SELECT DISTINCT model
FROM all_products
WHERE price = (SELECT MAX(price) FROM all_products);
