SELECT speed, AVG(price::numeric) AS average_price
FROM PC
WHERE speed > 600
GROUP BY speed;
