SELECT DISTINCT p.maker AS make
FROM Product AS p
JOIN PC AS pc ON pc.model = p.model
WHERE pc.ram = (SELECT MIN(ram) FROM PC)
  AND pc.speed = (
      SELECT MAX(speed)
      FROM PC
      WHERE ram = (SELECT MIN(ram) FROM PC)
  )
  AND EXISTS (
      SELECT 1
      FROM Product AS printer_product
      WHERE printer_product.maker = p.maker
        AND printer_product.type = 'Printer'
  );
