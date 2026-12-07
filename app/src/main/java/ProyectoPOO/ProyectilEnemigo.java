package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/**
 * Ataques que viajan por el mapa y hieren al jugador:
 *  - ORBE: bola mágica de los enemigos a distancia y del jefe.
 *  - ONDA: onda de choque que recorre el suelo (salto del jefe). Se esquiva saltando.
 *  - METEORO: cae del cielo (fase 2 del jefe) y avisa dónde caerá.
 *  - PILAR: columna de sombra que brota del suelo tras un aviso (jefe).
 *  - ESPADA: espada espectral que cae del cielo tras marcar su columna (fase 3).
 */
public class ProyectilEnemigo {

    public enum Tipo { ORBE, ONDA, METEORO, PILAR, ESPADA }

    // Tiempos del pilar: aviso, golpe y retirada
    private static final float PILAR_AVISO = 0.65f;
    private static final float PILAR_ACTIVO = 0.4f;
    private static final float PILAR_ALTO = 108f;

    private final Tipo tipo;
    private float x, y;          // centro (ORBE / METEORO) o base-centro (ONDA)
    private float vx, vy;
    private final float radio;
    private final Color color;
    private float reloj = 0f;
    private boolean activo = true;
    private final float sueloY;  // para meteoros y ondas
    private float persecucion = 0f;   // segundos que un orbe sigue al jugador
    private boolean cayendo = false;  // espada: ya terminó el aviso

    public ProyectilEnemigo(Tipo tipo, float x, float y, float vx, float vy,
                            float radio, Color color, float sueloY) {
        this.tipo = tipo;
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.radio = radio;
        this.color = new Color(color);
        this.sueloY = sueloY;
    }

    /** Pilar que brota en x después de 'retraso' segundos. */
    public static ProyectilEnemigo pilar(float x, float sueloY, float retraso, Color color) {
        ProyectilEnemigo p = new ProyectilEnemigo(Tipo.PILAR, x, sueloY, 0f, 0f, 26f, color, sueloY);
        p.reloj = -retraso;
        return p;
    }

    /** Orbe que persigue al jugador durante unos segundos. */
    public ProyectilEnemigo guiado(float segundos) {
        persecucion = segundos;
        return this;
    }

    /** Espada espectral que cae en x tras un aviso de 'retraso' segundos. */
    public static ProyectilEnemigo espada(float x, float altoPantalla, float sueloY, float retraso, Color color) {
        ProyectilEnemigo p = new ProyectilEnemigo(Tipo.ESPADA, x, altoPantalla + 80f, 0f, 0f, 9f, color, sueloY);
        p.reloj = -retraso;
        return p;
    }

    public static ProyectilEnemigo orbe(float x, float y, float objetivoX, float objetivoY,
                                        float velocidad, float radio, Color color) {
        float dx = objetivoX - x;
        float dy = objetivoY - y;
        float d = (float) Math.sqrt(dx * dx + dy * dy);
        if (d < 1f) {
            d = 1f;
        }
        return new ProyectilEnemigo(Tipo.ORBE, x, y, dx / d * velocidad, dy / d * velocidad, radio, color, 0f);
    }

    public void actualizar(float delta, Combate c) {
        reloj += delta;
        x += vx * delta;
        y += vy * delta;

        switch (tipo) {
            case ORBE:
                if (persecucion > 0f && reloj > 0.3f) {
                    persecucion -= delta;
                    float dx = c.jugadorX - x;
                    float dy = c.jugadorY - y;
                    float d = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
                    float vel = (float) Math.sqrt(vx * vx + vy * vy);
                    vx += (dx / d * vel - vx) * Math.min(1f, delta * 2.2f);
                    vy += (dy / d * vel - vy) * Math.min(1f, delta * 2.2f);
                }
                if (MathUtils.randomBoolean(0.6f)) {
                    c.efectos.particula(x + MathUtils.random(-4f, 4f), y + MathUtils.random(-4f, 4f),
                        -vx * 0.1f, -vy * 0.1f, 0.3f, radio * 0.6f, color, 0f, true);
                }
                if (reloj > 6f) {
                    activo = false;
                }
                break;

            case ONDA:
                if (MathUtils.randomBoolean(0.5f)) {
                    c.efectos.polvo(x, sueloY, 1, Color.valueOf("5a4a6a"));
                }
                break;

            case ESPADA: {
                if (reloj >= 0.6f && !cayendo) {
                    cayendo = true;
                    vy = -1300f;
                }
                if (!cayendo) {
                    x -= vx * delta;            // quieta durante el aviso
                    y -= vy * delta;
                } else if (MathUtils.randomBoolean(0.6f)) {
                    c.efectos.particula(x, y + 40f, 0f, 80f, 0.3f, 4f, color, 0f, true);
                }
                if (cayendo && y - 40f <= sueloY) {
                    activo = false;
                    c.efectos.estallido(x, sueloY + 6f, 14, color, 260f, 6f);
                    c.sonar("golpe", x, 0.5f);
                }
                break;
            }

            case PILAR: {
                float antes = reloj - delta;
                if (antes < PILAR_AVISO && reloj >= PILAR_AVISO) {
                    c.efectos.estallido(x, sueloY + 10f, 14, color, 300f, 6f);
                    c.efectos.polvo(x, sueloY, 6, Color.valueOf("3a2a4a"));
                    c.sonar("golpe", x, 0.6f);
                }
                if (reloj > PILAR_AVISO + PILAR_ACTIVO + 0.25f) {
                    activo = false;
                }
                break;
            }

            case METEORO:
                vy -= 900f * delta;
                c.efectos.particula(x + MathUtils.random(-6f, 6f), y + radio,
                    MathUtils.random(-30f, 30f), 60f, 0.4f, MathUtils.random(5f, 9f),
                    MathUtils.randomBoolean() ? color : Color.ORANGE, 0f, true);
                if (y - radio <= sueloY) {
                    activo = false;
                    c.efectos.estallido(x, sueloY + 6f, 22, color, 320f, 7f);
                    c.efectos.estallido(x, sueloY + 6f, 10, Color.valueOf("ffd27a"), 200f, 5f);
                    c.efectos.temblar(4f, 0.15f);
                    Sonido.reproducir("meteoro", 0.7f, true);
                }
                break;
        }

        if (x < -150f || x > c.anchoPantalla + 150f || y < -150f || y > c.altoPantalla + 400f) {
            activo = false;
        }
    }

