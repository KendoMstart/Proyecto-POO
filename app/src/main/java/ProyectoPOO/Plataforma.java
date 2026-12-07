package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Plataforma flotante de un solo sentido: el héroe puede atravesarla
 * saltando desde abajo y aterriza sobre ella al caer (como en Metal Slug).
 */
public class Plataforma extends ElementoMapa {

    public enum Estilo { PASTO, ARENA, RUNA, OBSIDIANA }

    public static final float GROSOR = 20f;

    private final Estilo estilo;

    /** @param alturaSuperficie altura de la parte de arriba medida desde el piso */
    public Plataforma(float fraccionX, float alturaSuperficie, float ancho, Estilo estilo) {
        super(fraccionX, alturaSuperficie - GROSOR, ancho, GROSOR);
        this.estilo = estilo;
    }

    @Override
    public void alColisionar(Personaje p, float w, float xAnterior, float yAnterior) {
        float x = getX(w);
        float techo = getY() + alto;

        boolean encimaEnX = p.x + p.ancho > x && p.x < x + ancho;
        boolean cayendo = p.velocidadY <= 0f;
        boolean veniaDeArriba = yAnterior >= techo - TOLERANCIA;

        if (encimaEnX && cayendo && veniaDeArriba && p.y <= techo) {
            p.y = techo;
            p.velocidadY = 0f;
            p.enSuelo = true;
            if (p.tiempoDobleSaltoRestante > 0f) {
                p.segundoSaltoDisponible = true;
            }
        }
    }

    @Override
    public void dibujar(ShapeRenderer sr, float w) {
        float x = getX(w);
        float y = getY();

        switch (estilo) {
            case PASTO:
                // Tierra + raíces colgando
                sr.setColor(Color.valueOf("6b4a2b"));
                sr.rect(x, y, ancho, alto);
                sr.setColor(Color.valueOf("4a3320"));
                colgantes(sr, x, y, 22f);
                // Pasto
                sr.setColor(Color.valueOf("3fae5a"));
                sr.rect(x - 3, y + alto - 7, ancho + 6, 7);
                sr.setColor(Color.valueOf("2e8b47"));
                for (float px = x + 6; px < x + ancho - 12; px += 14) {
                    sr.triangle(px, y + alto, px + 4, y + alto + 8, px + 8, y + alto);
                }
                break;

            case ARENA:
                // Losa de arenisca con ladrillos
                sr.setColor(Color.valueOf("c8923f"));
                sr.rect(x, y, ancho, alto);
                sr.setColor(Color.valueOf("a8763a"));
                for (float px = x + 30; px < x + ancho - 4; px += 38) {
                    sr.rect(px, y, 2, alto - 6);
                }
                colgantes(sr, x, y, 18f);
                sr.setColor(Color.valueOf("f0c987"));
                sr.rect(x - 2, y + alto - 6, ancho + 4, 6);
                break;

            case OBSIDIANA:
                // Roca volcánica con grietas de lava
                sr.setColor(Color.valueOf("2a1f2e"));
                sr.rect(x, y, ancho, alto);
                sr.setColor(Color.valueOf("1a1320"));
                colgantes(sr, x, y, 24f);
                sr.setColor(Color.valueOf("6a5478"));
                sr.rect(x - 3, y + alto - 5, ancho + 6, 5);
                sr.setColor(Color.valueOf("9a84a8"));
                sr.rect(x - 3, y + alto - 2, ancho + 6, 2);
                sr.setColor(Color.valueOf("ff6a2a"));
                for (float px = x + 14; px < x + ancho - 16; px += 34) {
                    sr.rect(px, y + 6, 10, 2);
                    sr.rect(px + 8, y + 8, 2, 5);
                }
                sr.setColor(1f, 0.45f, 0.15f, 0.25f);
                sr.rect(x, y - 3, ancho, 3);
                break;

            case RUNA:
            default:
                // Piedra antigua con runas brillantes
                sr.setColor(Color.valueOf("3b3f63"));
                sr.rect(x, y, ancho, alto);
                sr.setColor(Color.valueOf("2a2d49"));
                colgantes(sr, x, y, 20f);
                sr.setColor(Color.valueOf("6c74b8"));
                sr.rect(x - 2, y + alto - 5, ancho + 4, 5);
                sr.setColor(Color.valueOf("7df9ff"));
                for (float px = x + 20; px < x + ancho - 14; px += 36) {
                    sr.rect(px, y + 7, 8, 3);      // runa: cruz pequeña
                    sr.rect(px + 3, y + 4, 2, 9);
                }
                break;
        }
    }

    /** Triángulos que cuelgan por debajo para dar sensación de isla flotante. */
    private void colgantes(ShapeRenderer sr, float x, float y, float largo) {
        int n = Math.max(2, (int) (ancho / 60f));
        float paso = ancho / n;
        for (int i = 0; i < n; i++) {
            float ini = x + i * paso + paso * 0.15f;
            float fin = x + (i + 1) * paso - paso * 0.15f;
            float punta = largo * (i % 2 == 0 ? 1f : 0.6f);
            sr.triangle(ini, y, fin, y, (ini + fin) / 2f, y - punta);
        }
    }
}
