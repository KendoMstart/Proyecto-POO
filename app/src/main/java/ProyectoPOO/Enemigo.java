package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/**
 * Clase base de todos los enemigos (herencia + polimorfismo).
 *
 * Cada enemigo vive en una ZONA: un tramo horizontal [limiteIzq, limiteDer]
 * sobre una superficie (el suelo o una plataforma). Patrulla esa zona y solo
 * persigue o ataca al jugador cuando este entra en su rango.
 *
 * Los hijos deciden su inteligencia (actualizarIA) y su aspecto (dibujarCuerpo).
 */
public abstract class Enemigo {

    protected static final Color BLANCO = Color.WHITE;
    private static final float DURACION_MUERTE = 0.7f;
    private static final float DURACION_DESTELLO = 0.14f;

    protected float x, y;              // esquina inferior izquierda (los pies)
    protected final float ancho, alto;
    protected final float suelo;       // altura de la superficie donde está
    protected final float limiteIzq, limiteDer;
    protected final PaletaEnemigo paleta;

    protected int vida;
    protected int vidaMaxima;
    protected boolean mirandoDerecha = false;
    protected float reloj = MathUtils.random(10f);
    protected float empujeX = 0f;
    protected float tiempoDestello = 0f;
    protected float tiempoAturdido = 0f;
    protected float esperaInicial = 1.2f;   // no ataca nada más empezar el nivel

    private boolean muriendo = false;
    private float tiempoMuerte = 0f;
    private int ultimoAtaqueRecibido = -1;
    private float tiempoBarraVisible = 0f;

    private final Color tmp = new Color();

    /** Primera pasada de dibujo: silueta oscura un poco más grande (contorno pixel-art). */
    protected boolean modoContorno = false;
    private static final float GROSOR_CONTORNO = 2f;
    private static final Color COLOR_CONTORNO = new Color(0.06f, 0.04f, 0.08f, 1f);

    protected Enemigo(float x, float suelo, float ancho, float alto,
                      float limiteIzq, float limiteDer, int vida, PaletaEnemigo paleta) {
        this.x = x;
        this.y = suelo;
        this.suelo = suelo;
        this.ancho = ancho;
        this.alto = alto;
        this.limiteIzq = limiteIzq;
        this.limiteDer = Math.max(limiteIzq + ancho, limiteDer);
        this.vida = vida;
        this.vidaMaxima = vida;
        this.paleta = paleta;
    }

    // ------------------------------------------------------------------
    // Ciclo de vida
    // ------------------------------------------------------------------
    public final void actualizar(float delta, Personaje jugador, Combate c) {
        reloj += delta;
        tiempoDestello = Math.max(0f, tiempoDestello - delta);
        tiempoBarraVisible = Math.max(0f, tiempoBarraVisible - delta);
        esperaInicial = Math.max(0f, esperaInicial - delta);

        if (muriendo) {
            tiempoMuerte += delta;
            actualizarMuerte(delta, tiempoMuerte, c);
            return;
        }

        // Retroceso por los golpes del jugador
        if (empujeX != 0f) {
            x += empujeX * delta;
            empujeX *= Math.max(0f, 1f - 8f * delta);
            if (Math.abs(empujeX) < 8f) {
                empujeX = 0f;
            }
        }
        limitarAZona();

        if (tiempoAturdido > 0f) {
            tiempoAturdido -= delta;
            return;
        }
        actualizarIA(delta, jugador, c);
        limitarAZona();
    }

    protected void limitarAZona() {
        if (x < limiteIzq) {
            x = limiteIzq;
        }
        if (x + ancho > limiteDer) {
            x = limiteDer - ancho;
        }
    }

    protected abstract void actualizarIA(float delta, Personaje jugador, Combate c);

    // ------------------------------------------------------------------
    // Recibir daño
    // ------------------------------------------------------------------
    /**
     * @param ataqueId identifica un ataque que dura varios cuadros (espadazo, explosión)
     *                 para que golpee una sola vez. Usar -1 para proyectiles.
     * @return true si este golpe lo derrotó
     */
    public boolean recibirGolpe(int danio, float origenX, int ataqueId, Efectos ef) {
        if (!puedeSerGolpeado()) {
            return false;
        }
        if (ataqueId >= 0) {
            if (ataqueId == ultimoAtaqueRecibido) {
                return false;
            }
            ultimoAtaqueRecibido = ataqueId;
        }

        vida -= danio;
        tiempoDestello = DURACION_DESTELLO;
        tiempoBarraVisible = 3f;
        float dir = (x + ancho / 2f) >= origenX ? 1f : -1f;
        empujeX = dir * 260f * resistenciaEmpuje();
        alRecibirGolpe();

        float cx = x + ancho / 2f;
        float cy = y + alto / 2f;
        ef.estallido(cx, cy, 8, paleta.piel, 220f, 5f);
        ef.chispas(cx, cy, 6, Color.WHITE, 260f);
        ef.texto(String.valueOf(danio), cx, y + alto + 22f, Color.valueOf("ffe066"), 3f);
        Sonido.reproducir("golpe", 0.8f, true);

        if (vida <= 0) {
            vida = 0;
            if (evitarDerrota(ef)) {
                return false;   // por ejemplo, el jefe pasa a su siguiente fase
            }
            muriendo = true;
            alMorir(ef);
            return true;
        }
        return false;
    }

