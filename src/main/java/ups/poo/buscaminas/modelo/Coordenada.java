package ups.poo.buscaminas.modelo;

import ups.poo.buscaminas.modelo.excepciones.CoordenadaInvalidaException;

// Posicion de una casilla con fila y columna desde cero, creada a partir del texto que escribe el jugador
public class Coordenada {
    // Una letra seguida de uno o dos digitos, por ejemplo A5 o J10
    private static final String FORMATO = "[A-Z][0-9]{1,2}";

    private final int fila;
    private final int columna;

    public Coordenada(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    // Valida el formato de una coordenada y el tablero decide si esta dentro de sus limites
    public static Coordenada desdeTexto(String texto) throws CoordenadaInvalidaException {
        if (texto == null) {
            throw new CoordenadaInvalidaException("Debe ingresar una coordenada, por ejemplo A5.");
        }
        String limpio = texto.trim().toUpperCase();
        if (!limpio.matches(FORMATO)) {
            throw new CoordenadaInvalidaException("Formato invalido: '" + texto.trim() + "'. Use una letra y un numero, por ejemplo A5.");
        }
        // La letra A es la fila 0 y el numero 1 es la columna 0
        int fila = limpio.charAt(0) - 'A';
        int columna = Integer.parseInt(limpio.substring(1)) - 1;
        return new Coordenada(fila, columna);
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }
}
