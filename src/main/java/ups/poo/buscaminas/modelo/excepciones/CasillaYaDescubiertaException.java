package ups.poo.buscaminas.modelo.excepciones;

// Se lanza cuando el jugador intenta descubrir una casilla que ya estaba descubierta
public class CasillaYaDescubiertaException extends Exception {
    public CasillaYaDescubiertaException(String mensaje) {
        super(mensaje);
    }
}
