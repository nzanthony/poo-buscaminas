package ups.poo.buscaminas.modelo;

import ups.poo.buscaminas.modelo.excepciones.CasillaYaDescubiertaException;

// Clase base con lo comun a toda casilla: empieza cubierta y se descubre una sola vez
public abstract class Casilla {
    public static final char SIMBOLO_CUBIERTA = ' ';

    private boolean descubierta;

    public boolean estaDescubierta() {
        return descubierta;
    }

    // Impide descubrir dos veces la misma casilla para avisar al jugador que repitio la jugada
    public void descubrir() throws CasillaYaDescubiertaException {
        if (descubierta) {
            throw new CasillaYaDescubiertaException("La casilla ya fue descubierta.");
        }
        revelar();
    }

    // Lo usa el tablero para mostrar las minas al perder
    void revelar() {
        descubierta = true;
    }

    // Mientras este cubierta oculta su contenido; al descubrirse cada subclase decide que mostrar
    public char getSimbolo() {
        return descubierta ? getSimboloDescubierta() : SIMBOLO_CUBIERTA;
    }

    public abstract boolean esMina();

    // Una casilla vacia no tiene minas alrededor y por eso puede abrir a sus vecinas en cascada
    public abstract boolean esVacia();

    protected abstract char getSimboloDescubierta();
}