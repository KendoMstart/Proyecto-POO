package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Nivel 1: bosque encantado de día, con castillo lejano, hongos gigantes,
 * islas flotantes de pasto, una columna en ruinas y estacas.
 */
public class EscenarioPradera extends Escenario {

    public EscenarioPradera() {
        super("Bosque", "87ceeb", "2ecc71", 100f);

        // Escalera de islas flotantes (alturas medidas desde el piso)
        agregar(new Plataforma(0.19f,  95f, 150f, Plataforma.Estilo.PASTO));
        agregar(new Plataforma(0.33f, 185f, 150f, Plataforma.Estilo.PASTO));
        agregar(new Plataforma(0.47f, 275f, 180f, Plataforma.Estilo.PASTO));
        agregar(new Plataforma(0.64f, 185f, 150f, Plataforma.Estilo.PASTO));
        agregar(new Plataforma(0.78f,  95f, 150f, Plataforma.Estilo.PASTO));

        // Obstáculos en el suelo, a la derecha
        agregar(new BloqueSolido(0.905f, 0f, 40f, 80f, BloqueSolido.Estilo.COLUMNA_MUSGO));
        agregar(new Pinchos(0.945f, 0f, 56f, 28f, Pinchos.Estilo.ESTACAS));
    }

    @Override
    protected void dibujarFondo(ShapeRenderer sr, float w, float h) {
        // Sol
        sr.setColor(Color.valueOf("f9e04b"));
        sr.circle(w * 0.88f, h * 0.86f, 55);

        // Nubes
        sr.setColor(Color.WHITE);
        nube(sr, w * 0.15f, h * 0.80f, 1.2f);
        nube(sr, w * 0.50f, h * 0.88f, 1.0f);
        nube(sr, w * 0.72f, h * 0.70f, 1.4f);

        // Colinas (la mitad inferior queda tapada por el piso)
        sr.setColor(Color.valueOf("58d68d"));
        sr.circle(w * 0.25f, alturaPiso, 190);
        sr.circle(w * 0.78f, alturaPiso, 240);
        sr.setColor(Color.valueOf("45b974"));
        sr.circle(w * 0.52f, alturaPiso, 130);

        // Castillo lejano
        castillo(sr, w * 0.36f, alturaPiso);
    }

    @Override
    protected void dibujarDecoracion(ShapeRenderer sr, float w, float h) {
        // Franja de pasto oscuro sobre el piso
        sr.setColor(Color.valueOf("27ae60"));
        sr.rect(0, alturaPiso - 14, w, 14);

        // Arbustos
        sr.setColor(Color.valueOf("1e8449"));
        arbusto(sr, w * 0.20f, alturaPiso);
        arbusto(sr, w * 0.62f, alturaPiso);

        // Hongos gigantes
        hongo(sr, w * 0.07f, alturaPiso, 1.0f);
        hongo(sr, w * 0.55f, alturaPiso, 1.4f);
        hongo(sr, w * 0.84f, alturaPiso, 0.8f);
    }

    private void castillo(ShapeRenderer sr, float x, float y) {
        sr.setColor(Color.valueOf("8fa3b8"));
        sr.rect(x, y, 150, 120);                       // muro central
        sr.rect(x - 40, y, 44, 170);                   // torre izquierda
        sr.rect(x + 146, y, 44, 200);                  // torre derecha
        sr.setColor(Color.valueOf("c0392b"));          // techos rojos
        sr.triangle(x - 46, y + 170, x - 18, y + 215, x + 10, y + 170);
        sr.triangle(x + 140, y + 200, x + 168, y + 250, x + 196, y + 200);
        sr.setColor(Color.valueOf("5d6d7e"));          // puerta y ventanas
        sr.rect(x + 62, y, 26, 44);
        sr.rect(x - 24, y + 110, 12, 20);
        sr.rect(x + 162, y + 140, 12, 20);
    }

    private void arbusto(ShapeRenderer sr, float x, float y) {
        sr.circle(x, y, 22);
        sr.circle(x + 26, y + 6, 28);
        sr.circle(x + 54, y, 22);
    }

    private void hongo(ShapeRenderer sr, float x, float y, float e) {
        sr.setColor(Color.valueOf("f5e6c8"));
        sr.rect(x - 7 * e, y, 14 * e, 34 * e);                // tallo
        sr.setColor(Color.valueOf("c0392b"));
        sr.circle(x, y + 42 * e, 28 * e);                     // sombrero
        sr.setColor(Color.WHITE);                             // lunares
        sr.circle(x - 12 * e, y + 46 * e, 5 * e);
        sr.circle(x + 8 * e, y + 54 * e, 6 * e);
        sr.circle(x + 15 * e, y + 40 * e, 4 * e);
    }
}