    /** Si devuelve true, llegar a 0 de vida no lo derrota (lo usa el jefe para cambiar de fase). */
    protected boolean evitarDerrota(Efectos ef) {
        return false;
    }

    /** 1 = empuje normal, 0 = no se mueve (el jefe). */
    protected float resistenciaEmpuje() {
        return 1f;
    }

    protected void alRecibirGolpe() {
        tiempoAturdido = 0.18f;
    }

    protected void alMorir(Efectos ef) {
        float cx = x + ancho / 2f;
        float cy = y + alto / 2f;
        ef.estallido(cx, cy, 26, paleta.ropa, 320f, 7f);
        ef.estallido(cx, cy, 14, paleta.piel, 260f, 6f);
        ef.chispas(cx, cy, 14, paleta.ojos, 240f);
        ef.temblar(4f, 0.15f);
        Sonido.reproducir("enemigo_muere", 0.8f, true);
    }

    public boolean puedeSerGolpeado() {
        return !muriendo && vida > 0;
    }

    public boolean estaMuriendo() {
        return muriendo;
    }

    public boolean debeEliminarse() {
        return muriendo && tiempoMuerte >= duracionMuerte();
    }

    /** Cuánto dura la animación de derrota. */
    protected float duracionMuerte() {
        return DURACION_MUERTE;
    }

    /** Efectos mientras muere (el jefe explota varias veces). */
    protected void actualizarMuerte(float delta, float tiempo, Combate c) {
    }

    protected float getTiempoMuerte() {
        return tiempoMuerte;
    }

    // ------------------------------------------------------------------
    // Utilidades de geometría
    // ------------------------------------------------------------------
    public boolean tocaRect(float rx, float ry, float rw, float rh) {
        return x < rx + rw && x + ancho > rx && y < ry + rh && y + alto > ry;
    }

    public boolean tocaCirculo(float cx, float cy, float r) {
        float px = Math.max(x, Math.min(cx, x + ancho));
        float py = Math.max(y, Math.min(cy, y + alto));
        float dx = cx - px;
        float dy = cy - py;
        return dx * dx + dy * dy < r * r;
    }

    protected float centroX() {
        return x + ancho / 2f;
    }

    protected float distanciaX(Personaje p) {
        return (p.getX() + p.getAncho() / 2f) - centroX();
    }

