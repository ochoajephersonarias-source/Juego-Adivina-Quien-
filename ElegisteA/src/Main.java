import juego.controlador.ControladorJuego;
import juego.vista.VistaPrincipal;
import logica.InteligenciaComputadora;
import logica.JugadorHumano;
import logica.Partida;


import javax.swing.*;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.plaf.metal.OceanTheme;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        try {
            MetalLookAndFeel.setCurrentTheme(new OceanTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            List<modelo.Personaje> personajesVista = crearPersonajesVista();
            List<logica.modelo.Personaje> personajesLogica = convertirALogica(personajesVista);

            JugadorHumano jugador = new JugadorHumano(1, "Invitado");
            InteligenciaComputadora computadora = new InteligenciaComputadora(2, "Computadora", personajesLogica);
            Partida partida = new Partida(jugador, computadora, personajesLogica);

            VistaPrincipal vista = new VistaPrincipal();
            new ControladorJuego(vista, partida, personajesVista, personajesLogica);

            vista.setVisible(true);
        });
    }

    private static List<logica.modelo.Personaje> convertirALogica(List<modelo.Personaje> listaVista) {
        List<logica.modelo.Personaje> listaLogica = new ArrayList<>();
        for (modelo.Personaje p : listaVista) {
            listaLogica.add(new logica.modelo.Personaje(
                    p.getIdPersonaje(),
                    p.getNombre(),
                    p.getColorOjos(),
                    p.getTipoCabello(),
                    p.getColorCabello(),
                    p.getAccesorios(),
                    p.isUsaLentes(),
                    p.isTieneSonrisa(),
                    p.isTieneBarba(),
                    p.getRutaImagen(),
                    p.getColorPiel()
            ));
        }
        return listaLogica;
    }

    private static List<modelo.Personaje> crearPersonajesVista() {
        List<modelo.Personaje> lista = new ArrayList<>();
        String carpeta = "imagenes/";

        lista.add(new modelo.Personaje(1, "Abril", "Azul", "Ondulado", "Rubio", "Aretes", true, true, false, carpeta + "Abril01.jpg", "Clara", "Mujer"));
        lista.add(new modelo.Personaje(2, "Bruno", "Café", "Rizado", "Negro", "Sombrero", false, false, true, carpeta + "Bruno02.jpg", "Morena", "Hombre"));
        lista.add(new modelo.Personaje(3, "Camila", "Verde", "Lacio", "Castaño", "Collar", true, true, false, carpeta + "camila03.jpg", "Media", "Mujer"));
        lista.add(new modelo.Personaje(4, "Darío", "Gris", "Calvo", "Ninguno", "Corbata", false, false, true, carpeta + "Dario04.jpg", "Oscura", "Hombre"));
        lista.add(new modelo.Personaje(5, "Emilia", "Azul", "Rizado", "Pelirrojo", "Diadema", true, true, false, carpeta + "Emilia05.jpg", "Clara", "Mujer"));
        lista.add(new modelo.Personaje(6, "Fabio", "Café", "Lacio", "Negro", "Ninguno", true, false, false, carpeta + "Fabio06.jpg", "Oscura", "Hombre"));
        lista.add(new modelo.Personaje(7, "Gabriela", "Verde", "Ondulado", "Rubio", "Pañuelo", false, true, false, carpeta + "Gabriela07.jpg", "Media", "Mujer"));
        lista.add(new modelo.Personaje(8, "Héctor", "Gris", "Calvo", "Ninguno", "Bufanda", true, false, true, carpeta + "Hector08.jpg", "Morena", "Hombre"));
        lista.add(new modelo.Personaje(9, "Inés", "Azul", "Lacio", "Negro", "Hebilla", true, true, false, carpeta + "Ines09.jpg", "Clara", "Mujer"));
        lista.add(new modelo.Personaje(10, "Joaquín", "Café", "Ondulado", "Canoso", "Ninguno", false, false, false, carpeta + "Joaquin10.jpg", "Media", "Hombre"));
        lista.add(new modelo.Personaje(11, "Kiara", "Verde", "Rizado", "Castaño", "Pendientes", true, true, false, carpeta + "Kiara11.jpg", "Morena", "Mujer"));
        lista.add(new modelo.Personaje(12, "Leandro", "Gris", "Calvo", "Ninguno", "Gorra", false, false, true, carpeta + "Leandro12.jpg", "Oscura", "Hombre"));
        lista.add(new modelo.Personaje(13, "Mónica", "Azul", "Ondulado", "Pelirrojo", "Aretes", true, false, false, carpeta + "Monica13.jpg", "Media", "Mujer"));
        lista.add(new modelo.Personaje(14, "Nicolás", "Café", "Lacio", "Rubio", "Ninguno", false, true, false, carpeta + "Nicolas14.jpg", "Clara", "Hombre"));
        lista.add(new modelo.Personaje(15, "Óscar", "Verde", "Calvo", "Ninguno", "Ninguno", false, false, false, carpeta + "Oscar15.jpg", "Oscura", "Hombre"));
        lista.add(new modelo.Personaje(16, "Pablo", "Gris", "Rizado", "Negro", "Bufanda y corbata", true, true, true, carpeta + "Pablo16.jpg", "Morena", "Hombre"));
        lista.add(new modelo.Personaje(17, "Renata", "Azul", "Lacio", "Castaño", "Sombrero", false, false, false, carpeta + "Renata17.jpg", "Oscura", "Mujer"));
        lista.add(new modelo.Personaje(18, "Samuel", "Café", "Rizado", "Canoso", "Ninguno", true, true, false, carpeta + "Samuel18.jpg", "Media", "Hombre"));
        lista.add(new modelo.Personaje(19, "Teresa", "Verde", "Ondulado", "Pelirrojo", "Lazo", false, false, false, carpeta + "Teresa19.jpg", "Clara", "Mujer"));
        lista.add(new modelo.Personaje(20, "Ulises", "Gris", "Lacio", "Canoso", "Corbata", false, true, false, carpeta + "Ulises20.jpg", "Morena", "Hombre"));
        lista.add(new modelo.Personaje(21, "Valeria", "Azul", "Ondulado", "Rubio", "Ninguno", true, false, false, carpeta + "Valeria21.jpg", "Oscura", "Mujer"));
        lista.add(new modelo.Personaje(22, "William", "Café", "Calvo", "Ninguno", "Gorra", false, true, true, carpeta + "William21.jpg", "Media", "Hombre"));
        lista.add(new modelo.Personaje(23, "Ximena", "Verde", "Rizado", "Castaño", "Collar", true, false, false, carpeta + "Ximena23.jpg", "Clara", "Mujer"));
        lista.add(new modelo.Personaje(24, "Yadiel", "Gris", "Calvo", "Ninguno", "Ninguno", false, true, false, carpeta + "Yadiel24.jpg", "Morena", "Hombre"));

        return lista;
    }
}