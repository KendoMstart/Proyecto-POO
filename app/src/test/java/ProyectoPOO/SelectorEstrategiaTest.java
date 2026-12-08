package ProyectoPOO;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SelectorEstrategiaTest {

    @Test
    void debeSeleccionarEstrategiaNormal() {
        SelectorEstrategia selector = new SelectorEstrategia();

        EstrategiaAdaptativa estrategia = selector.seleccionar("NORMAL");

        assertNotNull(estrategia);
        assertInstanceOf(EstrategiaNormal.class, estrategia);
    }

    @Test
    void debeSeleccionarEstrategiaAyuda() {
        SelectorEstrategia selector = new SelectorEstrategia();

        EstrategiaAdaptativa estrategia = selector.seleccionar("NECESITA_AYUDA");

        assertNotNull(estrategia);
        assertInstanceOf(EstrategiaAyuda.class, estrategia);
    }

    @Test
    void debeSeleccionarEstrategiaScala() {
        SelectorEstrategia selector = new SelectorEstrategia();

        EstrategiaAdaptativa estrategia = selector.seleccionar("EXPERTO");

        assertNotNull(estrategia);
        assertEquals("ProyectoPOO.EstrategiaScala", estrategia.getClass().getName());
    }
}