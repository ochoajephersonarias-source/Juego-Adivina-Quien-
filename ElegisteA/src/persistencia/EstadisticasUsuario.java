package persistencia;

/** Estadísticas acumuladas para un id_usuario concreto. */
public record EstadisticasUsuario(
        int idUsuario,
        String nombreMostrado,
        int partidas,
        int victorias,
        int derrotas,
        int empates) {
}
