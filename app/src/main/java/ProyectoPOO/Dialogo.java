package ProyectoPOO;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import java.util.ArrayList;
import java.util.List;

/**
 * Conversación entre el jefe y el héroe antes de la pelea.
 * El texto aparece letra por letra; ENTER / ESPACIO / clic avanza
 * (o completa la línea si todavía se está escribiendo).
 */
public class Dialogo {

    public enum Hablante { JEFE, HEROE }

    private static class Linea {
        final Hablante hablante;
        final String texto;
        Linea(Hablante hablante, String texto) {
            this.hablante = hablante;
            this.texto = texto;
        }
    }

    private static final float LETRAS_POR_SEGUNDO = 42f;
    private static final Color COLOR_JEFE = Color.valueOf("ff4d6d");

    private final List<Linea> lineas = new ArrayList<>();
    private int indice = 0;
    private float tiempo = 0f;
    private float reloj = 0f;
    private int letrasSonadas = 0;

    /** Crea el diálogo del jefe con la respuesta propia de cada héroe (1, 2 o 3). */
    public static Dialogo deJefe(int heroe) {
        Dialogo d = new Dialogo();
        d.agregar(Hablante.JEFE, "¿ASÍ QUE TE ATREVES A PISAR MI TRONO? NADIE QUE ENTRA EN MI DOMINIO VUELVE A VER EL SOL.");
        switch (heroe) {
            case 2:
                d.agregar(Hablante.HEROE, "TU OSCURIDAD NO ES MÁS QUE MAGIA MAL USADA. VINE A DESHACER EL HECHIZO QUE PUSISTE SOBRE ESTAS TIERRAS.");
                d.agregar(Hablante.JEFE, "¿UN APRENDIZ DE HECHICERO? TE ENSEÑARÉ LO QUE ES EL VERDADERO PODER.");
                d.agregar(Hablante.HEROE, "LA ÚLTIMA LECCIÓN DE HOY LA DOY YO. ¡PREPÁRATE!");
                break;
            case 3:
                d.agregar(Hablante.HEROE, "TE HE SEGUIDO DESDE LAS SOMBRAS DEL BOSQUE, EL DESIERTO Y LA NOCHE. MI ÚLTIMA FLECHA LLEVA TU NOMBRE.");
                d.agregar(Hablante.JEFE, "TUS FLECHAS NO ATRAVIESAN LAS SOMBRAS, PEQUEÑO CAZADOR.");
                d.agregar(Hablante.HEROE, "NO NECESITO ATRAVESARLAS. SOLO NECESITO NO FALLAR.");
                break;
            default:
                d.agregar(Hablante.HEROE, "HE CRUZADO EL BOSQUE, EL DESIERTO Y LA NOCHE CON ESTA ESPADA. HOY TU REINADO TERMINA.");
                d.agregar(Hablante.JEFE, "¿ACERO CONTRA MÍ? HE FUNDIDO MIL ESPADAS COMO LA TUYA PARA FORJAR ESTE TRONO.");
                d.agregar(Hablante.HEROE, "ENTONCES ESTA SERÁ LA PRIMERA QUE NO PUEDAS ROMPER.");
                break;
        }
        d.agregar(Hablante.JEFE, "¡ENTONCES ARRODÍLLATE... O ARDE!");
        return d;
    }

