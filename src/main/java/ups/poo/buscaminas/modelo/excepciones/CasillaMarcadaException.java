package ups.poo.buscaminas.modelo.excepciones;

// Se lanza cuando el jugador intenta descubrir una casilla a la que le puso bandera
public class CasillaMarcadaException extends Exception {
    public CasillaMarcadaException(String mensaje) {
        super(mensaje);
    }
}