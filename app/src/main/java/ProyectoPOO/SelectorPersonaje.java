package ProyectoPOO;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/** Selección de héroe con tarjetas animadas, estadísticas y habilidades. */
public class SelectorPersonaje implements Screen {

    private final Main game;
    private final Escenario escenario;
    private final SpriteBatch batch;
    private final ShapeRenderer shapes;

    private final String[] nombres = {"GUERRERO", "MAGO", "ARQUERO"};

    private final String[] spritesCuerpo = {
        PRS1.SPRITE_DERECHA,
        PRS2.SPRITE_DERECHA,
        PRS3.SPRITE_DERECHA
    };

    private final Color[] colores = {
        Color.valueOf("ffd54f"),
        Color.valueOf("b388ff"),
        Color.valueOf("69f0ae")
    };

    // PODER, ALCANCE, DEFENSA (de 1 a 5)
    private final int[][] estadisticas = {
        {5, 2, 5},
        {4, 4, 2},
        {3, 5, 3}
    };
    private final String[] nombresEstadisticas = {"PODER", "ALCANCE", "DEFENSA"};

    private final String[][] habilidades = {
        {"IZQ: ESPADAZO", "DER: ONDA DE ESPADA", "Q: ESCUDO"},
        {"IZQ: BOLA MÁGICA", "DER: EXPLOSIÓN", "Q: TELETRANSPORTE"},
        {"IZQ: FLECHA", "DER: DISPARO TRIPLE", "Q: DASH EVASIVO"}
    };

    private final Texture[] texturasPreview = new Texture[3];
    private Texture fondo;
    private int seleccionado = 0;
    private final float[] elevacion = new float[3];
    private float reloj = 0f;
    private boolean saliendo = false; // evita seguir dibujando con recursos ya liberados

    public SelectorPersonaje(Main game, Escenario escenario) {
        this.game = game;
        this.escenario = (escenario != null) ? escenario : new EscenarioPradera();
        this.batch = new SpriteBatch();
        this.shapes = new ShapeRenderer();
        Gdx.input.setInputProcessor(null);
        Sonido.musica("menu");

        for (int i = 0; i < 3; i++) {
            texturasPreview[i] = Personaje.cargarTexturaSegura(spritesCuerpo[i], colores[i]);
        }
        try {
            if (Gdx.files.internal("fondo.png").exists()) {
                fondo = new Texture(Gdx.files.internal("fondo.png"));
                fondo.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            }
        } catch (Exception ignored) {
        }
    }

    public SelectorPersonaje(Main game) {
        this(game, new EscenarioPradera());
    }

