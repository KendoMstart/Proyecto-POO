package ProyectoPOO;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Héroe jugable con animaciones procedurales (no necesita spritesheets):
 * respiración al estar quieto, rebote y inclinación al caminar/correr,
 * estirar/aplastar al saltar y aterrizar, embestida al atacar, aura al usar
 * la habilidad especial y sombra bajo los pies.
 *
 * POO: Guerrero, Mago y Arquero heredan de esta clase y solo cambian
 * sus rasgos (protected) para verse y moverse distinto.
 */
public class Heroe extends Personaje {

    // ----- Rasgos propios de cada héroe (los ajustan PRS1, PRS2, PRS3) -----
    protected String nombreClase = "Héroe";
    protected Color colorAura = Color.WHITE;
    protected float amplitudRespiracion = 0.02f; // cuánto "late" el cuerpo quieto
    protected float rebotePaso = 4f;             // px que sube en cada paso
    protected float inclinacionCorrer = 6f;      // grados hacia delante al correr
    protected float levitacion = 0f;             // px que flota quieto (Mago)
    protected float embestidaAtaque = 10f;       // px que se lanza al atacar
    protected int cantidadChispas = 0;           // partículas que lo rodean (Mago)

    // ----- Estado de animación -----
    private static final float DURACION_ATAQUE = 0.18f;
    private static final float DURACION_ESPECIAL = 0.35f;
    private static final float DURACION_ATERRIZAJE = 0.12f;

    private float reloj = 0f;
    private float tiempoAtaque = 0f;
    private float tiempoEspecial = 0f;
    private float tiempoAterrizaje = 0f;
    private boolean estabaEnSuelo = true;

    private final Texture texturaPixel;
    private final Texture texturaBrillo;

    public Heroe(float x, float y, float ancho, float alto,
                 String archivoSelector, String archivoDerecha, String archivoIzquierda,
                 Color colorTint) {
        super(x, y, ancho, alto, archivoSelector, archivoDerecha, archivoIzquierda, colorTint);
        texturaPixel = crearPixel();
        texturaBrillo = crearBrillo(64);
    }

    public String getNombreClase() {
        return nombreClase;
    }

    /** Llamar cuando el héroe realmente lanza su ataque básico. */
    public void animarAtaque() {
        tiempoAtaque = DURACION_ATAQUE;
    }

    /** Llamar cuando el héroe realmente usa su habilidad especial. */
    public void animarEspecial() {
        tiempoEspecial = DURACION_ESPECIAL;
    }

