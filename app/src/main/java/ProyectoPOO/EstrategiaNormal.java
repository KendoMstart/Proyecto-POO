package ProyectoPOO;

public class EstrategiaNormal implements EstrategiaAdaptativa {

    @Override
    public String getNombre() {
        return "NORMAL";
    }

    @Override
    public void aplicar(Personaje jugador) {
        // Mantener las condiciones normales del juego
        System.out.println("Estrategia NORMAL aplicada");
    }
}