package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Pluma: permite un doble salto durante unos segundos. */
public class PlumaDobleSalto extends Item {

    private static final Color BRILLO = Color.valueOf("d38cff");

    public PlumaDobleSalto(float x, float y) {
        super(x, y, 30f, 40f);
    }

    // Dibujar el objeto flotando mientras no haya sido recogido
    @Override
    public void render(SpriteBatch batch) {
        dibujarFlotando(batch, Recursos.iconoPluma(), BRILLO);
    }

    @Override
    public void recoger(Personaje jugador) {
        if (!recogido) {
            jugador.activarDobleSalto();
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
