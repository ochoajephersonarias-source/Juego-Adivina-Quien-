package modelo;

import java.util.List;

// Resumen calculado a partir del historial real de un jugador
public record EstadisticasJugador(
        int totalPartidas,
        int victorias,
        int derrotas,
        int empates,
        double porcentajeVictorias,
        double promedioTurnos,
        List<String> personajesMasElegidos,
        int vecesPersonajeMasElegido,
        int rachaActualVictorias
) {
    public EstadisticasJugador {
        personajesMasElegidos = List.copyOf(personajesMasElegidos);
    }
}
