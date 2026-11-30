package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import java.util.Random;

/**
 * Nivel 3: bosque maldito de noche, con luna, torre en ruinas, fuegos fatuos,
 * piedras con runas flotantes, una lápida y cristales venenosos.
 */
public class EscenarioNoche extends Escenario {
    private static final int CANTIDAD_ESTRELLAS = 70;
    private final float[] estrellasX = new float[CANTIDAD_ESTRELLAS]; // 0..1
    private final float[] estrellasY = new float[CANTIDAD_ESTRELLAS]; // 0..1

    public EscenarioNoche() {
        super("Noche", "0b1026", "1e3d2f", 100f);
        Random r = new Random(42); // semilla fija: las estrellas no cambian de lugar
        for (int i = 0; i < CANTIDAD_ESTRELLAS; i++) {
            estrellasX[i] = r.nextFloat();
            estrellasY[i] = 0.35f + r.nextFloat() * 0.65f;
        }

        // Piedras con runas (alturas medidas desde el piso)
        agregar(new Plataforma(0.17f,  95f, 150f, Plataforma.Estilo.RUNA));
        agregar(new Plataforma(0.31f, 185f, 150f, Plataforma.Estilo.RUNA));
        Plataforma alta =
        agregar(new Plataforma(0.46f, 275f, 190f, Plataforma.Estilo.RUNA));
        agregar(new Plataforma(0.64f, 185f, 150f, Plataforma.Estilo.RUNA));
        Plataforma baja =
        agregar(new Plataforma(0.78f,  95f, 150f, Plataforma.Estilo.RUNA));

        // Lápida que cubre el paso en la piedra más alta
        agregar(BloqueSolido.sobre(alta, 120f, 40f, 52f, BloqueSolido.Estilo.LAPIDA));

        // Cristales venenosos
        agregar(Pinchos.sobre(baja, 80f, 54f, 26f, Pinchos.Estilo.CRISTAL));
        agregar(new Pinchos(0.945f, 0f, 56f, 28f, Pinchos.Estilo.CRISTAL));
    }

    @Override
    protected void dibujarFondo(ShapeRenderer sr, float w, float h) {
        // Estrellas
        sr.setColor(Color.WHITE);
        for (int i = 0; i < CANTIDAD_ESTRELLAS; i++) {
            sr.rect(estrellasX[i] * w, estrellasY[i] * h, 3, 3);
        }

        // Luna (círculo + círculo del color del cielo = creciente)
        sr.setColor(Color.valueOf("f4f1de"));
        sr.circle(w * 0.80f, h * 0.80f, 50);
        sr.setColor(colorCielo);
        sr.circle(w * 0.80f + 20, h * 0.80f + 10, 42);

        // Montañas
        sr.setColor(Color.valueOf("1b2540"));
        sr.triangle(w * 0.00f, alturaPiso, w * 0.20f, h * 0.45f, w * 0.42f, alturaPiso);
        sr.triangle(w * 0.30f, alturaPiso, w * 0.55f, h * 0.55f, w * 0.80f, alturaPiso);
        sr.triangle(w * 0.65f, alturaPiso, w * 0.85f, h * 0.40f, w * 1.05f, alturaPiso);

        // Torre en ruinas sobre la montaña del centro
        float tx = w * 0.53f;
        sr.setColor(Color.valueOf("141b30"));
        sr.rect(tx, h * 0.45f, 46, 120);
        sr.rect(tx - 6, h * 0.45f + 120, 14, 18);     // almenas
        sr.rect(tx + 16, h * 0.45f + 120, 14, 18);
        sr.rect(tx + 38, h * 0.45f + 120, 10, 10);    // almena rota
        sr.setColor(Color.valueOf("f4d03f"));         // ventana encendida
        sr.rect(tx + 17, h * 0.45f + 70, 10, 16);
    }

    @Override
    protected void dibujarDecoracion(ShapeRenderer sr, float w, float h) {
        sr.setColor(Color.valueOf("16301f"));
        sr.rect(0, alturaPiso - 12, w, 12);

        arbol(sr, w * 0.12f, alturaPiso, 1.0f);
        arbol(sr, w * 0.33f, alturaPiso, 1.4f);
        arbol(sr, w * 0.58f, alturaPiso, 1.1f);
        arbol(sr, w * 0.88f, alturaPiso, 1.5f);

        // Fuegos fatuos
        sr.setColor(Color.valueOf("7df9ff"));
        sr.circle(w * 0.22f, alturaPiso + 60, 5);
        sr.circle(w * 0.47f, alturaPiso + 120, 4);
        sr.circle(w * 0.71f, alturaPiso + 80, 5);
        sr.circle(w * 0.93f, alturaPiso + 150, 4);
    }

    private void arbol(ShapeRenderer sr, float x, float y, float e) {
        sr.setColor(Color.valueOf("4a3320"));
        sr.rect(x - 8 * e, y, 16 * e, 50 * e);                 // tronco
        sr.setColor(Color.valueOf("0f5132"));
        sr.triangle(x - 50 * e, y + 40 * e, x, y + 130 * e, x + 50 * e, y + 40 * e);
        sr.triangle(x - 40 * e, y + 90 * e, x, y + 170 * e, x + 40 * e, y + 90 * e);
    }
}
