package ups.poo.buscaminas.controlador;

import ups.poo.buscaminas.modelo.Coordenada;
import ups.poo.buscaminas.modelo.EstadoJuego;
import ups.poo.buscaminas.modelo.Tablero;
import ups.poo.buscaminas.modelo.excepciones.CasillaMarcadaException;
import ups.poo.buscaminas.modelo.excepciones.CasillaYaDescubiertaException;
import ups.poo.buscaminas.modelo.excepciones.CoordenadaInvalidaException;
import ups.poo.buscaminas.vista.VistaConsola;

// Coordina la vista de consola con el tablero: lee cada jugada, la aplica y muestra el resultado
public class ControladorJuego {
    private static final String OPCION_SALIR = "S";
    private static final char PREFIJO_MARCA = 'F';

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
            vista.mostrarInstrucciones();
            String entrada = vista.leerTexto("Ingrese una coordenada o " + OPCION_SALIR + " para salir: ");
            if (entrada == null || entrada.trim().equalsIgnoreCase(OPCION_SALIR)) {
                return false;
            }
            realizarJugada(tablero, entrada);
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
    private void realizarJugada(Tablero tablero, String entrada) {
        try {
            if (esMarca(entrada)) {
                tablero.alternarMarca(Coordenada.desdeTexto(entrada.trim().substring(1)));
            } else {
                tablero.descubrir(Coordenada.desdeTexto(entrada));
            }
        } catch (CoordenadaInvalidaException | CasillaYaDescubiertaException | CasillaMarcadaException e) {
            vista.mostrarError(e.getMessage());
        } catch (ArrayIndexOutOfBoundsException e) {
            char ultimaFila = (char) ('A' + tablero.getFilas() - 1);
            vista.mostrarError("La coordenada esta fuera del tablero. Use filas de A a " + ultimaFila + " y columnas de 1 a " + tablero.getColumnas() + ".");
        }
    }

    // Una marca es F seguida de una coordenada completa, como FA5; F5 sola es la coordenada fila F columna 5
    private boolean esMarca(String entrada) {
        String limpia = entrada.trim().toUpperCase();
        return limpia.length() > 1 && limpia.charAt(0) == PREFIJO_MARCA && Character.isLetter(limpia.charAt(1));
    }
}