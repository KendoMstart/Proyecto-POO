package ProyectoPOO;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class EvaluadorRendimientoTest {

    @Test
    void jugadorNormal() {
        EstadisticasJugador estadisticas = new EstadisticasJugador();
        EvaluadorRendimiento evaluador = new EvaluadorRendimiento();

        assertEquals("NORMAL", evaluador.evaluar(estadisticas));
    }

    @Test
    void jugadorNecesitaAyuda() {
        EstadisticasJugador estadisticas = new EstadisticasJugador();
        
        EvaluadorRendimiento evaluador = new EvaluadorRendimiento();

        estadisticas.registrarDanio();
        estadisticas.registrarDanio();

        assertEquals("NECESITA_AYUDA", evaluador.evaluar(estadisticas));
    }

    @Test
    void jugadorExperto() {
        EstadisticasJugador estadisticas = new EstadisticasJugador();
        EvaluadorRendimiento evaluador = new EvaluadorRendimiento();

        for (int i = 0; i < 10; i++) {
            estadisticas.registrarEnemigoDerrotado();
        }

        assertEquals("EXPERTO", evaluador.evaluar(estadisticas));
    }
}