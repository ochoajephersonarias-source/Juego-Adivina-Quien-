package persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Persistencia del historial y las estadísticas de partidas por id_usuario. */
public class PartidaDAO {

    /**
     * Registra el inicio y los dos participantes dentro de una transacción.
     * El ID se recibe desde la sesión activa de Persona 5. La computadora no tiene usuario.
     */
    public int registrarInicio(int idUsuario, String nombreMostrado,
                               int idPersonajeHumano, int idPersonajeComputadora) throws SQLException {
        if (idUsuario <= 0) throw new IllegalArgumentException("idUsuario debe ser positivo");
        if (nombreMostrado == null || nombreMostrado.isBlank()) {
            throw new IllegalArgumentException("El nombre mostrado es obligatorio");
        }

        try (Connection c = ConexionSQLite.abrir()) {
            c.setAutoCommit(false);
            try {
                try (Statement st = c.createStatement()) {
                    st.executeUpdate("INSERT INTO partidas DEFAULT VALUES");
                }
                int idPartida;
                try (Statement st = c.createStatement();
                     ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                    if (!rs.next()) throw new SQLException("No se pudo obtener el ID de la partida");
                    idPartida = rs.getInt(1);
                }

                String insertParticipante = """
                        INSERT INTO participantes_partida
                            (id_partida, rol, id_usuario, nombre_mostrado, id_personaje_secreto)
                        VALUES (?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement ps = c.prepareStatement(insertParticipante)) {
                    ps.setInt(1, idPartida);
                    ps.setString(2, "HUMANO");
                    ps.setInt(3, idUsuario);
                    ps.setString(4, nombreMostrado.trim());
                    ps.setInt(5, idPersonajeHumano);
                    ps.executeUpdate();

                    ps.setInt(1, idPartida);
                    ps.setString(2, "COMPUTADORA");
                    ps.setNull(3, java.sql.Types.INTEGER);
                    ps.setString(4, "Computadora");
                    ps.setInt(5, idPersonajeComputadora);
                    ps.executeUpdate();
                }
                c.commit();
                return idPartida;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Finaliza una partida y registra el resultado para el usuario y la computadora. */
    public boolean finalizar(int idPartida, int idUsuario, int turnos,
                             String resultadoUsuario) throws SQLException {
        if (idPartida <= 0 || idUsuario <= 0) {
            throw new IllegalArgumentException("Los IDs de partida y usuario deben ser positivos");
        }
        if (turnos < 0) throw new IllegalArgumentException("Los turnos no pueden ser negativos");
        String resultadoComputadora = switch (resultadoUsuario == null ? "" : resultadoUsuario) {
            case "VICTORIA" -> "DERROTA";
            case "DERROTA" -> "VICTORIA";
            case "EMPATE" -> "EMPATE";
            default -> throw new IllegalArgumentException("Resultado no válido: " + resultadoUsuario);
        };

        try (Connection c = ConexionSQLite.abrir()) {
            c.setAutoCommit(false);
            try {
                int filas;
                try (PreparedStatement ps = c.prepareStatement("""
                        UPDATE partidas
                        SET fecha_fin = strftime('%Y-%m-%dT%H:%M:%fZ', 'now'),
                            estado = 'FINALIZADA', turnos = ?
                        WHERE id_partida = ? AND estado = 'EN_CURSO'
                        """)) {
                    ps.setInt(1, turnos);
                    ps.setInt(2, idPartida);
                    filas = ps.executeUpdate();
                }
                if (filas != 1) {
                    c.rollback();
                    return false;
                }

                try (PreparedStatement ps = c.prepareStatement("""
                        UPDATE participantes_partida SET resultado = ?
                        WHERE id_partida = ? AND rol = ? AND id_usuario = ?
                        """)) {
                    ps.setString(1, resultadoUsuario);
                    ps.setInt(2, idPartida);
                    ps.setString(3, "HUMANO");
                    ps.setInt(4, idUsuario);
                    if (ps.executeUpdate() != 1) {
                        c.rollback();
                        return false;
                    }
                }
                try (PreparedStatement ps = c.prepareStatement("""
                        UPDATE participantes_partida SET resultado = ?
                        WHERE id_partida = ? AND rol = 'COMPUTADORA'
                        """)) {
                    ps.setString(1, resultadoComputadora);
                    ps.setInt(2, idPartida);
                    if (ps.executeUpdate() != 1) {
                        c.rollback();
                        return false;
                    }
                }
                c.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Devuelve partidas (en curso y finalizadas) asociadas a la cuenta indicada. */
    public List<PartidaHistorial> consultarHistorialPorUsuario(int idUsuario) throws SQLException {
        if (idUsuario <= 0) throw new IllegalArgumentException("idUsuario debe ser positivo");
        String sql = """
                SELECT j.id_partida, j.fecha_inicio, j.fecha_fin, j.estado, j.turnos,
                       humano.resultado AS resultado_usuario,
                       humano.id_personaje_secreto AS id_personaje_usuario,
                       personaje_humano.nombre AS personaje_usuario,
                       computadora.id_personaje_secreto AS id_personaje_computadora,
                       personaje_computadora.nombre AS personaje_computadora
                FROM participantes_partida humano
                JOIN partidas j ON j.id_partida = humano.id_partida
                LEFT JOIN personajes personaje_humano
                       ON personaje_humano.id_personaje = humano.id_personaje_secreto
                LEFT JOIN participantes_partida computadora
                       ON computadora.id_partida = j.id_partida
                      AND computadora.rol = 'COMPUTADORA'
                LEFT JOIN personajes personaje_computadora
                       ON personaje_computadora.id_personaje = computadora.id_personaje_secreto
                WHERE humano.rol = 'HUMANO' AND humano.id_usuario = ?
                ORDER BY j.fecha_inicio DESC, j.id_partida DESC
                """;
        try (Connection c = ConexionSQLite.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                List<PartidaHistorial> partidas = new ArrayList<>();
                while (rs.next()) {
                    partidas.add(new PartidaHistorial(
                            rs.getInt("id_partida"), rs.getString("fecha_inicio"),
                            rs.getString("fecha_fin"), rs.getString("estado"),
                            rs.getInt("turnos"), rs.getString("resultado_usuario"),
                            nullableInt(rs, "id_personaje_usuario"), rs.getString("personaje_usuario"),
                            nullableInt(rs, "id_personaje_computadora"),
                            rs.getString("personaje_computadora")));
                }
                return partidas;
            }
        }
    }

    /** Devuelve estadísticas por ID de usuario, incluso si aún no tiene partidas finalizadas. */
    public EstadisticasUsuario consultarEstadisticasPorUsuario(int idUsuario) throws SQLException {
        if (idUsuario <= 0) throw new IllegalArgumentException("idUsuario debe ser positivo");
        String sql = """
                SELECT id_usuario, jugador, partidas, victorias, derrotas, empates
                FROM vista_estadisticas_jugador
                WHERE id_usuario = ?
                """;
        try (Connection c = ConexionSQLite.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return new EstadisticasUsuario(idUsuario, "", 0, 0, 0, 0);
                return new EstadisticasUsuario(idUsuario, rs.getString("jugador"),
                        rs.getInt("partidas"), rs.getInt("victorias"),
                        rs.getInt("derrotas"), rs.getInt("empates"));
            }
        }
    }

    private static Integer nullableInt(ResultSet rs, String columna) throws SQLException {
        int valor = rs.getInt(columna);
        return rs.wasNull() ? null : valor;
    }
}
