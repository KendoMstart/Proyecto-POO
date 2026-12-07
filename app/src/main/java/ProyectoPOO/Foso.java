package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Foso sin fondo: un hueco en el suelo. Si el jugador cae, pierde una vida
 * y reaparece en el último lugar seguro (lo controla PantallaJuego).
 * Obliga a usar las plataformas para cruzar.
 *
 * Mientras el jugador está dentro del foso no puede "trepar" por las paredes:
 * se le mantiene entre los dos bordes.
 */
public class Foso extends ElementoMapa {

    private final Color borde;
    private final Color fondo;
    private final Color tmp = new Color();

    /** @param ancho en píxeles (no depende de la resolución, para que el salto sea siempre igual de difícil) */
    public Foso(float fraccionX, float ancho, Color borde, Color fondo) {
        super(fraccionX, 0f, ancho, 0f);
        this.borde = borde;
        this.fondo = fondo;
    }

    /** ¿La coordenada x del mapa está sobre el hueco? */
    public boolean contiene(float xMundo, float anchoMundo) {
        float fx = getX(anchoMundo);
        return xMundo > fx && xMundo < fx + ancho;
    }

    public float getInicio(float anchoMundo) {
        return getX(anchoMundo);
    }

    public float getFin(float anchoMundo) {
        return getX(anchoMundo) + ancho;
    }

    @Override
    public void alColisionar(Personaje p, float w, float xAnterior, float yAnterior) {
        float fx = getX(w);
        boolean dentro = p.y < alturaPiso - 2f && p.x + p.ancho > fx && p.x < fx + ancho;
        if (dentro) {
            if (p.x < fx) {
                p.x = fx;
            }
            if (p.x + p.ancho > fx + ancho) {
                p.x = fx + ancho - p.ancho;
            }
        }
    }

    @Override
    public void dibujar(ShapeRenderer sr, float w) {
        float x = getX(w);
        float alto = alturaPiso;
        // Hueco: oscuro arriba, negro abajo
        tmp.set(fondo);
        sr.rect(x, 0, ancho, alto, Color.BLACK, Color.BLACK, tmp, tmp);
        // Paredes de roca con bordes irregulares
        tmp.set(borde).mul(0.55f, 0.55f, 0.55f, 1f);
        sr.setColor(tmp);
        for (int i = 0; i < 6; i++) {
            float yy = alto - 16f - i * 16f;
            float salienteIzq = 6f + ((i * 7) % 3) * 5f;
            float salienteDer = 6f + ((i * 5 + 1) % 3) * 5f;
            sr.rect(x, yy, salienteIzq, 16f);
            sr.rect(x + ancho - salienteDer, yy, salienteDer, 16f);
        }
        // Labio del borde (pasto, arena o piedra) que sobresale un poco
        sr.setColor(borde);
        sr.rect(x - 4f, alto - 8f, 16f, 8f);
        sr.rect(x + ancho - 12f, alto - 8f, 16f, 8f);
        // Raíces / estalactitas colgando
        tmp.set(borde).mul(0.7f, 0.7f, 0.7f, 1f);
        sr.setColor(tmp);
        sr.triangle(x + 2f, alto - 8f, x + 12f, alto - 8f, x + 6f, alto - 30f);
        sr.triangle(x + ancho - 12f, alto - 8f, x + ancho - 2f, alto - 8f, x + ancho - 6f, alto - 26f);
        // Aviso: neblina oscura que sube
        sr.setColor(0f, 0f, 0f, 0.35f);
        sr.rect(x, 0, ancho, alto * 0.5f);
    }
}