    /** ¿Toca el rectángulo del jugador? */
    public boolean tocaA(Personaje p) {
        if (tipo == Tipo.ESPADA) {
            if (!cayendo) {
                return false;
            }
            return p.getX() < x + 10f && p.getX() + p.getAncho() > x - 10f
                && p.getY() < y + 40f && p.getY() + p.getAlto() > y - 40f;
        }
        if (tipo == Tipo.PILAR) {
            if (reloj < PILAR_AVISO + 0.05f || reloj > PILAR_AVISO + PILAR_ACTIVO) {
                return false;
            }
            return p.getX() < x + radio && p.getX() + p.getAncho() > x - radio
                && p.getY() < sueloY + PILAR_ALTO && p.getY() + p.getAlto() > sueloY;
        }
        if (tipo == Tipo.ONDA) {
            float ancho = radio * 1.2f;
            float alto = radio * 1.6f;
            return p.getX() < x + ancho / 2f && p.getX() + p.getAncho() > x - ancho / 2f
                && p.getY() < sueloY + alto && p.getY() + p.getAlto() > sueloY;
        }
        float cx = Math.max(p.getX(), Math.min(x, p.getX() + p.getAncho()));
        float cy = Math.max(p.getY(), Math.min(y, p.getY() + p.getAlto()));
        float dx = x - cx;
        float dy = y - cy;
        float r = radio * 0.8f;
        return dx * dx + dy * dy < r * r;
    }

    /** ¿Lo alcanza un área de ataque del jugador? (para desviar orbes con la espada) */
    public boolean tocaRect(float rx, float ry, float rw, float rh) {
        if (tipo != Tipo.ORBE) {
            return false;
        }
        float cx = Math.max(rx, Math.min(x, rx + rw));
        float cy = Math.max(ry, Math.min(y, ry + rh));
        float dx = x - cx;
        float dy = y - cy;
        return dx * dx + dy * dy < radio * radio;
    }

