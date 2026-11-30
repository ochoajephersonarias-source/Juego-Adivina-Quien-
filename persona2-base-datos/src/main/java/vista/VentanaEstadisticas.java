package vista;

import modelo.EstadisticasJugador;
import modelo.PartidaHistorial;
import servicio.ServicioEstadisticas;
import org.jfree.chart.ChartPanel;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

// Ventana de historial y estadísticas del jugador indicado
public class VentanaEstadisticas extends JFrame {
    private final String nombreJugador;
    private final ServicioEstadisticas servicio;
    private final JPanel resumen = new JPanel(new GridLayout(0, 2, 12, 8));
    private final JPanel graficas = new JPanel(new GridLayout(2, 2, 8, 8));
    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new Object[]{"Fecha", "Resultado", "Personaje jugador", "Personaje computadora", "Turnos"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public VentanaEstadisticas(String nombreJugador) throws SQLException {
        this(nombreJugador, new ServicioEstadisticas());
    }

    public VentanaEstadisticas(String nombreJugador, ServicioEstadisticas servicio) throws SQLException {
        if (nombreJugador == null || nombreJugador.isBlank()) {
            throw new IllegalArgumentException("Se necesita el nombre del jugador.");
        }
        this.nombreJugador = nombreJugador;
        this.servicio = servicio;

        setTitle("Estadísticas e historial - " + nombreJugador);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1050, 720);
        setLocationRelativeTo(null);

        JTable tabla = new JTable(modeloTabla);
        tabla.setAutoCreateRowSorter(true);
        resumen.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        graficas.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Resumen", new JScrollPane(resumen));
        pestanas.addTab("Historial", new JScrollPane(tabla));
        pestanas.addTab("Gráficas", new JScrollPane(graficas));
        add(pestanas, BorderLayout.CENTER);

        actualizarDatos();
    }

    // Vuelve a leer SQLite, se puede llamar al regresar de una partida.
    public void actualizarDatos() throws SQLException {
        List<PartidaHistorial> historial = servicio.obtenerHistorial(nombreJugador);
        EstadisticasJugador estadisticas = servicio.calcular(historial);

        resumen.removeAll();
        agregarDato("Jugador", nombreJugador);
        agregarDato("Partidas jugadas", Integer.toString(estadisticas.totalPartidas()));
        agregarDato("Victorias", Integer.toString(estadisticas.victorias()));
        agregarDato("Derrotas", Integer.toString(estadisticas.derrotas()));
        agregarDato("Empates", Integer.toString(estadisticas.empates()));
        agregarDato("Porcentaje de victorias", formato(estadisticas.porcentajeVictorias()) + "%");
        agregarDato("Promedio de turnos", formato(estadisticas.promedioTurnos()));
        agregarDato("Racha actual de victorias", Integer.toString(estadisticas.rachaActualVictorias()));
        String personajes = estadisticas.personajesMasElegidos().isEmpty()
                ? "Sin partidas registradas"
                : String.join(", ", estadisticas.personajesMasElegidos())
                    + " (" + estadisticas.vecesPersonajeMasElegido() + ")";
        agregarDato("Personaje(s) más elegido(s)", personajes);

        modeloTabla.setRowCount(0);
        for (PartidaHistorial partida : historial) {
            modeloTabla.addRow(new Object[]{
                    partida.fechaFin(),
                    partida.resultado(),
                    valorNoDisponible(partida.personajeJugador()),
                    valorNoDisponible(partida.personajeComputadora()),
                    partida.turnos()
            });
        }

        graficas.removeAll();
        graficas.add(new ChartPanel(GraficasEstadisticas.crearGraficaResultados(estadisticas)));
        graficas.add(new ChartPanel(GraficasEstadisticas.crearGraficaPersonajes(historial, servicio)));
        graficas.add(new ChartPanel(GraficasEstadisticas.crearGraficaRendimiento(historial)));

        resumen.revalidate();
        resumen.repaint();
        graficas.revalidate();
        graficas.repaint();
    }

    private void agregarDato(String etiqueta, String valor) {
        resumen.add(new JLabel(etiqueta + ":"));
        resumen.add(new JLabel(valor));
    }

    private static String formato(double valor) {
        return String.format(Locale.getDefault(), "%.1f", valor);
    }

    private static String valorNoDisponible(String valor) {
        return valor == null || valor.isBlank() ? "(no disponible)" : valor;
    }

    public static void mostrar(String nombreJugador) {
        try {
            new VentanaEstadisticas(nombreJugador).setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null,
                    "No se pudieron cargar las estadísticas: " + ex.getMessage(),
                    "Error de base de datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Punto de entrada para abrir la ventana directamente desde IntelliJ. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String nombre = JOptionPane.showInputDialog(
                    null,
                    "Escribe el nombre de usuario para consultar su historial:",
                    "Estadísticas del jugador",
                    JOptionPane.QUESTION_MESSAGE
            );

            if (nombre != null && !nombre.isBlank()) {
                mostrar(nombre.trim());
            }
        });
    }
}