    /** ¿El jugador está más o menos a la altura de la superficie de este enemigo? */
    protected boolean jugadorAMiAltura(Personaje p, float margenAbajo, float margenArriba) {
        return p.getY() >= suelo - margenAbajo && p.getY() <= suelo + margenArriba;
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------
    public final void dibujar(ShapeRenderer sr) {
        float alpha = 1f;
        float hundir = 0f;
        if (muriendo) {
            float k = tiempoMuerte / duracionMuerte();
            alpha = 1f - k;
            hundir = k * 12f;
        }

        // Sombra
        float altura = Math.max(0f, y - suelo);
        float anchoSombra = ancho * (1f - Math.min(0.5f, altura / 300f));
        sr.setColor(0f, 0f, 0f, 0.3f * alpha);
        sr.ellipse(centroX() - anchoSombra / 2f, suelo - 5f, anchoSombra, 10f);

        float yOriginal = y;
        y -= hundir;
        modoContorno = true;
        dibujarCuerpo(sr, alpha);
        modoContorno = false;
        dibujarCuerpo(sr, alpha);
        y = yOriginal;

        if (!muriendo && tiempoBarraVisible > 0f) {
            dibujarBarraVida(sr);
        }
    }

    protected abstract void dibujarCuerpo(ShapeRenderer sr, float alpha);

    protected void dibujarBarraVida(ShapeRenderer sr) {
        float w = Math.max(40f, ancho);
        float bx = centroX() - w / 2f;
        float by = y + alto + 12f;
        float a = Math.min(1f, tiempoBarraVisible);
        sr.setColor(0f, 0f, 0f, 0.75f * a);
        sr.rect(bx - 2f, by - 2f, w + 4f, 9f);
        sr.setColor(0.35f, 0.08f, 0.08f, a);
        sr.rect(bx, by, w, 5f);
        sr.setColor(0.95f, 0.25f, 0.25f, a);
        sr.rect(bx, by, w * vida / (float) vidaMaxima, 5f);
        sr.setColor(1f, 0.7f, 0.7f, 0.6f * a);
        sr.rect(bx, by + 3f, w * vida / (float) vidaMaxima, 2f);
    }

    /**
     * Rectángulo en coordenadas locales del enemigo (como si mirara a la derecha).
     * Si mira a la izquierda se refleja automáticamente.
     */
    protected void rectLocal(ShapeRenderer sr, float lx, float ly, float w, float h) {
        float wx = mirandoDerecha ? x + lx : x + ancho - lx - w;
        if (modoContorno) {
            float g = GROSOR_CONTORNO;
            sr.rect(wx - g, y + ly - g, w + g * 2f, h + g * 2f);
        } else {
            sr.rect(wx, y + ly, w, h);
        }
    }

    /** Rectángulo girado alrededor de un pivote local (armas). grados > 0 = hacia atrás. */
    protected void rectGiradoLocal(ShapeRenderer sr, float pivoteX, float pivoteY,
                                   float w, float largo, float grados) {
        rectGiradoLocal(sr, pivoteX, pivoteY, w, 0f, largo, grados);
    }

    /** Igual, pero el rectángulo empieza a 'desde' px del pivote a lo largo del arma. */
    protected void rectGiradoLocal(ShapeRenderer sr, float pivoteX, float pivoteY,
                                   float w, float desde, float largo, float grados) {
        float px = mirandoDerecha ? x + pivoteX : x + ancho - pivoteX;
        float rot = mirandoDerecha ? grados : -grados;
        if (modoContorno) {
            float g = GROSOR_CONTORNO;
            w += g * 2f;
            desde -= g;
            largo += g * 2f;
        }
        sr.rect(px - w / 2f, y + pivoteY + desde, w / 2f, -desde, w, largo, 1f, 1f, rot);
    }

    /** Triángulo en coordenadas locales (se refleja y se engorda en la pasada de contorno). */
    protected void trianguloLocal(ShapeRenderer sr, float x1, float y1, float x2, float y2, float x3, float y3) {
        float ax = mundoX(x1), ay = y + y1;
        float bx = mundoX(x2), by = y + y2;
        float cx = mundoX(x3), cy = y + y3;
        if (modoContorno) {
            float mx = (ax + bx + cx) / 3f;
            float my = (ay + by + cy) / 3f;
            float g = GROSOR_CONTORNO * 1.5f;
            float d;
            d = (float) Math.max(1e-3, Math.hypot(ax - mx, ay - my)); ax += (ax - mx) / d * g; ay += (ay - my) / d * g;
            d = (float) Math.max(1e-3, Math.hypot(bx - mx, by - my)); bx += (bx - mx) / d * g; by += (by - my) / d * g;
            d = (float) Math.max(1e-3, Math.hypot(cx - mx, cy - my)); cx += (cx - mx) / d * g; cy += (cy - my) / d * g;
        }
        sr.triangle(ax, ay, bx, by, cx, cy);
    }

    /** Punto local -> X del mundo. */
    protected float mundoX(float lx) {
        return mirandoDerecha ? x + lx : x + ancho - lx;
    }

    /**
     * Color "tal cual" para brillos y detalles. En la pasada de contorno no se ve
     * (así los brillos translúcidos no se dibujan dos veces).
     */
    protected void colorDirecto(ShapeRenderer sr, float r, float g, float b, float a) {
        sr.setColor(r, g, b, modoContorno ? 0f : a);
    }

    /** Pone el color (se aclara hacia blanco mientras dura el destello de golpe). */
    protected void color(ShapeRenderer sr, Color c, float alpha) {
        colorOscuro(sr, c, 1f, alpha);
    }

    protected void colorOscuro(ShapeRenderer sr, Color c, float factor, float alpha) {
        if (modoContorno) {
            sr.setColor(COLOR_CONTORNO.r, COLOR_CONTORNO.g, COLOR_CONTORNO.b, alpha * Math.min(1f, c.a));
            return;
        }
        tmp.set(c.r * factor, c.g * factor, c.b * factor, c.a * alpha);
        if (tiempoDestello > 0f) {
            float k = tiempoDestello / DURACION_DESTELLO;
            tmp.r += (1f - tmp.r) * k;
            tmp.g += (1f - tmp.g) * k;
            tmp.b += (1f - tmp.b) * k;
        }
        sr.setColor(tmp);
    }

    // Getters
    public float getX() { return x; }
    public float getY() { return y; }
    public float getAncho() { return ancho; }
    public float getAlto() { return alto; }
    public int getVida() { return vida; }
    public float getSuelo() { return suelo; }
    public int getVidaMaxima() { return vidaMaxima; }
}
