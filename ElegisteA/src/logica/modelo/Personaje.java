package logica.modelo;

import java.util.Objects;

public class Personaje implements Adivinable {
    private int idPersonaje;
    private String colorOjos;
    private String nombre;
    private String tipoCabello;
    private String colorCabello;
    private String accesorios;
    private boolean usaLentes;
    private boolean tieneSonrisa;
    private boolean tieneBarba;
    private String rutaImagen;
    private String colorPiel;

    public Personaje(int idPersonaje, String nombre, String colorOjos, String tipoCabello,
                     String colorCabello, String accesorios, boolean usaLentes,
                     boolean tieneSonrisa, boolean tieneBarba, String rutaImagen, String colorPiel) {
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
    }

    @Override
    public boolean esCandidatoValido(Personaje candidato) {
        if (candidato == null) {
            return false;
        }
        return this.idPersonaje == candidato.idPersonaje;
    }

    public int getIdPersonaje() {
        return idPersonaje;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public String getColorOjos() {
        return colorOjos;
    }

    public String getColorCabello() {
        return colorCabello;
    }

    public String getTipoCabello() {
        return tipoCabello;
    }

    public String getColorPiel() {
        return colorPiel;
    }

    public String getAccesorios() {
        return accesorios;
    }

    public boolean isUsaLentes() {
        return usaLentes;
    }

    public boolean isTieneSonrisa() {
        return tieneSonrisa;
    }

    public boolean isTieneBarba() {
        return tieneBarba;
    }

    public boolean coincideCaracteristica(String categoria, String valor) {
        if (categoria == null || valor == null) {
            return false;
        }
        String cat = categoria.trim().toLowerCase();
        String val = valor.trim().toLowerCase();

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
        if (this.idPersonaje != 0 && other.idPersonaje != 0) {
            return this.idPersonaje == other.idPersonaje;
        }
        return Objects.equals(this.nombre, other.nombre);
    }

    @Override
    public int hashCode() {
        return idPersonaje != 0 ? Integer.hashCode(idPersonaje) : Objects.hashCode(nombre);
    }
}
