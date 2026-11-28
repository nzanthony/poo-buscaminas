package ups.poo.buscaminas.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ups.poo.buscaminas.modelo.excepciones.CasillaMarcadaException;
import ups.poo.buscaminas.modelo.excepciones.CasillaYaDescubiertaException;

// Matriz de 10x10 casillas que coloca las minas y aplica las reglas de la partida
// Es Serializable porque guarda todo el estado de la partida y se escribe completo en el archivo
public class Tablero implements Serializable {
    // Fijo para que una partida guardada siga cargando aunque se recompile el programa
    private static final long serialVersionUID = 1L;
    private static final int FILAS = 10;
    private static final int COLUMNAS = 10;
    private static final int CANTIDAD_MINAS = 10;

    private final Casilla[][] casillas = new Casilla[FILAS][COLUMNAS];
    private boolean minaDescubierta;

    public Tablero() {
        this(generarMinasAleatorias());
    }

    // Sin modificador para que solo las pruebas del paquete puedan elegir donde van las minas
    Tablero(List<Coordenada> minas) {
        for (Coordenada mina : minas) {
            casillas[mina.getFila()][mina.getColumna()] = new CasillaMina();
        }
        colocarCasillasSeguras();
    }

    // Mezcla todas las posiciones y toma las primeras para que nunca se repita una mina
    private static List<Coordenada> generarMinasAleatorias() {
        List<Coordenada> posiciones = new ArrayList<>();
        for (int fila = 0; fila < FILAS; fila++) {
            for (int columna = 0; columna < COLUMNAS; columna++) {
                posiciones.add(new Coordenada(fila, columna));
            }
        }
        Collections.shuffle(posiciones);
        return posiciones.subList(0, CANTIDAD_MINAS);
    }

    // Llena los espacios que dejaron las minas; por eso debe ejecutarse despues de colocarlas
    private void colocarCasillasSeguras() {
        for (int fila = 0; fila < FILAS; fila++) {
            for (int columna = 0; columna < COLUMNAS; columna++) {
                if (casillas[fila][columna] == null) {
                    casillas[fila][columna] = new CasillaSegura(contarMinasAlrededor(fila, columna));
                }
            }
        }
    }

    private int contarMinasAlrededor(int fila, int columna) {
        int minas = 0;
        for (Coordenada vecina : vecinas(fila, columna)) {
            if (hayMinaEn(vecina.getFila(), vecina.getColumna())) {
                minas++;
            }
        }
        return minas;
    }

    // Las 8 posiciones alrededor de una casilla, incluidas las diagonales, sin las que quedan fuera del tablero
    private List<Coordenada> vecinas(int fila, int columna) {
        List<Coordenada> vecinas = new ArrayList<>();
        for (int vecinaFila = fila - 1; vecinaFila <= fila + 1; vecinaFila++) {
            for (int vecinaColumna = columna - 1; vecinaColumna <= columna + 1; vecinaColumna++) {
                boolean esLaMisma = vecinaFila == fila && vecinaColumna == columna;
                if (!esLaMisma && estaDentro(vecinaFila, vecinaColumna)) {
                    vecinas.add(new Coordenada(vecinaFila, vecinaColumna));
                }
            }
        }
        return vecinas;
    }

    // Ignora posiciones fuera del tablero y espacios que aun no tienen casilla mientras se construye
    boolean hayMinaEn(int fila, int columna) {
        return estaDentro(fila, columna)
                && casillas[fila][columna] != null
                && casillas[fila][columna].esMina();
    }

    private boolean estaDentro(int fila, int columna) {
        return fila >= 0 && fila < FILAS && columna >= 0 && columna < COLUMNAS;
    }

    // Accede a la matriz sin validar el rango: si la coordenada esta fuera se lanza ArrayIndexOutOfBoundsException
    public void descubrir(Coordenada coordenada) throws CasillaYaDescubiertaException, CasillaMarcadaException {
        Casilla casilla = casillas[coordenada.getFila()][coordenada.getColumna()];
        casilla.descubrir();
        if (casilla.esMina()) {
            minaDescubierta = true;
            revelarMinas();
        } else if (casilla.esVacia()) {
            revelarEnCascada(coordenada.getFila(), coordenada.getColumna());
        }
    }

    // Igual que descubrir: una coordenada fuera del tablero lanza ArrayIndexOutOfBoundsException
    public void alternarMarca(Coordenada coordenada) throws CasillaYaDescubiertaException {
        casillas[coordenada.getFila()][coordenada.getColumna()].alternarMarca();
    }

    // Las vecinas de una casilla vacia nunca son minas, asi que se descubren todas menos las que tienen bandera;
    // las que tambien estan vacias siguen la expansion hasta llegar a casillas con numero
    private void revelarEnCascada(int fila, int columna) {
        for (Coordenada posicion : vecinas(fila, columna)) {
            Casilla vecina = casillas[posicion.getFila()][posicion.getColumna()];
            if (!vecina.estaDescubierta() && !vecina.estaMarcada()) {
                vecina.revelar();
                if (vecina.esVacia()) {
                    revelarEnCascada(posicion.getFila(), posicion.getColumna());
                }
            }
        }
    }

    private void revelarMinas() {
        for (Casilla[] fila : casillas) {
            for (Casilla casilla : fila) {
                if (casilla.esMina()) {
                    casilla.revelar();
                }
            }
        }
    }

    // Se gana cuando solo quedan cubiertas las minas
    public EstadoJuego getEstado() {
        if (minaDescubierta) {
            return EstadoJuego.PERDIDO;
        }
        return quedanCasillasSegurasCubiertas() ? EstadoJuego.EN_CURSO : EstadoJuego.GANADO;
    }

    private boolean quedanCasillasSegurasCubiertas() {
        for (Casilla[] fila : casillas) {
            for (Casilla casilla : fila) {
                if (!casilla.esMina() && !casilla.estaDescubierta()) {
                    return true;
                }
            }
        }
        return false;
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