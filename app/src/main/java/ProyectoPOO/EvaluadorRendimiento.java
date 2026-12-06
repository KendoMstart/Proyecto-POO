package ProyectoPOO;

public class EvaluadorRendimiento {

    public String evaluar(EstadisticasJugador estadisticas) {

        int danios = estadisticas.getDaniosRecibidos();
        int derrotados = estadisticas.getEnemigosDerrotados();

        if (danios >= 2) {
            return "NECESITA_AYUDA";
        } else if (derrotados >= 10 && danios <= 2) {
            return "EXPERTO";
        } else {
            return "NORMAL";
        }
    }
    
    // Prueba independiente de los niveles de rendimiento
    public static void main(String[] args) {

        EstadisticasJugador estadisticas = new EstadisticasJugador();
        EvaluadorRendimiento evaluador = new EvaluadorRendimiento();

        System.out.println("Rendimiento inicial: "
                + evaluador.evaluar(estadisticas));

        // Simular 10 enemigos derrotados sin recibir daños
        for (int i = 0; i < 10; i++) {
            estadisticas.registrarEnemigoDerrotado();
        }

        System.out.println("Rendimiento después de 10 enemigos: "
                + evaluador.evaluar(estadisticas));
    }
}