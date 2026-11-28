package ups.poo.buscaminas.modelo.persistencia;

import java.io.IOException;

import ups.poo.buscaminas.modelo.Tablero;

// Abstraccion del almacenamiento para que el controlador no dependa de como ni donde se guarda la partida
public interface RepositorioJuego {
    void guardar(Tablero tablero) throws IOException;

    Tablero cargar() throws IOException;

    boolean existe();

    // No falla si no hay partida guardada, porque el objetivo es que no quede ninguna
    void eliminar() throws IOException;
}