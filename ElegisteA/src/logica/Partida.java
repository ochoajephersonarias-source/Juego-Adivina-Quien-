import java.util.ArrayList;
import java.util.List;
import modelo.Personaje;

/**
 * Coordina el estado y el flujo general de una partida entre el jugador humano
 * y la inteligencia de la computadora.
 */
public class Partida {

    private int turnoActual;
    private JugadorHumano jugadorHumano;
    private InteligenciaComputadora computadora;
    private List<Personaje> personajes;
    private boolean partidaFinalizada;

    /**
     * Crea una partida con los participantes y el listado de personajes disponibles.
     *
     * @param jugadorHumano participante humano
     * @param computadora   oponente controlado por la computadora
     * @param personajes    lista de personajes del juego
     */
    public Partida(JugadorHumano jugadorHumano,
                   InteligenciaComputadora computadora,
                   List<Personaje> personajes) {
        this.jugadorHumano = jugadorHumano;
        this.computadora = computadora;
        this.personajes = (personajes != null)
                ? new ArrayList<>(personajes)
                : new ArrayList<>();
        this.turnoActual = 0;
        this.partidaFinalizada = false;
    }

    /**
     * Inicializa el contador de turnos y el estado base de la partida.
     */
    public void iniciarPartida() {
        this.turnoActual = 1;
        this.partidaFinalizada = false;
    }

    /**
     * Verifica si ya existe una condición de victoria en la partida.
     *
     * @return {@code true} si la partida ya finalizó o queda un solo candidato en la computadora
     */
    public boolean verificarGanador() {
        if (partidaFinalizada) {
            return true;
        }
        if (computadora != null && computadora.getCandidatosRestantes() != null
                && computadora.getCandidatosRestantes().size() == 1) {
            partidaFinalizada = true;
            return true;
        }
        return false;
    }

    public void avanzarTurno() {
        this.turnoActual++;
    }

    public int getTurnoActual() {
        return turnoActual;
    }

    public JugadorHumano getJugadorHumano() {
        return jugadorHumano;
    }

    public InteligenciaComputadora getComputadora() {
        return computadora;
    }

    public List<Personaje> getPersonajes() {
        return personajes;
    }
}