    // ------------------------------------------------------------------
    // Dibujo con animación
    // ------------------------------------------------------------------
    @Override
    public void render(SpriteBatch batch) {
        float dt = Math.min(Gdx.graphics.getDeltaTime(), 1f / 30f);
        actualizarAnimacion(dt);

        Texture sprite = mirandoDerecha ? texturaDerecha : texturaIzquierda;
        float dir = mirandoDerecha ? 1f : -1f;

        boolean enAire = !enSuelo;
        boolean caminando = enSuelo && Math.abs(velocidadX) > 1f;
        boolean corriendo = caminando && Math.abs(velocidadX) > velocidadCaminar + 1f;

        float offsetX = 0f;
        float offsetY = 0f;
        float escalaX = 1f;
        float escalaY = 1f;
        float rotacion = 0f;

        if (enAire) {
            // Estirar al subir, achatar un poco al caer
            if (velocidadY > 0f) {
                escalaX = 0.94f;
                escalaY = 1.08f;
            } else {
                escalaX = 1.04f;
                escalaY = 0.96f;
            }
            rotacion = -dir * 3f;
        } else if (caminando) {
            float fase = reloj * (corriendo ? 18f : 11f);
            offsetY = Math.abs((float) Math.sin(fase)) * (corriendo ? rebotePaso * 1.5f : rebotePaso);
            rotacion = -dir * (corriendo ? inclinacionCorrer : inclinacionCorrer * 0.35f)
                     + (float) Math.sin(fase) * 2.5f;
        } else {
            // Quieto: respirar (y levitar si es el Mago)
            float latido = (float) Math.sin(reloj * 2.5f);
            escalaY = 1f + amplitudRespiracion * latido;
            escalaX = 1f - amplitudRespiracion * 0.5f * latido;
            offsetY = levitacion * (1f + (float) Math.sin(reloj * 3f)) * 0.5f;
        }

        // Aplastamiento al aterrizar
        if (tiempoAterrizaje > 0f) {
            float k = tiempoAterrizaje / DURACION_ATERRIZAJE;
            escalaY *= 1f - 0.15f * k;
            escalaX *= 1f + 0.10f * k;
        }

        // Embestida del ataque básico
        if (tiempoAtaque > 0f) {
            float p = 1f - tiempoAtaque / DURACION_ATAQUE;
            float onda = (float) Math.sin(p * Math.PI);
            offsetX += dir * embestidaAtaque * onda;
            rotacion += -dir * 12f * onda;
        }

        // Pulso de la habilidad especial
        float pulso = 0f;
        if (tiempoEspecial > 0f) {
            float p = 1f - tiempoEspecial / DURACION_ESPECIAL;
            pulso = (float) Math.sin(p * Math.PI);
            escalaX *= 1f + 0.10f * pulso;
            escalaY *= 1f + 0.10f * pulso;
        }

        float alpha = 1f;
        if (tiempoInvulnerable > 0f) {
            alpha = ((int) (reloj * 16f) % 2 == 0) ? 0.35f : 0.7f; // parpadeo al ser golpeado
        }

        float centroX = x + ancho / 2f;

        // Sombra bajo los pies (solo en el suelo o sobre una plataforma)
        if (enSuelo) {
            batch.setColor(0f, 0f, 0f, 0.35f);
            float anchoSombra = ancho * (1.1f - offsetY * 0.02f);
            batch.draw(texturaBrillo, centroX - anchoSombra / 2f, y - 5f, anchoSombra, 10f);
        }

        // Aura de la habilidad especial
        if (pulso > 0f) {
            float radio = (ancho + alto) * 0.55f * (0.8f + 0.5f * pulso);
            batch.setColor(colorAura.r, colorAura.g, colorAura.b, 0.55f * pulso);
            batch.draw(texturaBrillo, centroX - radio, y + alto / 2f - radio, radio * 2f, radio * 2f);
        }

        // Cuerpo del héroe (origen en los pies, centrado)
        batch.setColor(colorTint.r, colorTint.g, colorTint.b, alpha);
        batch.draw(sprite,
            x + offsetX, y + offsetY,
            ancho / 2f, 0f,
            ancho, alto,
            escalaX, escalaY,
            rotacion,
            0, 0, sprite.getWidth(), sprite.getHeight(),
            false, false);

        // Chispas mágicas orbitando
        for (int i = 0; i < cantidadChispas; i++) {
            float ang = reloj * 1.6f + i * (float) (2 * Math.PI / cantidadChispas);
            float cx = centroX + (float) Math.cos(ang) * ancho * 0.75f;
            float cy = y + alto * 0.55f + (float) Math.sin(ang * 1.3f) * alto * 0.40f;
            float brillo = 0.5f + 0.5f * (float) Math.sin(reloj * 6f + i);
            batch.setColor(colorAura.r, colorAura.g, colorAura.b, 0.35f + 0.5f * brillo);
            batch.draw(texturaPixel, cx - 2f, cy - 2f, 4f, 4f);
        }

        batch.setColor(Color.WHITE);
    }

    private void actualizarAnimacion(float dt) {
        reloj += dt;
        tiempoAtaque = Math.max(0f, tiempoAtaque - dt);
        tiempoEspecial = Math.max(0f, tiempoEspecial - dt);
        tiempoAterrizaje = Math.max(0f, tiempoAterrizaje - dt);

        // Detectar el instante en que toca el suelo
        if (enSuelo && !estabaEnSuelo) {
            tiempoAterrizaje = DURACION_ATERRIZAJE;
        }
        estabaEnSuelo = enSuelo;
    }

    // ------------------------------------------------------------------
    // Texturas generadas por código (no hacen falta archivos nuevos)
    // ------------------------------------------------------------------
    private static Texture crearPixel() {
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    /** Círculo con borde suave: sirve de sombra, aura y brillo. */
    private static Texture crearBrillo(int tam) {
        Pixmap pm = new Pixmap(tam, tam, Pixmap.Format.RGBA8888);
        float c = (tam - 1) / 2f;
        for (int py = 0; py < tam; py++) {
            for (int px = 0; px < tam; px++) {
                float d = (float) Math.sqrt((px - c) * (px - c) + (py - c) * (py - c)) / c;
                float a = Math.max(0f, 1f - d);
                pm.setColor(1f, 1f, 1f, a * a);
                pm.drawPixel(px, py);
            }
        }
        Texture t = new Texture(pm);
        pm.dispose();
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return t;
    }

    @Override
    public void dispose() {
        super.dispose();
        if (texturaPixel != null) {
            texturaPixel.dispose();
        }
        if (texturaBrillo != null) {
            texturaBrillo.dispose();
        }
    }
}
