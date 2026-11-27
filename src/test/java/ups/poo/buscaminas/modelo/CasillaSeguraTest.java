package ups.poo.buscaminas.modelo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import ups.poo.buscaminas.modelo.excepciones.CasillaYaDescubiertaException;

class CasillaSeguraTest {

    @Test
    void noEsMina() {
        assertFalse(new CasillaSegura(0).esMina());
    }

    @Test
    void esVaciaSoloSiNoTieneMinasAlrededor() {
        assertTrue(new CasillaSegura(0).esVacia());
        assertFalse(new CasillaSegura(2).esVacia());
    }

    @Test
    void cubiertaNoMuestraElNumero() {
        assertEquals(Casilla.SIMBOLO_CUBIERTA, new CasillaSegura(3).getSimbolo());
    }

    @Test
    void sinMinasAlrededorMuestraV() throws CasillaYaDescubiertaException {
        CasillaSegura casilla = new CasillaSegura(0);

        casilla.descubrir();

        assertEquals(CasillaSegura.SIMBOLO_VACIA, casilla.getSimbolo());
    }

    @Test
    void conMinasAlrededorMuestraLaCantidad() throws CasillaYaDescubiertaException {
        CasillaSegura casilla = new CasillaSegura(3);

        casilla.descubrir();

        assertEquals('3', casilla.getSimbolo());
    }

    @Test
    void lanzaExcepcionAlDescubrirseDosVeces() throws CasillaYaDescubiertaException {
        CasillaSegura casilla = new CasillaSegura(1);
        casilla.descubrir();

        assertThrows(CasillaYaDescubiertaException.class, casilla::descubrir);
    }
}