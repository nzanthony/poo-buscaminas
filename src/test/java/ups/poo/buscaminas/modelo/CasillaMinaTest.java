package ups.poo.buscaminas.modelo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;


class CasillaMinaTest {

    @Test
    void esMina() {
        assertTrue(new CasillaMina().esMina());
    }

    @Test
    void noEsVacia() {
        assertFalse(new CasillaMina().esVacia());
    }

    @Test
    void cubiertaNoMuestraLaMina() {
        assertEquals(Casilla.SIMBOLO_CUBIERTA, new CasillaMina().getSimbolo());
    }

    @Test
    void descubiertaMuestraX() throws Exception {
        CasillaMina casilla = new CasillaMina();

        casilla.descubrir();

        assertEquals(CasillaMina.SIMBOLO_MINA, casilla.getSimbolo());
    }
}