    @Override
    public void render(float delta) {
        reloj += delta;
        float ancho = Gdx.graphics.getWidth();
        float alto = Gdx.graphics.getHeight();

        float cardAncho = Math.min(300f, (ancho - 120f) / 3f);
        float cardAlto = 420f;
        float espacio = 40f;
        float totalAncho = cardAncho * 3f + espacio * 2f;
        float inicioX = (ancho - totalAncho) / 2f;
        float cardY = (alto - cardAlto) / 2f - 30f;

        // Mouse: pasar por encima selecciona, clic confirma
        float mx = Gdx.input.getX();
        float my = alto - Gdx.input.getY();
        for (int i = 0; i < 3; i++) {
            float cx = inicioX + i * (cardAncho + espacio);
            boolean encima = mx >= cx && mx <= cx + cardAncho && my >= cardY && my <= cardY + cardAlto;
            if (encima && (Gdx.input.getDeltaX() != 0 || Gdx.input.getDeltaY() != 0)) {
                seleccionado = i;
            }
            if (encima && Gdx.input.justTouched()) {
                seleccionado = i;
                confirmarSeleccion();
                return;
            }
        }

        int antes = seleccionado;
        procesarEntrada();
        if (saliendo) {
            return;
        }
        if (antes != seleccionado) {
            Sonido.reproducir("menu_mover", 0.6f, false);
        }

        for (int i = 0; i < 3; i++) {
            float objetivo = i == seleccionado ? 1f : 0f;
            elevacion[i] += (objetivo - elevacion[i]) * Math.min(1f, delta * 10f);
        }

        Gdx.gl.glClearColor(0.07f, 0.06f, 0.12f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.getProjectionMatrix().setToOrtho2D(0, 0, ancho, alto);
        shapes.getProjectionMatrix().setToOrtho2D(0, 0, ancho, alto);

        // Fondo oscurecido
        batch.begin();
        if (fondo != null) {
            batch.setColor(0.28f, 0.26f, 0.38f, 1f);
            // Solo la parte baja de la ilustración (sin el logotipo)
            int recorte = (int) (fondo.getHeight() * 0.22f);
            batch.draw(fondo, 0, 0, ancho, alto, 0, recorte, fondo.getWidth(), fondo.getHeight() - recorte, false, false);
            batch.setColor(Color.WHITE);
        }
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < 3; i++) {
            float cx = inicioX + i * (cardAncho + espacio);
            float cy = cardY + elevacion[i] * 14f;
            Color c = colores[i];

            // Resplandor de la tarjeta elegida
            if (elevacion[i] > 0.05f) {
                for (int k = 3; k >= 1; k--) {
                    shapes.setColor(c.r, c.g, c.b, 0.06f * elevacion[i]);
                    shapes.rect(cx - k * 8f, cy - k * 8f, cardAncho + k * 16f, cardAlto + k * 16f);
                }
            }
            shapes.setColor(0f, 0f, 0f, 0.5f);
            shapes.rect(cx + 8f, cy - 8f, cardAncho, cardAlto);
            Color relleno = new Color(0.10f, 0.09f, 0.16f, 0.95f).lerp(c, 0.12f * elevacion[i]);
            Color borde = new Color(0.3f, 0.28f, 0.4f, 1f).lerp(c, elevacion[i]);
            Recursos.panel(shapes, cx, cy, cardAncho, cardAlto, 5f, relleno, borde);

            // Pedestal de luz bajo el héroe
            float py = cy + 205f;
            shapes.setColor(c.r, c.g, c.b, 0.18f + 0.2f * elevacion[i]);
            shapes.ellipse(cx + cardAncho / 2f - 60f, py - 8f, 120f, 22f);

            // Barras de estadísticas
            for (int s = 0; s < 3; s++) {
                float by = cy + 150f - s * 26f;
                for (int n = 0; n < 5; n++) {
                    float bx = cx + cardAncho - 24f - (5 - n) * 22f;
                    if (n < estadisticas[i][s]) {
                        shapes.setColor(c);
                    } else {
                        shapes.setColor(0.22f, 0.2f, 0.3f, 1f);
                    }
                    shapes.rect(bx, by - 12f, 18f, 12f);
                }
            }
        }
        shapes.end();

        batch.begin();
        Recursos.textoCentrado(batch, "ELIGE TU HÉROE", ancho / 2f, alto - 40f, 6f, Color.WHITE);
        for (int i = 0; i < 3; i++) {
            float cx = inicioX + i * (cardAncho + espacio);
            float cy = cardY + elevacion[i] * 14f;
            Color c = colores[i];

            // Héroe de cuerpo entero, respira y salta cuando está elegido
            Texture t = texturasPreview[i];
            float spriteAlto = 170f;
            float spriteAncho = spriteAlto * t.getWidth() / (float) t.getHeight();
            float salto = i == seleccionado ? Math.abs(MathUtils.sin(reloj * 4f)) * 10f : 0f;
            float respiro = 1f + 0.02f * MathUtils.sin(reloj * 2.5f + i);
            float py = cy + 205f;
            batch.setColor(i == seleccionado ? Color.WHITE : new Color(0.65f, 0.65f, 0.7f, 1f));
            batch.draw(t, cx + (cardAncho - spriteAncho) / 2f, py + salto, spriteAncho, spriteAlto * respiro);
            batch.setColor(Color.WHITE);

            Recursos.textoCentrado(batch, "[" + (i + 1) + "]", cx + cardAncho / 2f, cy + cardAlto - 16f, 2f,
                new Color(0.7f, 0.7f, 0.8f, 1f));
            Recursos.textoCentrado(batch, nombres[i], cx + cardAncho / 2f, cy + 196f, 4f, c);

            for (int s = 0; s < 3; s++) {
                Recursos.texto(batch, nombresEstadisticas[s], cx + 20f, cy + 150f - s * 26f, 2f,
                    new Color(0.85f, 0.85f, 0.9f, 1f));
            }
            for (int s = 0; s < 3; s++) {
                Recursos.texto(batch, habilidades[i][s], cx + 20f, cy + 74f - s * 22f, 2f,
                    i == seleccionado ? Color.WHITE : new Color(0.7f, 0.7f, 0.78f, 1f));
            }
        }

        float parpadeo = 0.5f + 0.5f * MathUtils.sin(reloj * 3f);
        Recursos.textoCentrado(batch, "FLECHAS  ELEGIR      ENTER  CONFIRMAR      [1] [2] [3]  ELECCIÓN RÁPIDA",
            ancho / 2f, 44f, 2f, new Color(1f, 1f, 1f, 0.45f + 0.4f * parpadeo));
        batch.end();
    }

    private void procesarEntrada() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1) || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_1)) {
            seleccionado = 0;
            confirmarSeleccion();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2) || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_2)) {
            seleccionado = 1;
            confirmarSeleccion();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3) || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_3)) {
            seleccionado = 2;
            confirmarSeleccion();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.A)) {
            seleccionado = (seleccionado + 2) % 3;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            seleccionado = (seleccionado + 1) % 3;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            confirmarSeleccion();
        }
    }

    private void confirmarSeleccion() {
        saliendo = true;
        Sonido.reproducir("menu_aceptar", 1f, false);
        Personaje elegido = crearPersonaje(seleccionado, 150f, escenario.getAlturaPiso(), 48f, 64f);
        game.setScreen(new PantallaJuego(game, escenario, elegido));
        dispose();
    }

    private Personaje crearPersonaje(int indice, float x, float y, float ancho, float alto) {
        switch (indice) {
            case 1:
                return new PRS2(x, y, ancho, alto);
            case 2:
                return new PRS3(x, y, ancho, alto);
            case 0:
            default:
                return new PRS1(x, y, ancho, alto);
        }
    }

    @Override public void show() {}
    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
        for (int i = 0; i < texturasPreview.length; i++) {
            if (texturasPreview[i] != null) {
                texturasPreview[i].dispose();
            }
        }
        if (fondo != null) {
            fondo.dispose();
        }
    }
}
