package ups.poo.buscaminas.modelo.excepciones;

// Se lanza cuando el texto ingresado no tiene el formato letra y numero
public class CoordenadaInvalidaException extends Exception {
    public CoordenadaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
