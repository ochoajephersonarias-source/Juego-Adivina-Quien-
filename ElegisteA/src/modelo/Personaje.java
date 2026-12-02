package modelo;

import java.util.Locale;
import java.util.Objects;

/** DTO del módulo; conserva el constructor existente y añade el rasgo género. */
public class Personaje implements Adivinable {
    private final int idPersonaje;
    private final String nombre;
    private final String colorOjos;
    private final String tipoCabello;
    private final String colorCabello;
    private final String accesorios;
    private final boolean usaLentes;
    private final boolean tieneSonrisa;
    private final boolean tieneBarba;
    private final String rutaImagen;
    private final String colorPiel;
    private final String genero;

    public Personaje(int idPersonaje, String nombre, String colorOjos, String tipoCabello,
                     String colorCabello, String accesorios, boolean usaLentes,
                     boolean tieneSonrisa, boolean tieneBarba, String rutaImagen, String colorPiel) {
        this(idPersonaje, nombre, colorOjos, tipoCabello, colorCabello, accesorios,
                usaLentes, tieneSonrisa, tieneBarba, rutaImagen, colorPiel, "NO_ESPECIFICADO");
    }

    public Personaje(int idPersonaje, String nombre, String colorOjos, String tipoCabello,
                     String colorCabello, String accesorios, boolean usaLentes,
                     boolean tieneSonrisa, boolean tieneBarba, String rutaImagen,
                     String colorPiel, String genero) {
        this.idPersonaje = idPersonaje;
        this.nombre = nombre;
        this.colorOjos = colorOjos;
        this.tipoCabello = tipoCabello;
        this.colorCabello = colorCabello;
        this.accesorios = accesorios;
        this.usaLentes = usaLentes;
        this.tieneSonrisa = tieneSonrisa;
        this.tieneBarba = tieneBarba;
        this.rutaImagen = rutaImagen;
        this.colorPiel = colorPiel;
        this.genero = genero == null || genero.isBlank()
                ? "NO_ESPECIFICADO" : genero.trim().toUpperCase(Locale.ROOT);
    }

    public int getIdPersonaje() { return idPersonaje; }
    public String getNombre() { return nombre; }
    public String getColorOjos() { return colorOjos; }
    public String getTipoCabello() { return tipoCabello; }
    public String getColorCabello() { return colorCabello; }
    public String getAccesorios() { return accesorios; }
    public boolean isUsaLentes() { return usaLentes; }
    public boolean isTieneSonrisa() { return tieneSonrisa; }
    public boolean isTieneBarba() { return tieneBarba; }
    public String getRutaImagen() { return rutaImagen; }
    public String getColorPiel() { return colorPiel; }
    public String getGenero() { return genero; }

    @Override
    public boolean esCandidatoValido(Personaje candidato) {
        return candidato != null && idPersonaje == candidato.idPersonaje;
    }

    public boolean coincideCaracteristica(String categoria, String valor) {
        if (categoria == null || valor == null) {
            return false;
        }
        String cat = categoria.trim().toLowerCase(Locale.ROOT);
        String val = valor.trim().toLowerCase(Locale.ROOT);

        return switch (cat) {
            case "nombre" -> nombre != null && nombre.equalsIgnoreCase(val);
            case "colorojos", "color_ojos", "ojos" -> colorOjos != null && colorOjos.equalsIgnoreCase(val);
            case "tipocabello", "tipo_cabello" -> tipoCabello != null && tipoCabello.equalsIgnoreCase(val);
            case "colorcabello", "color_cabello", "cabello" -> colorCabello != null && colorCabello.equalsIgnoreCase(val);
            case "accesorios", "accesorio" -> accesorios != null && accesorios.equalsIgnoreCase(val);
            case "colorpiel", "color_piel", "piel" -> colorPiel != null && colorPiel.equalsIgnoreCase(val);
            case "usalentes", "usa_lentes", "lentes" -> Boolean.toString(usaLentes).equalsIgnoreCase(val);
            case "tienesonrisa", "tiene_sonrisa", "sonrisa" -> Boolean.toString(tieneSonrisa).equalsIgnoreCase(val);
            case "tienebarba", "tiene_barba", "barba" -> Boolean.toString(tieneBarba).equalsIgnoreCase(val);
            default -> false;
        };
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Personaje other)) return false;
        if (idPersonaje != 0 && other.idPersonaje != 0) {
            return idPersonaje == other.idPersonaje;
        }
        return Objects.equals(nombre, other.nombre);
    }

    @Override
    public int hashCode() {
        return idPersonaje != 0 ? Integer.hashCode(idPersonaje) : Objects.hashCode(nombre);
    }
}
