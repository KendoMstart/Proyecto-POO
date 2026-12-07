package ProyectoPOO;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public abstract class Item {

    // Características comunes de los objetos
    protected float x, y;
    protected float ancho, alto;
    protected boolean recogido = false;

    // Animación: flota arriba y abajo con un brillo detrás
    protected float reloj = (float) (Math.random() * 6f);

    // Constructor de la clase padre
    public Item(float x, float y, float ancho, float alto) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
    }

    // Cada objeto tendrá su propio efecto
    public abstract void recoger(Personaje jugador);
    public abstract void render(SpriteBatch batch);
    public abstract void dispose();

    /**
     * Dibuja el ícono del objeto flotando, con brillo y sombra.
     * Lo usan todos los ítems para verse iguales de "vivos".
     */
    protected void dibujarFlotando(SpriteBatch batch, Texture icono, Color brillo) {
        if (recogido) {
            return;
        }
        reloj += Math.min(Gdx.graphics.getDeltaTime(), 1f / 30f);
        float flota = 6f + (float) Math.sin(reloj * 3f) * 5f;
        float pulso = 0.75f + 0.25f * (float) Math.sin(reloj * 5f);

        // Sombra en el suelo (más pequeña cuanto más alto flota)
        float sombra = ancho * (1.1f - flota * 0.02f);
        batch.setColor(0f, 0f, 0f, 0.3f);
        batch.draw(Recursos.brillo(), x + ancho / 2f - sombra / 2f, y - 4f, sombra, 8f);

        // Brillo de color detrás del ícono
        float r = Math.max(ancho, alto) * 1.6f * pulso;
        batch.setColor(brillo.r, brillo.g, brillo.b, 0.45f);
        batch.draw(Recursos.brillo(), x + ancho / 2f - r / 2f, y + flota + alto / 2f - r / 2f, r, r);

        // Ícono (cuadrado, centrado en el área del objeto)
        float tam = Math.max(ancho, alto) * 1.05f;
        batch.setColor(Color.WHITE);
        batch.draw(icono, x + ancho / 2f - tam / 2f, y + flota, tam, tam);

        // Destello que cruza de vez en cuando
        float ciclo = reloj % 3f;
        if (ciclo < 0.25f) {
            float k = ciclo / 0.25f;
            batch.setColor(1f, 1f, 1f, 0.7f * (1f - Math.abs(k * 2f - 1f)));
            batch.draw(Recursos.brillo(), x + ancho / 2f - tam * 0.3f + tam * (k - 0.5f) * 0.6f,
                y + flota + tam * 0.35f, tam * 0.6f, tam * 0.6f);
        }
        batch.setColor(Color.WHITE);
    }

    /**
     * Crea un ítem de ayuda al azar. Pesos: poción 30, botas 20, pluma 20,
     * escudo 15, corazón 15.
     */
    public static Item aleatorio(float x, float y) {
        int r = (int) (Math.random() * 100);
        if (r < 30) {
            return new PocionStamina(x, y);
        } else if (r < 50) {
            return new BotasVelocidad(x, y);
        } else if (r < 70) {
            return new PlumaDobleSalto(x, y);
        } else if (r < 85) {
            return new EscudoProtector(x, y);
        }
        return new CorazonVida(x, y);
    }

    // Métodos comunes
    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getAncho() {
        return ancho;
    }

    public float getAlto() {
        return alto;
    }

    public boolean estaRecogido() {
        return recogido;
    }

    public void reiniciar() {
        recogido = false;
    }

}
