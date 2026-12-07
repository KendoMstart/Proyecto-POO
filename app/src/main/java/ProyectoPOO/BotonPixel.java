package ProyectoPOO;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Botón con estilo pixel-art para las pantallas de menú (Game Over, Victoria,
 * selector). Se resalta al pasar el mouse o al elegirlo con el teclado.
 */
public class BotonPixel {

    private final String texto;
    private final Color colorAcento;
    private float x, y;
    private final float ancho, alto;
    private float brillo = 0f;   // animación del resaltado

    public BotonPixel(String texto, float ancho, float alto, Color colorAcento) {
        this.texto = texto;
        this.ancho = ancho;
        this.alto = alto;
        this.colorAcento = colorAcento;
    }

    public void ubicar(float x, float y) {
        this.x = x;
        this.y = y;
    }

    /** ¿El mouse está encima? (coordenadas de pantalla con Y hacia arriba) */
    public boolean mouseEncima() {
        float mx = Gdx.input.getX();
        float my = Gdx.graphics.getHeight() - Gdx.input.getY();
        return mx >= x && mx <= x + ancho && my >= y && my <= y + alto;
    }

    public boolean clicado() {
        return Gdx.input.justTouched() && mouseEncima();
    }

    public void dibujar(ShapeRenderer sr, boolean seleccionado, float delta) {
        brillo += ((seleccionado ? 1f : 0f) - brillo) * Math.min(1f, delta * 12f);
        float levantar = brillo * 4f;

        // Sombra
        sr.setColor(0f, 0f, 0f, 0.5f);
        sr.rect(x + 6f, y - 6f, ancho, alto);

        Color relleno = new Color(0.12f, 0.10f, 0.18f, 0.95f).lerp(colorAcento, 0.55f * brillo);
        Color borde = new Color(0.35f, 0.32f, 0.45f, 1f).lerp(Color.WHITE, brillo);
        Recursos.panel(sr, x, y + levantar, ancho, alto, 4f, relleno, borde);

        // Brillo superior
        sr.setColor(1f, 1f, 1f, 0.08f + 0.12f * brillo);
        sr.rect(x + 8f, y + levantar + alto - 14f, ancho - 16f, 6f);

        // Marcador lateral
        if (brillo > 0.05f) {
            sr.setColor(colorAcento.r, colorAcento.g, colorAcento.b, brillo);
            float ty = y + levantar + alto / 2f;
            sr.triangle(x - 26f + brillo * 6f, ty - 10f, x - 26f + brillo * 6f, ty + 10f, x - 10f + brillo * 6f, ty);
        }
    }

    public void dibujarTexto(SpriteBatch batch) {
        float levantar = brillo * 4f;
        float escala = 3f;
        Recursos.textoCentrado(batch, texto, x + ancho / 2f,
            y + levantar + alto / 2f + Recursos.altoTexto(escala) / 2f, escala, Color.WHITE);
    }

    public float getAncho() { return ancho; }
    public float getAlto() { return alto; }
}
