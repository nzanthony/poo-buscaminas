package ups.poo.buscaminas.modelo;

// Casilla que hace perder la partida al descubrirse
public class CasillaMina extends Casilla {
    public static final char SIMBOLO_MINA = 'X';

    @Override
    public boolean esMina() {
        return true;
    }

    @Override
    public boolean esVacia() {
        return false;
    }

    @Override
    protected char getSimboloDescubierta() {
        return SIMBOLO_MINA;
    }
}