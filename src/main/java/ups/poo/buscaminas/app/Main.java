package ups.poo.buscaminas.app;

import ups.poo.buscaminas.controlador.ControladorJuego;
import ups.poo.buscaminas.vista.VistaConsola;

// Punto de entrada que crea las dependencias y se las entrega al controlador
public class Main {
    public static void main(String[] args) {
        VistaConsola vista = new VistaConsola();
        ControladorJuego controlador = new ControladorJuego(vista);
        controlador.iniciar();
    }
}