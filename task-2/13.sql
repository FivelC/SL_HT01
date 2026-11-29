SELECT AVG(pc.speed) AS average_speed
FROM PC AS pc
JOIN Product AS p ON p.model = pc.model
WHERE p.maker = 'A';
