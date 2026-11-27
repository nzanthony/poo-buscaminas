package ups.poo.buscaminas.modelo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import ups.poo.buscaminas.modelo.excepciones.CoordenadaInvalidaException;

class CoordenadaTest {

    @Test
    void convierteLetraYNumeroEnFilaYColumnaDesdeCero() throws CoordenadaInvalidaException {
        Coordenada coordenada = Coordenada.desdeTexto("A5");

        assertEquals(0, coordenada.getFila());
        assertEquals(4, coordenada.getColumna());
    }

    @Test
    void aceptaLaUltimaCasillaConColumnaDeDosDigitos() throws CoordenadaInvalidaException {
        Coordenada coordenada = Coordenada.desdeTexto("J10");

        assertEquals(9, coordenada.getFila());
        assertEquals(9, coordenada.getColumna());
    }

    @Test
    void aceptaMinusculasYEspaciosAlrededor() throws CoordenadaInvalidaException {
        Coordenada coordenada = Coordenada.desdeTexto("  c3 ");

        assertEquals(2, coordenada.getFila());
        assertEquals(2, coordenada.getColumna());
    }

    @Test
    void rechazaTextosConFormatoIncorrecto() {
        assertThrows(CoordenadaInvalidaException.class, () -> Coordenada.desdeTexto(null));
        assertThrows(CoordenadaInvalidaException.class, () -> Coordenada.desdeTexto(""));
        assertThrows(CoordenadaInvalidaException.class, () -> Coordenada.desdeTexto("   "));
        assertThrows(CoordenadaInvalidaException.class, () -> Coordenada.desdeTexto("A"));
        assertThrows(CoordenadaInvalidaException.class, () -> Coordenada.desdeTexto("5A"));
        assertThrows(CoordenadaInvalidaException.class, () -> Coordenada.desdeTexto("AB"));
        assertThrows(CoordenadaInvalidaException.class, () -> Coordenada.desdeTexto("A-1"));
        assertThrows(CoordenadaInvalidaException.class, () -> Coordenada.desdeTexto("A100"));
    }

    // El rango lo controla el tablero, la coordenada solo valida el formato
    @Test
    void noValidaElRangoDelTablero() throws CoordenadaInvalidaException {
        Coordenada coordenada = Coordenada.desdeTexto("K11");

        assertEquals(10, coordenada.getFila());
        assertEquals(10, coordenada.getColumna());
    }
}
