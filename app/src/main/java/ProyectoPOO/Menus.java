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

/** Menú principal: fondo ilustrado con partículas de luz y botones pixel-art. */
public class Menus implements Screen {
    private final Main game;
    private final SpriteBatch batch;
    private final ShapeRenderer shapes;
    private Texture backgroundTexture;

    private final BotonPixel[] botones;
    private int seleccionado = 0;
    private float reloj = 0f;
    private float avisoConfig = 0f;
    private boolean saliendo = false;

    public Menus(Main game) {
        this.game = game;
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        Gdx.input.setInputProcessor(null);

        // Intento de carga de la imagen con validación estricta
        try {
            if (Gdx.files.internal("fondo.png").exists()) {
                backgroundTexture = new Texture(Gdx.files.internal("fondo.png"));
                backgroundTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                System.out.println("¡IMAGEN 'fondo.png' CARGADA EXITOSAMENTE!");
            } else {
                System.out.println("ERROR: El archivo 'fondo.png' NO existe en el directorio de assets accesible por LibGDX.");
            }
        } catch (Exception e) {
            System.out.println("EXCEPCIÓN al cargar 'fondo.png': " + e.getMessage());
        }

        Sonido.musica("menu");

        botones = new BotonPixel[] {
            new BotonPixel("JUGAR", 360f, 66f, Color.valueOf("f39c12")),
            new BotonPixel("CONFIGURACIONES", 360f, 66f, Color.valueOf("3498db")),
            new BotonPixel("SALIR", 360f, 66f, Color.valueOf("c0392b"))
        };
    }

    @Override
    public void render(float delta) {
        reloj += delta;
        avisoConfig = Math.max(0f, avisoConfig - delta);
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        int antes = seleccionado;
        for (int i = 0; i < botones.length; i++) {
            botones[i].ubicar((w - botones[i].getAncho()) / 2f, h * 0.40f - i * 88f);
            if (botones[i].mouseEncima()) {
                seleccionado = i;
            }
            if (botones[i].clicado()) {
                ejecutar(i);
                if (saliendo) {
                    return;
                }
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            seleccionado = (seleccionado + 2) % 3;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            seleccionado = (seleccionado + 1) % 3;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            ejecutar(seleccionado);
            if (saliendo) {
                return;
            }
        }

        if (seleccionado != antes) {
            Sonido.reproducir("menu_mover", 0.6f, false);
        }

        Gdx.gl.glClearColor(0.1f, 0.1f, 0.18f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.getProjectionMatrix().setToOrtho2D(0, 0, w, h);
        shapes.getProjectionMatrix().setToOrtho2D(0, 0, w, h);

        // Fondo ilustrado con un leve movimiento (efecto "respiración" de cámara)
        batch.begin();
        if (backgroundTexture != null) {
            float zoom = 1.04f + 0.02f * MathUtils.sin(reloj * 0.3f);
            float bw = w * zoom;
            float bh = h * zoom;
            float ox = (w - bw) / 2f + MathUtils.sin(reloj * 0.2f) * 8f;
            float oy = (h - bh) / 2f;
            batch.draw(backgroundTexture, ox, oy, bw, bh);
        }
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        if (backgroundTexture == null) {
            Recursos.degradado(shapes, 0, 0, w, h, Color.valueOf("1a1a2e"), Color.valueOf("3a2a5e"));
        }
        // Oscurecer la parte de abajo para que los botones se lean bien
        Color negro = new Color(0.04f, 0.03f, 0.08f, 0.85f);
        Color transparente = new Color(0.04f, 0.03f, 0.08f, 0f);
        shapes.rect(0, 0, w, h * 0.62f, negro, negro, transparente, transparente);

        // Partículas de luz que suben
        for (int i = 0; i < 50; i++) {
            float vel = 0.02f + (i % 6) * 0.01f;
            float y = ((i * 0.131f + reloj * vel) % 1f) * h;
            float x = w * ((i * 0.0793f) % 1f) + MathUtils.sin(reloj * 0.8f + i) * 24f;
            float b = 0.5f + 0.5f * MathUtils.sin(reloj * 3f + i);
            shapes.setColor(1f, 0.85f, 0.45f, 0.15f * b);
            shapes.rect(x - 4, y - 4, 11, 11);
            shapes.setColor(1f, 0.92f, 0.6f, 0.5f + 0.5f * b);
            shapes.rect(x, y, 3, 3);
        }
        for (int i = 0; i < botones.length; i++) {
            botones[i].dibujar(shapes, i == seleccionado, delta);
        }
        shapes.end();

        batch.begin();
        for (BotonPixel b : botones) {
            b.dibujarTexto(batch);
        }
        if (avisoConfig > 0f) {
            Recursos.textoCentrado(batch, "PRÓXIMAMENTE", w / 2f, h * 0.40f - 88f + 100f, 2f,
                new Color(0.6f, 0.8f, 1f, Math.min(1f, avisoConfig)));
        }
        float parpadeo = 0.5f + 0.5f * MathUtils.sin(reloj * 3f);
        Recursos.textoCentrado(batch, "FLECHAS + ENTER  O  CLIC      P  PANTALLA COMPLETA", w / 2f, 40f, 2f,
            new Color(1f, 1f, 1f, 0.4f + 0.4f * parpadeo));
        batch.end();
    }

    private void ejecutar(int opcion) {
        Sonido.reproducir("menu_aceptar", 1f, false);
        if (opcion == 0) {
            System.out.println("Abriendo selector de personajes...");
            saliendo = true;
            game.setScreen(new SelectorPersonaje(game));
            dispose();
        } else if (opcion == 1) {
            System.out.println("Abriendo configuraciones...");
            avisoConfig = 1.8f;
        } else {
            saliendo = true;
            Gdx.app.exit();
        }
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
        }
    }
}
