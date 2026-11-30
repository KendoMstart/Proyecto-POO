package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Nivel 2: desierto de ruinas antiguas, con pirámides, dunas, losas de
 * arenisca flotantes, un pilar con jeroglíficos y rocas afiladas.
 */
public class EscenarioDesierto extends Escenario {

    public EscenarioDesierto() {
        super("Desierto", "f8c471", "e0b872", 100f);

        // Losas de arenisca en zigzag (alturas medidas desde el piso)
        agregar(new Plataforma(0.17f,  95f, 140f, Plataforma.Estilo.ARENA));
        agregar(new Plataforma(0.30f, 170f, 140f, Plataforma.Estilo.ARENA));
        Plataforma trampa =
        agregar(new Plataforma(0.43f,  95f, 200f, Plataforma.Estilo.ARENA));
        agregar(new Plataforma(0.62f, 185f, 150f, Plataforma.Estilo.ARENA));
        agregar(new Plataforma(0.76f, 270f, 150f, Plataforma.Estilo.ARENA));

        // Rocas afiladas sobre la losa baja del centro
        agregar(Pinchos.sobre(trampa, 65f, 70f, 30f, Pinchos.Estilo.ROCA_AFILADA));

        // Pilar en ruinas en el suelo, a la derecha
        agregar(new BloqueSolido(0.905f, 0f, 40f, 100f, BloqueSolido.Estilo.PILAR_ARENA));
    }

    @Override
    protected void dibujarFondo(ShapeRenderer sr, float w, float h) {
        // Sol grande
        sr.setColor(Color.valueOf("e74c3c"));
        sr.circle(w * 0.75f, h * 0.75f, 90);
        sr.setColor(Color.valueOf("f5b041"));
        sr.circle(w * 0.75f, h * 0.75f, 70);

        // Pirámides lejanas
        sr.setColor(Color.valueOf("c9974f"));
        sr.triangle(w * 0.08f, alturaPiso, w * 0.20f, alturaPiso + 190, w * 0.32f, alturaPiso);
        sr.setColor(Color.valueOf("b9863f"));
        sr.triangle(w * 0.26f, alturaPiso, w * 0.34f, alturaPiso + 120, w * 0.42f, alturaPiso);

        // Dunas
        sr.setColor(Color.valueOf("d4a35a"));
        sr.circle(w * 0.18f, alturaPiso - 20, 210);
        sr.circle(w * 0.70f, alturaPiso - 30, 260);
        sr.setColor(Color.valueOf("c8923f"));
        sr.circle(w * 0.45f, alturaPiso - 10, 150);
    }

    @Override
    protected void dibujarDecoracion(ShapeRenderer sr, float w, float h) {
        sr.setColor(Color.valueOf("c8923f"));
        sr.rect(0, alturaPiso - 12, w, 12);

        cactus(sr, w * 0.25f, alturaPiso, 120);
        cactus(sr, w * 0.55f, alturaPiso, 90);
        cactus(sr, w * 0.955f, alturaPiso, 110);

        // Rocas
        sr.setColor(Color.valueOf("7e5f3a"));
        sr.circle(w * 0.40f, alturaPiso, 24);
        sr.circle(w * 0.40f + 26, alturaPiso, 16);

        // Cráneo de bestia semienterrado
        sr.setColor(Color.valueOf("efe6d2"));
        sr.circle(w * 0.08f, alturaPiso + 6, 20);
        sr.setColor(Color.valueOf("3b2a14"));
        sr.circle(w * 0.08f - 7, alturaPiso + 9, 5);
        sr.circle(w * 0.08f + 7, alturaPiso + 9, 5);
    }

    private void cactus(ShapeRenderer sr, float x, float y, float alto) {
        sr.setColor(Color.valueOf("1e8449"));
        sr.rect(x, y, 22, alto);                      // tronco
        sr.circle(x + 11, y + alto, 11);              // punta
        sr.rect(x - 22, y + alto * 0.45f, 22, 12);    // brazo izquierdo
        sr.rect(x - 22, y + alto * 0.45f, 12, alto * 0.30f);
        sr.rect(x + 22, y + alto * 0.30f, 22, 12);    // brazo derecho
        sr.rect(x + 32, y + alto * 0.30f, 12, alto * 0.35f);
    }
}
