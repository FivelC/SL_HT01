SELECT maker, COUNT(DISTINCT model) AS model_count
FROM Product
WHERE type = 'PC'
GROUP BY maker
HAVING COUNT(DISTINCT model) >= 3;
