
package ProyectoPOO;

public class EstrategiaAyuda implements EstrategiaAdaptativa {

    @Override
    public String getNombre() {
        return "NECESITA_AYUDA";
    }

    @Override
    public void aplicar(Personaje jugador) {

        // Ayuda automática cuando el jugador tiene dificultades
        jugador.activarEscudo();

        System.out.println(
            "Estrategia AYUDA: escudo protector activado"
        );
    }
}
