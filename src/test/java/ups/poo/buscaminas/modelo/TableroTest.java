package ups.poo.buscaminas.modelo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import ups.poo.buscaminas.modelo.excepciones.CasillaMarcadaException;
import ups.poo.buscaminas.modelo.excepciones.CasillaYaDescubiertaException;
import ups.poo.buscaminas.modelo.excepciones.CoordenadaInvalidaException;

class TableroTest {

    // Crea un tablero con minas en posiciones conocidas para que las pruebas no dependan del azar
    private Tablero tableroConMinas(String... coordenadas) throws CoordenadaInvalidaException {
        List<Coordenada> minas = new ArrayList<>();
        for (String coordenada : coordenadas) {
            minas.add(Coordenada.desdeTexto(coordenada));
        }
        return new Tablero(minas);
    }

    // Columna 3 llena de minas: separa el tablero en dos zonas para probar la cascada y la victoria
    private Tablero tableroConParedDeMinas() throws CoordenadaInvalidaException {
        return tableroConMinas("A3", "B3", "C3", "D3", "E3", "F3", "G3", "H3", "I3", "J3");
    }

    @Test
    void tieneDiezFilasYDiezColumnas() {
        Tablero tablero = new Tablero();

        assertEquals(10, tablero.getFilas());
        assertEquals(10, tablero.getColumnas());
    }

