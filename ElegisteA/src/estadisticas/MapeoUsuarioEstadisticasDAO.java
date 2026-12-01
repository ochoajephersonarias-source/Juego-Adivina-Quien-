package estadisticas;

import persistencia.ConexionSQLite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// Relaciona el identificador UUID de una cuenta con el ID numérico del historial.
public class MapeoUsuarioEstadisticasDAO {

    public int obtenerOCrear(String idExterno, String nombreMostrado) throws SQLException {
        if (idExterno == null || idExterno.isBlank()) {
            throw new IllegalArgumentException("El identificador de la cuenta es obligatorio.");
        }
        if (nombreMostrado == null || nombreMostrado.isBlank()) {
            throw new IllegalArgumentException("El nombre del usuario es obligatorio.");
        }

        try (Connection conexion = ConexionSQLite.abrir()) {
            try (Statement sentencia = conexion.createStatement()) {
                sentencia.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS mapeo_usuario_estadisticas (
                            id_usuario INTEGER PRIMARY KEY AUTOINCREMENT,
                            id_usuario_externo TEXT NOT NULL UNIQUE,
                            nombre_mostrado TEXT NOT NULL
                        )
                        """);
            }
            // Mantiene estos IDs separados de posibles IDs numéricos históricos de otras cuentas.
            try (PreparedStatement sentencia = conexion.prepareStatement("""
                    UPDATE sqlite_sequence
                    SET seq = CASE WHEN seq < 1000000000 THEN 1000000000 ELSE seq END
                    WHERE name = 'mapeo_usuario_estadisticas'
                    """)) {
                int filas = sentencia.executeUpdate();
                if (filas == 0) {
                    try (Statement insertar = conexion.createStatement()) {
                        insertar.executeUpdate("""
                                INSERT INTO sqlite_sequence (name, seq)
                                VALUES ('mapeo_usuario_estadisticas', 1000000000)
                                """);
                    }
                }
            }

            try (PreparedStatement sentencia = conexion.prepareStatement("""
                    INSERT INTO mapeo_usuario_estadisticas (id_usuario_externo, nombre_mostrado)
                    VALUES (?, ?)
                    ON CONFLICT(id_usuario_externo)
                    DO UPDATE SET nombre_mostrado = excluded.nombre_mostrado
                    """)) {
                sentencia.setString(1, idExterno.trim());
                sentencia.setString(2, nombreMostrado.trim());
                sentencia.executeUpdate();
            }

            try (PreparedStatement sentencia = conexion.prepareStatement("""
                    SELECT id_usuario FROM mapeo_usuario_estadisticas
                    WHERE id_usuario_externo = ?
                    """)) {
                sentencia.setString(1, idExterno.trim());
                try (ResultSet resultado = sentencia.executeQuery()) {
                    if (!resultado.next()) {
                        throw new SQLException("No se pudo recuperar el ID numérico del usuario.");
                    }
                    return resultado.getInt("id_usuario");
                }
            }
        }
    }
}
