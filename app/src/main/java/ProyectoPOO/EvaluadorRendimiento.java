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
}