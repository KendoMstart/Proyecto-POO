package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/**
 * Arena del jefe final: el Trono Sombrío. Sala volcánica con plataformas de
 * obsidiana en varios niveles para esquivar las embestidas y las ondas de
 * choque del jefe. Sus bordes NO llevan a otro mapa.
 */
public class EscenarioJefe extends Escenario {

    private final Color tmpColor = new Color();

    public EscenarioJefe() {
        super("Trono Sombrío", "12040c", "4a0f1c", "2b1f2e", 100f);

        Plataforma izquierdaBaja = agregar(new Plataforma(0.06f, 115f, 170f, Plataforma.Estilo.OBSIDIANA));
        Plataforma derechaBaja = agregar(new Plataforma(0.80f, 115f, 170f, Plataforma.Estilo.OBSIDIANA));
        agregar(new Plataforma(0.24f, 225f, 160f, Plataforma.Estilo.OBSIDIANA));
        agregar(new Plataforma(0.62f, 225f, 160f, Plataforma.Estilo.OBSIDIANA));
        Plataforma cima = agregar(new Plataforma(0.43f, 335f, 170f, Plataforma.Estilo.OBSIDIANA));

        // Un solo ítem al azar en una de estas plataformas
        puntoItemSobre(cima);
        puntoItemSobre(izquierdaBaja);
        puntoItemSobre(derechaBaja);
    }

    @Override
    public String getSubtitulo() { return "JEFE FINAL"; }

    @Override
    public boolean esArenaJefe() { return true; }

    @Override
    public PaletaEnemigo getPaletaEnemigos() { return PaletaEnemigo.jefe(); }

    /** En la arena solo aparece el jefe. */
    public JefeFinal crearJefe(float anchoPantalla, float altoPantalla) {
        return new JefeFinal(anchoPantalla * 0.70f, alturaPiso, anchoPantalla, altoPantalla);
    }

    @Override
    protected int cantidadItems() {
        return 1;
    }

    @Override
    protected void dibujarFondo(ShapeRenderer sr, float w, float h) {
        // Luna roja eclipsada
        astro(sr, w * 0.5f, h * 0.74f, 90, Color.valueOf("ff5a4a"), Color.valueOf("ff2a3a"));
        float t = (h * 0.74f + 8 - alturaPiso) / (h - alturaPiso);
        sr.setColor(Recursos.mezclar(colorHorizonte, colorCielo, t, tmpColor).mul(0.8f, 0.8f, 0.8f, 1f));
        sr.circle(w * 0.5f + 14, h * 0.74f + 8, 82, 48);

        // Muro del salón con columnas
        sr.setColor(Color.valueOf("1d1220"));
        sr.rect(0, alturaPiso, w, h * 0.22f);
        for (int i = 0; i < 7; i++) {
            float cx = w * (i / 6f);
            sr.setColor(Color.valueOf("2a1b2e"));
            sr.rect(cx - 26, alturaPiso, 52, h * 0.62f);
            sr.setColor(Color.valueOf("231626"));
            sr.rect(cx - 26, alturaPiso, 14, h * 0.62f);
            sr.setColor(Color.valueOf("3a2840"));
            sr.rect(cx - 32, alturaPiso + h * 0.62f - 16, 64, 16);
            sr.rect(cx - 32, alturaPiso, 64, 14);
            // Antorcha con fuego
            if (i % 2 == 1) {
                float fuego = 0.7f + 0.3f * MathUtils.sin(tiempo * 12f + i);
                sr.setColor(1f, 0.45f, 0.1f, 0.15f * fuego);
                sr.circle(cx, alturaPiso + h * 0.36f, 55 * fuego, 24);
                sr.setColor(Color.valueOf("4a3a2a"));
                sr.rect(cx - 4, alturaPiso + h * 0.30f, 8, 24);
                sr.setColor(1f, 0.55f, 0.1f, 1f);
                sr.triangle(cx - 9, alturaPiso + h * 0.30f + 24, cx + 9, alturaPiso + h * 0.30f + 24,
                    cx + MathUtils.sin(tiempo * 9f + i) * 3f, alturaPiso + h * 0.30f + 24 + 26 * fuego);
                sr.setColor(1f, 0.9f, 0.4f, 1f);
                sr.triangle(cx - 4, alturaPiso + h * 0.30f + 24, cx + 4, alturaPiso + h * 0.30f + 24,
                    cx, alturaPiso + h * 0.30f + 24 + 13 * fuego);
            }
        }

        // Cadenas colgando del techo
        sr.setColor(Color.valueOf("3e3346"));
        for (int i = 0; i < 4; i++) {
            float cx = w * (0.17f + i * 0.22f) + MathUtils.sin(tiempo * 1.2f + i) * 4f;
            for (float cy = h; cy > h * 0.78f; cy -= 14) {
                sr.rect(cx - 3, cy - 10, 6, 10);
            }
        }

        // Trono al fondo
        float tx = w * 0.5f;
        sr.setColor(Color.valueOf("2e1f33"));
        sr.rect(tx - 70, alturaPiso, 140, 60);
        sr.rect(tx - 50, alturaPiso + 60, 100, 150);
        sr.setColor(Color.valueOf("6b1023"));
        sr.rect(tx - 34, alturaPiso + 60, 68, 120);
        sr.setColor(Color.valueOf("c9a227"));
        sr.triangle(tx - 50, alturaPiso + 210, tx - 30, alturaPiso + 210, tx - 40, alturaPiso + 245);
        sr.triangle(tx - 15, alturaPiso + 210, tx + 15, alturaPiso + 210, tx, alturaPiso + 255);
        sr.triangle(tx + 30, alturaPiso + 210, tx + 50, alturaPiso + 210, tx + 40, alturaPiso + 245);
    }

