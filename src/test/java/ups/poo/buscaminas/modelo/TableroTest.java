package ups.poo.buscaminas.modelo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import ups.poo.buscaminas.modelo.excepciones.CasillaYaDescubiertaException;
import ups.poo.buscaminas.modelo.excepciones.CoordenadaInvalidaException;

class TableroTest {

    @Test
    void tieneDiezFilasYDiezColumnas() {
        Tablero tablero = new Tablero();

        assertEquals(10, tablero.getFilas());
        assertEquals(10, tablero.getColumnas());
    }

    @Test
    void empiezaConTodasLasCasillasCubiertas() {
        Tablero tablero = new Tablero();

        for (int fila = 0; fila < tablero.getFilas(); fila++) {
            for (int columna = 0; columna < tablero.getColumnas(); columna++) {
                assertEquals(Casilla.SIMBOLO_CUBIERTA, tablero.getSimbolo(fila, columna));
            }
        }
    }

    @Test
    void descubrirMuestraLaCasillaComoVacia() throws Exception {
        Tablero tablero = new Tablero();

        tablero.descubrir(Coordenada.desdeTexto("B3"));

        assertEquals(Casilla.SIMBOLO_VACIA, tablero.getSimbolo(1, 2));
    }

    @Test
    void descubrirSoloAfectaALaCasillaElegida() throws Exception {
        Tablero tablero = new Tablero();

        tablero.descubrir(Coordenada.desdeTexto("B3"));

        assertEquals(Casilla.SIMBOLO_CUBIERTA, tablero.getSimbolo(1, 3));
        assertEquals(Casilla.SIMBOLO_CUBIERTA, tablero.getSimbolo(2, 2));
    }

    @Test
    void lanzaExcepcionAlDescubrirDosVecesLaMismaCasilla() throws Exception {
        Tablero tablero = new Tablero();
        Coordenada coordenada = Coordenada.desdeTexto("D7");
        tablero.descubrir(coordenada);

        assertThrows(CasillaYaDescubiertaException.class, () -> tablero.descubrir(coordenada));
    }

    @Test
    void lanzaExcepcionConCoordenadasFueraDelTablero() throws CoordenadaInvalidaException {
        Tablero tablero = new Tablero();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> tablero.descubrir(Coordenada.desdeTexto("K1")));
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> tablero.descubrir(Coordenada.desdeTexto("A11")));
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> tablero.descubrir(Coordenada.desdeTexto("A0")));
    }
}
