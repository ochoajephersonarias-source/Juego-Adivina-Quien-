package juego.controlador;

import juego.vista.PanelTarjetaPersonaje;
import juego.vista.VistaPrincipal;
import logica.InteligenciaComputadora;
import logica.JugadorHumano;
import logica.Partida;
import logica.Pregunta;
import persistencia.PartidaDAO;
import persistencia.EstadisticasUsuario;
import servicio.ServicioEstadisticas;

import java.sql.SQLException;

import javax.swing.*;
import java.util.*;

public class ControladorJuego {

    private final VistaPrincipal vista;
    private final Partida partida;
    private final List<modelo.Personaje> personajesVista;
    private final List<logica.modelo.Personaje> personajesLogica;
    private final Map<Integer, logica.modelo.Personaje> mapaLogicaPorId;
    private final Map<String, Pregunta> mapaPreguntas;
    private final Random random;
    private final int idUsuarioEstadisticas;
    private final PartidaDAO partidaDAO;

    private int idSeleccionado;
    private boolean esperandoSeleccionSecreta;
    private boolean partidaCerradaPorFallo;
    private int partidasGanadas;
    private int partidasPerdidas;
    private int idPartidaPersistida;
    private boolean resultadoPersistido;

    public ControladorJuego(VistaPrincipal vista,
                            Partida partida,
                            List<modelo.Personaje> personajesVista,
                            List<logica.modelo.Personaje> personajesLogica,
                            int idUsuarioEstadisticas) {
        this.vista = vista;
        this.partida = partida;
        this.personajesVista = personajesVista;
        this.personajesLogica = personajesLogica;
        this.mapaLogicaPorId = new HashMap<>();
        this.mapaPreguntas = new LinkedHashMap<>();
        this.random = new Random();
        this.idUsuarioEstadisticas = idUsuarioEstadisticas;
        this.partidaDAO = new PartidaDAO();

        this.idSeleccionado = -1;
        this.esperandoSeleccionSecreta = true;
        this.partidaCerradaPorFallo = false;
        this.partidasGanadas = 0;
        this.partidasPerdidas = 0;
        this.idPartidaPersistida = -1;
        this.resultadoPersistido = false;

        for (logica.modelo.Personaje p : personajesLogica) {
            mapaLogicaPorId.put(p.getIdPersonaje(), p);
        }

        inicializarCatalogoPreguntas();
        cargarTotalesPersistidos();
        inicializarVista();
        registrarListeners();
    }

    private void inicializarVista() {
        vista.getPanelTablero().inicializarTablero(personajesVista);
        vista.cargarPreguntas(new ArrayList<>(mapaPreguntas.keySet()));
        vista.getPanelEstadisticas().actualizarDatosGrafico(partidasGanadas, partidasPerdidas);
    }

