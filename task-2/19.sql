SELECT p.maker, AVG(l.screen) AS average_screen
FROM Product AS p
JOIN Laptop AS l ON l.model = p.model
GROUP BY p.maker;
