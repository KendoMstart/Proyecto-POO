package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import java.util.ArrayList;

/**
 * Efectos visuales del combate: partículas, números de daño flotantes,
 * temblor de cámara y destello de pantalla.
 */
public class Efectos {

    /** Partícula cuadrada (pixel-art) con gravedad y desvanecimiento. */
    private static class Particula {
        float x, y, vx, vy, vida, vidaMax, tam, gravedad;
        final Color color = new Color();
        boolean brilla;
    }

    /** Texto que sube y se desvanece (daño, "+1 vida", etc.). */
    private static class TextoFlotante {
        String texto;
        float x, y, vida, vidaMax, escala;
        final Color color = new Color();
    }

    private final ArrayList<Particula> particulas = new ArrayList<>();
    private final ArrayList<TextoFlotante> textos = new ArrayList<>();

    private float temblor = 0f;
    private float intensidadTemblor = 0f;
    private float destello = 0f;
    private final Color colorDestello = new Color(Color.WHITE);
    private final Color tmp = new Color();

    // ------------------------------------------------------------------
    // Crear efectos
    // ------------------------------------------------------------------
    public void particula(float x, float y, float vx, float vy, float vida, float tam,
                          Color color, float gravedad, boolean brilla) {
        if (particulas.size() > 900) {
            return;
        }
        Particula p = new Particula();
        p.x = x;
        p.y = y;
        p.vx = vx;
        p.vy = vy;
        p.vida = vida;
        p.vidaMax = vida;
        p.tam = tam;
        p.color.set(color);
        p.gravedad = gravedad;
        p.brilla = brilla;
        particulas.add(p);
    }

    /** Explosión de partículas en todas direcciones. */
    public void estallido(float x, float y, int cantidad, Color color, float velocidad, float tam) {
        for (int i = 0; i < cantidad; i++) {
            float ang = MathUtils.random(MathUtils.PI2);
            float v = velocidad * MathUtils.random(0.3f, 1f);
            particula(x, y, MathUtils.cos(ang) * v, MathUtils.sin(ang) * v + velocidad * 0.3f,
                MathUtils.random(0.35f, 0.8f), tam * MathUtils.random(0.6f, 1.2f), color, -700f, false);
        }
    }

    /** Chispas brillantes sin gravedad (magia, impactos). */
    public void chispas(float x, float y, int cantidad, Color color, float velocidad) {
        for (int i = 0; i < cantidad; i++) {
            float ang = MathUtils.random(MathUtils.PI2);
            float v = velocidad * MathUtils.random(0.2f, 1f);
            particula(x, y, MathUtils.cos(ang) * v, MathUtils.sin(ang) * v,
                MathUtils.random(0.2f, 0.5f), MathUtils.random(3f, 6f), color, 0f, true);
        }
    }

    /** Polvo que levantan los pies o los golpes contra el suelo. */
    public void polvo(float x, float y, int cantidad, Color color) {
        for (int i = 0; i < cantidad; i++) {
            particula(x + MathUtils.random(-12f, 12f), y + MathUtils.random(0f, 6f),
                MathUtils.random(-90f, 90f), MathUtils.random(20f, 110f),
                MathUtils.random(0.3f, 0.6f), MathUtils.random(4f, 8f), color, -150f, false);
        }
    }

    public void texto(String texto, float x, float y, Color color, float escala) {
        TextoFlotante t = new TextoFlotante();
        t.texto = texto;
        t.x = x + MathUtils.random(-8f, 8f);
        t.y = y;
        t.vida = 0.9f;
        t.vidaMax = 0.9f;
        t.escala = escala;
        t.color.set(color);
        textos.add(t);
    }

    public void temblar(float intensidad, float duracion) {
        intensidadTemblor = Math.max(intensidadTemblor, intensidad);
        temblor = Math.max(temblor, duracion);
    }

    public void destellar(Color color, float intensidad) {
        colorDestello.set(color);
        destello = Math.max(destello, intensidad);
    }

    // ------------------------------------------------------------------
    // Actualizar y dibujar
    // ------------------------------------------------------------------
    public void actualizar(float delta) {
        for (int i = particulas.size() - 1; i >= 0; i--) {
            Particula p = particulas.get(i);
            p.vida -= delta;
            if (p.vida <= 0f) {
                particulas.remove(i);
                continue;
            }
            p.vy += p.gravedad * delta;
            p.x += p.vx * delta;
            p.y += p.vy * delta;
            p.vx *= (1f - 1.5f * delta);
        }
        for (int i = textos.size() - 1; i >= 0; i--) {
            TextoFlotante t = textos.get(i);
            t.vida -= delta;
            t.y += 55f * delta;
            if (t.vida <= 0f) {
                textos.remove(i);
            }
        }
        if (temblor > 0f) {
            temblor -= delta;
            if (temblor <= 0f) {
                temblor = 0f;
                intensidadTemblor = 0f;
            }
        }
        destello = Math.max(0f, destello - delta * 2.5f);
    }

    public float getTemblorX() {
        return temblor > 0f ? MathUtils.random(-intensidadTemblor, intensidadTemblor) : 0f;
    }

    public float getTemblorY() {
        return temblor > 0f ? MathUtils.random(-intensidadTemblor, intensidadTemblor) : 0f;
    }

    /** Requiere ShapeRenderer en modo Filled y blending activado. */
    public void dibujarParticulas(ShapeRenderer sr) {
        for (Particula p : particulas) {
            float k = p.vida / p.vidaMax;
            float t = p.tam * (0.4f + 0.6f * k);
            if (p.brilla) {
                sr.setColor(p.color.r, p.color.g, p.color.b, 0.25f * k);
                sr.rect(p.x - t, p.y - t, t * 2f, t * 2f);
            }
            sr.setColor(p.color.r, p.color.g, p.color.b, Math.min(1f, k * 1.5f));
            sr.rect(p.x - t / 2f, p.y - t / 2f, t, t);
        }
    }

    public void dibujarTextos(SpriteBatch batch) {
        for (TextoFlotante t : textos) {
            float k = t.vida / t.vidaMax;
            float pop = k > 0.8f ? 1f + (k - 0.8f) * 2.5f : 1f;   // pequeño "salto" al aparecer
            tmp.set(t.color);
            tmp.a = Math.min(1f, k * 2f);
            Recursos.textoCentrado(batch, t.texto, t.x, t.y, Math.round(t.escala * pop), tmp);
        }
    }

    /** Destello que cubre toda la pantalla (golpes fuertes, fases del jefe). */
    public void dibujarDestello(ShapeRenderer sr, float ancho, float alto) {
        if (destello > 0f) {
            sr.setColor(colorDestello.r, colorDestello.g, colorDestello.b, Math.min(0.6f, destello));
            sr.rect(0, 0, ancho, alto);
        }
    }

    public void limpiar() {
        particulas.clear();
        textos.clear();
        temblor = 0f;
        intensidadTemblor = 0f;
        destello = 0f;
    }
}
