package ups.poo.buscaminas.modelo.persistencia;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ups.poo.buscaminas.modelo.Coordenada;
import ups.poo.buscaminas.modelo.Tablero;

class RepositorioBinarioTest {

    // JUnit crea una carpeta nueva para cada prueba y la borra al terminar
    @TempDir
    Path carpeta;

    private Path ruta;
    private RepositorioBinario repositorio;

    @BeforeEach
    void prepararRepositorio() {
        ruta = carpeta.resolve("partida.ser");
        repositorio = new RepositorioBinario(ruta);
    }

    // Representa todo lo visible del tablero en un texto para comparar dos tableros completos
    private String simbolos(Tablero tablero) {
        StringBuilder texto = new StringBuilder();
        for (int fila = 0; fila < tablero.getFilas(); fila++) {
            for (int columna = 0; columna < tablero.getColumnas(); columna++) {
                texto.append(tablero.getSimbolo(fila, columna));
            }
        }
        return texto.toString();
    }

    @Test
    void cargarDevuelveElMismoEstadoQueSeGuardo() throws Exception {
        Tablero original = new Tablero();
        original.alternarMarca(Coordenada.desdeTexto("A1"));
        original.alternarMarca(Coordenada.desdeTexto("J10"));
        original.descubrir(Coordenada.desdeTexto("E5"));

        repositorio.guardar(original);
        Tablero cargado = repositorio.cargar();

        assertEquals(simbolos(original), simbolos(cargado));
        assertEquals(original.getEstado(), cargado.getEstado());
    }

    @Test
    void existeSoloDespuesDeGuardar() throws IOException {
        assertFalse(repositorio.existe());

        repositorio.guardar(new Tablero());

        assertTrue(repositorio.existe());
    }

    @Test
    void eliminarBorraLaPartidaGuardada() throws IOException {
        repositorio.guardar(new Tablero());

        repositorio.eliminar();

        assertFalse(repositorio.existe());
    }

    @Test
    void eliminarSinPartidaGuardadaNoFalla() {
        assertDoesNotThrow(repositorio::eliminar);
    }

    @Test
    void cargarSinPartidaGuardadaLanzaExcepcion() {
        assertThrows(IOException.class, repositorio::cargar);
    }

    @Test
    void cargarUnArchivoDanadoLanzaExcepcion() throws IOException {
        Files.writeString(ruta, "esto no es una partida");

        assertThrows(IOException.class, repositorio::cargar);
    }

    @Test
    void cargarUnArchivoConOtroObjetoLanzaExcepcion() throws IOException {
        try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(ruta))) {
            salida.writeObject("un texto serializado");
        }

        assertThrows(IOException.class, repositorio::cargar);
    }
}