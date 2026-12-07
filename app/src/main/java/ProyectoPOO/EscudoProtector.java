package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Escudo: bloquea el siguiente golpe. */
public class EscudoProtector extends Item {

    private static final Color BRILLO = Color.valueOf("6fa0ff");

    public EscudoProtector(float x, float y) {
        super(x, y, 35f, 40f);
    }

    // Dibujar el objeto flotando mientras no haya sido recogido
    @Override
    public void render(SpriteBatch batch) {
        dibujarFlotando(batch, Recursos.iconoEscudo(), BRILLO);
    }

    @Override
    public void recoger(Personaje jugador) {
        if (!recogido) {
            jugador.activarEscudo();
            recogido = true;
        }
    }

    @Override
    public boolean estaRecogido() {
        return recogido;
    }

    // El ícono es compartido (Recursos), no hay nada que liberar
    @Override
    public void dispose() {
    }
}
