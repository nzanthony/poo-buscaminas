package ups.poo.buscaminas.modelo;

// Casilla sin mina que al descubrirse indica cuantas minas tiene en sus 8 casillas vecinas
public class CasillaSegura extends Casilla {
    private static final long serialVersionUID = 1L;

    public static final char SIMBOLO_VACIA = 'V';

    private final int minasAlrededor;

    public CasillaSegura(int minasAlrededor) {
        this.minasAlrededor = minasAlrededor;
    }

    @Override
    public boolean esMina() {
        return false;
    }

    @Override
    public boolean esVacia() {
        return minasAlrededor == 0;
    }

    // Muestra V si no hay minas alrededor o el digito con la cantidad de minas
    @Override
    protected char getSimboloDescubierta() {
        return minasAlrededor == 0 ? SIMBOLO_VACIA : (char) ('0' + minasAlrededor);
    }
}