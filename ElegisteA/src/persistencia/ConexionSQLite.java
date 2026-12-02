package persistencia;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Abre la base SQLite y la inicializa con el esquema y los datos base la primera vez. */
public final class ConexionSQLite {
    private static final String DEFAULT_PATH = "data/adivina-quien.db";
    private static final int VERSION_ESQUEMA = 4;
    private static final Set<Path> basesInicializadas = ConcurrentHashMap.newKeySet();

    private ConexionSQLite() { }

    public static Connection abrir() throws SQLException {
        String path = System.getProperty("adivina.db.path", DEFAULT_PATH);
        Path archivo = Path.of(path).toAbsolutePath().normalize();
        try {
            Path directorio = archivo.getParent();
            if (directorio != null) Files.createDirectories(directorio);
        } catch (IOException e) {
            throw new SQLException("No se pudo crear el directorio de la base de datos: " + archivo, e);
        }

        Connection conexion = DriverManager.getConnection("jdbc:sqlite:" + archivo);
        try {
            try (Statement st = conexion.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
                st.execute("PRAGMA busy_timeout = 5000");
            }
            inicializarUnaVez(conexion, archivo);
            return conexion;
        } catch (SQLException e) {
            try {
                conexion.close();
            } catch (SQLException cierre) {
                e.addSuppressed(cierre);
            }
            throw e;
        }
    }

    private static void inicializarUnaVez(Connection conexion, Path archivo) throws SQLException {
        if (basesInicializadas.contains(archivo)) return;
        synchronized (ConexionSQLite.class) {
            if (basesInicializadas.contains(archivo)) return;
            ejecutarRecurso(conexion, "/db/schema.sql");
            migrarEsquema(conexion);
            ejecutarRecurso(conexion, "/db/seed.sql");
            basesInicializadas.add(archivo);
        }
    }

    /** Migra las bases gradualmente, conservando partidas y personajes existentes. */
    private static void migrarEsquema(Connection conexion) throws SQLException {
        int version;
        try (Statement st = conexion.createStatement();
             var rs = st.executeQuery("PRAGMA user_version")) {
            version = rs.next() ? rs.getInt(1) : 0;
        }
        if (version < 2) {
            if (!tieneColumnaIdUsuario(conexion)) {
                try (Statement st = conexion.createStatement()) {
                    st.execute("ALTER TABLE participantes_partida ADD COLUMN id_usuario INTEGER "
                            + "CHECK (id_usuario IS NULL OR id_usuario > 0)");
                }
            }
            ejecutarRecurso(conexion, "/db/migration-v2.sql");
            fijarVersion(conexion, 2);
        }

        if (version < 3) {
            if (!tieneColumnaGenero(conexion)) {
                try (Statement st = conexion.createStatement()) {
                    st.execute("ALTER TABLE personajes ADD COLUMN genero TEXT NOT NULL "
                            + "DEFAULT 'NO_ESPECIFICADO' "
                            + "CHECK (genero IN ('FEMENINO', 'MASCULINO', 'NO_ESPECIFICADO'))");
                }
            }
            ejecutarRecurso(conexion, "/db/migration-v3.sql");
            fijarVersion(conexion, 3);
        }

        if (version < 4) {
            ejecutarRecurso(conexion, "/db/migration-v4.sql");
            fijarVersion(conexion, 4);
        }
    }

    private static void fijarVersion(Connection conexion, int version) throws SQLException {
        try (Statement st = conexion.createStatement()) {
            st.execute("PRAGMA user_version = " + version);
        }
    }

    private static boolean tieneColumnaIdUsuario(Connection conexion) throws SQLException {
        try (Statement st = conexion.createStatement();
             var rs = st.executeQuery("PRAGMA table_info(participantes_partida)")) {
            while (rs.next()) {
                if ("id_usuario".equalsIgnoreCase(rs.getString("name"))) return true;
            }
            return false;
        }
    }

    private static boolean tieneColumnaGenero(Connection conexion) throws SQLException {
        try (Statement st = conexion.createStatement();
             var rs = st.executeQuery("PRAGMA table_info(personajes)")) {
            while (rs.next()) {
                if ("genero".equalsIgnoreCase(rs.getString("name"))) return true;
            }
            return false;
        }
    }

    private static void ejecutarRecurso(Connection conexion, String recurso) throws SQLException {
        try (InputStream in = ConexionSQLite.class.getResourceAsStream(recurso)) {
            if (in == null) throw new SQLException("No se encontró el recurso " + recurso);
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            try (Statement st = conexion.createStatement()) {
                for (String sentencia : sql.split(";")) {
                    if (!sentencia.isBlank()) st.execute(sentencia);
                }
            }
        } catch (IOException e) {
            throw new SQLException("No se pudo leer el recurso " + recurso, e);
        }
    }
}
