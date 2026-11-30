-- Asigna género a los 24 personajes oficiales conservando otros registros.
UPDATE personajes
SET genero = CASE
    WHEN id_personaje IN (1, 3, 5, 7, 9, 11, 13, 17, 19, 21, 23)
        THEN 'FEMENINO'
    ELSE 'MASCULINO'
END
WHERE id_personaje BETWEEN 1 AND 24
  AND genero = 'NO_ESPECIFICADO';
