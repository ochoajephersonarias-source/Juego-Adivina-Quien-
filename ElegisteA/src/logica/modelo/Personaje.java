package modelo;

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

    public boolean coincideCarasteristica(String categoria, String valor) {
        if (categoria == null || valor == null) {
            return false;
        }
        String cat = categoria.trim().toLowerCase();
        String val = valor.trim().toLowerCase();

        return switch (cat) {
            case "nombre" -> nombre != null && nombre.toLowerCase().equals(val);
            case "colorojos" -> colorOjos != null && colorOjos.toLowerCase().equals(val);
            case "tipocabello" -> tipoCabello != null && tipoCabello.toLowerCase().equals(val);
            case "colorcabello" -> colorCabello != null && colorCabello.toLowerCase().equals(val);
            case "accesorios" -> accesorios != null && accesorios.toLowerCase().equals(val);
            case "colorpiel" -> colorPiel != null && colorPiel.toLowerCase().equals(val);
            case "usalentes" -> String.valueOf(usaLentes).equalsIgnoreCase(val);
            case "tienesonrisa" -> String.valueOf(tieneSonrisa).equalsIgnoreCase(val);
            case "tienebarba" -> String.valueOf(tieneBarba).equalsIgnoreCase(val);
            default -> false;
        };
    }
}