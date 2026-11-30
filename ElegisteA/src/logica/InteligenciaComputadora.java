import java.util.ArrayList;
import java.util.List;
import modelo.Personaje;

/**
 * Representa al oponente controlado por la computadora, manteniendo la lista
 * de personajes candidatos restantes para formular preguntas y filtrar opciones.
 */
public class InteligenciaComputadora extends Participante {

    private List<Personaje> candidatosRestantes;

    /**
     * Crea una inteligencia artificial con su identificador, nombre y lista inicial de candidatos.
     *
     * @param idParticipante identificador único del participante
     * @param nombre         nombre de la computadora
     * @param candidatos     lista inicial de personajes del tablero
     */
    public InteligenciaComputadora(int idParticipante, String nombre, List<Personaje> candidatos) {
        super(idParticipante, nombre);
        this.candidatosRestantes = (candidatos != null)
                ? new ArrayList<>(candidatos)
                : new ArrayList<>();
    }

    /**
     * Genera la siguiente pregunta a partir de los candidatos restantes.
     *
     * @return una {@link Pregunta} para filtrar candidatos, o {@code null} si no quedan candidatos
     */
    public Pregunta formularPregunta() {
        if (candidatosRestantes == null || candidatosRestantes.isEmpty()) {
            return null;
        }
        Personaje referencia = candidatosRestantes.get(0);
        if (referencia.getColorCabello() != null && !referencia.getColorCabello().isBlank()) {
            return new Pregunta(
                    "colorcabello",
                    referencia.getColorCabello(),
                    "¿El personaje tiene el cabello de color " + referencia.getColorCabello() + "?"
            );
        }
        return new Pregunta(
                "usalentes",
                String.valueOf(referencia.isUsaLentes()),
                referencia.isUsaLentes() ? "¿El personaje usa lentes?" : "¿El personaje no usa lentes?"
        );
    }

    /**
     * Actualiza la lista de candidatos restantes según la pregunta realizada y la respuesta obtenida.
     *
     * @param pregunta  pregunta formulada
     * @param respuesta {@code true} si el oponente respondió afirmativamente, {@code false} si respondió no
     * @return {@code true} si la lista de candidatos fue actualizada, {@code false} si faltan datos
     */
    public boolean actualizarCandidatos(Pregunta pregunta, boolean respuesta) {
        if (pregunta == null || candidatosRestantes == null) {
            return false;
        }
        candidatosRestantes.removeIf(candidato -> pregunta.evaluar(candidato) != respuesta);
        return true;
    }

    public List<Personaje> getCandidatosRestantes() {
        return candidatosRestantes;
    }
}