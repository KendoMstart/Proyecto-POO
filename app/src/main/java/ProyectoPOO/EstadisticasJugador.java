package ProyectoPOO;

public class EstadisticasJugador {

    private int daniosRecibidos = 0;
    private int enemigosDerrotados = 0;

    public void registrarDanio() {
        daniosRecibidos++;
    }

    public void registrarEnemigoDerrotado() {
        enemigosDerrotados++;
    }

    public int getDaniosRecibidos() {
        return daniosRecibidos;
    }

    public int getEnemigosDerrotados() {
        return enemigosDerrotados;
    }
}