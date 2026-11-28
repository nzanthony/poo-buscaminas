package ups.poo.buscaminas.modelo;

import java.io.Serializable;

import ups.poo.buscaminas.modelo.excepciones.CasillaMarcadaException;
import ups.poo.buscaminas.modelo.excepciones.CasillaYaDescubiertaException;

// Clase base con lo comun a toda casilla: empieza cubierta y se descubre una sola vez
public abstract class Casilla implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final char SIMBOLO_CUBIERTA = ' ';
    public static final char SIMBOLO_MARCADA = 'F';

    private boolean descubierta;
    private boolean marcada;

    public boolean estaDescubierta() {
        return descubierta;
    }

    public boolean estaMarcada() {
        return marcada;
    }

    // La bandera protege la casilla de descubrirse por accidente hasta que el jugador la quite
    public void descubrir() throws CasillaYaDescubiertaException, CasillaMarcadaException {
        if (descubierta) {
            throw new CasillaYaDescubiertaException("La casilla ya fue descubierta.");
        }
        if (marcada) {
            throw new CasillaMarcadaException("La casilla tiene bandera. Quitela con F y la coordenada antes de descubrirla.");
        }
        revelar();
    }

    // Pone la bandera si no la tiene y la quita si ya la tenia; solo se permite en casillas cubiertas
    public void alternarMarca() throws CasillaYaDescubiertaException {
        if (descubierta) {
            throw new CasillaYaDescubiertaException("No se puede poner bandera en una casilla ya descubierta.");
        }
        marcada = !marcada;
    }

    // Lo usa el tablero para mostrar las minas al perder
    void revelar() {
        descubierta = true;
    }

    // Mientras este cubierta oculta su contenido; al descubrirse cada subclase decide que mostrar
    public char getSimbolo() {
        if (descubierta) {
            return getSimboloDescubierta();
        }
        return marcada ? SIMBOLO_MARCADA : SIMBOLO_CUBIERTA;
    }

    public abstract boolean esMina();

    // Una casilla vacia no tiene minas alrededor y por eso puede abrir a sus vecinas en cascada
    public abstract boolean esVacia();

    protected abstract char getSimboloDescubierta();
}