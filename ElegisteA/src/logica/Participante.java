package logica;

import logica.modelo.Personaje;

/**
 * Clase base abstracta que representa a un participante del juego
 * (jugador humano o inteligencia de la computadora).
 */
public abstract class Participante {

    private int idParticipante;
    private String nombre;
    protected Personaje personajeSecreto;

    /**
     * Crea un participante con su identificador y nombre inicial.
     *
     * @param idParticipante identificador único del participante
     * @param nombre         nombre visible del participante
     */
    public Participante(int idParticipante, String nombre) {
        this.idParticipante = idParticipante;
        this.nombre = nombre;
    }

    /**
     * Asigna el personaje secreto que el participante deberá defender.
     *
     * @param personaje personaje secreto elegido
     */
    public void seleccionarPersonaje(Personaje personaje) {
        this.personajeSecreto = personaje;
    }

    /**
     * Responde si el personaje secreto cumple con la pregunta formulada.
     *
     * @param pregunta pregunta a evaluar contra el personaje secreto
     * @return {@code true} si el personaje secreto coincide con la pregunta, {@code false} en caso contrario
     */
    public boolean responderPregunta(Pregunta pregunta) {
        if (pregunta == null || personajeSecreto == null) {
            return false;
        }
        return pregunta.evaluar(personajeSecreto);
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getIdParticipante() {
        return idParticipante;
    }

    public String getNombre() {
        return nombre;
    }

    public Personaje getPersonajeSecreto() {
        return personajeSecreto;
    }
}