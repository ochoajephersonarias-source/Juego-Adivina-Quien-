package logica;

import java.util.Objects;
import logica.modelo.Personaje;

/**
 * Representa una pregunta del juego asociada a una categoría, un valor esperado
 * y el enunciado que se muestra en pantalla.
 */
public class Pregunta {

    private String categoria;
    private String valorEsperado;
    private String textoPregunta;

    public Pregunta(String categoria, String valorEsperado, String textoPregunta) {
        this.categoria = categoria;
        this.valorEsperado = valorEsperado;
        this.textoPregunta = textoPregunta;
    }

    public boolean evaluar(Personaje personaje) {
        if (personaje == null || categoria == null || valorEsperado == null) {
            return false;
        }
        return personaje.coincideCaracteristica(categoria, valorEsperado);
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pregunta other)) return false;
        String catA = categoria != null ? categoria.trim().toLowerCase() : null;
        String catB = other.categoria != null ? other.categoria.trim().toLowerCase() : null;
        String valA = valorEsperado != null ? valorEsperado.trim().toLowerCase() : null;
        String valB = other.valorEsperado != null ? other.valorEsperado.trim().toLowerCase() : null;
        return Objects.equals(catA, catB) && Objects.equals(valA, valB);
    }

    @Override
    public int hashCode() {
        String cat = categoria != null ? categoria.trim().toLowerCase() : null;
        String val = valorEsperado != null ? valorEsperado.trim().toLowerCase() : null;
        return Objects.hash(cat, val);
    }
}
