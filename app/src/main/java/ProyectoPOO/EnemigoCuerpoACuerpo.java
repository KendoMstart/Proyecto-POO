package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/**
 * Enemigo cuerpo a cuerpo: patrulla su zona, persigue al jugador cuando lo ve
 * y lanza un golpe con su arma. Antes de golpear levanta el arma (aviso)
 * para que el jugador pueda reaccionar.
 */
public class EnemigoCuerpoACuerpo extends Enemigo {

    private enum Estado { PATRULLA, PERSEGUIR, PREPARAR, ATACAR, RECUPERAR }

    private static final float U = 4f;                 // tamaño de un "pixel" del dibujo
    private static final float VEL_PATRULLA = 65f;
    private static final float VEL_PERSECUCION = 150f;
    private static final float RANGO_VISION = 340f;
    private static final float RANGO_ATAQUE = 62f;
    private static final float T_PREPARAR = 0.45f;
    private static final float T_ATACAR = 0.16f;
    private static final float T_RECUPERAR = 0.6f;
    private static final float ALCANCE_GOLPE = 42f;

    private Estado estado = Estado.PATRULLA;
    private float tiempoEstado = 0f;
    private float pausaPatrulla = 0f;
    private boolean golpeAplicado = false;
    private float alerta = 0f;          // "!" sobre la cabeza
    private boolean moviendose = false;

    public EnemigoCuerpoACuerpo(float x, float suelo, float limiteIzq, float limiteDer, PaletaEnemigo paleta) {
        super(x, suelo, 11 * U, 15 * U, limiteIzq, limiteDer, 4, paleta);
        mirandoDerecha = MathUtils.randomBoolean();
    }

    @Override
    protected void actualizarIA(float delta, Personaje p, Combate c) {
        tiempoEstado += delta;
        alerta = Math.max(0f, alerta - delta);
        moviendose = false;

        float dx = distanciaX(p);
        boolean loVe = esperaInicial <= 0f && p.estaVivo()
            && Math.abs(dx) < RANGO_VISION
            && jugadorAMiAltura(p, 40f, 120f);

        switch (estado) {
            case PATRULLA:
                if (loVe) {
                    cambiar(Estado.PERSEGUIR);
                    alerta = 0.7f;
                    break;
                }
                patrullar(delta);
                break;

            case PERSEGUIR:
                if (!loVe) {
                    cambiar(Estado.PATRULLA);
                    break;
                }
                mirandoDerecha = dx > 0f;
                if (Math.abs(dx) <= RANGO_ATAQUE) {
                    cambiar(Estado.PREPARAR);
                } else {
                    float antes = x;
                    x += Math.signum(dx) * VEL_PERSECUCION * delta;
                    limitarAZona();
                    moviendose = Math.abs(x - antes) > 0.01f;
                }
                break;

            case PREPARAR:
                if (tiempoEstado >= T_PREPARAR) {
                    cambiar(Estado.ATACAR);
                    golpeAplicado = false;
                    c.sonar("enemigo_ataque", centroX(), 0.7f);
                    c.efectos.polvo(mundoX(ancho * 0.8f), suelo, 4, Color.valueOf("b8a890"));
                }
                break;

            case ATACAR:
                if (!golpeAplicado) {
                    float hx = mirandoDerecha ? x + ancho * 0.5f : x - ALCANCE_GOLPE;
                    float hw = ancho * 0.5f + ALCANCE_GOLPE;
                    boolean toca = p.getX() < hx + hw && p.getX() + p.getAncho() > hx
                        && p.getY() < y + alto && p.getY() + p.getAlto() > y;
                    if (toca) {
                        c.herirJugador(p, centroX(), 420f);
                        golpeAplicado = true;
                    }
                }
                if (tiempoEstado >= T_ATACAR) {
                    cambiar(Estado.RECUPERAR);
                }
                break;

            case RECUPERAR:
                if (tiempoEstado >= T_RECUPERAR) {
                    cambiar(loVe ? Estado.PERSEGUIR : Estado.PATRULLA);
                }
                break;
        }
    }

