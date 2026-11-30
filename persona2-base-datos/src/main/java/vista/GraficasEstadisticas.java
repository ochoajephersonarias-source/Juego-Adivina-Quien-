package vista;

import modelo.EstadisticasJugador;
import modelo.PartidaHistorial;
import modelo.ResultadoPartida;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import servicio.ServicioEstadisticas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

// Construye gráficos a partir de registros leídos del historial.
public final class GraficasEstadisticas {
    private GraficasEstadisticas() { }

    public static JFreeChart crearGraficaResultados(EstadisticasJugador estadisticas) {
        DefaultPieDataset<String> datos = new DefaultPieDataset<>();
        datos.setValue("Victorias", estadisticas.victorias());
        datos.setValue("Derrotas", estadisticas.derrotas());
        datos.setValue("Empates", estadisticas.empates());
        return ChartFactory.createPieChart("Partidas ganadas, perdidas y empatadas", datos,
                true, true, false);
    }

    public static JFreeChart crearGraficaPersonajes(
            List<PartidaHistorial> historial,
            ServicioEstadisticas servicio
    ) {
        DefaultCategoryDataset datos = new DefaultCategoryDataset();
        Map<String, Integer> conteos = servicio.contarPersonajesElegidos(historial);
        conteos.forEach((personaje, veces) -> datos.addValue(veces, "Elecciones", personaje));
        return ChartFactory.createBarChart("Personajes elegidos", "Personaje", "Partidas",
                datos, PlotOrientation.VERTICAL, false, true, false);
    }

    public static JFreeChart crearGraficaRendimiento(List<PartidaHistorial> historial) {
        DefaultCategoryDataset datos = new DefaultCategoryDataset();
        List<PartidaHistorial> cronologico = new ArrayList<>(historial);
        Collections.reverse(cronologico);

        int victorias = 0;
        for (int i = 0; i < cronologico.size(); i++) {
            PartidaHistorial partida = cronologico.get(i);
            if (partida.resultado() == ResultadoPartida.VICTORIA) victorias++;
            double porcentaje = (victorias * 100.0) / (i + 1);
            String fecha = partida.fechaFin() == null ? "" : partida.fechaFin()
                    .replace('T', ' ').replace("Z", "");
            if (fecha.length() > 19) fecha = fecha.substring(0, 19);
            datos.addValue(porcentaje, "Porcentaje acumulado de victorias",
                    (i + 1) + ". " + fecha + " (#" + partida.idPartida() + ")");
        }

        return ChartFactory.createLineChart("Rendimiento histórico", "Partida", "Victorias (%)",
                datos, PlotOrientation.VERTICAL, true, true, false);
    }
}
