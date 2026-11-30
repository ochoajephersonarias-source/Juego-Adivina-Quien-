
import modelo.Personaje;

/**
 * Representa una pregunta del juego asociada a una categoría, un valor esperado
 * y el enunciado que se muestra en pantalla.
 */
public class Pregunta {

    private String categoria;
    private String valorEsperado;
    private String textoPregunta;

    /**
     * Crea una nueva pregunta con sus datos principales.
     *
     * @param categoria     categoría o característica a evaluar
     * @param valorEsperado valor esperado para considerar la respuesta afirmativa
     * @param textoPregunta texto de la pregunta a mostrar
     */
    public Pregunta(String categoria, String valorEsperado, String textoPregunta) {
        this.categoria = categoria;
        this.valorEsperado = valorEsperado;
        this.textoPregunta = textoPregunta;
    }

    /**
     * Evalúa si un personaje coincide con esta pregunta.
     *
     * @param personaje personaje a evaluar
     * @return {@code true} si el personaje cumple con la pregunta, {@code false} en caso contrario
     */
    public boolean evaluar(Personaje personaje) {
        if (personaje == null || categoria == null || valorEsperado == null) {
            return false;
        }
        return personaje.coincideCarasteristica(categoria, valorEsperado);
    }

    public String getCategoria() {
        return categoria;
    }

    public String getValorEsperado() {
        return valorEsperado;
    }

    public String getTextoPregunta() {
        return textoPregunta;
    }
}