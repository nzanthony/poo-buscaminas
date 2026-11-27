package ups.poo.buscaminas.modelo;

import ups.poo.buscaminas.modelo.excepciones.CasillaYaDescubiertaException;

// Matriz de 10x10 casillas que crea y administra el tablero durante toda la partida
public class Tablero {
    private static final int FILAS = 10;
    private static final int COLUMNAS = 10;

    private final Casilla[][] casillas = new Casilla[FILAS][COLUMNAS];

    public Tablero() {
        for (int fila = 0; fila < FILAS; fila++) {
            for (int columna = 0; columna < COLUMNAS; columna++) {
                casillas[fila][columna] = new Casilla();
            }
        }
    }

    // Accede a la matriz sin validar el rango: si la coordenada esta fuera se lanza ArrayIndexOutOfBoundsException
    public void descubrir(Coordenada coordenada) throws CasillaYaDescubiertaException {
        casillas[coordenada.getFila()][coordenada.getColumna()].descubrir();
    }

    // Entrega solo el simbolo para que la vista no pueda modificar las casillas
    public char getSimbolo(int fila, int columna) {
        return casillas[fila][columna].getSimbolo();
    }

    public int getFilas() {
        return FILAS;
    }

    public int getColumnas() {
        return COLUMNAS;
    }
}
