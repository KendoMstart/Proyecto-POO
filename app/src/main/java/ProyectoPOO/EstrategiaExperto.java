package ProyectoPOO;

public class EstrategiaExperto implements EstrategiaAdaptativa {

    @Override
    public String getNombre() {
        return "EXPERTO";
    }

    @Override
    public void aplicar(Personaje jugador) {
        // Por ahora solo notificamos la estrategia seleccionada
        System.out.println("Estrategia EXPERTO aplicada");
    }
}
