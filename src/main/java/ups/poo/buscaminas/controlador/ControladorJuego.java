package ups.poo.buscaminas.controlador;

import java.io.IOException;

import ups.poo.buscaminas.modelo.Coordenada;
import ups.poo.buscaminas.modelo.EstadoJuego;
import ups.poo.buscaminas.modelo.Tablero;
import ups.poo.buscaminas.modelo.excepciones.CasillaMarcadaException;
import ups.poo.buscaminas.modelo.excepciones.CasillaYaDescubiertaException;
import ups.poo.buscaminas.modelo.excepciones.CoordenadaInvalidaException;
import ups.poo.buscaminas.modelo.persistencia.RepositorioJuego;
import ups.poo.buscaminas.vista.VistaConsola;

// Coordina la vista de consola con el tablero y el repositorio: lee cada jugada, la aplica y muestra el resultado
public class ControladorJuego {
    private static final int OPCION_NUEVA_PARTIDA = 1;
    private static final int OPCION_CONTINUAR = 2;
    private static final String COMANDO_GUARDAR = "G";
    private static final String COMANDO_SALIR = "S";
    private static final char PREFIJO_MARCA = 'F';

    private final VistaConsola vista;
    private final RepositorioJuego repositorio;

    public ControladorJuego(VistaConsola vista, RepositorioJuego repositorio) {
        this.vista = vista;
        this.repositorio = repositorio;
    }

    // Muestra el menu despues de cada partida terminada hasta que el jugador salga
    public void iniciar() {
        vista.mostrarBienvenida();
        boolean salir = false;
        while (!salir) {
            int opcion = vista.pedirOpcionMenu();
            if (opcion == OPCION_NUEVA_PARTIDA) {
                salir = jugarPartida(new Tablero());
            } else if (opcion == OPCION_CONTINUAR) {
                salir = continuarPartida();
            } else {
                vista.mostrarMensaje("Hasta luego.");
                salir = true;
            }
        }
    }

    // Si no hay partida o el archivo no se puede leer, avisa y vuelve al menu
    private boolean continuarPartida() {
        if (!repositorio.existe()) {
            vista.mostrarError("No hay partidas guardadas.");
            return false;
        }
        try {
            return jugarPartida(repositorio.cargar());
        } catch (IOException e) {
            vista.mostrarError("No se pudo cargar la partida guardada: " + e.getMessage());
            return false;
        }
    }

    // Devuelve true si el jugador salio a mitad de la partida y false si la partida termino
    private boolean jugarPartida(Tablero tablero) {
        while (tablero.getEstado() == EstadoJuego.EN_CURSO) {
            vista.mostrarTablero(tablero);
            vista.mostrarInstrucciones();
            String entrada = vista.leerTexto("Ingrese una coordenada o comando: ");
            // Cerrar la entrada cuenta como salir para no perder la partida
            if (entrada == null || esComando(entrada, COMANDO_SALIR)) {
                vista.mostrarMensaje(guardarPartida(tablero) ? "Partida guardada. Hasta luego." : "Hasta luego.");
                return true;
            }
            if (esComando(entrada, COMANDO_GUARDAR)) {
                if (guardarPartida(tablero)) {
                    vista.mostrarMensaje("Partida guardada.");
                }
            } else {
                realizarJugada(tablero, entrada);
            }
        }
        vista.mostrarTablero(tablero);
        if (tablero.getEstado() == EstadoJuego.GANADO) {
            vista.mostrarVictoria();
        } else {
            vista.mostrarDerrota();
        }
        borrarPartidaGuardada();
        return false;
    }

    // Devuelve false si no se pudo escribir para que el mensaje no diga que se guardo
    private boolean guardarPartida(Tablero tablero) {
        try {
            repositorio.guardar(tablero);
            return true;
        } catch (IOException e) {
            vista.mostrarError("No se pudo guardar la partida: " + e.getMessage());
            return false;
        }
    }

    // Una partida terminada no se puede continuar, por eso se borra su archivo
    private void borrarPartidaGuardada() {
        try {
            repositorio.eliminar();
        } catch (IOException e) {
            vista.mostrarError("No se pudo borrar la partida guardada: " + e.getMessage());
        }
    }

    private boolean esComando(String entrada, String comando) {
        return entrada.trim().equalsIgnoreCase(comando);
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