package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;

/** Arquero: ágil. Se inclina hacia delante al correr y retrocede un poco al disparar. */
public class PRS3 extends Heroe {

    public static final String SPRITE_SELECTOR = "prs3_selector.png";
    public static final String SPRITE_DERECHA = "prs3_der.png";
    public static final String SPRITE_IZQUIERDA = "prs3_izq.png";

    public PRS3(float x, float y, float ancho, float alto) {
        super(x, y, ancho, alto, SPRITE_SELECTOR, SPRITE_DERECHA, SPRITE_IZQUIERDA, Color.WHITE);
        nombreClase = "Arquero";
        colorAura = Color.valueOf("69f0ae");   // verde
        amplitudRespiracion = 0.02f;
        rebotePaso = 5f;
        inclinacionCorrer = 9f;
        embestidaAtaque = -6f;                 // retroceso del disparo
    }
}
