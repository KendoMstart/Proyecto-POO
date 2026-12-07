package ProyectoPOO;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Recursos gráficos compartidos por todas las pantallas (fuente pixel, texturas
 * generadas por código e íconos) y utilidades de dibujo.
 *
 * Se crean una sola vez (perezosamente) y viven mientras dure el juego, así
 * las pantallas no tienen que crearlos ni liberarlos cada vez.
 */
public final class Recursos {

    private Recursos() {}

    private static BitmapFont fuente;
    private static Texture pixel;
    private static Texture brillo;
    private static Texture vineta;
    private static Texture iconoPocion;
    private static Texture iconoBotas;
    private static Texture iconoPluma;
    private static Texture iconoEscudo;
    private static Texture iconoCorazon;

    private static final GlyphLayout LAYOUT = new GlyphLayout();

    // ------------------------------------------------------------------
    // Fuente pixel-art (pixel.fnt) con contorno negro incluido
    // ------------------------------------------------------------------
    public static BitmapFont fuente() {
        if (fuente == null) {
            try {
                fuente = new BitmapFont(Gdx.files.internal("pixel.fnt"));
                fuente.getRegion().getTexture().setFilter(
                    Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            } catch (Exception e) {
                fuente = new BitmapFont();   // respaldo: fuente por defecto de LibGDX
            }
            fuente.setUseIntegerPositions(true);
        }
        return fuente;
    }

    /** Dibuja texto con la escala indicada; (x, y) es la esquina superior izquierda. */
    public static float texto(SpriteBatch batch, String s, float x, float y, float escala, Color color) {
        BitmapFont f = fuente();
        f.getData().setScale(escala);
        f.setColor(color);
        LAYOUT.setText(f, s);
        f.draw(batch, s, x, y);
        return LAYOUT.width;
    }

    /** Texto centrado horizontalmente en cx. */
    public static void textoCentrado(SpriteBatch batch, String s, float cx, float y, float escala, Color color) {
        float ancho = medir(s, escala);
        texto(batch, s, cx - ancho / 2f, y, escala, color);
    }

    /** Texto alineado a la derecha en xDerecha. */
    public static void textoDerecha(SpriteBatch batch, String s, float xDerecha, float y, float escala, Color color) {
        float ancho = medir(s, escala);
        texto(batch, s, xDerecha - ancho, y, escala, color);
    }

    public static float medir(String s, float escala) {
        BitmapFont f = fuente();
        f.getData().setScale(escala);
        LAYOUT.setText(f, s);
        return LAYOUT.width;
    }

    public static float altoTexto(float escala) {
        BitmapFont f = fuente();
        f.getData().setScale(escala);
        return f.getCapHeight();
    }

    // ------------------------------------------------------------------
    // Texturas básicas
    // ------------------------------------------------------------------
    public static Texture pixel() {
        if (pixel == null) {
            Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pm.setColor(Color.WHITE);
            pm.fill();
            pixel = new Texture(pm);
            pm.dispose();
        }
        return pixel;
    }

    /** Círculo blanco con borde difuminado: brillos, sombras y auras. */
    public static Texture brillo() {
        if (brillo == null) {
            int tam = 64;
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
            brillo = new Texture(pm);
            pm.dispose();
            brillo.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
        return brillo;
    }

    /** Oscurecimiento suave en los bordes de la pantalla. */
    public static Texture vineta() {
        if (vineta == null) {
            int tam = 128;
            Pixmap pm = new Pixmap(tam, tam, Pixmap.Format.RGBA8888);
            float c = (tam - 1) / 2f;
            for (int py = 0; py < tam; py++) {
                for (int px = 0; px < tam; px++) {
                    float dx = (px - c) / c;
                    float dy = (py - c) / c;
                    float d = (float) Math.sqrt(dx * dx * 0.8f + dy * dy * 0.8f);
                    float a = Math.max(0f, Math.min(1f, (d - 0.55f) / 0.6f));
                    pm.setColor(0f, 0f, 0f, a * a * 0.85f);
                    pm.drawPixel(px, py);
                }
            }
            vineta = new Texture(pm);
            pm.dispose();
            vineta.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
        return vineta;
    }

    // ------------------------------------------------------------------
    // Íconos pixel-art de los power-ups (dibujados con código, 16x16)
    // ------------------------------------------------------------------
    public static Texture iconoPocion() {
        if (iconoPocion == null) {
            iconoPocion = desdeMapa(new String[] {
                "................",
                "......kkkk......",
                "......kwwk......",
                "......kccK......",
                ".......kk.......",
                "......kllk......",
                ".....kllllk.....",
                "....klwccccK....",
                "...klwccccccK...",
                "...klcccccccK...",
                "...kcccccccdK...",
                "...kcccccccdK...",
                "...kccccccddK...",
                "....kddddddK....",
                ".....KKKKKK.....",
                "................"},
                'k', "1b2a3a", 'K', "0f1822", 'w', "ffffff", 'c', "35d7ff",
                'd', "1a8fc4", 'l', "b9f2ff");
        }
        return iconoPocion;
    }

    public static Texture iconoBotas() {
        if (iconoBotas == null) {
            iconoBotas = desdeMapa(new String[] {
                "................",
                "....kkkkkk......",
                "....kyyyyk..w...",
                "....kyywyk.w....",
                "....kyyyyk......",
                "....kyyyyk..w...",
                "....kooook.w....",
                "....kyyyyk......",
                "....kyyyykkkk...",
                "....kyyyyyyyyk..",
                "...kyyyyyyyyyk..",
                "...kyyyyyyyyyyk.",
                "...koooooooooook",
                "...kbbbbbbbbbbbk",
                "....kkkkkkkkkkk.",
                "................"},
                'k', "2b1a08", 'y', "ffcf3a", 'o', "e08a1e", 'b', "7a4a1c", 'w', "fff6c0");
        }
        return iconoBotas;
    }

    public static Texture iconoPluma() {
        if (iconoPluma == null) {
            iconoPluma = desdeMapa(new String[] {
                "...........kk...",
                "..........kppk..",
                ".........kpllpk.",
                "........kpplppk.",
                ".......kpplppk..",
                "......kpplppk...",
                ".....kpplppk....",
                "....kpplppk.....",
                "...kpplppk......",
                "...kpllpk.......",
                "..kpplpk........",
                "..kpppk.........",
                ".kwkkk..........",
                ".kw.............",
                "kw..............",
                "k..............."},
                'k', "2a103a", 'p', "c46cff", 'l', "f2d6ff", 'w', "e8e0c8");
        }
        return iconoPluma;
    }

    public static Texture iconoEscudo() {
        if (iconoEscudo == null) {
            iconoEscudo = desdeMapa(new String[] {
                "................",
                "..kkkkkkkkkkkk..",
                "..kgbbbbbbbbgk..",
                "..kbllbbbbbbbk..",
                "..kblbbyybbbbk..",
                "..kbbbyyyybbbk..",
                "..kbbbbyybbbbk..",
                "..kbbbbyybbbbk..",
                "..kbbbbbbbbbdk..",
                "...kbbbbbbbdk...",
                "...kbbbbbbbdk...",
                "....kbbbbbdk....",
                ".....kbbbdk.....",
                "......kbdk......",
                ".......kk.......",
                "................"},
                'k', "0c1633", 'b', "3d7cff", 'd', "2350b8", 'l', "a9c8ff", 'g', "ffd54f", 'y', "ffe27a");
        }
        return iconoEscudo;
    }

    public static Texture iconoCorazon() {
        if (iconoCorazon == null) {
            try {
                if (Gdx.files.internal("Cora.png").exists()) {
                    iconoCorazon = new Texture(Gdx.files.internal("Cora.png"));
                    iconoCorazon.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
                    return iconoCorazon;
                }
            } catch (Exception ignored) {
            }
            iconoCorazon = desdeMapa(new String[] {
                "................",
                "..kkkk....kkkk..",
                ".krrrrk..krrrrk.",
                "krwwrrrkkrrrrrrk",
                "krwrrrrrrrrrrrrk",
                "krrrrrrrrrrrrrrk",
                "krrrrrrrrrrrrrrk",
                ".krrrrrrrrrrrrk.",
                "..krrrrrrrrrrk..",
                "...krrrrrrrrk...",
                "....krrrrrrk....",
                ".....krrrrk.....",
                "......krrk......",
                ".......kk.......",
                "................",
                "................"},
                'k', "1a0505", 'r', "e8262b", 'w', "ffb3b3");
        }
        return iconoCorazon;
    }

    /** Convierte un dibujo de texto (un carácter = un píxel) en textura. */
    private static Texture desdeMapa(String[] filas, Object... paleta) {
        int alto = filas.length;
        int ancho = filas[0].length();
        Pixmap pm = new Pixmap(ancho, alto, Pixmap.Format.RGBA8888);
        pm.setColor(0, 0, 0, 0);
        pm.fill();
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                char c = filas[y].charAt(x);
                for (int i = 0; i < paleta.length; i += 2) {
                    if ((Character) paleta[i] == c) {
                        pm.setColor(Color.valueOf((String) paleta[i + 1]));
                        pm.drawPixel(x, y);
                    }
                }
            }
        }
        Texture t = new Texture(pm);
        pm.dispose();
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }

    // ------------------------------------------------------------------
    // Utilidades de dibujo con ShapeRenderer (modo Filled)
    // ------------------------------------------------------------------

    /** Rectángulo "pixelado": esquinas recortadas en escalón, estilo retro. */
    public static void panel(ShapeRenderer sr, float x, float y, float w, float h, float paso,
                             Color relleno, Color borde) {
        sr.setColor(borde);
        sr.rect(x + paso, y, w - paso * 2, h);
        sr.rect(x, y + paso, w, h - paso * 2);
        sr.setColor(relleno);
        sr.rect(x + paso * 2, y + paso, w - paso * 4, h - paso * 2);
        sr.rect(x + paso, y + paso * 2, w - paso * 2, h - paso * 4);
    }

    /** Barra con fondo, relleno, brillo superior y borde. */
    public static void barra(ShapeRenderer sr, float x, float y, float w, float h, float porcentaje,
                             Color fondo, Color relleno) {
        porcentaje = Math.max(0f, Math.min(1f, porcentaje));
        sr.setColor(0.05f, 0.05f, 0.08f, 0.9f);
        sr.rect(x - 3, y - 3, w + 6, h + 6);
        sr.setColor(fondo);
        sr.rect(x, y, w, h);
        if (porcentaje > 0f) {
            sr.setColor(relleno);
            sr.rect(x, y, w * porcentaje, h);
            sr.setColor(1f, 1f, 1f, 0.28f);
            sr.rect(x, y + h * 0.6f, w * porcentaje, h * 0.25f);
            sr.setColor(0f, 0f, 0f, 0.22f);
            sr.rect(x, y, w * porcentaje, h * 0.2f);
        }
    }

    /** Degradado vertical (abajo -> arriba). */
    public static void degradado(ShapeRenderer sr, float x, float y, float w, float h, Color abajo, Color arriba) {
        sr.rect(x, y, w, h, abajo, abajo, arriba, arriba);
    }

    public static Color mezclar(Color a, Color b, float t, Color destino) {
        destino.set(a).lerp(b, Math.max(0f, Math.min(1f, t)));
        return destino;
    }
}