    private void patrullar(float delta) {
        if (pausaPatrulla > 0f) {
            pausaPatrulla -= delta;
            return;
        }
        float dir = mirandoDerecha ? 1f : -1f;
        x += dir * VEL_PATRULLA * delta;
        moviendose = true;
        if (x <= limiteIzq) {
            x = limiteIzq;
            mirandoDerecha = true;
            pausaPatrulla = 0.8f;
        } else if (x + ancho >= limiteDer) {
            x = limiteDer - ancho;
            mirandoDerecha = false;
            pausaPatrulla = 0.8f;
        }
    }

    private void cambiar(Estado nuevo) {
        estado = nuevo;
        tiempoEstado = 0f;
    }

    @Override
    protected void alRecibirGolpe() {
        super.alRecibirGolpe();
        // Un golpe interrumpe la preparación del ataque
        if (estado == Estado.PREPARAR) {
            cambiar(Estado.RECUPERAR);
            tiempoEstado = T_RECUPERAR * 0.4f;
        }
    }

    // ------------------------------------------------------------------
    // Dibujo pixel-art (11 x 15 "pixeles" de 4 px)
    // ------------------------------------------------------------------
    @Override
    protected void dibujarCuerpo(ShapeRenderer sr, float a) {
        String tipo = paleta.nombreCuerpoACuerpo;
        float fase = moviendose ? MathUtils.sin(reloj * (estado == Estado.PERSEGUIR ? 14f : 9f)) : 0f;
        float rebote = moviendose ? Math.abs(fase) * 2f : MathUtils.sin(reloj * 3f) * 1f;

        // Inclinación del cuerpo según el ataque
        float lean = 0f;
        if (estado == Estado.PREPARAR) {
            lean = -U * 0.75f;
        } else if (estado == Estado.ATACAR) {
            lean = U;
        }

        // --- Piernas ---
        float piernaAtras = Math.max(0f, fase) * U;
        float piernaFrente = Math.max(0f, -fase) * U;
        colorOscuro(sr, paleta.ropaOscura, 1f, a);
        rectLocal(sr, 2 * U, piernaAtras, 3 * U, 4 * U);
        rectLocal(sr, 6 * U, piernaFrente, 3 * U, 4 * U);
        colorOscuro(sr, paleta.ropaOscura, 0.55f, a);
        rectLocal(sr, 2 * U, piernaAtras, 3 * U, U);
        rectLocal(sr, 6 * U, piernaFrente, 3.5f * U, U);

        float by = 4 * U + rebote;

        // --- Brazo trasero ---
        colorOscuro(sr, paleta.piel, 0.7f, a);
        rectLocal(sr, 1 * U + lean, by + 1.5f * U, 2 * U, 4 * U);

        // --- Torso ---
        color(sr, paleta.ropa, a);
        rectLocal(sr, 2 * U + lean, by, 7 * U, 6 * U);
        colorOscuro(sr, paleta.ropa, 0.75f, a);
        rectLocal(sr, 2 * U + lean, by, 1.5f * U, 6 * U);
        color(sr, paleta.acento, a);
        rectLocal(sr, 2 * U + lean, by + 0.5f * U, 7 * U, U);
        colorOscuro(sr, paleta.acento, 1.3f, a);
        rectLocal(sr, 5 * U + lean, by + 0.5f * U, U, U);

        if (tipo.equals("Esqueleto")) {            // costillas
            color(sr, paleta.piel, a);
            for (int i = 0; i < 3; i++) {
                rectLocal(sr, 3.5f * U + lean, by + (2.2f + i * 1.2f) * U, 4 * U, 0.5f * U);
            }
            rectLocal(sr, 5.2f * U + lean, by + 1.8f * U, 0.6f * U, 4 * U);
        } else if (tipo.equals("Momia")) {         // vendas
            colorOscuro(sr, paleta.ropa, 0.8f, a);
            rectLocal(sr, 2 * U + lean, by + 2.5f * U, 7 * U, 0.5f * U);
            rectLocal(sr, 2 * U + lean, by + 4.2f * U, 7 * U, 0.5f * U);
        } else {                                    // chaleco de cuero
            colorOscuro(sr, paleta.ropa, 1.25f, a);
            rectLocal(sr, 6.5f * U + lean, by + 2f * U, 2.5f * U, 4 * U);
        }

        // --- Cabeza ---
        float hy = by + 6 * U;
        float hx = 2 * U + lean;
        color(sr, paleta.piel, a);
        rectLocal(sr, hx, hy, 7 * U, 5 * U);
        colorOscuro(sr, paleta.piel, 0.78f, a);
        rectLocal(sr, hx, hy, 1.5f * U, 5 * U);
        rectLocal(sr, hx, hy, 7 * U, 0.75f * U);

        if (tipo.equals("Trasgo")) {
            // Orejas puntiagudas y casco de cuero
            color(sr, paleta.piel, a);
            rectLocal(sr, hx - U, hy + 2.5f * U, U, 1.5f * U);
            rectLocal(sr, hx - 2 * U, hy + 3.5f * U, U, U);
            colorOscuro(sr, paleta.ropa, 0.9f, a);
            rectLocal(sr, hx - 0.5f * U, hy + 4 * U, 8 * U, 1.5f * U);
            // Colmillo
            color(sr, Color.WHITE, a);
            rectLocal(sr, hx + 5.5f * U, hy + 0.75f * U, 0.75f * U, 0.75f * U);
        } else if (tipo.equals("Momia")) {
            colorOscuro(sr, paleta.piel, 0.82f, a);
            rectLocal(sr, hx, hy + 1.6f * U, 7 * U, 0.5f * U);
            rectLocal(sr, hx, hy + 3.6f * U, 7 * U, 0.5f * U);
            color(sr, paleta.acento, a);                       // pañuelo rojo
            rectLocal(sr, hx - U, hy - 0.5f * U, 8 * U, U);
            rectLocal(sr, hx - 2 * U, hy - 1.5f * U, 1.5f * U, 1.5f * U);
        } else if (tipo.equals("Esqueleto")) {
            colorOscuro(sr, paleta.piel, 0.5f, a);              // mandíbula
            rectLocal(sr, hx + 3.5f * U, hy + 0.75f * U, 3 * U, 0.5f * U);
            color(sr, paleta.ropa, a);                         // casco
            rectLocal(sr, hx - 0.5f * U, hy + 4 * U, 8 * U, 1.5f * U);
            color(sr, paleta.acento, a);
            rectLocal(sr, hx + 3 * U, hy + 5.5f * U, U, U);
        }

        // Ojos brillantes (mirando hacia delante)
        float ojoY = hy + 2.3f * U;
        colorDirecto(sr, paleta.ojos.r, paleta.ojos.g, paleta.ojos.b, 0.35f * a);
        rectLocal(sr, hx + 3.5f * U, ojoY - 0.5f * U, 4 * U, 2 * U);
        color(sr, paleta.ojos, a);
        rectLocal(sr, hx + 4 * U, ojoY, U, U);
        rectLocal(sr, hx + 6 * U, ojoY, U, U);

        // --- Arma ---
        float angulo = anguloArma();
        float pivX = 8.5f * U + lean;
        float pivY = by + 2.5f * U;
        if (estado == Estado.ATACAR) {
            dibujarEstela(sr, pivX, pivY, a);
        }
        dibujarArma(sr, tipo, pivX, pivY, angulo, a);

        // --- Brazo delantero ---
        color(sr, paleta.piel, a);
        rectLocal(sr, 7 * U + lean, by + 1.5f * U, 2.5f * U, 3.5f * U);

        // "!" de alerta
        if (alerta > 0f) {
            float ay = y + alto + 18f + (0.7f - alerta) * 10f;
            float ax = centroX() - 3f;
            colorDirecto(sr, 0f, 0f, 0f, a);
            sr.rect(ax - 3f, ay - 3f, 12f, 26f);
            colorDirecto(sr, 1f, 0.25f, 0.2f, a);
            sr.rect(ax, ay + 7f, 6f, 13f);
            sr.rect(ax, ay, 6f, 4f);
        }
    }

