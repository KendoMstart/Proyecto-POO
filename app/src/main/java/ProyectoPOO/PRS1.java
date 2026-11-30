package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;

/** Guerrero: pesado y firme. Embiste fuerte con la espada, casi no rebota al caminar. */
public class PRS1 extends Heroe {

    public static final String SPRITE_SELECTOR = "prs1_selector.png";
    public static final String SPRITE_DERECHA = "prs1_der.png";
    public static final String SPRITE_IZQUIERDA = "prs1_izq.png";

    public PRS1(float x, float y, float ancho, float alto) {
        super(x, y, ancho, alto, SPRITE_SELECTOR, SPRITE_DERECHA, SPRITE_IZQUIERDA, Color.WHITE);
        nombreClase = "Guerrero";
        colorAura = Color.valueOf("ffd54f");   // dorado
        amplitudRespiracion = 0.025f;
        rebotePaso = 3f;
        inclinacionCorrer = 5f;
        embestidaAtaque = 18f;
    }
}
