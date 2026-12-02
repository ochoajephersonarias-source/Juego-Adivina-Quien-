package persistencia;

/** Vista de una partida desde el historial del usuario humano. */
public record PartidaHistorial(
        int idPartida,
        String fechaInicio,
        String fechaFin,
        String estado,
        int turnos,
        String resultadoUsuario,
        Integer idPersonajeUsuario,
        String personajeUsuario,
        Integer idPersonajeComputadora,
        String personajeComputadora) {
}
