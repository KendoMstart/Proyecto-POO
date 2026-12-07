package ProyectoPOO;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/**
 * Plataforma que se mueve de lado a lado o de arriba a abajo y lleva al
 * jugador encima. Sirve para cruzar fosos grandes (parkour obligatorio).
 */
public class PlataformaMovil extends Plataforma {

    private final float rangoX;
    private final float rangoY;
    private final float periodo;
    private float fase;
    private float offX, offY;
    private float dX, dY;
    private boolean jugadorEncima = false;

    /**
     * @param rangoX  cuántos píxeles se aleja a cada lado (0 = no se mueve en X)
     * @param rangoY  cuántos píxeles sube y baja (0 = no se mueve en Y)
     * @param periodo segundos que tarda una ida y vuelta
     */
    public PlataformaMovil(float fraccionX, float alturaSuperficie, float ancho, Estilo estilo,
                           float rangoX, float rangoY, float periodo) {
        super(fraccionX, alturaSuperficie, ancho, estilo);
        this.rangoX = rangoX;
        this.rangoY = rangoY;
        this.periodo = periodo;
    }

    @Override
    public void actualizar(float delta) {
        fase += delta;
        float ang = MathUtils.PI2 * fase / periodo;
        float nx = MathUtils.sin(ang) * rangoX;
        float ny = MathUtils.sin(ang) * rangoY;
        dX = nx - offX;
        dY = ny - offY;
        offX = nx;
        offY = ny;
    }

    @Override
    public float getX(float anchoPantalla) {
        return super.getX(anchoPantalla) + offX;
    }

    @Override
    public float getY() {
        return super.getY() + offY;
    }

    @Override
    public void alColisionar(Personaje p, float w, float xAnterior, float yAnterior) {
        float x = getX(w);
        float techo = getY() + alto;
        boolean encimaEnX = p.x + p.ancho > x && p.x < x + ancho;
        boolean cayendo = p.velocidadY <= 0f;
        boolean veniaDeArriba = yAnterior >= techo - Math.abs(dY) - TOLERANCIA - 2f;
        // Si ya estaba encima, se pega aunque la plataforma baje más rápido que la gravedad
        boolean pegado = jugadorEncima && cayendo && p.y <= techo + 12f && p.y >= techo - 12f;

        if (encimaEnX && cayendo && ((veniaDeArriba && p.y <= techo) || pegado)) {
            p.y = techo;
            p.velocidadY = 0f;
            p.enSuelo = true;
            p.x += dX;                       // la plataforma lo lleva
            if (p.tiempoDobleSaltoRestante > 0f) {
                p.segundoSaltoDisponible = true;
            }
            jugadorEncima = true;
        } else {
            jugadorEncima = false;
        }
    }

    @Override
    public void dibujar(ShapeRenderer sr, float w) {
        // Guía del recorrido (puntos tenues)
        float baseX = super.getX(w);
        float baseY = super.getY() + alto / 2f;
        sr.setColor(1f, 1f, 1f, 0.18f);
        for (int i = -4; i <= 4; i++) {
            float k = i / 4f;
            sr.rect(baseX + ancho / 2f + k * rangoX - 2f, baseY + k * rangoY - 2f, 4f, 4f);
        }
        super.dibujar(sr, w);
        // Engranaje / runa central para que se note que se mueve
        float x = getX(w);
        float y = getY();
        sr.setColor(1f, 0.85f, 0.3f, 0.9f);
        sr.rect(x + ancho / 2f - 6f, y + 4f, 12f, 4f);
        sr.rect(x + ancho / 2f - 2f, y, 4f, 12f);
    }
}