    /** Diálogo al vaciar la barra del jefe (fase 2 o fase 3), con respuesta de cada héroe. */
    public static Dialogo deFase(int fase, int heroe) {
        Dialogo d = new Dialogo();
        if (fase == 2) {
            d.agregar(Hablante.JEFE, "NADA MAL... PERO APENAS HE EMPEZADO. ¡LAS SOMBRAS ME DEVUELVEN LA FUERZA!");
            switch (heroe) {
                case 2:
                    d.agregar(Hablante.HEROE, "CADA HECHIZO QUE LANZAS ME ENSEÑA CÓMO ROMPERLO.");
                    break;
                case 3:
                    d.agregar(Hablante.HEROE, "MÁS FUERZA, MÁS TAMAÑO... Y MÁS FÁCIL DE ACERTAR.");
                    break;
                default:
                    d.agregar(Hablante.HEROE, "LEVÁNTATE LAS VECES QUE QUIERAS. MI ESPADA SEGUIRÁ AQUÍ.");
                    break;
            }
            d.agregar(Hablante.JEFE, "¡BASTA DE JUEGOS! ¡SIENTE MI VERDADERO PODER!");
        } else {
            d.agregar(Hablante.JEFE, "¡SUFICIENTE! ME FUNDIRÉ CON LA OSCURIDAD MISMA... ¡Y ESTE REINO DESAPARECERÁ CONMIGO!");
            switch (heroe) {
                case 2:
                    d.agregar(Hablante.HEROE, "LA OSCURIDAD TAMBIÉN TIENE UN FINAL. YO SERÉ LA LUZ QUE LO TRAIGA.");
                    break;
                case 3:
                    d.agregar(Hablante.HEROE, "RESPIRA HONDO... APUNTA... ESTA ES LA ÚLTIMA.");
                    break;
                default:
                    d.agregar(Hablante.HEROE, "ENTONCES TE DETENDRÉ, AUNQUE SEA LO ÚLTIMO QUE HAGA.");
                    break;
            }
            d.agregar(Hablante.JEFE, "¡SIERVOS, LEVÁNTENSE! ¡QUE NO QUEDE NADA DE ESTE INTRUSO!");
        }
        return d;
    }

    public void agregar(Hablante hablante, String texto) {
        lineas.add(new Linea(hablante, texto));
    }

    public boolean terminado() {
        return indice >= lineas.size();
    }

    public void actualizar(float delta) {
        reloj += delta;
        if (terminado()) {
            return;
        }
        tiempo += delta;
        int visibles = letrasVisibles();
        if (visibles > letrasSonadas + 2 && visibles < lineas.get(indice).texto.length()) {
            letrasSonadas = visibles;
            Sonido.reproducir("menu_mover", lineas.get(indice).hablante == Hablante.JEFE ? 0.25f : 0.35f, true);
        }
    }

    private int letrasVisibles() {
        return Math.min(lineas.get(indice).texto.length(), (int) (tiempo * LETRAS_POR_SEGUNDO));
    }

    /** Completa la línea o pasa a la siguiente. */
    public void avanzar() {
        if (terminado()) {
            return;
        }
        if (letrasVisibles() < lineas.get(indice).texto.length()) {
            tiempo = 999f;
        } else {
            indice++;
            tiempo = 0f;
            letrasSonadas = 0;
            Sonido.reproducir("menu_aceptar", 0.6f, false);
        }
    }