    public void dibujar(ShapeRenderer sr) {
        float pulso = 1f + 0.15f * MathUtils.sin(reloj * 18f);
        switch (tipo) {
            case ORBE: {
                float r = radio * pulso;
                sr.setColor(color.r, color.g, color.b, 0.22f);
                sr.circle(x, y, r * 2.0f, 20);
                sr.setColor(color.r, color.g, color.b, 0.45f);
                sr.circle(x, y, r * 1.35f, 20);
                sr.setColor(color);
                sr.circle(x, y, r, 16);
                sr.setColor(1f, 1f, 1f, 0.9f);
                sr.circle(x - r * 0.25f, y + r * 0.25f, r * 0.45f, 12);
                break;
            }
            case ONDA: {
                float ancho = radio * 1.2f;
                float alto = radio * 1.6f * (0.85f + 0.15f * MathUtils.sin(reloj * 30f));
                sr.setColor(color.r, color.g, color.b, 0.35f);
                sr.triangle(x - ancho, sueloY, x + ancho, sueloY, x, sueloY + alto * 1.3f);
                sr.setColor(color);
                sr.triangle(x - ancho / 2f, sueloY, x + ancho / 2f, sueloY, x, sueloY + alto);
                sr.setColor(1f, 0.95f, 0.85f, 0.9f);
                sr.triangle(x - ancho / 5f, sueloY, x + ancho / 5f, sueloY, x, sueloY + alto * 0.6f);
                break;
            }
            case ESPADA: {
                if (reloj < 0f) {
                    break;
                }
                if (!cayendo) {
                    // Aviso: columna roja que parpadea donde caerá
                    float k = reloj / 0.6f;
                    float parp = (int) (reloj * 16f) % 2 == 0 ? 1f : 0.5f;
                    sr.setColor(1f, 0.2f, 0.3f, (0.08f + 0.18f * k) * parp);
                    sr.rect(x - 12f, sueloY, 24f, y - sueloY);
                    sr.setColor(1f, 0.3f, 0.4f, 0.8f * parp);
                    sr.rect(x - 14f * k - 4f, sueloY - 3f, (14f * k + 4f) * 2f, 6f);
                } else {
                    // Hoja espectral apuntando hacia abajo
                    sr.setColor(color.r, color.g, color.b, 0.35f);
                    sr.rect(x - 12f, y - 20f, 24f, 90f);
                    sr.setColor(0.85f, 0.85f, 1f, 1f);
                    sr.rect(x - 5f, y - 25f, 10f, 60f);
                    sr.triangle(x - 5f, y - 25f, x + 5f, y - 25f, x, y - 42f);
                    sr.setColor(color);
                    sr.rect(x - 13f, y + 35f, 26f, 5f);
                    sr.rect(x - 3f, y + 40f, 6f, 14f);
                }
                break;
            }
            case PILAR: {
                if (reloj < 0f) {
                    break;
                }
                if (reloj < PILAR_AVISO) {
                    // Aviso: mancha que crece y parpadea en el suelo
                    float k = reloj / PILAR_AVISO;
                    float parpadeo = (int) (reloj * 14f) % 2 == 0 ? 1f : 0.6f;
                    sr.setColor(color.r, color.g, color.b, 0.25f + 0.4f * k * parpadeo);
                    sr.ellipse(x - radio * (0.4f + 0.8f * k), sueloY - 6f, radio * 2f * (0.4f + 0.8f * k), 12f);
                    sr.setColor(0.05f, 0f, 0.08f, 0.6f);
                    sr.ellipse(x - radio * 0.6f * k, sueloY - 3f, radio * 1.2f * k, 6f);
                } else {
                    float t = reloj - PILAR_AVISO;
                    float subir = Math.min(1f, t / 0.08f);
                    float bajar = t > PILAR_ACTIVO ? 1f - Math.min(1f, (t - PILAR_ACTIVO) / 0.25f) : 1f;
                    float alto = PILAR_ALTO * subir * bajar;
                    // Columna de sombra con punta y brillo
                    sr.setColor(color.r, color.g, color.b, 0.3f);
                    sr.rect(x - radio * 1.4f, sueloY, radio * 2.8f, alto * 0.9f);
                    sr.setColor(0.12f, 0.04f, 0.16f, 1f);
                    sr.rect(x - radio, sueloY, radio * 2f, alto - 18f);
                    sr.triangle(x - radio, sueloY + alto - 18f, x + radio, sueloY + alto - 18f, x, sueloY + alto + 14f);
                    sr.setColor(color);
                    sr.rect(x - radio * 0.35f, sueloY, radio * 0.7f, alto - 20f);
                    sr.triangle(x - radio * 0.35f, sueloY + alto - 20f, x + radio * 0.35f, sueloY + alto - 20f, x, sueloY + alto + 4f);
                    sr.setColor(1f, 0.85f, 0.95f, 0.9f);
                    sr.rect(x - 2f, sueloY, 4f, alto - 24f);
                }
                break;
            }
            case METEORO: {
                // Aviso en el suelo: círculo que crece mientras se acerca
                float distancia = Math.max(0f, y - sueloY);
                float k = 1f - Math.min(1f, distancia / 700f);
                sr.setColor(1f, 0.2f, 0.2f, 0.25f + 0.35f * k);
                sr.rect(x - radio * 1.6f * k - 6f, sueloY - 4f, (radio * 1.6f * k + 6f) * 2f, 8f);
                // Roca ardiente
                sr.setColor(color.r, color.g, color.b, 0.3f);
                sr.circle(x, y, radio * 1.7f * pulso, 18);
                sr.setColor(Color.valueOf("3a1a12"));
                sr.circle(x, y, radio, 14);
                sr.setColor(color);
                sr.circle(x - radio * 0.2f, y - radio * 0.2f, radio * 0.7f, 12);
                sr.setColor(Color.valueOf("ffe08a"));
                sr.circle(x - radio * 0.3f, y - radio * 0.35f, radio * 0.35f, 10);
                break;
            }
        }
    }

    public boolean estaActivo() {
        return activo;
    }

    public void desactivar() {
        activo = false;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }
}