    @Override
    protected void dibujarDecoracion(ShapeRenderer sr, float w, float h) {
        // Borde del suelo y grietas de lava que laten
        sr.setColor(Color.valueOf("3e2e44"));
        sr.rect(0, alturaPiso - 8, w, 8);
        float lat = 0.6f + 0.4f * MathUtils.sin(tiempo * 2.5f);
        for (int i = 0; i < 10; i++) {
            float gx = w * (i * 0.1f + 0.03f);
            float gy = 20f + (i * 31 % 50);
            sr.setColor(1f, 0.4f, 0.1f, 0.25f * lat);
            sr.rect(gx - 6, gy - 4, 60, 12);
            sr.setColor(1f, 0.45f + 0.2f * lat, 0.1f, 1f);
            sr.rect(gx, gy, 24, 3);
            sr.rect(gx + 22, gy + 3, 3, 6);
            sr.rect(gx + 24, gy + 8, 22, 3);
        }
        // Calaveras decorativas a los lados
        calavera(sr, w * 0.03f, alturaPiso);
        calavera(sr, w * 0.96f, alturaPiso);
    }

    private void calavera(ShapeRenderer sr, float x, float y) {
        sr.setColor(Color.valueOf("d8d0c0"));
        sr.rect(x - 10, y, 20, 18);
        sr.rect(x - 7, y - 4, 14, 6);
        sr.setColor(Color.valueOf("12040c"));
        sr.rect(x - 7, y + 7, 5, 5);
        sr.rect(x + 2, y + 7, 5, 5);
    }

    @Override
    public void dibujarAmbiente(ShapeRenderer sr, float w, float h) {
        // Brasas que suben
        for (int i = 0; i < 36; i++) {
            float vel = 0.04f + (i % 4) * 0.02f;
            float py = ((i * 0.113f + tiempo * vel) % 1f) * h;
            float px = w * ((i * 0.0731f) % 1f) + MathUtils.sin(tiempo * 2f + i) * 14f;
            float vida = 1f - py / h;
            sr.setColor(1f, 0.5f + 0.3f * (i % 2), 0.15f, 0.7f * vida);
            sr.rect(px, py, i % 3 == 0 ? 4 : 3, i % 3 == 0 ? 4 : 3);
        }
    }
}
