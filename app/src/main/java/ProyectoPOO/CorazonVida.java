package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Corazón: recupera una vida (solo si falta alguna). */
public class CorazonVida extends Item {

    private static final Color BRILLO = Color.valueOf("ff5a6a");

    public CorazonVida(float x, float y) {
        super(x, y, 30f, 30f);
    }

    // Dibujar el objeto flotando mientras no haya sido recogido
    @Override
    public void render(SpriteBatch batch) {
        dibujarFlotando(batch, Recursos.iconoCorazon(), BRILLO);
    }

    @Override
    public void recoger(Personaje jugador) {
        if (!recogido && jugador.getVidas() < jugador.getVidasMaximas()) {
            jugador.recuperarVida();
            recogido = true;
        }
    }


    // El ícono es compartido (Recursos), no hay nada que liberar
    @Override
    public void dispose() {
    }
}
