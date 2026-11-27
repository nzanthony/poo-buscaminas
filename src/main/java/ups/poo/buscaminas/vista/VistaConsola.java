package ups.poo.buscaminas.vista;

import java.util.Scanner;
import ups.poo.buscaminas.modelo.Tablero;

// Interfaz de consola que dibuja el tablero y lee lo que escribe el jugador
public class VistaConsola {
    private final Scanner scanner = new Scanner(System.in);

    public void mostrarBienvenida() {
        System.out.println("=== Buscaminas ===");
        System.out.println("Descubra todas las casillas sin minas.");
    }

    // Dibuja la cuadricula con los numeros de columna arriba y las letras de fila a la izquierda
    public void mostrarTablero(Tablero tablero) {
        String separador = "+---".repeat(tablero.getColumnas() + 1) + "+";
        System.out.println();
        System.out.println(separador);

        StringBuilder encabezado = new StringBuilder("|   |");
        for (int columna = 1; columna <= tablero.getColumnas(); columna++) {
            encabezado.append(String.format("%2d |", columna));
        }
        System.out.println(encabezado);
        System.out.println(separador);

        for (int fila = 0; fila < tablero.getFilas(); fila++) {
            StringBuilder linea = new StringBuilder("| " + (char) ('A' + fila) + " |");
            for (int columna = 0; columna < tablero.getColumnas(); columna++) {
                linea.append(" ").append(tablero.getSimbolo(fila, columna)).append(" |");
            }
            System.out.println(linea);
            System.out.println(separador);
        }
    }

    // Devuelve null si la entrada se cierra (Ctrl+D o Ctrl+Z) para que el controlador termine sin error
    public String leerTexto(String mensaje) {
        System.out.print(mensaje);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine();
    }

    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    public void mostrarError(String mensaje) {
        System.out.println("Error: " + mensaje);
    }
}
