package servicio;

import modelo.EstadisticasJugador;
import modelo.ResultadoPartida;
import persistencia.EstadisticasUsuario;
import persistencia.PartidaDAO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Calcula indicadores a partir del historial y resumen consultados en SQLite.
public class ServicioEstadisticas {
    private final PartidaDAO partidaDAO;

    public ServicioEstadisticas() {
        this(new PartidaDAO());
    }

    public ServicioEstadisticas(PartidaDAO partidaDAO) {
        this.partidaDAO = partidaDAO;
    }

    // Obtiene únicamente las partidas finalizadas del usuario.
    public List<modelo.PartidaHistorial> obtenerHistorial(int idUsuario) throws SQLException {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("idUsuario debe ser positivo.");
        }

        return partidaDAO.consultarHistorialPorUsuario(idUsuario).stream()
                .filter(partida -> "FINALIZADA".equals(partida.estado())
                        && partida.resultadoUsuario() != null)
                .map(partida -> new modelo.PartidaHistorial(
                        partida.idPartida(),
                        partida.fechaFin(),
                        partida.turnos(),
                        partida.personajeUsuario(),
                        partida.personajeComputadora(),
                        ResultadoPartida.valueOf(partida.resultadoUsuario())
                ))
                .toList();
    }

    // Usa los totales agrupados por id_usuario que prepara Persona 2.
    public EstadisticasUsuario obtenerEstadisticasPersistidas(int idUsuario) throws SQLException {
        return partidaDAO.consultarEstadisticasPorUsuario(idUsuario);
    }

    // Combina el resumen de SQLite con indicadores calculados desde el historial.
    public EstadisticasJugador calcular(
            List<modelo.PartidaHistorial> historial,
            EstadisticasUsuario resumenPersistido
    ) {
        int racha = 0;
        for (modelo.PartidaHistorial partida : historial) {
            if (partida.resultado() != ResultadoPartida.VICTORIA) break;
            racha++;
        }

        Map<String, Integer> selecciones = contarPersonajesElegidos(historial);
        int maximo = selecciones.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        List<String> masElegidos = selecciones.entrySet().stream()
                .filter(e -> e.getValue() == maximo && maximo > 0)
                .map(Map.Entry::getKey)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();

        int total = resumenPersistido.partidas();
        double porcentaje = total == 0
                ? 0.0
                : redondearUnaDecimal(resumenPersistido.victorias() * 100.0 / total);
        double promedioTurnos = historial.isEmpty()
                ? 0.0
                : (double) historial.stream().mapToInt(modelo.PartidaHistorial::turnos).sum()
                    / historial.size();

        return new EstadisticasJugador(
                total,
                resumenPersistido.victorias(),
                resumenPersistido.derrotas(),
                resumenPersistido.empates(),
                porcentaje,
                promedioTurnos,
                masElegidos,
                maximo,
                racha
        );
    }

    // Alternativa útil para calcular el resumen solo con una lista ya cargada.
    public EstadisticasJugador calcular(List<modelo.PartidaHistorial> historial) {
        int victorias = 0;
        int derrotas = 0;
        int empates = 0;
        for (modelo.PartidaHistorial partida : historial) {
            if (partida.resultado() == ResultadoPartida.VICTORIA) victorias++;
            else if (partida.resultado() == ResultadoPartida.DERROTA) derrotas++;
            else if (partida.resultado() == ResultadoPartida.EMPATE) empates++;
        }
        return calcular(historial, new EstadisticasUsuario(
                0, "", historial.size(), victorias, derrotas, empates
        ));
    }

    // Conteo de personajes del jugador, ordenado del más elegido al menos elegido. */
    public Map<String, Integer> contarPersonajesElegidos(List<modelo.PartidaHistorial> historial) {
        Map<String, Integer> canonicos = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (modelo.PartidaHistorial partida : historial) {
            String nombre = partida.personajeJugador();
            if (nombre == null || nombre.isBlank()) continue;
            canonicos.merge(nombre.trim(), 1, Integer::sum);
        }

        List<Map.Entry<String, Integer>> ordenados = new ArrayList<>(canonicos.entrySet());
        ordenados.sort(Comparator.<Map.Entry<String, Integer>>comparingInt(Map.Entry::getValue)
                .reversed()
                .thenComparing(Map.Entry::getKey, String.CASE_INSENSITIVE_ORDER));

        Map<String, Integer> resultado = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entrada : ordenados) {
            resultado.put(entrada.getKey(), entrada.getValue());
        }
        return resultado;
    }

    private static double redondearUnaDecimal(double valor) {
        return Math.round(valor * 10.0) / 10.0;
    }
}