    @Test
    void elTableroAleatorioTieneDiezMinas() {
        Tablero tablero = new Tablero();
        int minas = 0;

        for (int fila = 0; fila < tablero.getFilas(); fila++) {
            for (int columna = 0; columna < tablero.getColumnas(); columna++) {
                if (tablero.hayMinaEn(fila, columna)) {
                    minas++;
                }
            }
        }

        assertEquals(10, minas);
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
    void empiezaConLaPartidaEnCurso() {
        assertEquals(EstadoJuego.EN_CURSO, new Tablero().getEstado());
    }

    @Test
    void casillaSinMinasAlrededorMuestraV() throws Exception {
        Tablero tablero = tableroConMinas("J10");

        tablero.descubrir(Coordenada.desdeTexto("A1"));

        assertEquals(CasillaSegura.SIMBOLO_VACIA, tablero.getSimbolo(0, 0));
    }

    @Test
    void muestraCuantasMinasHayAlrededor() throws Exception {
        Tablero tablero = tableroConMinas("A1", "A3");

        tablero.descubrir(Coordenada.desdeTexto("A2"));
        tablero.descubrir(Coordenada.desdeTexto("B2"));
        tablero.descubrir(Coordenada.desdeTexto("B1"));

        assertEquals('2', tablero.getSimbolo(0, 1));
        assertEquals('2', tablero.getSimbolo(1, 1));
        assertEquals('1', tablero.getSimbolo(1, 0));
    }

    @Test
    void cuentaLasMinasEnDiagonal() throws Exception {
        Tablero tablero = tableroConMinas("B2");

        tablero.descubrir(Coordenada.desdeTexto("A1"));
        tablero.descubrir(Coordenada.desdeTexto("C3"));

        assertEquals('1', tablero.getSimbolo(0, 0));
        assertEquals('1', tablero.getSimbolo(2, 2));
    }

    // Las esquinas tienen vecinas fuera del tablero que no se deben revisar
    @Test
    void cuentaLasMinasEnLasEsquinasSinSalirseDelTablero() throws Exception {
        Tablero tablero = tableroConMinas("A2", "B1", "B2", "I9");

        tablero.descubrir(Coordenada.desdeTexto("A1"));
        tablero.descubrir(Coordenada.desdeTexto("J10"));

        assertEquals('3', tablero.getSimbolo(0, 0));
        assertEquals('1', tablero.getSimbolo(9, 9));
    }

    @Test
    void casillaConNumeroSoloSeDescubreElla() throws Exception {
        Tablero tablero = tableroConParedDeMinas();

        tablero.descubrir(Coordenada.desdeTexto("B2"));

        assertEquals('3', tablero.getSimbolo(1, 1));
        assertEquals(Casilla.SIMBOLO_CUBIERTA, tablero.getSimbolo(1, 0));
        assertEquals(Casilla.SIMBOLO_CUBIERTA, tablero.getSimbolo(2, 1));
    }

    @Test
    void casillaVaciaDescubreEnCascadaHastaLosNumeros() throws Exception {
        Tablero tablero = tableroConParedDeMinas();

        tablero.descubrir(Coordenada.desdeTexto("A1"));

        assertEquals(CasillaSegura.SIMBOLO_VACIA, tablero.getSimbolo(0, 0));
        assertEquals(CasillaSegura.SIMBOLO_VACIA, tablero.getSimbolo(9, 0));
        assertEquals('2', tablero.getSimbolo(0, 1));
        assertEquals('3', tablero.getSimbolo(4, 1));
        // La pared de minas y lo que esta detras siguen cubiertos
        assertEquals(Casilla.SIMBOLO_CUBIERTA, tablero.getSimbolo(0, 2));
        assertEquals(Casilla.SIMBOLO_CUBIERTA, tablero.getSimbolo(0, 3));
        assertEquals(Casilla.SIMBOLO_CUBIERTA, tablero.getSimbolo(9, 9));
    }

    @Test
    void sigueEnCursoMientrasQuedenCasillasSegurasCubiertas() throws Exception {
        Tablero tablero = tableroConParedDeMinas();

        tablero.descubrir(Coordenada.desdeTexto("A1"));

        assertEquals(EstadoJuego.EN_CURSO, tablero.getEstado());
    }

    @Test
    void ganaAlDescubrirTodasLasCasillasSeguras() throws Exception {
        Tablero tablero = tableroConParedDeMinas();

        tablero.descubrir(Coordenada.desdeTexto("A1"));
        tablero.descubrir(Coordenada.desdeTexto("A10"));

        assertEquals(EstadoJuego.GANADO, tablero.getEstado());
    }

    @Test
    void descubrirUnaMinaPierdeLaPartidaYMuestraTodasLasMinas() throws Exception {
        Tablero tablero = tableroConMinas("A1", "E5", "J10");

        tablero.descubrir(Coordenada.desdeTexto("E5"));

        assertEquals(EstadoJuego.PERDIDO, tablero.getEstado());
        assertEquals(CasillaMina.SIMBOLO_MINA, tablero.getSimbolo(0, 0));
        assertEquals(CasillaMina.SIMBOLO_MINA, tablero.getSimbolo(4, 4));
        assertEquals(CasillaMina.SIMBOLO_MINA, tablero.getSimbolo(9, 9));
    }

    @Test
    void marcarPoneLaBanderaEnLaCasillaElegida() throws Exception {
        Tablero tablero = tableroConParedDeMinas();

        tablero.alternarMarca(Coordenada.desdeTexto("A5"));

        assertEquals(Casilla.SIMBOLO_MARCADA, tablero.getSimbolo(0, 4));
    }

    @Test
    void lanzaExcepcionAlDescubrirUnaCasillaMarcada() throws Exception {
        Tablero tablero = tableroConParedDeMinas();
        Coordenada coordenada = Coordenada.desdeTexto("A1");
        tablero.alternarMarca(coordenada);

        assertThrows(CasillaMarcadaException.class, () -> tablero.descubrir(coordenada));
    }

    @Test
    void laCascadaNoAbreLasCasillasMarcadas() throws Exception {
        Tablero tablero = tableroConParedDeMinas();
        tablero.alternarMarca(Coordenada.desdeTexto("J1"));

        tablero.descubrir(Coordenada.desdeTexto("A1"));

        assertEquals(Casilla.SIMBOLO_MARCADA, tablero.getSimbolo(9, 0));
        assertEquals(CasillaSegura.SIMBOLO_VACIA, tablero.getSimbolo(8, 0));
    }

    @Test
    void alPerderLaMinaMarcadaTambienMuestraX() throws Exception {
        Tablero tablero = tableroConParedDeMinas();
        tablero.alternarMarca(Coordenada.desdeTexto("A3"));

        tablero.descubrir(Coordenada.desdeTexto("B3"));

        assertEquals(EstadoJuego.PERDIDO, tablero.getEstado());
        assertEquals(CasillaMina.SIMBOLO_MINA, tablero.getSimbolo(0, 2));
    }

    // Las banderas son una ayuda: no hace falta marcar las minas para ganar ni estorba haberlo hecho
    @Test
    void lasMinasMarcadasNoImpidenGanar() throws Exception {
        Tablero tablero = tableroConParedDeMinas();
        tablero.alternarMarca(Coordenada.desdeTexto("A3"));

        tablero.descubrir(Coordenada.desdeTexto("A1"));
        tablero.descubrir(Coordenada.desdeTexto("A10"));

        assertEquals(EstadoJuego.GANADO, tablero.getEstado());
    }

    @Test
    void lanzaExcepcionAlMarcarFueraDelTablero() throws CoordenadaInvalidaException {
        Tablero tablero = tableroConParedDeMinas();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> tablero.alternarMarca(Coordenada.desdeTexto("K1")));
    }

    @Test
    void lanzaExcepcionAlDescubrirDosVecesLaMismaCasilla() throws Exception {
        Tablero tablero = tableroConMinas("J10");
        Coordenada coordenada = Coordenada.desdeTexto("D7");
        tablero.descubrir(coordenada);

        assertThrows(CasillaYaDescubiertaException.class, () -> tablero.descubrir(coordenada));
    }

    @Test
    void lanzaExcepcionConCoordenadasFueraDelTablero() throws CoordenadaInvalidaException {
        Tablero tablero = tableroConMinas("J10");

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> tablero.descubrir(Coordenada.desdeTexto("K1")));
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> tablero.descubrir(Coordenada.desdeTexto("A11")));
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> tablero.descubrir(Coordenada.desdeTexto("A0")));
    }
}