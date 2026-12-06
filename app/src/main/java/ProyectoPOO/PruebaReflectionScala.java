package ProyectoPOO;

public class PruebaReflectionScala {

    public static void main(String[] args) {

        // Crear las estadísticas del jugador
        EstadisticasJugador estadisticas = new EstadisticasJugador();

        // Simular 10 enemigos derrotados
        for (int i = 0; i < 10; i++) {
            estadisticas.registrarEnemigoDerrotado();
        }

        // Evaluar automáticamente el rendimiento
        EvaluadorRendimiento evaluador = new EvaluadorRendimiento();
        String rendimiento = evaluador.evaluar(estadisticas);

        System.out.println("Rendimiento detectado: " + rendimiento);

        // Seleccionar la estrategia mediante Java Reflection
        SelectorEstrategia selector = new SelectorEstrategia();
        EstrategiaAdaptativa estrategia = selector.seleccionar(rendimiento);

        System.out.println(
            "Clase cargada: " + estrategia.getClass().getName()
        );

        System.out.println(
            "Estrategia seleccionada: " + estrategia.getNombre()
        );

        // Ejecutar la estrategia implementada en Scala
        estrategia.aplicar(null);
    }
}
