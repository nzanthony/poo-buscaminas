package ups.poo.buscaminas.modelo;

import ups.poo.buscaminas.modelo.excepciones.CasillaYaDescubiertaException;

// Celda del tablero que empieza cubierta y se descubre una sola vez
public class Casilla {
    public static final char SIMBOLO_CUBIERTA = ' ';
    public static final char SIMBOLO_VACIA = 'V';

    private boolean descubierta;

    public boolean estaDescubierta() {
        return descubierta;
    }

    // Impide descubrir dos veces la misma casilla para avisar al jugador que repitio la jugada
    public void descubrir() throws CasillaYaDescubiertaException {
        if (descubierta) {
            throw new CasillaYaDescubiertaException("La casilla ya fue descubierta.");
        }
        descubierta = true;
    }

    public char getSimbolo() {
        return descubierta ? SIMBOLO_VACIA : SIMBOLO_CUBIERTA;
    }
}
