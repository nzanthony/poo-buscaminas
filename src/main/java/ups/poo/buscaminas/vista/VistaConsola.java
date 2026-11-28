package ups.poo.buscaminas.vista;

import java.util.InputMismatchException;
import java.util.Scanner;
import ups.poo.buscaminas.modelo.Tablero;

// Interfaz de consola que dibuja el tablero y lee lo que escribe el jugador
public class VistaConsola {
    private final Scanner scanner = new Scanner(System.in);

    public void mostrarBienvenida() {
        System.out.println("=== Buscaminas ===");
        System.out.print("Descubre todas las casillas sin minas.");
    }

    public void mostrarInstrucciones() {
        System.out.println("- Use Letra + Numero para elegir coordenada (ej. A5)");
        System.out.println("- Use F + Letra + Numero para poner una bandera en una coordenada (ej. FA5)");
        System.out.println("- Ingrese G para guardar la partida o S para salir");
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

    public void mostrarVictoria() {
        System.out.println("Descubriste todas las casillas seguras. Ganaste la partida!");
    }

    public void mostrarDerrota() {
        System.out.println("Pisaste una mina. Perdiste la partida.");
    }

    // Lee con nextInt y captura InputMismatchException cuando se escribe texto en lugar de un numero
    public int pedirOpcionMenu() {
        while (true) {
            System.out.println();
            System.out.println("1. Nueva partida");
            System.out.println("2. Continuar partida guardada");
            System.out.println("3. Salir");
            System.out.print("Opcion: ");
            // Si la entrada se cierra se toma como salir
            if (!scanner.hasNext()) {
                return 3;
            }
            int opcion;
            try {
                opcion = scanner.nextInt();
            } catch (InputMismatchException e) {
                opcion = -1;
            }
            // nextInt deja el resto de la linea en el Scanner y la siguiente lectura de texto la tomaria como entrada
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }
            if (opcion >= 1 && opcion <= 3) {
                return opcion;
            }
            mostrarError("Opcion invalida. Ingrese 1, 2 o 3.");
        }
    }

    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    public void mostrarError(String mensaje) {
        System.out.println("Error: " + mensaje);
    }
}