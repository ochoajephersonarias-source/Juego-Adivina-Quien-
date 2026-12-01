package logica;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import logica.modelo.Personaje;
import logica.modelo.ResultadoPartida;

/**
 * Coordina el estado, los turnos, las preguntas, el descarte y la finalización
 * de una partida entre el jugador humano y la inteligencia de la computadora.
 */
public class Partida {

    public static final int TURNO_JUGADOR = 1;
    public static final int TURNO_COMPUTADORA = 2;

    private int turnoActual;
    private int numeroTurno;
    private JugadorHumano jugadorHumano;
    private InteligenciaComputadora computadora;
    private List<Personaje> personajes;
    private List<Personaje> candidatosJugador;
    private Participante ganador;
    private ResultadoPartida resultadoPartida;
    private boolean partidaFinalizada;
    private final Random random;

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
        this.candidatosJugador = new ArrayList<>(this.personajes);
        this.turnoActual = 0;
        this.numeroTurno = 0;
        this.ganador = null;
        this.resultadoPartida = null;
        this.partidaFinalizada = false;
        this.random = new Random();
    }

    /**
     * Inicializa la partida, reinicia los candidatos y asigna quién inicia el primer turno.
     */
    public void iniciarPartida() {
        this.candidatosJugador = new ArrayList<>(this.personajes);
        if (computadora != null) {
            computadora.reiniciarEstado(this.personajes);
        }
        this.ganador = null;
        this.resultadoPartida = null;
        this.partidaFinalizada = false;
        this.numeroTurno = 1;
        this.turnoActual = random.nextBoolean() ? TURNO_JUGADOR : TURNO_COMPUTADORA;
    }

    /**
     * Alterna el turno entre el jugador humano y la computadora e incrementa el contador de turnos.
     */
    public void alternarTurno() {
        if (partidaFinalizada) {
            return;
        }
        this.turnoActual = (this.turnoActual == TURNO_JUGADOR)
                ? TURNO_COMPUTADORA
                : TURNO_JUGADOR;
        avanzarTurno();
    }

    /**
     * Incrementa el contador de turnos transcurridos.
     */
    public void avanzarTurno() {
        this.numeroTurno++;
    }

    public boolean esTurnoJugador() {
        return !partidaFinalizada && turnoActual == TURNO_JUGADOR;
    }

    public boolean esTurnoComputadora() {
        return !partidaFinalizada && turnoActual == TURNO_COMPUTADORA;
    }

    /**
     * Evalúa una pregunta realizada por el jugador contra el personaje secreto
     * de la computadora.
     *
     * @param pregunta pregunta formulada por el jugador
     * @return {@code true} si el personaje secreto de la computadora cumple la condición
     */
    public boolean responderPreguntaComputadora(Pregunta pregunta) {
        if (partidaFinalizada || pregunta == null || computadora == null) {
            return false;
        }
        return computadora.responderPregunta(pregunta);
    }

    /**
     * Filtra automáticamente los candidatos restantes del jugador según la respuesta
     * obtenida al preguntar sobre el personaje de la computadora.
     *
     * @param pregunta  pregunta realizada
     * @param respuesta respuesta afirmativa o negativa de la computadora
     * @return lista actualizada de candidatos del jugador
     */
    public List<Personaje> filtrarCandidatosJugador(Pregunta pregunta, boolean respuesta) {
        if (pregunta == null) {
            return candidatosJugador;
        }
        List<Personaje> filtrados = new ArrayList<>();
        for (Personaje candidato : candidatosJugador) {
            if (pregunta.evaluar(candidato) == respuesta) {
                filtrados.add(candidato);
            }
        }
        this.candidatosJugador = filtrados;
        return this.candidatosJugador;
    }

    /**
     * Evalúa una pregunta formulada por la computadora contra el personaje secreto
     * del jugador humano y actualiza los candidatos de la computadora.
     *
     * @param pregunta pregunta formulada por la computadora
     * @return {@code true} si el personaje secreto del jugador cumple la pregunta
     */
    public boolean procesarPreguntaComputadora(Pregunta pregunta) {
        if (partidaFinalizada || pregunta == null || jugadorHumano == null || computadora == null) {
            return false;
        }
        boolean respuesta = jugadorHumano.responderPregunta(pregunta);
        computadora.actualizarCandidatos(pregunta, respuesta);
        return respuesta;
    }

    /**
     * Verifica si un participante adivina correctamente el personaje secreto del rival.
     * Si acierta, finaliza la partida y asigna el ganador.
     *
     * @param declarante       participante que realiza la declaración
     * @param personajeElegido personaje sospechoso declarado
     * @return {@code true} si la declaración coincide con el personaje secreto del rival
     */
    public boolean declararIdentidad(Participante declarante, Personaje personajeElegido) {
        if (partidaFinalizada || declarante == null || personajeElegido == null) {
            return false;
        }

        Participante rival = (declarante == jugadorHumano) ? computadora : jugadorHumano;
        if (rival == null || rival.getPersonajeSecreto() == null) {
            return false;
        }

        boolean acierto = personajeElegido.equals(rival.getPersonajeSecreto());
        if (acierto) {
            this.ganador = declarante;
            this.partidaFinalizada = true;
            this.resultadoPartida = (declarante == jugadorHumano)
                    ? ResultadoPartida.VICTORIA
                    : ResultadoPartida.DERROTA;
        }
        return acierto;
    }

    /**
     * Verifica si ya existe una condición de cierre en la partida.
     *
     * @return {@code true} si la partida ya finalizó o si ya se determinó un ganador
     */
    public boolean verificarGanador() {
        return partidaFinalizada || ganador != null;
    }

    public int getTurnoActual() {
        return turnoActual;
    }

    public int getNumeroTurno() {
        return numeroTurno;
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

    public List<Personaje> getCandidatosJugador() {
        return candidatosJugador;
    }

    public Participante getGanador() {
        return ganador;
    }

    public ResultadoPartida getResultadoPartida() {
        return resultadoPartida;
    }

    public boolean isPartidaFinalizada() {
        return partidaFinalizada;
    }
}