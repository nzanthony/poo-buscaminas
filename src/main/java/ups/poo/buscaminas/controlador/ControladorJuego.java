package ups.poo.buscaminas.controlador;

import ups.poo.buscaminas.modelo.Coordenada;
import ups.poo.buscaminas.modelo.EstadoJuego;
import ups.poo.buscaminas.modelo.Tablero;
import ups.poo.buscaminas.modelo.excepciones.CasillaYaDescubiertaException;
import ups.poo.buscaminas.modelo.excepciones.CoordenadaInvalidaException;
import ups.poo.buscaminas.vista.VistaConsola;

// Coordina la vista de consola con el tablero: lee cada jugada, la aplica y muestra el resultado
public class ControladorJuego {
    private static final String OPCION_SALIR = "S";

    private final VistaConsola vista;

    public ControladorJuego(VistaConsola vista) {
        this.vista = vista;
    }

    // Juega partidas una tras otra hasta que el jugador decida salir
    public void iniciar() {
        vista.mostrarBienvenida();
        boolean seguirJugando = true;
        while (seguirJugando) {
            seguirJugando = jugarPartida();
        }
        vista.mostrarMensaje("Gracias por jugar.");
    }

    // Cada partida usa un tablero nuevo con minas en otras posiciones
    // Devuelve true si al terminar el jugador quiere jugar otra vez
    private boolean jugarPartida() {
        Tablero tablero = new Tablero();
        while (tablero.getEstado() == EstadoJuego.EN_CURSO) {
            vista.mostrarTablero(tablero);
            String entrada = vista.leerTexto("Ingrese una coordenada (ej. A5) o " + OPCION_SALIR + " para salir: ");
            if (entrada == null || entrada.trim().equalsIgnoreCase(OPCION_SALIR)) {
                return false;
            }
            descubrirCasilla(tablero, entrada);
        }
        vista.mostrarTablero(tablero);
        if (tablero.getEstado() == EstadoJuego.GANADO) {
            vista.mostrarVictoria();
        } else {
            vista.mostrarDerrota();
        }
        return vista.preguntarVolverAJugar();
    }

    // Convierte los errores de la jugada en mensajes para que el juego continue
    private void descubrirCasilla(Tablero tablero, String entrada) {
        try {
            tablero.descubrir(Coordenada.desdeTexto(entrada));
        } catch (CoordenadaInvalidaException | CasillaYaDescubiertaException e) {
            vista.mostrarError(e.getMessage());
        } catch (ArrayIndexOutOfBoundsException e) {
            char ultimaFila = (char) ('A' + tablero.getFilas() - 1);
            vista.mostrarError("La coordenada esta fuera del tablero. Use filas de A a " + ultimaFila + " y columnas de 1 a " + tablero.getColumnas() + ".");
        }
    }
}