package ups.poo.buscaminas.modelo.persistencia;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import ups.poo.buscaminas.modelo.Tablero;

// Guarda la partida serializando el tablero completo en un archivo binario
public class RepositorioBinario implements RepositorioJuego {
    private final Path ruta;

    public RepositorioBinario(Path ruta) {
        this.ruta = ruta;
    }

    @Override
    public void guardar(Tablero tablero) throws IOException {
        try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(ruta))) {
            salida.writeObject(tablero);
        }
    }

    // Convierte cualquier problema de lectura en IOException para que el controlador maneje un solo tipo de error
    @Override
    public Tablero cargar() throws IOException {
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(ruta))) {
            Object objeto = entrada.readObject();
            if (objeto instanceof Tablero tablero) {
                return tablero;
            }
            throw new IOException("el archivo no contiene una partida de buscaminas");
        } catch (ClassNotFoundException e) {
            throw new IOException("el archivo fue creado por otra version del juego", e);
        }
    }

    @Override
    public boolean existe() {
        return Files.exists(ruta);
    }

    @Override
    public void eliminar() throws IOException {
        Files.deleteIfExists(ruta);
    }
}