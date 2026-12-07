package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/**
 * Enemigo a distancia: un lanzador encapuchado que flota sobre su zona.
 * Cuando ve al jugador carga su báculo (el orbe brilla y crece) y dispara
 * una bola mágica dirigida. Si el jugador se le acerca, retrocede.
 */
public class EnemigoDistancia extends Enemigo {

    private enum Estado { PATRULLA, APUNTAR, ENFRIAR }

    private static final float U = 4f;
    private static final float VEL_PATRULLA = 40f;
    private static final float VEL_HUIDA = 85f;
    private static final float RANGO_VISION_X = 560f;
    private static final float RANGO_VISION_Y = 380f;
    private static final float T_APUNTAR = 0.8f;
    private static final float VEL_PROYECTIL = 320f;

    private Estado estado = Estado.PATRULLA;
    private float tiempoEstado = 0f;
    private float recarga = 0.5f;
    private float pausa = 0f;

    public EnemigoDistancia(float x, float suelo, float limiteIzq, float limiteDer, PaletaEnemigo paleta) {
        super(x, suelo, 10 * U, 15 * U, limiteIzq, limiteDer, 3, paleta);
        mirandoDerecha = MathUtils.randomBoolean();
        esperaInicial = 1.8f;
    }

    @Override
    protected void actualizarIA(float delta, Personaje p, Combate c) {
        tiempoEstado += delta;
        recarga = Math.max(0f, recarga - delta);

        float dx = distanciaX(p);
        float dy = (p.getY() + p.getAlto() / 2f) - (y + alto / 2f);
        boolean loVe = esperaInicial <= 0f && p.estaVivo()
            && Math.abs(dx) < RANGO_VISION_X && Math.abs(dy) < RANGO_VISION_Y;

        // Mantener la distancia si el jugador se acerca demasiado
        if (loVe && estado != Estado.APUNTAR && Math.abs(dx) < 150f && Math.abs(dy) < 90f) {
            x -= Math.signum(dx) * VEL_HUIDA * delta;
        }

        switch (estado) {
            case PATRULLA:
                if (loVe && recarga <= 0f) {
                    mirandoDerecha = dx > 0f;
                    cambiar(Estado.APUNTAR);
                    c.sonar("carga_magica", centroX(), 0.35f);
                    break;
                }
                if (loVe) {
                    mirandoDerecha = dx > 0f;
                } else {
                    flotar(delta);
                }
                break;

            case APUNTAR:
                mirandoDerecha = dx > 0f;
                // Partículas que se concentran en el orbe
                if (MathUtils.randomBoolean(0.5f)) {
                    float ox = orbeX();
                    float oy = orbeY();
                    float ang = MathUtils.random(MathUtils.PI2);
                    c.efectos.particula(ox + MathUtils.cos(ang) * 30f, oy + MathUtils.sin(ang) * 30f,
                        -MathUtils.cos(ang) * 90f, -MathUtils.sin(ang) * 90f, 0.3f, 4f, paleta.magia, 0f, true);
                }
                if (tiempoEstado >= T_APUNTAR) {
                    disparar(p, c);
                    cambiar(Estado.ENFRIAR);
                    recarga = 1.7f + MathUtils.random(0.9f);
                }
                break;

            case ENFRIAR:
                if (tiempoEstado > 0.4f) {
                    cambiar(Estado.PATRULLA);
                }
                break;
        }
    }

    private void disparar(Personaje p, Combate c) {
        float ox = orbeX();
        float oy = orbeY();
        float tx = p.getX() + p.getAncho() / 2f;
        float ty = p.getY() + p.getAlto() * 0.45f;
        c.proyectiles.add(ProyectilEnemigo.orbe(ox, oy, tx, ty, VEL_PROYECTIL, 10f, paleta.magia));
        c.efectos.chispas(ox, oy, 10, paleta.magia, 200f);
        c.sonar("enemigo_disparo", ox, 0.7f);
    }

    private void flotar(float delta) {
        if (pausa > 0f) {
            pausa -= delta;
            return;
        }
        x += (mirandoDerecha ? 1f : -1f) * VEL_PATRULLA * delta;
        if (x <= limiteIzq) {
            x = limiteIzq;
            mirandoDerecha = true;
            pausa = 1.2f;
        } else if (x + ancho >= limiteDer) {
            x = limiteDer - ancho;
            mirandoDerecha = false;
            pausa = 1.2f;
        }
    }

    private void cambiar(Estado e) {
        estado = e;
        tiempoEstado = 0f;
    }

    private float flotacion() {
        return 5f + MathUtils.sin(reloj * 2.6f) * 3f;
    }

    private float orbeX() {
        return mundoX(9f * U);
    }

    private float orbeY() {
        return y + flotacion() + 15.5f * U;
    }