    public void saltar() {
        indice = lineas.size();
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------
    public void dibujar(ShapeRenderer sr, SpriteBatch batch, float w, float h,
                        Texture retratoHeroe, String nombreHeroe, Color colorHeroe) {
        if (terminado()) {
            return;
        }
        Linea l = lineas.get(indice);
        boolean jefe = l.hablante == Hablante.JEFE;
        Color color = jefe ? COLOR_JEFE : colorHeroe;

        float pw = Math.min(1100f, w - 80f);
        float ph = 170f;
        float px = (w - pw) / 2f;
        float py = 30f;
        float retrato = 130f;
        float rx = jefe ? px + pw - retrato - 20f : px + 20f;
        float tx = jefe ? px + 30f : px + retrato + 44f;
        float anchoTexto = pw - retrato - 80f;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        // Franjas de cine
        sr.setColor(0f, 0f, 0f, 0.9f);
        sr.rect(0, h - 50f, w, 50f);
        sr.setColor(0f, 0f, 0f, 0.35f);
        sr.rect(0, 0, w, h - 50f);
        Recursos.panel(sr, px, py, pw, ph, 5f, new Color(0.05f, 0.04f, 0.09f, 0.95f), color);
        Recursos.panel(sr, rx, py + 20f, retrato, retrato, 4f,
            jefe ? new Color(0.22f, 0.05f, 0.09f, 1f) : new Color(0.18f, 0.16f, 0.26f, 1f),
            new Color(0.03f, 0.02f, 0.05f, 1f));
        // Etiqueta con el nombre
        float nombreW = Recursos.medir(jefe ? "REY SOMBRÍO" : nombreHeroe, 2f) + 30f;
        float ex = jefe ? px + pw - nombreW - 20f : px + 20f;
        Recursos.panel(sr, ex, py + ph - 14f, nombreW, 34f, 3f, new Color(0.05f, 0.04f, 0.09f, 1f), color);
        if (jefe) {
            dibujarRetratoJefe(sr, rx + retrato / 2f, py + 20f + retrato / 2f);
        }
        sr.end();

        batch.begin();
        if (!jefe && retratoHeroe != null) {
            batch.setColor(Color.WHITE);
            batch.draw(retratoHeroe, rx + 8f, py + 28f, retrato - 16f, retrato - 16f);
        }
        Recursos.texto(batch, jefe ? "REY SOMBRÍO" : nombreHeroe, ex + 15f, py + ph + 12f, 2f, color);

        String visible = l.texto.substring(0, letrasVisibles());
        float y = py + ph - 34f;
        for (String renglon : partirEnRenglones(visible, anchoTexto, 3f)) {
            Recursos.texto(batch, renglon, tx, y, 3f, Color.WHITE);
            y -= 34f;
        }
        if (letrasVisibles() >= l.texto.length()) {
            float parp = 0.5f + 0.5f * MathUtils.sin(reloj * 6f);
            Recursos.textoDerecha(batch, "ENTER >", jefe ? px + pw - retrato - 40f : px + pw - 24f, py + 30f, 2f,
                new Color(color.r, color.g, color.b, 0.4f + 0.6f * parp));
        }
        Recursos.texto(batch, "ESC  SALTAR", 20f, h - 18f, 2f, new Color(1f, 1f, 1f, 0.5f));
        batch.end();
    }

    /** Casco del Rey Sombrío dibujado con formas, para el retrato. */
    private void dibujarRetratoJefe(ShapeRenderer sr, float cx, float cy) {
        float u = 6f;
        sr.setColor(Color.valueOf("e8dcc0"));
        sr.triangle(cx - 5 * u, cy + 2 * u, cx - 3 * u, cy + 4 * u, cx - 8 * u, cy + 9 * u);
        sr.triangle(cx + 5 * u, cy + 2 * u, cx + 3 * u, cy + 4 * u, cx + 8 * u, cy + 9 * u);
        sr.setColor(Color.valueOf("2b2433"));
        sr.rect(cx - 5 * u, cy - 6 * u, 10 * u, 10 * u);
        sr.setColor(Color.valueOf("1b1522"));
        sr.rect(cx - 5 * u, cy - 6 * u, 2 * u, 10 * u);
        sr.setColor(Color.valueOf("ffcf3a"));
        sr.rect(cx - 5 * u, cy + 4 * u, 10 * u, 1.4f * u);
        sr.triangle(cx - 4.5f * u, cy + 5.4f * u, cx - 2.5f * u, cy + 5.4f * u, cx - 3.5f * u, cy + 8 * u);
        sr.triangle(cx - u, cy + 5.4f * u, cx + u, cy + 5.4f * u, cx, cy + 9 * u);
        sr.triangle(cx + 2.5f * u, cy + 5.4f * u, cx + 4.5f * u, cy + 5.4f * u, cx + 3.5f * u, cy + 8 * u);
        sr.setColor(0.02f, 0f, 0.03f, 1f);
        sr.rect(cx - 3.5f * u, cy - 0.5f * u, 7 * u, 2 * u);
        float brillo = 0.6f + 0.4f * MathUtils.sin(reloj * 5f);
        sr.setColor(1f, 0.23f, 0.23f, 0.4f * brillo);
        sr.rect(cx - 4 * u, cy - 1.2f * u, 8 * u, 3.4f * u);
        sr.setColor(1f, 0.23f, 0.23f, 1f);
        sr.rect(cx - 2.6f * u, cy, 1.4f * u, u);
        sr.rect(cx + 1.2f * u, cy, 1.4f * u, u);
    }

    /** Parte el texto en renglones que caben en 'ancho' píxeles. */
    static List<String> partirEnRenglones(String texto, float ancho, float escala) {
        List<String> renglones = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        for (String palabra : texto.split(" ")) {
            String prueba = actual.length() == 0 ? palabra : actual + " " + palabra;
            if (Recursos.medir(prueba, escala) > ancho && actual.length() > 0) {
                renglones.add(actual.toString());
                actual = new StringBuilder(palabra);
            } else {
                actual = new StringBuilder(prueba);
            }
        }
        if (actual.length() > 0) {
            renglones.add(actual.toString());
        }
        return renglones;
    }
}