    private float anguloArma() {
        switch (estado) {
            case PREPARAR: {
                float k = Math.min(1f, tiempoEstado / T_PREPARAR);
                float temblor = k > 0.6f ? MathUtils.sin(reloj * 60f) * 4f : 0f;
                return MathUtils.lerp(-25f, 120f, k) + temblor;
            }
            case ATACAR: {
                float k = Math.min(1f, tiempoEstado / T_ATACAR);
                return MathUtils.lerp(120f, -100f, k);
            }
            case RECUPERAR: {
                float k = Math.min(1f, tiempoEstado / T_RECUPERAR);
                return MathUtils.lerp(-100f, -25f, k * k);
            }
            default:
                return -25f + MathUtils.sin(reloj * 3f) * 4f;
        }
    }

    private void dibujarArma(ShapeRenderer sr, String tipo, float pivX, float pivY, float ang, float a) {
        if (tipo.equals("Trasgo")) {
            // Garrote de madera con clavos
            colorOscuro(sr, paleta.arma, 0.7f, a);
            rectGiradoLocal(sr, pivX, pivY, 1.4f * U, -U, 5 * U, ang);
            color(sr, paleta.arma, a);
            rectGiradoLocal(sr, pivX, pivY, 2.8f * U, 4 * U, 5 * U, ang);
            colorOscuro(sr, paleta.arma, 1.25f, a);
            rectGiradoLocal(sr, pivX, pivY, 0.8f * U, 4.5f * U, 4 * U, ang);
            color(sr, Color.LIGHT_GRAY, a);
            rectGiradoLocal(sr, pivX, pivY, 4.2f * U, 6 * U, 0.7f * U, ang);
            rectGiradoLocal(sr, pivX, pivY, 4.2f * U, 7.8f * U, 0.7f * U, ang);
        } else {
            // Hoja de metal con empuñadura
            colorOscuro(sr, paleta.acento, 0.6f, a);
            rectGiradoLocal(sr, pivX, pivY, 1.1f * U, -U, 2.2f * U, ang);
            color(sr, paleta.acento, a);
            rectGiradoLocal(sr, pivX, pivY, 3.6f * U, 1.1f * U, 0.9f * U, ang);
            color(sr, paleta.arma, a);
            rectGiradoLocal(sr, pivX, pivY, 1.6f * U, 2f * U, 9 * U, ang);
            rectGiradoLocal(sr, pivX, pivY, 0.8f * U, 11f * U, 0.8f * U, ang);
            colorDirecto(sr, 1f, 1f, 1f, 0.65f * a);
            rectGiradoLocal(sr, pivX, pivY, 0.45f * U, 2.4f * U, 8.4f * U, ang);
        }
    }

