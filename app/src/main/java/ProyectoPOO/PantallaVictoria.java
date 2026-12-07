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

/** Pantalla final tras derrotar al Rey Sombrío, con un resumen de la partida. */
public class PantallaVictoria implements Screen {

    private final Main juego;
    private final int personajeSeleccionado;
    private final int enemigosDerrotados;
    private final int daniosRecibidos;
    private final float tiempo;

    private final SpriteBatch batch;
    private final ShapeRenderer shapes;
    private final Texture retrato;
    private final BotonPixel[] botones;
    private int opcion = 0;
    private float reloj = 0f;
    private boolean saliendo = false;

    private static final String[] COLORES_CONFETI = {"ffd54f", "ff6b9a", "5fe3ff", "7dff6a", "b388ff", "ffffff"};

    public PantallaVictoria(Main juego, int personajeSeleccionado, int enemigosDerrotados,
                            int daniosRecibidos, float tiempo) {
        this.juego = juego;
        this.personajeSeleccionado = personajeSeleccionado;
        this.enemigosDerrotados = enemigosDerrotados;
        this.daniosRecibidos = daniosRecibidos;
        this.tiempo = tiempo;
        this.batch = new SpriteBatch();
        this.shapes = new ShapeRenderer();
        Gdx.input.setInputProcessor(null);
        Sonido.musica("menu");

        String sprite = personajeSeleccionado == 2 ? PRS2.SPRITE_SELECTOR
            : personajeSeleccionado == 3 ? PRS3.SPRITE_SELECTOR : PRS1.SPRITE_SELECTOR;
        retrato = Personaje.cargarTexturaSegura(sprite, Color.WHITE);

        botones = new BotonPixel[] {
            new BotonPixel("JUGAR DE NUEVO", 340f, 60f, Color.valueOf("2ecc71")),
            new BotonPixel("MENÚ PRINCIPAL", 340f, 60f, Color.valueOf("f39c12")),
            new BotonPixel("SALIR", 340f, 60f, Color.valueOf("e74c3c"))
        };
    }

    @Override
    public void render(float delta) {
        reloj += delta;
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        for (int i = 0; i < botones.length; i++) {
            botones[i].ubicar((w - botones[i].getAncho()) / 2f, h * 0.30f - i * 76f);
            if (botones[i].mouseEncima()) {
                opcion = i;
            }
            if (botones[i].clicado()) {
                ejecutar(i);
                return;
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            opcion = (opcion + 2) % 3;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            opcion = (opcion + 1) % 3;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            ejecutar(opcion);
            return;
        }

        Gdx.gl.glClearColor(0.05f, 0.04f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.getProjectionMatrix().setToOrtho2D(0, 0, w, h);
        batch.getProjectionMatrix().setToOrtho2D(0, 0, w, h);

        float cx = w / 2f;
        float cy = h * 0.62f;

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        Recursos.degradado(shapes, 0, 0, w, h, Color.valueOf("1a1030"), Color.valueOf("3a2a10"));
        // Rayos de luz que giran
        for (int i = 0; i < 16; i++) {
            float a0 = reloj * 10f + i * 22.5f;
            float a1 = a0 + 9f;
            float r = Math.max(w, h);
            shapes.setColor(1f, 0.85f, 0.4f, 0.07f);
            shapes.triangle(cx, cy, cx + MathUtils.cosDeg(a0) * r, cy + MathUtils.sinDeg(a0) * r,
                cx + MathUtils.cosDeg(a1) * r, cy + MathUtils.sinDeg(a1) * r);
        }
        // Confeti
        for (int i = 0; i < 90; i++) {
            float vel = 0.05f + (i % 7) * 0.012f;
            float y = h - ((i * 0.0917f + reloj * vel) % 1f) * (h + 40f);
            float x = w * ((i * 0.0613f) % 1f) + MathUtils.sin(reloj * 2f + i) * 30f;
            shapes.setColor(Color.valueOf(COLORES_CONFETI[i % COLORES_CONFETI.length]));
            float giro = Math.abs(MathUtils.sin(reloj * 5f + i)) * 8f + 2f;
            shapes.rect(x, y, giro, 8f);
        }
        // Pedestal
        shapes.setColor(Color.valueOf("c9a227"));
        shapes.rect(cx - 90f, cy - 100f, 180f, 20f);
        shapes.setColor(Color.valueOf("8a6d14"));
        shapes.rect(cx - 80f, cy - 130f, 160f, 30f);
        // Panel de estadísticas
        Recursos.panel(shapes, cx - 300f, h * 0.30f + 80f, 600f, 64f, 4f,
            new Color(0.06f, 0.05f, 0.1f, 0.8f), Color.valueOf("ffd54f"));
        for (int i = 0; i < botones.length; i++) {
            botones[i].dibujar(shapes, i == opcion, delta);
        }
        shapes.end();

        batch.begin();
        float salto = Math.abs(MathUtils.sin(reloj * 4f)) * 18f;
        batch.setColor(1f, 0.9f, 0.5f, 0.6f);
        batch.draw(Recursos.brillo(), cx - 130f, cy - 100f, 260f, 260f);
        batch.setColor(Color.WHITE);
        batch.draw(retrato, cx - 80f, cy - 80f + salto, 160f, 160f);
        Recursos.textoCentrado(batch, "¡VICTORIA!", cx, h - 50f, 10f, Color.valueOf("ffd54f"));
        Recursos.textoCentrado(batch, "EL REINO ESTÁ A SALVO", cx, h - 150f, 3f, Color.WHITE);

        int minutos = (int) (tiempo / 60f);
        int segundos = (int) (tiempo % 60f);
        String stats = "ENEMIGOS: " + enemigosDerrotados
            + "     GOLPES RECIBIDOS: " + daniosRecibidos
            + "     TIEMPO: " + minutos + ":" + (segundos < 10 ? "0" : "") + segundos;
        Recursos.textoCentrado(batch, stats, cx, h * 0.30f + 80f + 42f, 2f, Color.WHITE);
        for (BotonPixel b : botones) {
            b.dibujarTexto(batch);
        }
        batch.end();
    }

    private void ejecutar(int i) {
        saliendo = true;
        Sonido.reproducir("menu_aceptar", 1f, false);
        if (i == 0) {
            Personaje p = personajeSeleccionado == 2 ? new PRS2(150f, 100f, 48f, 64f)
                : personajeSeleccionado == 3 ? new PRS3(150f, 100f, 48f, 64f)
                : new PRS1(150f, 100f, 48f, 64f);
            juego.setScreen(new PantallaJuego(juego, new EscenarioPradera(), p));
            dispose();
        } else if (i == 1) {
            juego.setScreen(new Menus(juego));
            dispose();
        } else {
            Gdx.app.exit();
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
        retrato.dispose();
    }
}