    private void inicializarCatalogoPreguntas() {
        registrarPregunta("¿Tiene los ojos azules?", "colorojos", "Azul");
        registrarPregunta("¿Tiene los ojos café?", "colorojos", "Café");
        registrarPregunta("¿Tiene los ojos verdes?", "colorojos", "Verde");
        registrarPregunta("¿Tiene los ojos grises?", "colorojos", "Gris");

        registrarPregunta("¿Tiene el cabello lacio?", "tipocabello", "Lacio");
        registrarPregunta("¿Tiene el cabello ondulado?", "tipocabello", "Ondulado");
        registrarPregunta("¿Tiene el cabello rizado?", "tipocabello", "Rizado");
        registrarPregunta("¿Es calvo/a?", "tipocabello", "Calvo");

        registrarPregunta("¿Tiene el cabello rubio?", "colorcabello", "Rubio");
        registrarPregunta("¿Tiene el cabello negro?", "colorcabello", "Negro");
        registrarPregunta("¿Tiene el cabello castaño?", "colorcabello", "Castaño");
        registrarPregunta("¿Tiene el cabello pelirrojo?", "colorcabello", "Pelirrojo");
        registrarPregunta("¿Tiene el cabello canoso?", "colorcabello", "Canoso");

        registrarPregunta("¿Tiene piel clara?", "colorpiel", "Clara");
        registrarPregunta("¿Tiene piel media?", "colorpiel", "Media");
        registrarPregunta("¿Tiene piel morena?", "colorpiel", "Morena");
        registrarPregunta("¿Tiene piel oscura?", "colorpiel", "Oscura");

        registrarPregunta("¿Usa lentes?", "usalentes", "true");
        registrarPregunta("¿Tiene sonrisa?", "tienesonrisa", "true");
        registrarPregunta("¿Tiene barba?", "tienebarba", "true");

        registrarPregunta("¿Usa aretes?", "accesorios", "Aretes");
        registrarPregunta("¿Usa sombrero?", "accesorios", "Sombrero");
        registrarPregunta("¿Usa collar?", "accesorios", "Collar");
        registrarPregunta("¿Usa corbata?", "accesorios", "Corbata");
        registrarPregunta("¿Usa diadema?", "accesorios", "Diadema");
        registrarPregunta("¿Usa pañuelo?", "accesorios", "Pañuelo");
        registrarPregunta("¿Usa bufanda?", "accesorios", "Bufanda");
        registrarPregunta("¿Usa hebilla?", "accesorios", "Hebilla");
        registrarPregunta("¿Usa pendientes?", "accesorios", "Pendientes");
        registrarPregunta("¿Usa gorra?", "accesorios", "Gorra");
        registrarPregunta("¿Usa lazo?", "accesorios", "Lazo");
    }

    private void registrarPregunta(String textoVisible, String categoria, String valorEsperado) {
        mapaPreguntas.put(textoVisible, new Pregunta(categoria, valorEsperado, textoVisible));
    }