    /** Arco blanco que deja el arma al golpear. */
    private void dibujarEstela(ShapeRenderer sr, float pivX, float pivY, float a) {
        float k = Math.min(1f, tiempoEstado / T_ATACAR);
        float cx = mundoX(pivX);
        float cy = y + pivY;
        float dir = mirandoDerecha ? 1f : -1f;
        float desde = 110f;
        float hasta = MathUtils.lerp(110f, -100f, k);
        int pasos = 10;
        for (int i = 0; i < pasos; i++) {
            float a1 = MathUtils.lerp(desde, hasta, i / (float) pasos);
            float a2 = MathUtils.lerp(desde, hasta, (i + 1) / (float) pasos);
            float alpha = 0.55f * a * (i + 1) / pasos;
            colorDirecto(sr, 1f, 1f, 1f, alpha);
            float r1 = 7 * U;
            float r2 = 12 * U;
            float x1 = cx - dir * MathUtils.sinDeg(a1) * r1, y1 = cy + MathUtils.cosDeg(a1) * r1;
            float x2 = cx - dir * MathUtils.sinDeg(a1) * r2, y2 = cy + MathUtils.cosDeg(a1) * r2;
            float x3 = cx - dir * MathUtils.sinDeg(a2) * r2, y3 = cy + MathUtils.cosDeg(a2) * r2;
            float x4 = cx - dir * MathUtils.sinDeg(a2) * r1, y4 = cy + MathUtils.cosDeg(a2) * r1;
            sr.triangle(x1, y1, x2, y2, x3, y3);
            sr.triangle(x1, y1, x3, y3, x4, y4);
        }
    }
}
