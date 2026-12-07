package ProyectoPOO;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

public class PantallaGameOver implements Screen {

    private final Main juego;

    // Recordar qué personaje eligió el jugador y en qué mapa cayó
    private final int personajeSeleccionado;
    private final int nivel;

    private final SpriteBatch batch;
    private final ShapeRenderer shapes;

    private int opcionSeleccionada = 0; // 0 = Reintentar, 1 = Cambiar personaje, 2 = Salir
    private final BotonPixel[] botones;
    private float reloj = 0f;
    private boolean saliendo = false;

    private static final String[] NOMBRES_NIVEL = {"BOSQUE", "DESIERTO", "NOCHE", "REY SOMBRÍO"};

    public PantallaGameOver(Main juego, int personajeSeleccionado) {
        this(juego, personajeSeleccionado, PantallaJuego.NIVEL_BOSQUE);
    }

    public PantallaGameOver(Main juego, int personajeSeleccionado, int nivel) {
        this.juego = juego;
        this.personajeSeleccionado = personajeSeleccionado;
        this.nivel = nivel;
        this.batch = new SpriteBatch();
        this.shapes = new ShapeRenderer();
        Gdx.input.setInputProcessor(null);
        Sonido.detenerMusica();
        Sonido.reproducir("game_over", 1f, false);

        botones = new BotonPixel[] {
            new BotonPixel("REINTENTAR", 340f, 60f, Color.valueOf("2ecc71")),
            new BotonPixel("CAMBIAR PERSONAJE", 340f, 60f, Color.valueOf("3498db")),
            new BotonPixel("SALIR", 340f, 60f, Color.valueOf("e74c3c"))
        };
    }

    @Override
    public void render(float delta) {
        reloj += delta;
        float ancho = Gdx.graphics.getWidth();
        float alto = Gdx.graphics.getHeight();

        for (int i = 0; i < botones.length; i++) {
            botones[i].ubicar((ancho - botones[i].getAncho()) / 2f, alto * 0.42f - i * 80f);
            if (botones[i].mouseEncima()) {
                opcionSeleccionada = i;
            }
        }

        int antes = opcionSeleccionada;
        procesarEntrada();
        if (!saliendo && antes != opcionSeleccionada) {
            Sonido.reproducir("menu_mover", 0.6f, false);
        }
        if (saliendo) {
            return;
        }

        Gdx.gl.glClearColor(0.06f, 0.02f, 0.04f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.getProjectionMatrix().setToOrtho2D(0, 0, ancho, alto);
        batch.getProjectionMatrix().setToOrtho2D(0, 0, ancho, alto);

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        Recursos.degradado(shapes, 0, 0, ancho, alto, Color.valueOf("3a0a14"), Color.valueOf("0a0206"));
        // Cenizas que caen
        for (int i = 0; i < 60; i++) {
            float vel = 0.03f + (i % 5) * 0.012f;
            float y = alto - ((i * 0.137f + reloj * vel) % 1f) * alto;
            float x = ancho * ((i * 0.0713f) % 1f) + MathUtils.sin(reloj + i) * 20f;
            shapes.setColor(1f, 0.35f + (i % 3) * 0.15f, 0.2f, 0.5f);
            shapes.rect(x, y, 3, 3);
        }
        for (int i = 0; i < botones.length; i++) {
            botones[i].dibujar(shapes, i == opcionSeleccionada, delta);
        }
        shapes.end();

        batch.begin();
        batch.setColor(1f, 1f, 1f, 0.9f);
        batch.draw(Recursos.vineta(), 0, 0, ancho, alto);
        float temblor = MathUtils.sin(reloj * 3f) * 3f;
        Recursos.textoCentrado(batch, "GAME OVER", ancho / 2f, alto * 0.80f + temblor, 10f, Color.valueOf("ff3b4a"));
        String donde = "CAÍSTE EN: " + NOMBRES_NIVEL[MathUtils.clamp(nivel, 0, 3)];
        Recursos.textoCentrado(batch, donde, ancho / 2f, alto * 0.80f - 100f, 3f, Color.valueOf("e0c9c9"));
        Recursos.textoCentrado(batch, "REINTENTAR TE DEVUELVE A ESTE MAPA CON TODAS TUS VIDAS",
            ancho / 2f, alto * 0.80f - 140f, 2f, Color.valueOf("9a8a8a"));
        for (BotonPixel b : botones) {
            b.dibujarTexto(batch);
        }
        Recursos.textoCentrado(batch, "TECLAS [1] [2] [3]  O  FLECHAS + ENTER", ancho / 2f, 50f, 2f,
            Color.valueOf("8a7f8f"));
        batch.end();
    }

    private void procesarEntrada() {
        for (int i = 0; i < botones.length; i++) {
            if (botones[i].clicado()) {
                ejecutar(i);
                return;
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1) || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_1)) {
            ejecutar(0);
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2) || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_2)) {
            ejecutar(1);
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3) || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_3)) {
            ejecutar(2);
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            opcionSeleccionada = (opcionSeleccionada + 2) % 3;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            opcionSeleccionada = (opcionSeleccionada + 1) % 3;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            ejecutar(opcionSeleccionada);
        }
    }

    private void ejecutar(int opcion) {
        Sonido.reproducir("menu_aceptar", 1f, false);
        if (opcion == 0) {
            reintentar();
        } else if (opcion == 1) {
            cambiarPersonaje();
        } else {
            salir();
        }
    }

    private void reintentar() {
        saliendo = true;
        float x = 150f;
        float y = 100f;
        float ancho = 48f;
        float alto = 64f;

        Personaje personaje;

        if (personajeSeleccionado == 2) {
            personaje = new PRS2(x, y, ancho, alto);
        } else if (personajeSeleccionado == 3) {
            personaje = new PRS3(x, y, ancho, alto);
        } else {
            personaje = new PRS1(x, y, ancho, alto);
        }

        Escenario escenario;
        switch (nivel) {
            case PantallaJuego.NIVEL_DESIERTO: escenario = new EscenarioDesierto(); break;
            case PantallaJuego.NIVEL_NOCHE:    escenario = new EscenarioNoche(); break;
            case PantallaJuego.NIVEL_JEFE:     escenario = new EscenarioJefe(); break;
            default:                           escenario = new EscenarioPradera(); break;
        }
        if (nivel != PantallaJuego.NIVEL_BOSQUE) {
            personaje.colocarEn(2f, 100f);
        }

        juego.setScreen(new PantallaJuego(juego, escenario, personaje));
        dispose();
    }

    // Volver al selector para elegir otro personaje
    private void cambiarPersonaje() {
        saliendo = true;
        juego.setScreen(new SelectorPersonaje(juego));
        dispose();
    }

    private void salir() {
        saliendo = true;
        Gdx.app.exit();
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
    }
}
