SELECT pc.model, pc.price
FROM Product AS p
JOIN PC AS pc ON pc.model = p.model
WHERE p.maker = 'B'
UNION
SELECT l.model, l.price
FROM Product AS p
JOIN Laptop AS l ON l.model = p.model
WHERE p.maker = 'B'
UNION
SELECT pr.model, pr.price
FROM Product AS p
JOIN Printer AS pr ON pr.model = p.model
WHERE p.maker = 'B';
