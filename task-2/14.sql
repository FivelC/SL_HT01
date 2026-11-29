SELECT speed, AVG(price::numeric) AS average_price
FROM PC
GROUP BY speed;