    private void registrarListeners() {
        vista.agregarIniciarPartidaListener(e -> {
            String nombre = vista.getNombreJugadorIngresado();
            if (nombre.isEmpty()) {
                vista.mostrarMensaje("Validación", "Ingresa tu nombre para iniciar.", JOptionPane.WARNING_MESSAGE);
                return;
            }
            partida.getJugadorHumano().setNombre(nombre);
            prepararNuevaPartida();
            vista.mostrarVista(VistaPrincipal.VISTA_JUEGO);
        });

        vista.agregarAbrirEstadisticasListener(e -> vista.mostrarVista(VistaPrincipal.VISTA_ESTADISTICAS));
        vista.agregarVolverEstadisticasListener(e -> vista.mostrarVista(VistaPrincipal.VISTA_JUEGO));
        vista.agregarVolverMenuListener(e -> volverAlMenu());

        vista.agregarTarjetasListener(e -> {
            int id = Integer.parseInt(e.getActionCommand().replace("PERSONAJE_", ""));
            PanelTarjetaPersonaje tarjeta = buscarTarjetaPorId(id);
            if (tarjeta == null) {
                return;
            }

            if (esperandoSeleccionSecreta) {
                seleccionarPersonajeSecretoJugador(tarjeta);
                return;
            }

            if (isJuegoTerminado()) {
                return;
            }

            if (vista.isModoArriesgarActivo()) {
                if (!tarjeta.isDescartado()) {
                    idSeleccionado = id;
                    vista.getPanelTablero().marcarTarjetaSeleccionada(id);
                    vista.setConfirmarIdentidadHabilitado(true);
                    vista.setTextoRespuesta("Seleccionado para arriesgar: " + tarjeta.getNombrePersonaje());
                }
            } else {
                vista.getPanelTablero().actualizarEstadoDescarte(id, !tarjeta.isDescartado());
            }
        });

        vista.agregarModoArriesgarListener(e -> {
            if (esperandoSeleccionSecreta || isJuegoTerminado()) {
                vista.setModoArriesgarActivo(false);
                return;
            }
            if (!vista.isModoArriesgarActivo()) {
                idSeleccionado = -1;
                vista.getPanelTablero().marcarTarjetaSeleccionada(-1);
                vista.setConfirmarIdentidadHabilitado(false);
                vista.setTextoRespuesta(" ");
            } else {
                vista.setTextoRespuesta("Haz clic sobre el personaje que crees que eligió la computadora.");
            }
        });

        vista.agregarConfirmarIdentidadListener(e -> procesarDeclaracionJugador());

        vista.agregarHacerPreguntaListener(e -> procesarPreguntaJugador());

        vista.agregarNuevaPartidaListener(e -> {
            if (!esperandoSeleccionSecreta && !isJuegoTerminado()
                    && !vista.confirmarAccion("Nueva Partida", "¿Quieres abandonar la partida actual e iniciar otra?")) {
                return;
            }
            prepararNuevaPartida();
            vista.mostrarMensaje("Nueva Partida", "Tablero reiniciado. Elige tu personaje secreto.", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void prepararNuevaPartida() {
        idPartidaPersistida = -1;
        resultadoPersistido = false;
        vista.getPanelTablero().reiniciarVisualizacion();
        vista.setModoArriesgarActivo(false);
        vista.setConfirmarIdentidadHabilitado(false);
        idSeleccionado = -1;
        esperandoSeleccionSecreta = true;
        partidaCerradaPorFallo = false;

        partida.iniciarPartida();

        // Asignar personaje secreto aleatorio a la computadora
        logica.modelo.Personaje secretoIA = personajesLogica.get(random.nextInt(personajesLogica.size()));
        partida.getComputadora().seleccionarPersonaje(secretoIA);

        String nombreJugador = partida.getJugadorHumano().getNombre();
        vista.setTextoEstado("Jugador: " + nombreJugador + " | Paso 1: Elige tu personaje secreto en el tablero");
        vista.setTextoRespuesta("Haz clic sobre la tarjeta del personaje que será tu identidad secreta.");
    }

    private void seleccionarPersonajeSecretoJugador(PanelTarjetaPersonaje tarjeta) {
        boolean confirmado = vista.confirmarAccion(
                "Personaje Secreto",
                "¿Elegir a " + tarjeta.getNombrePersonaje() + " como tu personaje secreto?"
        );
        if (!confirmado) {
            return;
        }

        logica.modelo.Personaje elegido = mapaLogicaPorId.get(tarjeta.getIdPersonaje());
        partida.getJugadorHumano().seleccionarPersonaje(elegido);
        registrarInicioPersistido(elegido, partida.getComputadora().getPersonajeSecreto());
        esperandoSeleccionSecreta = false;

        vista.setTextoRespuesta("Tu personaje secreto es: " + tarjeta.getNombrePersonaje());

        if (partida.esTurnoComputadora()) {
            actualizarBarraEstadoTurno("Computadora");
            ejecutarTurnoComputadora();
        } else {
            actualizarBarraEstadoTurno(partida.getJugadorHumano().getNombre());
        }
    }

    private void procesarPreguntaJugador() {
        if (esperandoSeleccionSecreta) {
            vista.mostrarMensaje("Paso pendiente", "Primero debes hacer clic en un personaje para elegirlo como tu personaje secreto.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (isJuegoTerminado()) {
            vista.mostrarMensaje("Partida finalizada", "La partida ya terminó. Pulsa 'Nueva Partida' para volver a jugar.", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (!partida.esTurnoJugador()) {
            return;
        }

        String textoPregunta = vista.getPreguntaSeleccionada();
        Pregunta pregunta = mapaPreguntas.get(textoPregunta);
        if (pregunta == null) {
            return;
        }

        boolean respuesta = partida.responderPreguntaComputadora(pregunta);
        partida.filtrarCandidatosJugador(pregunta, respuesta);

        String textoResp = respuesta ? "SÍ" : "NO";
        vista.setTextoRespuesta("Tu pregunta: \"" + textoPregunta + "\" -> Respuesta: " + textoResp);

        partida.alternarTurno();
        actualizarBarraEstadoTurno("Computadora");
        ejecutarTurnoComputadora();
    }

    private void ejecutarTurnoComputadora() {
        if (isJuegoTerminado() || !partida.esTurnoComputadora()) {
            return;
        }

        InteligenciaComputadora ia = partida.getComputadora();
        JugadorHumano humano = partida.getJugadorHumano();

        // 1. Si la computadora ya redujo a 1 candidato, declara identidad
        if (ia.debeDeclararIdentidad()) {
            logica.modelo.Personaje sospechoso = ia.obtenerPersonajeADeclarar();
            boolean acierto = partida.declararIdentidad(ia, sospechoso);
            if (acierto) {
                partidasPerdidas++;
                finalizarPartidaPersistida("DERROTA");
                vista.getPanelEstadisticas().actualizarDatosGrafico(partidasGanadas, partidasPerdidas);
                vista.setTextoEstado("Partida finalizada | Ganador: Computadora");
                manejarOpcionesFinPartida("¡Derrota! La computadora adivinó tu personaje secreto: "
                        + sospechoso.getNombre() + ".");
                return;
            }
        }

        // 2. La computadora formula una pregunta al jugador humano
        Pregunta preguntaIA = ia.formularPregunta();
        if (preguntaIA != null) {
            boolean respuestaSobreJugador = partida.procesarPreguntaComputadora(preguntaIA);
            String respTexto = respuestaSobreJugador ? "SÍ" : "NO";
            vista.mostrarMensaje(
                    "Turno de la Computadora (Turno " + partida.getNumeroTurno() + ")",
                    "La computadora pregunta:\n\"" + preguntaIA.getTextoPregunta() + "\"\n\nRespuesta automática según tu personaje: " + respTexto,
                    JOptionPane.INFORMATION_MESSAGE
            );
        }

        partida.alternarTurno();
        actualizarBarraEstadoTurno(humano.getNombre());
    }

    private void procesarDeclaracionJugador() {
        if (esperandoSeleccionSecreta || isJuegoTerminado() || idSeleccionado == -1) {
            return;
        }

        PanelTarjetaPersonaje tarjeta = buscarTarjetaPorId(idSeleccionado);
        if (tarjeta == null) {
            return;
        }

        if (!vista.confirmarAccion("Confirmar Identidad", "¿Estás seguro de declarar que el personaje secreto es " + tarjeta.getNombrePersonaje() + "?")) {
            return;
        }

        logica.modelo.Personaje objetivo = mapaLogicaPorId.get(idSeleccionado);
        JugadorHumano humano = partida.getJugadorHumano();
        logica.modelo.Personaje secretoRealIA = partida.getComputadora().getPersonajeSecreto();

        boolean acierto = partida.declararIdentidad(humano, objetivo);

        vista.setModoArriesgarActivo(false);
        vista.setConfirmarIdentidadHabilitado(false);
        vista.getPanelTablero().marcarTarjetaSeleccionada(-1);
        idSeleccionado = -1;

        if (acierto) {
            partidasGanadas++;
            finalizarPartidaPersistida("VICTORIA");
            vista.getPanelEstadisticas().actualizarDatosGrafico(partidasGanadas, partidasPerdidas);
            vista.setTextoEstado("Partida finalizada | ¡Ganaste!");
            manejarOpcionesFinPartida("¡Victoria! El personaje secreto de la computadora era "
                    + tarjeta.getNombrePersonaje() + ".");
        } else {
            partidaCerradaPorFallo = true;
            partidasPerdidas++;
            finalizarPartidaPersistida("DERROTA");
            vista.getPanelEstadisticas().actualizarDatosGrafico(partidasGanadas, partidasPerdidas);
            vista.setTextoEstado("Partida finalizada | Derrota");
            String nombreReal = (secretoRealIA != null) ? secretoRealIA.getNombre() : "desconocido";
            manejarOpcionesFinPartida("¡Derrota! Fallaste al declarar a " + tarjeta.getNombrePersonaje()
                    + ". El personaje secreto de la computadora era " + nombreReal + ".");
        }
    }

    private void manejarOpcionesFinPartida(String mensaje) {
        int opcion = vista.mostrarOpcionesFinPartida(mensaje);
        if (opcion == 0) {
            prepararNuevaPartida();
            vista.mostrarMensaje("Nueva Partida", "Elige tu personaje secreto para comenzar.",
                    JOptionPane.INFORMATION_MESSAGE);
        } else if (opcion == 1) {
            vista.volverAlMenu();
        } else if (opcion == 2) {
            vista.dispose();
            System.exit(0);
        }
    }

    private void volverAlMenu() {
        if (!esperandoSeleccionSecreta && !isJuegoTerminado()
                && !vista.confirmarAccion("Volver al menú", "La partida actual quedará sin finalizar. ¿Deseas salir?")) {
            return;
        }
        vista.volverAlMenu();
    }

    private void registrarInicioPersistido(logica.modelo.Personaje personajeJugador,
                                           logica.modelo.Personaje personajeComputadora) {
        if (personajeJugador == null || personajeComputadora == null) return;
        try {
            idPartidaPersistida = partidaDAO.registrarInicio(
                    idUsuarioEstadisticas,
                    partida.getJugadorHumano().getNombre(),
                    personajeJugador.getIdPersonaje(),
                    personajeComputadora.getIdPersonaje());
        } catch (SQLException | IllegalArgumentException ex) {
            idPartidaPersistida = -1;
            vista.mostrarMensaje("Historial no disponible",
                    "La partida seguirá, pero no se pudo guardar su inicio: " + ex.getMessage(),
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void finalizarPartidaPersistida(String resultado) {
        if (idPartidaPersistida <= 0 || resultadoPersistido) return;
        try {
            boolean finalizada = partidaDAO.finalizar(idPartidaPersistida,
                    idUsuarioEstadisticas, partida.getNumeroTurno(), resultado);
            if (finalizada) {
                resultadoPersistido = true;
                cargarTotalesPersistidos();
            } else {
                vista.mostrarMensaje("Historial no actualizado",
                        "La partida terminó, pero no se pudo actualizar su resultado en el historial.",
                        JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException | IllegalArgumentException ex) {
            vista.mostrarMensaje("Historial no actualizado",
                    "La partida terminó, pero no se pudo guardar el resultado: " + ex.getMessage(),
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void cargarTotalesPersistidos() {
        try {
            EstadisticasUsuario totales = new ServicioEstadisticas(partidaDAO)
                    .obtenerEstadisticasPersistidas(idUsuarioEstadisticas);
            partidasGanadas = totales.victorias();
            partidasPerdidas = totales.derrotas();
            vista.getPanelEstadisticas().actualizarDatosGrafico(partidasGanadas, partidasPerdidas);
        } catch (SQLException ex) {
            // El juego puede continuar aunque las estadísticas no estén disponibles.
        }
    }

    private void actualizarBarraEstadoTurno(String turnoDe) {
        String nombreJugador = partida.getJugadorHumano().getNombre();
        vista.setTextoEstado("Jugador: " + nombreJugador + " | Turno " + partida.getNumeroTurno() + " (" + turnoDe + "): Haz una pregunta o descarta cartas");
    }

    private boolean isJuegoTerminado() {
        return partida.isPartidaFinalizada() || partidaCerradaPorFallo;
    }

    private PanelTarjetaPersonaje buscarTarjetaPorId(int id) {
        for (PanelTarjetaPersonaje t : vista.getPanelTablero().getTarjetas()) {
            if (t.getIdPersonaje() == id) {
                return t;
            }
        }
        return null;
    }
}
