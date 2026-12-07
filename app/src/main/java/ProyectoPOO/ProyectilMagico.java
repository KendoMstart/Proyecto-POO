package ProyectoPOO;

public class ProyectilMagico {

    private float x;
    private float y;
    private float velocidadX;

    private final float ancho = 25f;
    private final float alto = 25f;

    // Distancia que recorre antes de desvanecerse (la bola mágica y la onda de espada)
    private float alcance = 520f;
    private float recorrido = 0f;

    public ProyectilMagico(float x, float y, boolean haciaDerecha) {
        this.x = x;
        this.y = y;
        this.velocidadX = haciaDerecha ? 500f : -500f;
    }

    public void actualizar(float delta) {
        x += velocidadX * delta;
        recorrido += Math.abs(velocidadX) * delta;
    }

    public ProyectilMagico conAlcance(float alcance) {
        this.alcance = alcance;
        return this;
    }

    public boolean agotado() {
        return recorrido >= alcance;
    }

    /** 1 al salir, 0 al final del recorrido (para desvanecerlo). */
    public float vidaRestante() {
        return Math.max(0f, 1f - recorrido / alcance);
    }

    public boolean vaHaciaDerecha() {
        return velocidadX > 0f;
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