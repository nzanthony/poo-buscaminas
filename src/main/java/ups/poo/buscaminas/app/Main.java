package ups.poo.buscaminas.app;

import java.nio.file.Path;

import ups.poo.buscaminas.controlador.ControladorJuego;
import ups.poo.buscaminas.modelo.persistencia.RepositorioBinario;
import ups.poo.buscaminas.modelo.persistencia.RepositorioJuego;
import ups.poo.buscaminas.vista.VistaConsola;

// Punto de entrada que crea las dependencias y se las entrega al controlador
public class Main {
    public static void main(String[] args) {
        VistaConsola vista = new VistaConsola();
        // La ruta es relativa a la carpeta desde donde se ejecuta el programa
        RepositorioJuego repositorio = new RepositorioBinario(Path.of("partida.ser"));
        ControladorJuego controlador = new ControladorJuego(vista, repositorio);
        controlador.iniciar();
    }
}