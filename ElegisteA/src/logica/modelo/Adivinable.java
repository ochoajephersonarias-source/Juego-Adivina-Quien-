package logica.modelo;

/**
 * Define el contrato para evaluar si un personaje candidato es válido dentro del juego.
 */
public interface Adivinable {

    /**
     * Evalúa si el personaje candidato cumple con las condiciones de validez.
     *
     * @param candidato personaje a evaluar
     * @return {@code true} si el candidato es válido, {@code false} en caso contrario
     */
    boolean esCandidatoValido(Personaje candidato);
}