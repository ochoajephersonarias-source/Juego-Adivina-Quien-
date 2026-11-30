package servicio;

import modelo.EstadisticasJugador;
import modelo.PartidaHistorial;
import modelo.ResultadoPartida;
import persistencia.HistorialPartidaDAO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Calcula indicadores usando las partidas leídas desde SQLite.
public class ServicioEstadisticas {
    private final HistorialPartidaDAO historialDAO;

    public ServicioEstadisticas() {
        this(new HistorialPartidaDAO());
    }

    public ServicioEstadisticas(HistorialPartidaDAO historialDAO) {
        this.historialDAO = historialDAO;
    }

    public List<PartidaHistorial> obtenerHistorial(String nombreJugador) throws SQLException {
        return historialDAO.obtenerHistorial(nombreJugador);
    }

    public EstadisticasJugador obtenerEstadisticas(String nombreJugador) throws SQLException {
        return calcular(obtenerHistorial(nombreJugador));
    }

    public EstadisticasJugador calcular(List<PartidaHistorial> historial) {
        int victorias = 0;
        int derrotas = 0;
        int empates = 0;
        long sumaTurnos = 0;

        for (PartidaHistorial partida : historial) {
            if (partida.resultado() == ResultadoPartida.VICTORIA) victorias++;
            else if (partida.resultado() == ResultadoPartida.DERROTA) derrotas++;
            else if (partida.resultado() == ResultadoPartida.EMPATE) empates++;
            sumaTurnos += partida.turnos();
        }

        int total = historial.size();
        double porcentaje = total == 0 ? 0.0 : redondearUnaDecimal(victorias * 100.0 / total);
        double promedioTurnos = total == 0 ? 0.0 : (double) sumaTurnos / total;

        Map<String, Integer> selecciones = contarPersonajesElegidos(historial);
        int maximo = selecciones.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        List<String> masElegidos = selecciones.entrySet().stream()
                .filter(e -> e.getValue() == maximo && maximo > 0)
                .map(Map.Entry::getKey)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();

        // El DAO devuelve el historial de más reciente a más antiguo.
        int racha = 0;
        for (PartidaHistorial partida : historial) {
            if (partida.resultado() != ResultadoPartida.VICTORIA) break;
            racha++;
        }

        return new EstadisticasJugador(
                total, victorias, derrotas, empates, porcentaje, promedioTurnos,
                masElegidos, maximo, racha
        );
    }

    // Devuelve conteos ordenados por nombre para gráficas y tablas.
    public Map<String, Integer> contarPersonajesElegidos(List<PartidaHistorial> historial) {
        Map<String, Integer> canonicos = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (PartidaHistorial partida : historial) {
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
