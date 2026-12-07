package ProyectoPOO;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Clase base de todo lo que se coloca dentro de un escenario
 * (plataformas, bloques sólidos y obstáculos peligrosos).
 *
 * POO: herencia + polimorfismo. Cada hijo decide cómo se dibuja
 * y cómo reacciona cuando el personaje lo toca.
 *
 * Las posiciones son independientes de la resolución:
 *  - X se da como fracción del ancho de pantalla (0.0 = izquierda, 1.0 = derecha).
 *  - La altura se da en píxeles por encima del piso del escenario.
 */
public abstract class ElementoMapa {

    /** Margen (px) para decidir por dónde llegó el personaje. */
    protected static final float TOLERANCIA = 3f;

    protected final float fraccionX;
    protected final float alturaSobrePiso;
    protected final float ancho;
    protected final float alto;

    protected float desplazamientoX = 0f;
    protected float alturaPiso = 0f;

    protected ElementoMapa(float fraccionX, float alturaSobrePiso, float ancho, float alto) {
        this.fraccionX = fraccionX;
        this.alturaSobrePiso = alturaSobrePiso;
        this.ancho = ancho;
        this.alto = alto;
    }

    /** La llama el Escenario al agregar el elemento. */
    void asignarPiso(float alturaPiso) {
        this.alturaPiso = alturaPiso;
    }

    /** Mueve el elemento unos píxeles a la derecha de su posición base. */
    public ElementoMapa conDesplazamiento(float pixeles) {
        this.desplazamientoX = pixeles;
        return this;
    }

    public float getX(float anchoPantalla) {
        return fraccionX * anchoPantalla + desplazamientoX;
    }

    public float getY() {
        return alturaPiso + alturaSobrePiso;
    }

    public float getAncho() { return ancho; }
    public float getAlto() { return alto; }
    public float getFraccionX() { return fraccionX; }
    public float getDesplazamientoX() { return desplazamientoX; }

    /** Altura de la cara superior, medida desde el piso (sirve para apilar cosas encima). */
    public float getAlturaSuperior() {
        return alturaSobrePiso + alto;
    }

    /** ¿El rectángulo del personaje se cruza con este elemento? */
    protected boolean tocaA(Personaje p, float anchoPantalla) {
        float ex = getX(anchoPantalla);
        float ey = getY();
        return p.getX() < ex + ancho
            && p.getX() + p.getAncho() > ex
            && p.getY() < ey + alto
            && p.getY() + p.getAlto() > ey;
    }

    /** Para elementos animados (plataformas móviles). Por defecto no hace nada. */
    public void actualizar(float delta) {
    }

    /** Dibuja con el ShapeRenderer ya iniciado en modo Filled. */
    public abstract void dibujar(ShapeRenderer sr, float anchoPantalla);

    /**
     * Se llama cada frame DESPUÉS de mover al personaje.
     * (xAnterior, yAnterior) es donde estaba el personaje antes de moverse.
     */
    public abstract void alColisionar(Personaje p, float anchoPantalla,
                                      float xAnterior, float yAnterior);
}
