package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Obstáculo sólido (columna, pilar, lápida): no se puede atravesar.
 * El héroe se detiene contra sus lados, se golpea la cabeza por debajo
 * y puede pararse encima.
 */
public class BloqueSolido extends ElementoMapa {

    public enum Estilo { COLUMNA_MUSGO, PILAR_ARENA, LAPIDA }

    private final Estilo estilo;

    public BloqueSolido(float fraccionX, float alturaSobrePiso, float ancho, float alto, Estilo estilo) {
        super(fraccionX, alturaSobrePiso, ancho, alto);
        this.estilo = estilo;
    }

    /** Bloque apoyado encima de una plataforma. */
    public static BloqueSolido sobre(ElementoMapa base, float desplazamiento,
                                     float ancho, float alto, Estilo estilo) {
        BloqueSolido b = new BloqueSolido(base.getFraccionX(), base.getAlturaSuperior(), ancho, alto, estilo);
        b.desplazamientoX = base.getDesplazamientoX() + desplazamiento;
        return b;
    }

    @Override
    public void alColisionar(Personaje p, float w, float xAnterior, float yAnterior) {
        if (!tocaA(p, w)) {
            return;
        }
        float bx = getX(w);
        float by = getY();
        float techo = by + alto;

        boolean veniaDeArriba = yAnterior >= techo - TOLERANCIA;
        boolean veniaDeAbajo = yAnterior + p.alto <= by + TOLERANCIA;
        boolean veniaDeLaIzquierda = xAnterior + p.ancho <= bx + TOLERANCIA;
        boolean veniaDeLaDerecha = xAnterior >= bx + ancho - TOLERANCIA;

        if (veniaDeArriba) {
            // Aterrizar encima
            p.y = techo;
            p.velocidadY = 0f;
            p.enSuelo = true;
            if (p.tiempoDobleSaltoRestante > 0f) {
                p.segundoSaltoDisponible = true;
            }
        } else if (veniaDeLaIzquierda) {
            p.x = bx - p.ancho;
        } else if (veniaDeLaDerecha) {
            p.x = bx + ancho;
        } else if (veniaDeAbajo) {
            // Golpe de cabeza
            p.y = by - p.alto;
            if (p.velocidadY > 0f) {
                p.velocidadY = 0f;
            }
        } else {
            // Apareció dentro (por ejemplo, tras un teletransporte): sacarlo por el lado más cercano
            float centroPersonaje = p.x + p.ancho / 2f;
            float centroBloque = bx + ancho / 2f;
            p.x = (centroPersonaje < centroBloque) ? bx - p.ancho : bx + ancho;
        }
    }

    @Override
    public void dibujar(ShapeRenderer sr, float w) {
        float x = getX(w);
        float y = getY();

        switch (estilo) {
            case COLUMNA_MUSGO:
                sr.setColor(Color.valueOf("7f8c8d"));
                sr.rect(x, y, ancho, alto);
                sr.setColor(Color.valueOf("95a5a6"));             // base y capitel
                sr.rect(x - 4, y, ancho + 8, 10);
                sr.rect(x - 5, y + alto - 12, ancho + 10, 12);
                sr.setColor(Color.valueOf("5d6d6e"));             // grietas
                sr.rect(x + ancho * 0.3f, y + 14, 2, alto * 0.4f);
                sr.rect(x + ancho * 0.65f, y + alto * 0.4f, 2, alto * 0.3f);
                sr.setColor(Color.valueOf("2e8b47"));             // musgo
                sr.circle(x + 6, y + alto - 12, 7);
                sr.circle(x + ancho - 6, y + 22, 6);
                sr.circle(x + ancho * 0.5f, y + 10, 6);
                break;

            case PILAR_ARENA:
                sr.setColor(Color.valueOf("d9a95b"));
                sr.rect(x, y, ancho, alto);
                sr.setColor(Color.valueOf("b3803a"));             // franjas
                sr.rect(x, y + alto * 0.33f, ancho, 4);
                sr.rect(x, y + alto * 0.66f, ancho, 4);
                sr.setColor(Color.valueOf("8a5a24"));             // jeroglíficos
                sr.rect(x + ancho * 0.25f, y + alto * 0.42f, 6, 10);
                sr.rect(x + ancho * 0.55f, y + alto * 0.42f, 6, 6);
                sr.rect(x + ancho * 0.35f, y + alto * 0.75f, 12, 5);
                sr.setColor(Color.valueOf("f0c987"));             // tapa
                sr.rect(x - 4, y + alto - 10, ancho + 8, 10);
                break;

            case LAPIDA:
            default:
                float r = ancho / 2f;
                sr.setColor(Color.valueOf("8d93a8"));
                sr.rect(x, y, ancho, alto - r);
                sr.circle(x + r, y + alto - r, r);
                sr.setColor(Color.valueOf("5f6580"));             // sombra lateral
                sr.rect(x + ancho - 6, y, 6, alto - r);
                sr.setColor(Color.valueOf("d5d9ea"));             // cruz grabada
                sr.rect(x + r - 2, y + alto * 0.30f, 4, alto * 0.45f);
                sr.rect(x + r - 8, y + alto * 0.55f, 16, 4);
                break;
        }
    }
}
