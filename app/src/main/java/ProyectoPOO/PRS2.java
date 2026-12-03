package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;

/** Mago: liviano. Levita suavemente cuando está quieto y lo rodean chispas mágicas. */
public class PRS2 extends Heroe {

    public static final String SPRITE_SELECTOR = "prs2_selector.png";
    public static final String SPRITE_DERECHA = "prs2_der.png";
    public static final String SPRITE_IZQUIERDA = "prs2_izq.png";

    public PRS2(float x, float y, float ancho, float alto) {
        super(x, y, ancho, alto, SPRITE_SELECTOR, SPRITE_DERECHA, SPRITE_IZQUIERDA, Color.WHITE);
        nombreClase = "Mago";
        colorAura = Color.valueOf("b388ff");   // violeta
        amplitudRespiracion = 0.015f;
        rebotePaso = 2f;
        inclinacionCorrer = 4f;
        levitacion = 6f;
        embestidaAtaque = 6f;
        cantidadChispas = 6;
    }
}
