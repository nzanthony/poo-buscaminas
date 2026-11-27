package ups.poo.buscaminas.controlador;

import ups.poo.buscaminas.modelo.Coordenada;
import ups.poo.buscaminas.modelo.Tablero;
import ups.poo.buscaminas.modelo.excepciones.CasillaYaDescubiertaException;
import ups.poo.buscaminas.modelo.excepciones.CoordenadaInvalidaException;
import ups.poo.buscaminas.vista.VistaConsola;

// Coordina la vista de consola con el tablero: lee cada jugada, la aplica y muestra el resultado
public class ControladorJuego {
    private static final String OPCION_SALIR = "S";

    private final VistaConsola vista;
    private final Tablero tablero;

    public ControladorJuego(VistaConsola vista, Tablero tablero) {
        this.vista = vista;
        this.tablero = tablero;
    }

    // Muestra el tablero despues de cada jugada hasta que el jugador decida salir
    public void iniciar() {
        vista.mostrarBienvenida();
        while (true) {
            vista.mostrarTablero(tablero);
            String entrada = vista.leerTexto("Ingrese una coordenada (ej. A5) o " + OPCION_SALIR + " para salir: ");
            if (entrada == null || entrada.trim().equalsIgnoreCase(OPCION_SALIR)) {
                break;
            }
            descubrirCasilla(entrada);
        }
        vista.mostrarMensaje("Gracias por jugar.");
    }

    // Convierte los errores de la jugada en mensajes para que el juego continue
    private void descubrirCasilla(String entrada) {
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
