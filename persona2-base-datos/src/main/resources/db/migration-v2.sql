-- Post-migración v2: índice por usuario y estadísticas identificadas por id_usuario.
CREATE INDEX IF NOT EXISTS idx_participantes_usuario_partida
    ON participantes_partida(id_usuario, id_partida);

DROP VIEW IF EXISTS vista_estadisticas_jugador;

CREATE VIEW vista_estadisticas_jugador AS
SELECT p.id_usuario AS id_usuario,
       MAX(p.nombre_mostrado) AS jugador,
       COUNT(*) AS partidas,
       SUM(CASE WHEN p.resultado = 'VICTORIA' THEN 1 ELSE 0 END) AS victorias,
       SUM(CASE WHEN p.resultado = 'DERROTA' THEN 1 ELSE 0 END) AS derrotas,
       SUM(CASE WHEN p.resultado = 'EMPATE' THEN 1 ELSE 0 END) AS empates
FROM participantes_partida p
JOIN partidas j ON j.id_partida = p.id_partida
WHERE p.rol = 'HUMANO'
  AND p.id_usuario IS NOT NULL
  AND j.estado = 'FINALIZADA'
GROUP BY p.id_usuario;
