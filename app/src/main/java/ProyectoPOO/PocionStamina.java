package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Poción de energía: recupera stamina. */
public class PocionStamina extends Item {

    private static final Color BRILLO = Color.valueOf("5fe3ff");
    private final float energiaRecuperada = 50f;


    public PocionStamina(float x, float y) {
        super(x, y, 30f, 40f);
    }

    // Dibujar el objeto flotando mientras no haya sido recogido
    @Override
    public void render(SpriteBatch batch) {
        dibujarFlotando(batch, Recursos.iconoPocion(), BRILLO);
    }

    @Override
    public void recoger(Personaje jugador) {
        if (!recogido) {
            jugador.recuperarStamina(energiaRecuperada);
            recogido = true;
        }
    }

    public boolean estaRecogida() {
        return recogido;
    }

    // El ícono es compartido (Recursos), no hay nada que liberar
    @Override
    public void dispose() {
    }
}
