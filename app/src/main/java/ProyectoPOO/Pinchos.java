package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Obstáculo peligroso: al tocarlo el héroe pierde una vida
 * (el escudo del Guerrero sí lo bloquea) y rebota hacia arriba.
 * Usa el mismo recibirDanio() que el resto del juego, así que respeta
 * la invulnerabilidad temporal.
 */
public class Pinchos extends ElementoMapa {

    public enum Estilo { ESTACAS, ROCA_AFILADA, CRISTAL }

    private static final float REBOTE = 380f;

    private final Estilo estilo;

    public Pinchos(float fraccionX, float alturaSobrePiso, float ancho, float alto, Estilo estilo) {
        super(fraccionX, alturaSobrePiso, ancho, alto);
        this.estilo = estilo;
    }

    /** Pinchos apoyados encima de una plataforma. */
    public static Pinchos sobre(ElementoMapa base, float desplazamiento,
                                float ancho, float alto, Estilo estilo) {
        Pinchos p = new Pinchos(base.getFraccionX(), base.getAlturaSuperior(), ancho, alto, estilo);
        p.desplazamientoX = base.getDesplazamientoX() + desplazamiento;
        return p;
    }

    @Override
    public void alColisionar(Personaje p, float w, float xAnterior, float yAnterior) {
        // Zona de daño un poco más pequeña que el dibujo para que sea justo
        float zx = getX(w) + ancho * 0.12f;
        float zw = ancho * 0.76f;
        float zy = getY();
        float zh = alto * 0.6f;

        boolean toca = p.getX() < zx + zw
            && p.getX() + p.getAncho() > zx
            && p.getY() < zy + zh
            && p.getY() + p.getAlto() > zy;

        if (toca && p.tiempoInvulnerable <= 0f) {
            p.recibirDanio();
            p.velocidadY = REBOTE;
            p.enSuelo = false;
        }
    }

    @Override
    public void dibujar(ShapeRenderer sr, float w) {
        float x = getX(w);
        float y = getY();
        int n = Math.max(2, Math.round(ancho / 18f));
        float paso = ancho / n;

        Color base;
        Color brillo;
        switch (estilo) {
            case CRISTAL:
                base = Color.valueOf("8e24aa");
                brillo = Color.valueOf("e1a8ff");
                break;
            case ROCA_AFILADA:
                base = Color.valueOf("8a6a3a");
                brillo = Color.valueOf("d9b777");
                break;
            case ESTACAS:
            default:
                base = Color.valueOf("7a4a22");
                brillo = Color.valueOf("c28a4e");
                break;
        }

        for (int i = 0; i < n; i++) {
            float ini = x + i * paso;
            float alturaPico = alto * (i % 2 == 0 ? 1f : 0.78f);
            sr.setColor(base);
            sr.triangle(ini, y, ini + paso, y, ini + paso / 2f, y + alturaPico);
            sr.setColor(brillo);
            sr.triangle(ini + paso * 0.30f, y, ini + paso * 0.55f, y, ini + paso * 0.5f, y + alturaPico * 0.8f);
        }
    }
}
