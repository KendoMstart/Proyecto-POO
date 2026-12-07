package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Botas de velocidad: correr más rápido durante unos segundos. */
public class BotasVelocidad extends Item {

    private static final Color BRILLO = Color.valueOf("ffd23f");

    public BotasVelocidad(float x, float y) {
        super(x, y, 35f, 35f);
    }

    // Dibujar el objeto flotando mientras no haya sido recogido
    @Override
    public void render(SpriteBatch batch) {
        dibujarFlotando(batch, Recursos.iconoBotas(), BRILLO);
    }

    @Override
    public void recoger(Personaje jugador) {
        if (!recogido) {
            jugador.activarBotasVelocidad();
            recogido = true;
        }
    }

    public boolean estanRecogidas() {
        return recogido;
    }

    // El ícono es compartido (Recursos), no hay nada que liberar
    @Override
    public void dispose() {
    }
}