    @Override
    protected void alRecibirGolpe() {
        super.alRecibirGolpe();
        if (estado == Estado.APUNTAR) {       // el golpe cancela el disparo
            cambiar(Estado.ENFRIAR);
            recarga = 1.0f;
        }
    }

    // ------------------------------------------------------------------
    // Dibujo pixel-art (10 x 15 "pixeles" de 4 px)
    // ------------------------------------------------------------------
    @Override
    protected void dibujarCuerpo(ShapeRenderer sr, float a) {
        float yBase = y;
        y += flotacion();

        // Halo mágico bajo los pies
        colorDirecto(sr, paleta.magia.r, paleta.magia.g, paleta.magia.b, 0.18f * a);
        sr.ellipse(centroX() - 22f, yBase - 2f, 44f, 10f);

        // Túnica (más ancha abajo) con borde deshilachado
        color(sr, paleta.ropa, a);
        rectLocal(sr, 1.5f * U, 1 * U, 7 * U, 3 * U);
        rectLocal(sr, 2 * U, 4 * U, 6 * U, 5 * U);
        rectLocal(sr, 1.5f * U, 9 * U, 7 * U, 1.5f * U);
        for (int i = 0; i < 4; i++) {
            float dx = (i % 2 == 0) ? 0f : 0.5f * U;
            float onda = MathUtils.sin(reloj * 6f + i) * 0.4f * U;
            rectLocal(sr, (1.5f + i * 1.75f) * U, dx + onda, 1.5f * U, U);
        }
        colorOscuro(sr, paleta.ropa, 0.7f, a);
        rectLocal(sr, 1.5f * U, 1 * U, 1.5f * U, 3 * U);
        rectLocal(sr, 2 * U, 4 * U, 1.2f * U, 5 * U);

        // Ribete y cinturón
        color(sr, paleta.acento, a);
        rectLocal(sr, 1.5f * U, 1 * U, 7 * U, 0.6f * U);
        rectLocal(sr, 2 * U, 6 * U, 6 * U, 0.8f * U);
        rectLocal(sr, 4.6f * U, 1.6f * U, 0.8f * U, 4.4f * U);

        // Capucha
        float hy = 10.5f * U;
        colorOscuro(sr, paleta.ropa, 0.85f, a);
        rectLocal(sr, 2.5f * U, hy, 6 * U, 4 * U);
        rectLocal(sr, 3.5f * U, hy + 4 * U, 3.5f * U, 1.2f * U);
        rectLocal(sr, 1.5f * U, hy + 1.5f * U, 1.5f * U, 2 * U);   // pico de la capucha hacia atrás
        // Cara en sombra
        colorDirecto(sr, 0.04f, 0.03f, 0.06f, a);
        rectLocal(sr, 5 * U, hy + 0.5f * U, 3.5f * U, 2.8f * U);
        // Ojos brillantes
        float parpadeo = (MathUtils.sin(reloj * 1.3f) > 0.97f) ? 0.2f : 1f;
        colorDirecto(sr, paleta.ojos.r, paleta.ojos.g, paleta.ojos.b, 0.4f * a);
        rectLocal(sr, 5.5f * U, hy + 1.2f * U, 3 * U, 1.6f * U);
        color(sr, paleta.ojos, a);
        rectLocal(sr, 6 * U, hy + 1.6f * U, 0.8f * U, 0.8f * U * parpadeo);
        rectLocal(sr, 7.6f * U, hy + 1.6f * U, 0.8f * U, 0.8f * U * parpadeo);

        // Báculo
        colorOscuro(sr, paleta.acento, 0.55f, a);
        rectLocal(sr, 8.6f * U, 1 * U, 0.8f * U, 13.5f * U);
        color(sr, paleta.acento, a);
        rectLocal(sr, 8.2f * U, 14 * U, 1.6f * U, 0.8f * U);

        // Mano
        color(sr, paleta.piel, a);
        rectLocal(sr, 7.8f * U, 8 * U, 1.8f * U, 1.6f * U);

        // Orbe del báculo (crece al cargar el disparo)
        float carga = estado == Estado.APUNTAR ? Math.min(1f, tiempoEstado / T_APUNTAR) : 0f;
        float r = 6f + 6f * carga + MathUtils.sin(reloj * 8f) * 1f;
        float ox = orbeX();
        float oy = y + 15.5f * U;
        colorDirecto(sr, paleta.magia.r, paleta.magia.g, paleta.magia.b, (0.2f + 0.3f * carga) * a);
        sr.circle(ox, oy, r * 2.2f, 18);
        color(sr, paleta.magia, a);
        sr.circle(ox, oy, r, 14);
        colorDirecto(sr, 1f, 1f, 1f, 0.85f * a);
        sr.circle(ox - r * 0.25f, oy + r * 0.25f, r * 0.4f, 10);

        y = yBase;
    }
}
