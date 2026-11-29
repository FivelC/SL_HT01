SELECT DISTINCT p.maker, pr.price
FROM Product AS p
JOIN Printer AS pr ON pr.model = p.model
WHERE pr.color = 'y'
  AND pr.price = (
      SELECT MIN(price)
      FROM Printer
      WHERE color = 'y'
  );
