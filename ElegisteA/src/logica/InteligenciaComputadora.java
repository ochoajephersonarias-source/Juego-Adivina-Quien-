package logica;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import logica.modelo.Personaje;

/**
 * Representa al oponente controlado por la computadora, manteniendo la lista
 * de personajes candidatos restantes para formular preguntas sin repetir y filtrar opciones.
 */
public class InteligenciaComputadora extends Participante {

    private List<Personaje> candidatosRestantes;
    private final Set<Pregunta> preguntasRealizadas;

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
        this.preguntasRealizadas = new HashSet<>();
    }

    /**
     * Reinicia la lista de candidatos y el historial de preguntas para una nueva partida.
     *
     * @param candidatos lista completa de personajes disponibles
     */
    public void reiniciarEstado(List<Personaje> candidatos) {
        this.candidatosRestantes = (candidatos != null)
                ? new ArrayList<>(candidatos)
                : new ArrayList<>();
        this.preguntasRealizadas.clear();
    }

    /**
     * Genera la siguiente pregunta no repetida a partir de los candidatos restantes.
     *
     * @return una {@link Pregunta} para filtrar candidatos, o {@code null} si no quedan preguntas útiles
     */
    public Pregunta formularPregunta() {
        if (candidatosRestantes == null || candidatosRestantes.isEmpty()) {
            return null;
        }

        List<Pregunta> candidatas = generarPreguntasPosibles();
        for (Pregunta candidata : candidatas) {
            if (!preguntasRealizadas.contains(candidata)) {
                preguntasRealizadas.add(candidata);
                return candidata;
            }
        }
        return null;
    }

    /**
     * Determina si conviene que la computadora declare identidad en este momento.
     *
     * @return {@code true} si queda exactamente un candidato posible
     */
    public boolean debeDeclararIdentidad() {
        return candidatosRestantes != null && candidatosRestantes.size() == 1;
    }

    /**
     * Devuelve el personaje candidato final cuando solo queda uno en la lista.
     *
     * @return único candidato restante, o {@code null} si no aplica
     */
    public Personaje obtenerPersonajeADeclarar() {
        if (debeDeclararIdentidad()) {
            return candidatosRestantes.get(0);
        }
        return null;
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
        preguntasRealizadas.add(pregunta);
        candidatosRestantes.removeIf(candidato -> pregunta.evaluar(candidato) != respuesta);
        return true;
    }

    private List<Pregunta> generarPreguntasPosibles() {
        List<Pregunta> posibles = new ArrayList<>();
        for (Personaje p : candidatosRestantes) {
            if (p.getColorCabello() != null && !p.getColorCabello().isBlank()) {
                posibles.add(new Pregunta(
                        "colorcabello",
                        p.getColorCabello(),
                        "¿El personaje tiene el cabello de color " + p.getColorCabello() + "?"
                ));
            }
            if (p.getTipoCabello() != null && !p.getTipoCabello().isBlank()) {
                posibles.add(new Pregunta(
                        "tipocabello",
                        p.getTipoCabello(),
                        "¿El personaje tiene el cabello " + p.getTipoCabello() + "?"
                ));
            }
            if (p.getColorOjos() != null && !p.getColorOjos().isBlank()) {
                posibles.add(new Pregunta(
                        "colorojos",
                        p.getColorOjos(),
                        "¿El personaje tiene los ojos de color " + p.getColorOjos() + "?"
                ));
            }
            if (p.getColorPiel() != null && !p.getColorPiel().isBlank()) {
                posibles.add(new Pregunta(
                        "colorpiel",
                        p.getColorPiel(),
                        "¿El personaje tiene piel de tono " + p.getColorPiel() + "?"
                ));
            }
            if (p.getAccesorios() != null && !p.getAccesorios().isBlank()
                    && !"ninguno".equalsIgnoreCase(p.getAccesorios().trim())) {
                posibles.add(new Pregunta(
                        "accesorios",
                        p.getAccesorios(),
                        "¿El personaje usa " + p.getAccesorios() + "?"
                ));
            }
            posibles.add(new Pregunta(
                    "usalentes",
                    String.valueOf(p.isUsaLentes()),
                    p.isUsaLentes() ? "¿El personaje usa lentes?" : "¿El personaje no usa lentes?"
            ));
            posibles.add(new Pregunta(
                    "tienesonrisa",
                    String.valueOf(p.isTieneSonrisa()),
                    p.isTieneSonrisa() ? "¿El personaje está sonriendo?" : "¿El personaje no está sonriendo?"
            ));
            posibles.add(new Pregunta(
                    "tienebarba",
                    String.valueOf(p.isTieneBarba()),
                    p.isTieneBarba() ? "¿El personaje tiene barba?" : "¿El personaje no tiene barba?"
            ));
        }
        return posibles;
    }

    public List<Personaje> getCandidatosRestantes() {
        return candidatosRestantes;
    }

    public Set<Pregunta> getPreguntasRealizadas() {
        return preguntasRealizadas;
    }
}