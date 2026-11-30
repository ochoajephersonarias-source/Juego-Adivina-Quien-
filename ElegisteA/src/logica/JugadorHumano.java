import modelo.Personaje;

/**
 * Representa al jugador humano que participa en la partida y puede declarar
 * cuál es su personaje secreto o confirmar un intento de adivinanza.
 */
public class JugadorHumano extends Participante {

    /**
     * Crea un jugador humano con su identificador y nombre.
     *
     * @param idParticipante identificador único del jugador
     * @param nombre         nombre del jugador humano
     */
    public JugadorHumano(int idParticipante, String nombre) {
        super(idParticipante, nombre);
    }

    /**
     * Verifica si el personaje objetivo coincide con el personaje secreto del jugador.
     *
     * @param objetivo personaje propuesto o declarado para comparar
     * @return {@code true} si el personaje secreto existe y coincide con {@code objetivo}
     */
    public boolean declararIdentidad(Personaje objetivo) {
        Personaje secreto = getPersonajeSecreto();
        if (secreto == null || objetivo == null) {
            return false;
        }
        return secreto.equals(objetivo) || secreto.getIdPersonaje() == objetivo.getIdPersonaje();
    }
}