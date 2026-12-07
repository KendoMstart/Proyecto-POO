package ProyectoPOO;

public class Flecha {

    private float x;
    private float y;
    private float velocidadX;
    private float velocidadY;

    private final float ancho = 30f;
    private final float alto = 8f;

    // Alcance máximo: la flecha cae y desaparece al recorrer esta distancia
    public static final float ALCANCE = 650f;
    private float recorrido = 0f;

    public Flecha(float x, float y, boolean haciaDerecha, float velocidadVertical) {
        this.x = x;
        this.y = y;
        this.velocidadX = haciaDerecha ? 650f : -650f;
        this.velocidadY = velocidadVertical;
    }

    public void actualizar(float delta) {
        x += velocidadX * delta;
        y += velocidadY * delta;
        recorrido += Math.abs(velocidadX) * delta;
    }

    /** ¿Ya recorrió todo su alcance? */
    public boolean agotada() {
        return recorrido >= ALCANCE;
    }

    public float getVelocidadX() {
        return velocidadX;
    }

    public float getVelocidadY() {
        return velocidadY;
    }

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
}