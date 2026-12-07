package ProyectoPOO;

import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;

/**
 * Pantalla principal del juego.
 *
 * Recorrido: Bosque -> Desierto -> Noche -> Arena del jefe.
 * Al tocar el borde derecho de un mapa el jugador aparece en el borde
 * izquierdo del siguiente. En la arena del jefe los bordes no llevan a
 * ningún lado: solo queda derrotar al Rey Sombrío.
 */
public class PantallaJuego implements Screen {

    private final Main game;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camara;
    private final Matrix4 matrizHud = new Matrix4();

    // Personaje e ítems
    private Personaje jugador;
    private int personajeSeleccionado;
    private HabilidadEspecial habilidadEspecial;

    // Área del golpe especial del Guerrero
    private boolean golpeEspecialActivo = false;
    private float tiempoGolpeEspecial = 0f;

    // Tiempo mínimo entre golpes
    private float cooldownGolpe = 0f;
    private final float duracionCooldownGolpe = 0.5f;

    // Cooldown independiente para habilidades especiales
    private float cooldownAtaqueEspecial = 0f;
    private boolean ataqueEspecialDisponible = true;
    private final float duracionCooldownAtaqueEspecial = 2f;

    private final float duracionGolpeEspecial = 0.2f;
    private final float alcanceGolpeEspecial = 80f;
    private final float alturaGolpeEspecial = 50f;

    // Cooldown exclusivo del escudo del Guerrero
    private float cooldownEscudo = 0f;
    private final float duracionCooldownEscudo = 10f;

    // Estadísticas para el sistema adaptativo
    private final EstadisticasJugador estadisticas = new EstadisticasJugador();

    // Evaluador del sistema adaptativo
    private final EvaluadorRendimiento evaluador = new EvaluadorRendimiento();

    // Selector de estrategias mediante Java Reflection
    private final SelectorEstrategia selectorEstrategia = new SelectorEstrategia();

    // Historial de decisiones del sistema adaptativo
    private final RegistroDecisiones registroDecisiones = new RegistroDecisiones();

    // Evitar que la ayuda automática se active varias veces
    private boolean ayudaAutomaticaUtilizada = false;

    // Recordar el último rendimiento evaluado
    private String ultimoRendimiento = "";

    // Recordar cuántos enemigos había derrotado el jugador
    private int enemigosDerrotadosAnteriores = 0;

    // Vidas antes de comprobar si el jugador recibió daño
    private int vidasAnteriores = -1;

    // Efecto visual del teletransporte del Mago
    private boolean efectoTeletransporteActivo = false;
    private float tiempoEfectoTeletransporte = 0f;
    private final float duracionEfectoTeletransporte = 0.25f;

    private List<Item> items = new ArrayList<>();
    private ArrayList<ProyectilMagico> proyectilesMagicos = new ArrayList<>();

    // Explosión mágica especial del Mago
    private boolean explosionMagicaActiva = false;
    private float tiempoExplosionMagica = 0f;
    private final float duracionExplosionMagica = 0.35f;
    private final float radioExplosionMagica = 100f;

    private ArrayList<Flecha> flechas = new ArrayList<>();
    private ArrayList<ProyectilMagico> ondasEspada = new ArrayList<>();

    // ---------------- Niveles ----------------
    public static final int NIVEL_BOSQUE = 0;
    public static final int NIVEL_DESIERTO = 1;
    public static final int NIVEL_NOCHE = 2;
    public static final int NIVEL_JEFE = 3;
    private static final String[] NOMBRES_NIVEL = {"BOSQUE", "DESIERTO", "NOCHE", "REY SOMBRÍO"};
    private static final String[] MUSICA_NIVEL = {"bosque", "desierto", "noche", "jefe"};

    private Escenario escenario;
    private int nivelActual = NIVEL_BOSQUE;

    // Cámara que sigue al jugador: el mapa mide varias pantallas de ancho
    private float anchoMundo;
    private float camX = 0f;
    private static final float PROBABILIDAD_DROP = 0.12f;   // ítem al derrotar un enemigo

    // Último lugar seguro del suelo (para reaparecer si cae a un foso)
    private float puntoSeguroX = 150f;

    // ---------------- Enemigos y combate ----------------
    private List<Enemigo> enemigos = new ArrayList<>();
    private JefeFinal jefe;
    private int enemigosEnNivel = 0;
    private final Efectos efectos = new Efectos();
    private final Combate combate = new Combate(efectos);
    private int contadorAtaques = 0;
    private int idGolpeGuerrero = -1;
    private int idExplosionMago = -1;

    // Daño de cada ataque del jugador
    private static final int DANIO_ESPADAZO = 2;
    private static final int DANIO_ONDA = 2;
    private static final int DANIO_BOLA = 1;
    private static final int DANIO_EXPLOSION = 3;
    private static final int DANIO_FLECHA = 1;

    // ---------------- Presentación ----------------
    private float tiempoNivel = 0f;
    private float tiempoTotal = 0f;
    private float fundido = 1f;          // negro que se aclara al entrar a un mapa
    private float tiempoBanner = 0f;
    private float tiempoVictoria = -1f;
    private boolean pausado = false;
    private boolean tutorialAbierto = false;
    private Dialogo dialogo = null;
    private boolean dialogoMostrado = false;
    private int tipoDialogo = 1;            // 1 = presentación, 2 o 3 = cambio de fase
    private String anuncioFase = null;
    private float tiempoAnuncio = 0f;
    private boolean saliendo = false;
    private float reloj = 0f;

    private final Color tmp = new Color();
    private static final Color PANEL = new Color(0.06f, 0.05f, 0.10f, 0.78f);
    private static final Color PANEL_BORDE = new Color(0.95f, 0.85f, 0.55f, 0.9f);
    private static final Color DORADO = Color.valueOf("ffd54f");
    private static final Color GRIS = Color.valueOf("b9b4c9");

    // Constructor principal con personaje elegido
    public PantallaJuego(Main game, Escenario escenario, Personaje jugadorElegido) {

        // Preparar la base de datos del sistema adaptativo
        ConexionBD.crearTabla();

        this.game = game;

        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        camara = new OrthographicCamera();
        camara.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        matrizHud.setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.input.setInputProcessor(null);

        // Asignar personaje elegido (por defecto PRS1)
        if (jugadorElegido != null) {
            this.jugador = jugadorElegido;
        } else {
            this.jugador = new PRS1(
                150f,
                escenario != null ? escenario.getAlturaPiso() : 100f,
                48f,
                64f
            );
        }

        // Identificar al personaje y asignarle su habilidad especial
        if (jugador instanceof PRS2) {
            personajeSeleccionado = 2;
            habilidadEspecial = new HabilidadMago();

        } else if (jugador instanceof PRS3) {
            personajeSeleccionado = 3;
            habilidadEspecial = new HabilidadArquero();

        } else {
            personajeSeleccionado = 1;
            habilidadEspecial = new HabilidadGuerrero();
        }

        // Empezar en el nivel que corresponda al escenario recibido
        int nivelInicial = NIVEL_BOSQUE;
        if (escenario instanceof EscenarioDesierto) {
            nivelInicial = NIVEL_DESIERTO;
        } else if (escenario instanceof EscenarioNoche) {
            nivelInicial = NIVEL_NOCHE;
        } else if (escenario instanceof EscenarioJefe) {
            nivelInicial = NIVEL_JEFE;
        }
        cargarNivel(nivelInicial, false);
        // Al empezar una partida nueva se explica cómo se juega con este héroe
        tutorialAbierto = nivelInicial == NIVEL_BOSQUE;
    }

    public PantallaJuego(Main game, Escenario escenario) {
        this(game, escenario, null);
    }

    public PantallaJuego(Main game) {
        this(game, new EscenarioPradera(), null);
    }

    // ------------------------------------------------------------------
    // Niveles
    // ------------------------------------------------------------------
    private static Escenario crearEscenario(int nivel) {
        switch (nivel) {
            case NIVEL_DESIERTO: return new EscenarioDesierto();
            case NIVEL_NOCHE:    return new EscenarioNoche();
            case NIVEL_JEFE:     return new EscenarioJefe();
            default:             return new EscenarioPradera();
        }
    }

    /**
     * Prepara un mapa: escenario, enemigos de sus zonas e ítems.
     * @param entrarPorIzquierda true cuando el jugador llega desde el mapa anterior
     */
    void cargarNivel(int nivel, boolean entrarPorIzquierda) {
        nivelActual = MathUtils.clamp(nivel, NIVEL_BOSQUE, NIVEL_JEFE);
        escenario = crearEscenario(nivelActual);
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        anchoMundo = escenario.getAnchoMundo(w);
        jugador.setAnchoMundo(anchoMundo);

        for (Item item : items) {
            item.dispose();
        }
        items = new ArrayList<>(escenario.crearItems(anchoMundo));

        enemigos = escenario.crearEnemigos(anchoMundo);
        jefe = null;
        if (escenario instanceof EscenarioJefe arena) {
            jefe = arena.crearJefe(w, h);
            enemigos.add(jefe);
        }
        enemigosEnNivel = enemigos.size();

        combate.proyectiles.clear();
        combate.anchoPantalla = anchoMundo;
        combate.altoPantalla = h;
        combate.alturaPiso = escenario.getAlturaPiso();
        flechas.clear();
        proyectilesMagicos.clear();
        ondasEspada.clear();
        efectos.limpiar();

        if (entrarPorIzquierda) {
            jugador.colocarEn(2f, escenario.getAlturaPiso());
        } else if (jugador.getY() < escenario.getAlturaPiso()) {
            jugador.colocarEn(jugador.getX(), escenario.getAlturaPiso());
        }

        puntoSeguroX = jugador.getX();

        // La cámara empieza donde está el jugador (sin deslizarse)
        camX = MathUtils.clamp(jugador.getX() + jugador.getAncho() / 2f - w / 2f, 0f, anchoMundo - w);

        tiempoNivel = 0f;
        fundido = 1f;
        Sonido.musica(MUSICA_NIVEL[nivelActual]);
        if (entrarPorIzquierda) {
            Sonido.reproducir("portal");
        }
        if (escenario.esArenaJefe()) {
            Sonido.reproducir("jefe_rugido", 0.8f, false);
        }
        tiempoBanner = escenario.esArenaJefe() ? 3.4f : 2.6f;
        System.out.println("Entrando a: " + escenario.getNombre()
            + " (" + enemigosEnNivel + " enemigos)");
    }

    private boolean hayColision(Item item) {
        return jugador.getX() < item.getX() + item.getAncho()
            && jugador.getX() + jugador.getAncho() > item.getX()
            && jugador.getY() < item.getY() + item.getAlto()
            && jugador.getY() + jugador.getAlto() > item.getY();
    }

    // ------------------------------------------------------------------
    // Bucle principal
    // ------------------------------------------------------------------
    @Override
    public void render(float delta) {
        delta = Math.min(delta, 1f / 30f);
        reloj += delta;

        if (dialogo == null && !tutorialAbierto
                && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            pausado = !pausado;
            Sonido.atenuarMusica(pausado);
            Sonido.reproducir("menu_aceptar");
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.N)) {
            Sonido.alternarSilencio();
        }
        // Conversación con el jefe: el juego se detiene mientras hablan
        if (dialogo != null) {
            dialogo.actualizar(delta);
            efectos.actualizar(delta);
            escenario.actualizar(delta);
            fundido = Math.max(0f, fundido - delta * 1.6f);
            tiempoBanner = Math.max(0f, tiempoBanner - delta);
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                dialogo.saltar();
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                    || Gdx.input.justTouched()) {
                dialogo.avanzar();
            }
            if (dialogo.terminado()) {
                dialogo = null;
                if (jefe != null && tipoDialogo == 1) {
                    jefe.empezarPelea();
                } else if (jefe != null) {
                    jefe.empezarFase();       // la barra se vuelve a llenar
                    anuncioFase = "FASE " + tipoDialogo;
                    tiempoAnuncio = 3.2f;
                }
                Sonido.reproducir("jefe_rugido", 1f, false);
                efectos.temblar(8f, 0.5f);
            }
            dibujarTodo();
            return;
        }
        if (tutorialAbierto) {
            fundido = Math.max(0f, fundido - delta * 1.6f);
            escenario.actualizar(delta);
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                    || Gdx.input.justTouched()) {
                tutorialAbierto = false;
                Sonido.reproducir("menu_aceptar", 1f, false);
            }
            dibujarTodo();
            return;
        }
        if (pausado) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {
                saliendo = true;
                Sonido.atenuarMusica(false);
                game.setScreen(new Menus(game));
                dispose();
                return;
            }
            dibujarTodo();
            return;
        }

        actualizar(delta);
        if (saliendo) {
            return;
        }
        dibujarTodo();
    }

    private void actualizar(float delta) {
        tiempoNivel += delta;
        tiempoTotal += delta;
        fundido = Math.max(0f, fundido - delta * 1.6f);
        tiempoBanner = Math.max(0f, tiempoBanner - delta);
        escenario.actualizar(delta);
        efectos.actualizar(delta);

        procesarAtaques();
        actualizarTemporizadores(delta);
        actualizarProyectilesJugador(delta);

        // Actualizar movimiento y stamina
        float xAnterior = jugador.getX();
        float yAnterior = jugador.getY();
        boolean estabaEnSuelo = jugador.estaEnSuelo();
        float vyAnterior = jugador.velocidadY;

        // Si el centro del jugador está sobre un foso, no hay suelo debajo
        float centroJugador = jugador.getX() + jugador.getAncho() / 2f;
        float piso = escenario.hayFoso(centroJugador, anchoMundo) ? -100000f : escenario.getAlturaPiso();

        jugador.actualizar(
            delta,
            piso
        );

        // Sonido de salto / doble salto (la velocidad vertical se reinició hacia arriba)
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && jugador.velocidadY > 400f
                && jugador.velocidadY > vyAnterior + 100f) {
            Sonido.reproducir(estabaEnSuelo ? "salto" : "doble_salto", 0.6f, true);
        }

        // Plataformas, bloques sólidos y obstáculos del escenario
        escenario.resolverColisiones(jugador, xAnterior, yAnterior, anchoMundo);

        // La cámara sigue al jugador hasta los bordes del mapa
        float vista = Gdx.graphics.getWidth();
        float objetivoCam = MathUtils.clamp(jugador.getX() + jugador.getAncho() / 2f - vista / 2f,
            0f, Math.max(0f, anchoMundo - vista));
        camX += (objetivoCam - camX) * Math.min(1f, delta * 7f);
        combate.camX = camX;
        combate.jugadorX = jugador.getX() + jugador.getAncho() / 2f;
        combate.jugadorY = jugador.getY() + jugador.getAlto() / 2f;
        combate.anchoVista = vista;

        efectosDeMovimiento(estabaEnSuelo);

        // Recordar el último lugar seguro y reaparecer si cae a un foso
        float centro = jugador.getX() + jugador.getAncho() / 2f;
        if (jugador.estaEnSuelo() && jugador.getY() <= escenario.getAlturaPiso() + 1f
                && escenario.distanciaAFoso(centro, anchoMundo) > 70f) {
            puntoSeguroX = jugador.getX();
        }
        if (jugador.getY() < -140f) {
            caerAlFoso();
        }

        // Pasar al siguiente mapa por el borde derecho
        if (comprobarBordeDerecho()) {
            return;
        }

        actualizarEnemigos(delta);
        if (!combate.enemigosNuevos.isEmpty()) {         // siervos invocados por el jefe
            enemigos.addAll(combate.enemigosNuevos);
            combate.enemigosNuevos.clear();
        }
        // Cuando el jefe aterriza, empieza la conversación
        if (jefe != null && jefe.estaEntrando() && jefe.haAterrizado() && dialogo == null
                && !dialogoMostrado && tiempoNivel > 1.6f) {
            dialogo = Dialogo.deJefe(personajeSeleccionado);
            tipoDialogo = 1;
            dialogoMostrado = true;
            flechas.clear();
            proyectilesMagicos.clear();
            ondasEspada.clear();
            golpeEspecialActivo = false;
            explosionMagicaActiva = false;
        }
        // La barra del jefe se vació: diálogo y cambio de fase
        if (jefe != null && jefe.getDialogoPendiente() > 0 && dialogo == null) {
            tipoDialogo = jefe.getDialogoPendiente();
            dialogo = Dialogo.deFase(tipoDialogo, personajeSeleccionado);
            combate.proyectiles.clear();
            flechas.clear();
            proyectilesMagicos.clear();
            ondasEspada.clear();
            golpeEspecialActivo = false;
            explosionMagicaActiva = false;
        }
        tiempoAnuncio = Math.max(0f, tiempoAnuncio - delta);
        aplicarAtaquesCuerpoACuerpo();
        actualizarProyectilesEnemigos(delta);

        sistemaAdaptativo();

        // Comprobar si perdió las 3 vidas -> ir a Game Over
        if (!jugador.estaVivo()) {
            saliendo = true;
            game.setScreen(new PantallaGameOver(game, personajeSeleccionado, nivelActual));
            dispose();
            return;
        }

        // Detectar colisiones de todos los power-ups
        for (Item item : items) {
            if (!item.estaRecogido() && hayColision(item)) {
                item.recoger(jugador);
                if (item.estaRecogido()) {
                    anunciarItem(item);
                    Sonido.reproducir("item", 0.8f, false);
                }
            }
        }

        // Victoria: el jefe terminó su animación de derrota
        if (tiempoVictoria >= 0f) {
            tiempoVictoria += delta;
            if (tiempoVictoria > 3.5f) {
                Sonido.detenerMusica();
                saliendo = true;
                game.setScreen(new PantallaVictoria(game, personajeSeleccionado,
                    estadisticas.getEnemigosDerrotados(), estadisticas.getDaniosRecibidos(), tiempoTotal));
                dispose();
            }
        }
    }

    // ------------------------------------------------------------------
    // Entrada del jugador (ataques y habilidades)
    // ------------------------------------------------------------------
    private void procesarAtaques() {
        boolean clicIzq = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        boolean clicDer = Gdx.input.isButtonJustPressed(Input.Buttons.RIGHT);

        // [Mario] Animación del héroe al atacar y al usar su habilidad especial
        if (jugador instanceof Heroe heroe) {
            if (clicIzq && cooldownGolpe <= 0f) {
                heroe.animarAtaque();
            }
            if (clicDer && cooldownAtaqueEspecial <= 0f) {
                heroe.animarEspecial();
            }
        }

        boolean derecha = jugador.estaMirandoDerecha();
        float frenteX = derecha ? jugador.getX() + jugador.getAncho() : jugador.getX();
        float medioY = jugador.getY() + jugador.getAlto() / 2f;

        // ----- Arquero -----
        if (personajeSeleccionado == 3) {
            // Ataque básico con clic izquierdo
            if (clicIzq && cooldownGolpe <= 0f) {
                float flechaX = derecha ? frenteX : jugador.getX() - 30f;
                flechas.add(new Flecha(flechaX, medioY, derecha, 0f));
                cooldownGolpe = duracionCooldownGolpe;
                Sonido.reproducir("flecha");
                System.out.println("¡El Arquero dispara una flecha!");
            }
            // Disparo triple especial con clic derecho
            if (clicDer) {
                if (cooldownAtaqueEspecial <= 0f) {
                    cooldownAtaqueEspecial = duracionCooldownAtaqueEspecial;
                    float flechaX = derecha ? frenteX : jugador.getX() - 30f;
                    flechas.add(new Flecha(flechaX, medioY, derecha, 150f));
                    flechas.add(new Flecha(flechaX, medioY, derecha, 0f));
                    flechas.add(new Flecha(flechaX, medioY, derecha, -150f));
                    efectos.chispas(frenteX, medioY, 10, Color.valueOf("69f0ae"), 200f);
                    Sonido.reproducir("flecha", 1f, false);
                    Sonido.reproducir("carga_magica", 0.5f, true);
                    habilidadEspecial.activar(jugador);
                } else {
                    System.out.println("¡No tienes suficiente energía!");
                }
            }
        }

        // ----- Mago -----
        if (personajeSeleccionado == 2) {
            // Explosión mágica con clic derecho
            if (clicDer && cooldownAtaqueEspecial <= 0f) {
                explosionMagicaActiva = true;
                tiempoExplosionMagica = duracionExplosionMagica;
                idExplosionMago = ++contadorAtaques;
                cooldownAtaqueEspecial = duracionCooldownAtaqueEspecial;
                float cx = jugador.getX() + jugador.getAncho() / 2f;
                efectos.chispas(cx, medioY, 40, Color.valueOf("e040fb"), 420f);
                efectos.chispas(cx, medioY, 20, Color.valueOf("b388ff"), 300f);
                efectos.temblar(5f, 0.2f);
                Sonido.reproducir("explosion");
                habilidadEspecial.activar(jugador);
            }
            // Bola mágica con clic izquierdo
            if (clicIzq && cooldownGolpe <= 0f) {
                float proyectilX = derecha ? frenteX : jugador.getX() - 25f;
                proyectilesMagicos.add(new ProyectilMagico(proyectilX, medioY, derecha).conAlcance(520f));
                cooldownGolpe = duracionCooldownGolpe;
                Sonido.reproducir("bola_magica");
                System.out.println("¡El Mago lanza una bola mágica!");
            }
        }

        // ----- Guerrero -----
        if (personajeSeleccionado == 1) {
            // Onda de espada con clic derecho
            if (clicDer && cooldownAtaqueEspecial <= 0f) {
                cooldownAtaqueEspecial = duracionCooldownAtaqueEspecial;
                float ondaX = derecha ? frenteX : jugador.getX() - 25f;
                ondasEspada.add(new ProyectilMagico(ondaX, medioY, derecha).conAlcance(560f));
                efectos.chispas(frenteX, medioY, 12, DORADO, 220f);
                Sonido.reproducir("onda");
                habilidadEspecial.activar(jugador);
            }
            // Espadazo con clic izquierdo
            if (clicIzq && cooldownGolpe <= 0f) {
                golpeEspecialActivo = true;
                tiempoGolpeEspecial = duracionGolpeEspecial;
                idGolpeGuerrero = ++contadorAtaques;
                cooldownGolpe = duracionCooldownGolpe;
                Sonido.reproducir("espadazo");
                System.out.println("¡El Guerrero realiza un espadazo!");
            }
            // Escudo con Q
            if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
                if (cooldownEscudo <= 0f) {
                    jugador.activarEscudo();
                    cooldownEscudo = duracionCooldownEscudo;
                    efectos.chispas(jugador.getX() + jugador.getAncho() / 2f, medioY, 20,
                        Color.valueOf("7fb2ff"), 250f);
                    Sonido.reproducir("escudo", 1f, false);
                    System.out.println("¡Escudo del Guerrero activado!");
                } else {
                    System.out.println("Escudo en recarga. Faltan "
                        + (int) Math.ceil(cooldownEscudo) + " segundos.");
                }
            }
        }

        // Defensa del Mago y del Arquero con Q
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)
                && (personajeSeleccionado == 2 || personajeSeleccionado == 3)
                && cooldownEscudo <= 0f) {

            float origenX = jugador.getX() + jugador.getAncho() / 2f;
            if (personajeSeleccionado == 2) {
                // Mago: teletransporte instantáneo
                DashEvasivo teletransporte = new DashEvasivo();
                float destinoX = teletransporte.calcularDestino(jugador.getX(), jugador.estaMirandoDerecha());
                efectos.chispas(origenX, medioY, 24, Color.valueOf("b388ff"), 260f);
                jugador.desplazarHorizontalmente(destinoX);
                efectoTeletransporteActivo = true;
                tiempoEfectoTeletransporte = duracionEfectoTeletransporte;
                Sonido.reproducir("teletransporte");
                System.out.println("¡Teletransporte mágico!");
            } else {
                // Arquero: dash fluido
                jugador.iniciarDash();
                Sonido.reproducir("dash");
                efectos.polvo(origenX, jugador.getY(), 8, Color.valueOf("d9e8d0"));
                System.out.println("¡Dash evasivo!");
            }
            cooldownEscudo = duracionCooldownEscudo;
        }

        // PRUEBA: simular un golpe con H
        if (Gdx.input.isKeyJustPressed(Input.Keys.H)) {
            combate.herirJugador(jugador, jugador.getX() + (jugador.estaMirandoDerecha() ? 60f : -10f), 200f);
        }

        // Atajos de prueba para saltar de mapa: 1, 2, 3 y 4 (jefe)
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) cargarNivel(NIVEL_BOSQUE, false);
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) cargarNivel(NIVEL_DESIERTO, false);
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) cargarNivel(NIVEL_NOCHE, false);
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) cargarNivel(NIVEL_JEFE, false);
    }

    private void actualizarTemporizadores(float delta) {
        if (cooldownAtaqueEspecial > 0f) {
            cooldownAtaqueEspecial = Math.max(0f, cooldownAtaqueEspecial - delta);
        }
        ataqueEspecialDisponible = cooldownAtaqueEspecial <= 0f;

        if (cooldownGolpe > 0f) {
            cooldownGolpe = Math.max(0f, cooldownGolpe - delta);
        }
        if (explosionMagicaActiva) {
            tiempoExplosionMagica -= delta;
            if (tiempoExplosionMagica <= 0f) {
                tiempoExplosionMagica = 0f;
                explosionMagicaActiva = false;
            }
        }
        if (golpeEspecialActivo) {
            tiempoGolpeEspecial -= delta;
            if (tiempoGolpeEspecial <= 0f) {
                tiempoGolpeEspecial = 0f;
                golpeEspecialActivo = false;
            }
        }
        if (cooldownEscudo > 0f) {
            cooldownEscudo = Math.max(0f, cooldownEscudo - delta);
        }
        if (efectoTeletransporteActivo) {
            tiempoEfectoTeletransporte -= delta;
            if (tiempoEfectoTeletransporte <= 0f) {
                tiempoEfectoTeletransporte = 0f;
                efectoTeletransporteActivo = false;
            }
        }
    }

    // ------------------------------------------------------------------
    // Proyectiles del jugador contra enemigos
    // ------------------------------------------------------------------
    private void actualizarProyectilesJugador(float delta) {
        float w = anchoMundo;
        float h = Gdx.graphics.getHeight();

        // Flechas del Arquero
        for (int i = flechas.size() - 1; i >= 0; i--) {
            Flecha flecha = flechas.get(i);
            flecha.actualizar(delta);
            Enemigo golpeado = primerEnemigoEnRect(flecha.getX(), flecha.getY(), flecha.getAncho(), flecha.getAlto());
            if (golpeado != null) {
                golpearEnemigo(golpeado, DANIO_FLECHA, flecha.getX(), -1);
                flechas.remove(i);
                continue;
            }
            if (flecha.agotada() || fueraDeVista(flecha.getX(), flecha.getAncho())
                    || flecha.getY() > h || flecha.getY() + flecha.getAlto() < 0) {
                if (flecha.agotada()) {
                    efectos.polvo(flecha.getX() + 15f, flecha.getY(), 3, Color.valueOf("c9a57a"));
                }
                flechas.remove(i);
            }
        }

        // Ondas de espada del Guerrero
        for (int i = ondasEspada.size() - 1; i >= 0; i--) {
            ProyectilMagico onda = ondasEspada.get(i);
            onda.actualizar(delta);
            if (MathUtils.randomBoolean(0.6f)) {
                efectos.particula(onda.getX() + 15f, onda.getY() + MathUtils.random(-20f, 40f),
                    onda.vaHaciaDerecha() ? -60f : 60f, 0f, 0.3f, 4f, DORADO, 0f, true);
            }
            Enemigo golpeado = primerEnemigoEnRect(onda.getX(), onda.getY() - 20f, 35f, jugador.getAlto());
            if (golpeado != null) {
                golpearEnemigo(golpeado, DANIO_ONDA, onda.getX(), -1);
                ondasEspada.remove(i);
                continue;
            }
            if (onda.agotado() || fueraDeVista(onda.getX(), onda.getAncho())) {
                if (onda.agotado()) {
                    efectos.chispas(onda.getX() + 15f, onda.getY() + 10f, 10, DORADO, 160f);
                }
                ondasEspada.remove(i);
            }
        }

        // Bolas mágicas del Mago
        for (int i = proyectilesMagicos.size() - 1; i >= 0; i--) {
            ProyectilMagico proyectil = proyectilesMagicos.get(i);
            proyectil.actualizar(delta);
            if (MathUtils.randomBoolean(0.7f)) {
                efectos.particula(proyectil.getX() + 12f, proyectil.getY() + 12f,
                    proyectil.vaHaciaDerecha() ? -40f : 40f, MathUtils.random(-30f, 30f),
                    0.35f, 5f, Color.valueOf("5ff7ff"), 0f, true);
            }
            Enemigo golpeado = primerEnemigoEnRect(proyectil.getX(), proyectil.getY(),
                proyectil.getAncho(), proyectil.getAlto());
            if (golpeado != null) {
                golpearEnemigo(golpeado, DANIO_BOLA, proyectil.getX(), -1);
                efectos.chispas(proyectil.getX() + 12f, proyectil.getY() + 12f, 12, Color.valueOf("5ff7ff"), 260f);
                proyectilesMagicos.remove(i);
                continue;
            }
            if (proyectil.agotado() || fueraDeVista(proyectil.getX(), proyectil.getAncho())) {
                if (proyectil.agotado()) {
                    efectos.chispas(proyectil.getX() + 12f, proyectil.getY() + 12f, 10, Color.valueOf("5ff7ff"), 160f);
                }
                proyectilesMagicos.remove(i);
            }
        }
    }

    /** Los proyectiles desaparecen al salir de lo que se ve en pantalla. */
    private boolean fueraDeVista(float x, float ancho) {
        float vista = Gdx.graphics.getWidth();
        return x > camX + vista + 20f || x + ancho < camX - 20f;
    }

    private Enemigo primerEnemigoEnRect(float x, float y, float ancho, float alto) {
        for (Enemigo e : enemigos) {
            if (e.puedeSerGolpeado() && e.tocaRect(x, y, ancho, alto)) {
                return e;
            }
        }
        return null;
    }

    private void golpearEnemigo(Enemigo e, int danio, float origenX, int ataqueId) {
        boolean derrotado = e.recibirGolpe(danio, origenX, ataqueId, efectos);
        if (derrotado) {
            estadisticas.registrarEnemigoDerrotado();
            // A veces el enemigo suelta un ítem de ayuda
            if (!(e instanceof JefeFinal) && MathUtils.random() < PROBABILIDAD_DROP) {
                items.add(Item.aleatorio(e.getX() + e.getAncho() / 2f - 16f, e.getSuelo()));
                efectos.chispas(e.getX() + e.getAncho() / 2f, e.getSuelo() + 20f, 14, DORADO, 200f);
            }
            System.out.println("Enemigo derrotado. Total: " + estadisticas.getEnemigosDerrotados());
        }
    }

    /** Espadazo del Guerrero y explosión del Mago: duran varios cuadros. */
    private void aplicarAtaquesCuerpoACuerpo() {
        if (golpeEspecialActivo) {
            float gx = jugador.estaMirandoDerecha()
                ? jugador.getX() + jugador.getAncho()
                : jugador.getX() - alcanceGolpeEspecial;
            float gy = jugador.getY() + (jugador.getAlto() - alturaGolpeEspecial) / 2f;
            // Un poco más alto para que también alcance enemigos más grandes
            float gAlto = alturaGolpeEspecial + 30f;
            for (Enemigo e : enemigos) {
                if (e.puedeSerGolpeado() && e.tocaRect(gx - 10f, gy - 10f, alcanceGolpeEspecial + 10f, gAlto)) {
                    golpearEnemigo(e, DANIO_ESPADAZO, jugador.getX() + jugador.getAncho() / 2f, idGolpeGuerrero);
                }
            }
            // La espada desvía las bolas mágicas enemigas
            for (ProyectilEnemigo pe : combate.proyectiles) {
                if (pe.estaActivo() && pe.tocaRect(gx, gy - 10f, alcanceGolpeEspecial, gAlto)) {
                    pe.desactivar();
                    efectos.chispas(pe.getX(), pe.getY(), 12, DORADO, 260f);
                    efectos.texto("¡DESVÍO!", pe.getX(), pe.getY() + 20f, DORADO, 2f);
                    Sonido.reproducir("bloqueo");
                }
            }
        }

        if (explosionMagicaActiva) {
            float cx = jugador.getX() + jugador.getAncho() / 2f;
            float cy = jugador.getY() + jugador.getAlto() / 2f;
            for (Enemigo e : enemigos) {
                if (e.puedeSerGolpeado() && e.tocaCirculo(cx, cy, radioExplosionMagica)) {
                    golpearEnemigo(e, DANIO_EXPLOSION, cx, idExplosionMago);
                }
            }
            for (ProyectilEnemigo pe : combate.proyectiles) {
                float dx = pe.getX() - cx;
                float dy = pe.getY() - cy;
                if (pe.getTipo() == ProyectilEnemigo.Tipo.ORBE && dx * dx + dy * dy < radioExplosionMagica * radioExplosionMagica) {
                    pe.desactivar();
                    efectos.chispas(pe.getX(), pe.getY(), 8, Color.valueOf("e040fb"), 200f);
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Enemigos
    // ------------------------------------------------------------------
    private void actualizarEnemigos(float delta) {
        for (int i = enemigos.size() - 1; i >= 0; i--) {
            Enemigo e = enemigos.get(i);
            e.actualizar(delta, jugador, combate);
            if (e.debeEliminarse()) {
                enemigos.remove(i);
                if (e == jefe && tiempoVictoria < 0f) {
                    tiempoVictoria = 0f;
                    Sonido.detenerMusica();
                    Sonido.reproducir("victoria", 1f, false);
                }
            }
        }
    }

    private void actualizarProyectilesEnemigos(float delta) {
        for (int i = combate.proyectiles.size() - 1; i >= 0; i--) {
            ProyectilEnemigo pe = combate.proyectiles.get(i);
            if (pe.estaActivo()) {
                pe.actualizar(delta, combate);
            }
            if (pe.estaActivo() && pe.tocaA(jugador)) {
                if (combate.herirJugador(jugador, pe.getX(), 300f)
                        || pe.getTipo() != ProyectilEnemigo.Tipo.ONDA) {
                    if (pe.getTipo() != ProyectilEnemigo.Tipo.ONDA) {
                        efectos.chispas(pe.getX(), pe.getY(), 10, Color.WHITE, 200f);
                        pe.desactivar();
                    }
                }
            }
            if (!pe.estaActivo()) {
                combate.proyectiles.remove(i);
            }
        }
    }

    private int enemigosVivos() {
        int n = 0;
        for (Enemigo e : enemigos) {
            if (!e.estaMuriendo()) {
                n++;
            }
        }
        return n;
    }

    private void caerAlFoso() {
        int vidasAntes = jugador.getVidas();
        jugador.tiempoInvulnerable = 0f;        // la caída siempre duele (salvo el escudo)
        jugador.recibirDanio();
        jugador.colocarEn(puntoSeguroX, escenario.getAlturaPiso() + 1f);
        float cx = jugador.getX() + jugador.getAncho() / 2f;
        efectos.chispas(cx, jugador.getY() + 30f, 24, Color.WHITE, 260f);
        efectos.temblar(6f, 0.25f);
        if (jugador.getVidas() < vidasAntes) {
            efectos.texto("-1", cx, jugador.getY() + jugador.getAlto() + 30f, Color.valueOf("ff4d4d"), 4f);
            efectos.destellar(Color.valueOf("ff4d4d"), 0.35f);
            Sonido.reproducir("herido", 0.9f, false);
        } else {
            Sonido.reproducir("bloqueo");
        }
        Sonido.reproducir("portal", 0.6f, true);
    }

    private boolean comprobarBordeDerecho() {
        if (escenario.esArenaJefe()) {
            return false;   // en la arena del jefe no hay salida
        }
        boolean empujandoDerecha = Gdx.input.isKeyPressed(Input.Keys.D);
        if (jugador.getX() + jugador.getAncho() >= anchoMundo - 1f && empujandoDerecha) {
            cargarNivel(nivelActual + 1, true);
            return true;
        }
        return false;
    }

    private void efectosDeMovimiento(boolean estabaEnSuelo) {
        float pies = jugador.getY();
        float centro = jugador.getX() + jugador.getAncho() / 2f;
        // Polvo al aterrizar
        if (!estabaEnSuelo && jugador.estaEnSuelo()) {
            efectos.polvo(centro, pies, 6, Color.valueOf("e8e0d0"));
        }
        // Estela de las botas de velocidad
        boolean moviendose = Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.D);
        if (jugador.tieneBotasActivas() && moviendose && MathUtils.randomBoolean(0.6f)) {
            efectos.particula(centro, pies + MathUtils.random(4f, 40f), 0f, 0f, 0.35f, 5f, DORADO, 0f, true);
        }
        // Plumas al estar con doble salto en el aire
        if (jugador.tieneDobleSaltoActivo() && !jugador.estaEnSuelo() && MathUtils.randomBoolean(0.3f)) {
            efectos.particula(centro + MathUtils.random(-12f, 12f), pies, MathUtils.random(-20f, 20f), -40f,
                0.6f, 4f, Color.valueOf("e7c6ff"), 0f, false);
        }
    }

    private void anunciarItem(Item item) {
        String texto;
        Color color;
        if (item instanceof PocionStamina) {
            texto = "+ENERGÍA";
            color = Color.valueOf("5fe3ff");
        } else if (item instanceof BotasVelocidad) {
            texto = "¡VELOCIDAD!";
            color = DORADO;
        } else if (item instanceof PlumaDobleSalto) {
            texto = "¡DOBLE SALTO!";
            color = Color.valueOf("d38cff");
        } else if (item instanceof EscudoProtector) {
            texto = "¡ESCUDO!";
            color = Color.valueOf("7fb2ff");
        } else {
            texto = "+1 VIDA";
            color = Color.valueOf("ff6b7a");
        }
        float cx = item.getX() + item.getAncho() / 2f;
        efectos.texto(texto, cx, item.getY() + 70f, color, 3f);
        efectos.chispas(cx, item.getY() + 25f, 18, color, 220f);
    }

    // ------------------------------------------------------------------
    // Sistema adaptativo (sin cambios de lógica)
    // ------------------------------------------------------------------
    private void sistemaAdaptativo() {
        // Detectar si el jugador ha derrotado nuevos enemigos
        boolean enemigosNuevos =
                estadisticas.getEnemigosDerrotados() > enemigosDerrotadosAnteriores;

        int vidasActuales = jugador.getVidas();

        if (vidasAnteriores == -1) {
            // Primera lectura: guardar las vidas iniciales
            vidasAnteriores = vidasActuales;
        } else if (vidasActuales < vidasAnteriores || enemigosNuevos) {

            int vidasPerdidas = Math.max(0, vidasAnteriores - vidasActuales);

            for (int i = 0; i < vidasPerdidas; i++) {
                estadisticas.registrarDanio();
            }

            System.out.println("Daños recibidos: " + estadisticas.getDaniosRecibidos());

            // Evaluar el rendimiento del jugador
            String rendimiento = evaluador.evaluar(estadisticas);

            // Detectar si cambió el nivel de rendimiento
            boolean rendimientoCambio = !rendimiento.equals(ultimoRendimiento);

            // Recordar el rendimiento actual
            ultimoRendimiento = rendimiento;

            System.out.println("Rendimiento del jugador: " + rendimiento);

            // Seleccionar la estrategia mediante Java Reflection
            EstrategiaAdaptativa estrategia = selectorEstrategia.seleccionar(rendimiento);

            System.out.println("Multiplicador de velocidad antes de aplicar estrategia: "
                + jugador.getMultiplicadorVelocidad());

            // Restaurar la velocidad si el jugador ya no es EXPERTO
            if (!"EXPERTO".equals(rendimiento)) {
                jugador.setMultiplicadorVelocidad(1.0f);
            }

            // Evitar repetir la ayuda automática
            if ("NECESITA_AYUDA".equals(rendimiento)) {
                if (!ayudaAutomaticaUtilizada) {
                    estrategia.aplicar(jugador);
                    ayudaAutomaticaUtilizada = true;
                    efectos.texto("¡AYUDA: ESCUDO!", jugador.getX() + jugador.getAncho() / 2f,
                        jugador.getY() + jugador.getAlto() + 60f, Color.valueOf("7fb2ff"), 2f);
                }
            } else {
                estrategia.aplicar(jugador);
            }

            System.out.println("Estrategia seleccionada: " + estrategia.getNombre());
            System.out.println("Multiplicador de velocidad después de aplicar estrategia: "
                + jugador.getMultiplicadorVelocidad());

            // Registrar solamente cuando cambie el rendimiento
            if (rendimientoCambio) {
                String motivo;
                if (enemigosNuevos && vidasActuales >= vidasAnteriores) {
                    motivo = "El jugador ha derrotado "
                            + estadisticas.getEnemigosDerrotados()
                            + " enemigos durante la partida";
                } else {
                    motivo = "El jugador ha recibido "
                            + estadisticas.getDaniosRecibidos()
                            + " daños durante la partida";
                }

                registroDecisiones.registrar(rendimiento, estrategia.getNombre(), motivo);

                // Guardar las decisiones automáticamente en JSON
                registroDecisiones.guardarEnArchivo();

                // Guardar también la decisión en SQLite mediante JDBC
                ConexionBD.guardarDecision(rendimiento, estrategia.getNombre(), motivo);
            }
        }

        // Actualizar las vidas guardadas
        vidasAnteriores = vidasActuales;

        // Actualizar el contador de enemigos derrotados
        enemigosDerrotadosAnteriores = estadisticas.getEnemigosDerrotados();
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------
    private void dibujarTodo() {
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        Color cielo = escenario.getColorCielo();
        Gdx.gl.glClearColor(cielo.r, cielo.g, cielo.b, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // Cámara del mundo con temblor
        camara.position.set(camX + w / 2f + efectos.getTemblorX(), h / 2f + efectos.getTemblorY(), 0f);
        camara.update();
        shapeRenderer.setProjectionMatrix(camara.combined);
        batch.setProjectionMatrix(camara.combined);

        // 1) Escenario
        iniciarFormas();
        escenario.dibujar(shapeRenderer, w, h, camX, anchoMundo);
        dibujarIndicadorSalida(shapeRenderer, anchoMundo);
        shapeRenderer.end();

        // 2) Ítems
        batch.begin();
        for (Item item : items) {
            item.render(batch);
        }
        batch.end();

        // 3) Enemigos y sus proyectiles
        iniciarFormas();
        for (Enemigo e : enemigos) {
            e.dibujar(shapeRenderer);
        }
        shapeRenderer.end();

        // 4) Jugador
        batch.begin();
        batch.setColor(Color.WHITE);
        jugador.render(batch);
        batch.end();

        // 5) Ataques del jugador, proyectiles enemigos, partículas y ambiente
        iniciarFormas();
        dibujarEscudoJugador(shapeRenderer);
        dibujarAtaquesJugador(shapeRenderer);
        for (ProyectilEnemigo pe : combate.proyectiles) {
            pe.dibujar(shapeRenderer);
        }
        efectos.dibujarParticulas(shapeRenderer);
        escenario.dibujarCapaAmbiente(shapeRenderer, w, h, camX);
        shapeRenderer.end();

        batch.begin();
        efectos.dibujarTextos(batch);
        batch.end();
        dibujarFraseJefe();

        // 6) Interfaz (sin temblor)
        matrizHud.setToOrtho2D(0, 0, w, h);
        shapeRenderer.setProjectionMatrix(matrizHud);
        batch.setProjectionMatrix(matrizHud);
        dibujarHud(w, h);
        dibujarSuperposiciones(w, h);
    }

    /**
     * SpriteBatch.end() apaga la transparencia, así que hay que volver a
     * activarla antes de cada tanda de formas.
     */
    private void iniciarFormas() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
    }

    /** Burbuja azul alrededor del jugador mientras tiene el escudo. */
    private void dibujarEscudoJugador(ShapeRenderer sr) {
        if (!jugador.tieneEscudoActivo()) {
            return;
        }
        float cx = jugador.getX() + jugador.getAncho() / 2f;
        float cy = jugador.getY() + jugador.getAlto() / 2f;
        float r = jugador.getAlto() * 0.72f + MathUtils.sin(reloj * 4f) * 2f;
        sr.setColor(0.45f, 0.65f, 1f, 0.12f);
        sr.circle(cx, cy, r, 32);
        anillo(sr, cx, cy, r - 3f, r, 0f, 360f, 0.55f, 0.75f, 1f, 0.6f);
        // Hexágono que gira
        for (int i = 0; i < 6; i++) {
            float ang = reloj * 1.5f + i * MathUtils.PI2 / 6f;
            sr.setColor(0.8f, 0.9f, 1f, 0.7f);
            sr.rect(cx + MathUtils.cos(ang) * r - 2f, cy + MathUtils.sin(ang) * r - 2f, 4f, 4f);
        }
    }

    private void dibujarAtaquesJugador(ShapeRenderer sr) {
        // Espadazo del Guerrero: arco brillante
        if (golpeEspecialActivo) {
            float k = 1f - tiempoGolpeEspecial / duracionGolpeEspecial;
            boolean der = jugador.estaMirandoDerecha();
            float cx = jugador.getX() + jugador.getAncho() / 2f;
            float cy = jugador.getY() + jugador.getAlto() * 0.5f;
            float desde = 80f;
            float hasta = MathUtils.lerp(80f, -70f, Math.min(1f, k * 1.4f));
            float a0 = der ? hasta : 180f - desde;
            float a1 = der ? desde : 180f - hasta;
            float alpha = 1f - k * 0.6f;
            anillo(sr, cx, cy, 40f, 40f + alcanceGolpeEspecial, a0, a1, 1f, 0.95f, 0.7f, 0.35f * alpha);
            anillo(sr, cx, cy, 70f, 40f + alcanceGolpeEspecial, a0, a1, 1f, 1f, 1f, 0.75f * alpha);
            anillo(sr, cx, cy, 104f, 40f + alcanceGolpeEspecial + 4f, a0, a1, 1f, 0.85f, 0.3f, 0.9f * alpha);
        }

        // Ondas de espada: media luna dorada
        for (ProyectilMagico onda : ondasEspada) {
            boolean der = onda.vaHaciaDerecha();
            float cx = onda.getX() + (der ? -10f : 45f);
            float cy = onda.getY() + jugador.getAlto() / 2f - 20f;
            float a0 = der ? -70f : 110f;
            float a1 = der ? 70f : 250f;
            anillo(sr, cx, cy, 22f, 48f, a0, a1, 1f, 0.8f, 0.2f, 0.25f);
            anillo(sr, cx, cy, 30f, 44f, a0, a1, 1f, 0.85f, 0.3f, 0.85f);
            anillo(sr, cx, cy, 36f, 42f, a0, a1, 1f, 1f, 0.9f, 1f);
        }

        // Flechas: astil, punta y plumas, giradas según su dirección
        for (Flecha f : flechas) {
            float ang = MathUtils.atan2(f.getVelocidadY(), f.getVelocidadX()) * MathUtils.radiansToDegrees;
            float cx = f.getX() + f.getAncho() / 2f;
            float cy = f.getY() + f.getAlto() / 2f;
            float cos = MathUtils.cosDeg(ang);
            float sin = MathUtils.sinDeg(ang);
            sr.setColor(Color.valueOf("8b5a2b"));
            sr.rect(cx - 15f, cy - 1.5f, 15f, 1.5f, 30f, 3f, 1f, 1f, ang);
            float px = cx + cos * 15f;
            float py = cy + sin * 15f;
            sr.setColor(Color.valueOf("d9dde6"));
            sr.triangle(px + cos * 9f, py + sin * 9f, px - sin * 5f, py + cos * 5f, px + sin * 5f, py - cos * 5f);
            float bx = cx - cos * 15f;
            float by = cy - sin * 15f;
            sr.setColor(Color.valueOf("69f0ae"));
            sr.triangle(bx, by, bx - cos * 7f - sin * 5f, by - sin * 7f + cos * 5f, bx + cos * 4f, by + sin * 4f);
            sr.triangle(bx, by, bx - cos * 7f + sin * 5f, by - sin * 7f - cos * 5f, bx + cos * 4f, by + sin * 4f);
        }

        // Bolas mágicas del Mago
        for (ProyectilMagico p : proyectilesMagicos) {
            float cx = p.getX() + p.getAncho() / 2f;
            float cy = p.getY() + p.getAlto() / 2f;
            float pul = 1f + 0.15f * MathUtils.sin(reloj * 25f);
            sr.setColor(0.37f, 0.97f, 1f, 0.2f);
            sr.circle(cx, cy, 22f * pul, 20);
            sr.setColor(0.37f, 0.97f, 1f, 0.5f);
            sr.circle(cx, cy, 14f * pul, 18);
            sr.setColor(0.6f, 1f, 1f, 1f);
            sr.circle(cx, cy, 9f, 14);
            sr.setColor(1f, 1f, 1f, 1f);
            sr.circle(cx - 2f, cy + 2f, 4f, 10);
        }

        // Explosión mágica: anillo que se expande
        if (explosionMagicaActiva) {
            float k = 1f - tiempoExplosionMagica / duracionExplosionMagica;
            float cx = jugador.getX() + jugador.getAncho() / 2f;
            float cy = jugador.getY() + jugador.getAlto() / 2f;
            float r = MathUtils.lerp(25f, radioExplosionMagica, (float) Math.sqrt(k));
            sr.setColor(0.88f, 0.25f, 0.98f, 0.25f * (1f - k));
            sr.circle(cx, cy, r, 40);
            anillo(sr, cx, cy, r - 14f, r, 0f, 360f, 0.88f, 0.25f, 0.98f, 0.9f * (1f - k));
            anillo(sr, cx, cy, r * 0.6f - 6f, r * 0.6f, 0f, 360f, 1f, 0.85f, 1f, 0.8f * (1f - k));
        }

        // Teletransporte del Mago: dos anillos y partículas
        if (efectoTeletransporteActivo && personajeSeleccionado == 2) {
            float cx = jugador.getX() + jugador.getAncho() / 2f;
            float cy = jugador.getY() + jugador.getAlto() / 2f;
            float progreso = tiempoEfectoTeletransporte / duracionEfectoTeletransporte;
            float radio = 85f * progreso;
            anillo(sr, cx, cy, radio - 4f, radio, 0f, 360f, 0.6f, 0.3f, 0.9f, 0.9f);
            anillo(sr, cx, cy, radio * 0.65f - 4f, radio * 0.65f, 0f, 360f, 0.3f, 0.95f, 1f, 0.9f);
            sr.setColor(Color.YELLOW);
            for (int i = 0; i < 8; i++) {
                float ang = i * 45f;
                sr.rect(cx + MathUtils.cosDeg(ang) * radio - 3f, cy + MathUtils.sinDeg(ang) * radio - 3f, 6f, 6f);
            }
        }
    }

    /** Sector de anillo (arco con grosor) entre los ángulos a0 y a1 (grados). */
    private void anillo(ShapeRenderer sr, float cx, float cy, float rIn, float rOut,
                        float a0, float a1, float r, float g, float b, float a) {
        if (rIn < 0f) {
            rIn = 0f;
        }
        int pasos = Math.max(8, (int) (Math.abs(a1 - a0) / 8f));
        sr.setColor(r, g, b, a);
        for (int i = 0; i < pasos; i++) {
            float t0 = a0 + (a1 - a0) * i / pasos;
            float t1 = a0 + (a1 - a0) * (i + 1) / pasos;
            float c0 = MathUtils.cosDeg(t0), s0 = MathUtils.sinDeg(t0);
            float c1 = MathUtils.cosDeg(t1), s1 = MathUtils.sinDeg(t1);
            sr.triangle(cx + c0 * rIn, cy + s0 * rIn, cx + c0 * rOut, cy + s0 * rOut, cx + c1 * rOut, cy + s1 * rOut);
            sr.triangle(cx + c0 * rIn, cy + s0 * rIn, cx + c1 * rOut, cy + s1 * rOut, cx + c1 * rIn, cy + s1 * rIn);
        }
    }

    /** Flechas en el borde derecho que invitan a pasar al siguiente mapa. */
    private void dibujarIndicadorSalida(ShapeRenderer sr, float w) {
        if (escenario.esArenaJefe()) {
            return;
        }
        float base = escenario.getAlturaPiso() + 40f;
        boolean despejado = enemigosVivos() == 0;
        boolean haciaJefe = nivelActual == NIVEL_NOCHE;
        for (int i = 0; i < 3; i++) {
            float fase = (reloj * 2f + i * 0.33f) % 1f;
            float alpha = (despejado ? 0.9f : 0.5f) * (1f - Math.abs(fase - 0.5f) * 2f);
            float x = w - 70f + i * 18f;
            shapeRenderer.setColor(0.05f, 0.03f, 0.08f, alpha * 0.8f);
            sr.triangle(x - 3f, base - 5f, x - 3f, base + 41f, x + 19f, base + 18f);
            if (haciaJefe) {
                sr.setColor(1f, 0.3f, 0.3f, alpha);
            } else {
                sr.setColor(1f, 0.95f, 0.6f, alpha);
            }
            sr.triangle(x, base, x, base + 36f, x + 14f, base + 18f);
        }
    }

    // ------------------------------------------------------------------
    // HUD
    // ------------------------------------------------------------------
    private void dibujarHud(float w, float h) {
        // Viñeta suave en los bordes
        batch.begin();
        batch.setColor(1f, 1f, 1f, escenario.esArenaJefe() || nivelActual == NIVEL_NOCHE ? 0.9f : 0.5f);
        batch.draw(Recursos.vineta(), 0, 0, w, h);
        if (jefe != null && jefe.getFase() == 3) {
            // Fase final: los bordes de la pantalla laten en violeta
            float pulso = 0.5f + 0.5f * MathUtils.sin(reloj * 3f);
            batch.setColor(0.69f, 0.3f, 1f, 0.35f + 0.35f * pulso);
            batch.draw(Recursos.vineta(), 0, 0, w, h);
        }
        batch.setColor(Color.WHITE);
        batch.end();
        if (dialogo != null) {
            return;     // durante la conversación no se muestra la interfaz
        }

        float panelX = 16f;
        float panelY = h - 16f - 118f;
        float panelW = 360f;
        float panelH = 118f;

        // ---- Formas ----
        iniciarFormas();
        Recursos.panel(shapeRenderer, panelX, panelY, panelW, panelH, 4f, PANEL, PANEL_BORDE);
        // Marco del retrato
        Recursos.panel(shapeRenderer, panelX + 12f, panelY + 12f, 94f, 94f, 4f,
            new Color(0.18f, 0.16f, 0.26f, 1f), new Color(0.05f, 0.04f, 0.08f, 1f));

        // Barra de energía
        float porcentajeStamina = jugador.getStamina() / jugador.getStaminaMaxima();
        Color colorStamina = porcentajeStamina >= 0.5f ? Color.valueOf("4cd964")
            : porcentajeStamina >= 0.25f ? Color.valueOf("ffcc00") : Color.valueOf("ff3b30");
        Recursos.barra(shapeRenderer, panelX + 124f, panelY + 18f, 218f, 14f, porcentajeStamina,
            new Color(0.15f, 0.12f, 0.2f, 1f), colorStamina);

        // Habilidades (abajo a la izquierda)
        float slot = 64f;
        float sx = 20f;
        float sy = 20f;
        float[] progreso = {
            1f - cooldownGolpe / duracionCooldownGolpe,
            1f - cooldownAtaqueEspecial / duracionCooldownAtaqueEspecial,
            1f - cooldownEscudo / duracionCooldownEscudo
        };
        for (int i = 0; i < 3; i++) {
            float x = sx + i * (slot + 12f);
            boolean listo = progreso[i] >= 1f;
            Recursos.panel(shapeRenderer, x, sy, slot, slot, 4f, PANEL,
                listo ? PANEL_BORDE : new Color(0.4f, 0.38f, 0.5f, 0.9f));
            dibujarIconoHabilidad(shapeRenderer, i, x + slot / 2f, sy + slot / 2f + 4f, listo);
            if (!listo) {
                shapeRenderer.setColor(0f, 0f, 0f, 0.6f);
                float alto = (slot - 8f) * (1f - progreso[i]);
                shapeRenderer.rect(x + 4f, sy + 4f + (slot - 8f) - alto, slot - 8f, alto);
            }
        }

        // Ranuras de power-ups activos
        float px = panelX;
        float py = panelY - 52f;
        if (jugador.tieneBotasActivas()) {
            dibujarRanuraPowerUp(px, py, jugador.getTiempoBotasRestante() / 5f, DORADO);
            px += 54f;
        }
        if (jugador.tieneDobleSaltoActivo()) {
            dibujarRanuraPowerUp(px, py, jugador.getTiempoDobleSaltoRestante() / 10f, Color.valueOf("d38cff"));
            px += 54f;
        }
        if (jugador.tieneEscudoActivo()) {
            dibujarRanuraPowerUp(px, py, 1f, Color.valueOf("7fb2ff"));
        }

        // Panel del mapa (arriba a la derecha)
        float mapaW = 260f;
        float mapaH = 96f;
        Recursos.panel(shapeRenderer, w - mapaW - 16f, h - 16f - mapaH, mapaW, mapaH, 4f, PANEL, PANEL_BORDE);
        // Progreso del recorrido: 4 puntos
        for (int i = 0; i < 4; i++) {
            float cx = w - mapaW - 16f + 40f + i * 60f;
            float cy = h - 16f - 50f;
            if (i < 3) {
                shapeRenderer.setColor(i < nivelActual ? DORADO : new Color(0.35f, 0.32f, 0.45f, 1f));
                shapeRenderer.rect(cx, cy - 2f, 60f, 4f);
            }
            Color c = i < nivelActual ? DORADO : i == nivelActual ? Color.WHITE : new Color(0.35f, 0.32f, 0.45f, 1f);
            if (i == 3) {
                c = i == nivelActual ? Color.valueOf("ff4d6d") : new Color(0.5f, 0.15f, 0.2f, 1f);
            }
            shapeRenderer.setColor(0f, 0f, 0f, 1f);
            shapeRenderer.rect(cx - 9f, cy - 9f, 18f, 18f);
            shapeRenderer.setColor(c);
            shapeRenderer.rect(cx - 6f, cy - 6f, 12f, 12f);
        }

        // Marcador del jugador entre el mapa actual y el siguiente
        if (!escenario.esArenaJefe()) {
            float progresoMapa = MathUtils.clamp((jugador.getX() + jugador.getAncho() / 2f) / anchoMundo, 0f, 1f);
            float mx = w - mapaW - 16f + 40f + nivelActual * 60f + progresoMapa * 60f;
            float my = h - 16f - 50f + 12f;
            shapeRenderer.setColor(Color.WHITE);
            shapeRenderer.triangle(mx - 6f, my + 8f, mx + 6f, my + 8f, mx, my);
        }

        // Barra del jefe
        if (jefe != null && enemigos.contains(jefe) && !jefe.estaEntrando()) {
            float bw = Math.min(700f, w * 0.5f);
            float bx = (w - bw) / 2f;
            float by = 40f;
            Color colorVida = colorFase(jefe.getFase());
            Recursos.panel(shapeRenderer, bx - 16f, by - 14f, bw + 32f, 70f, 4f, PANEL,
                jefe.getFase() == 1 ? PANEL_BORDE : colorVida);
            if (jefe.rellenando()) {
                float brillo = 0.5f + 0.5f * MathUtils.sin(reloj * 20f);
                shapeRenderer.setColor(colorVida.r, colorVida.g, colorVida.b, 0.35f * brillo);
                shapeRenderer.rect(bx - 10f, by - 8f, bw + 20f, 34f);
            }
            Recursos.barra(shapeRenderer, bx, by, bw, 18f, jefe.getVida() / (float) jefe.getVidaMaxima(),
                new Color(0.2f, 0.05f, 0.08f, 1f), colorVida);
            // Tres rombos: fases completadas y la actual
            for (int f = 1; f <= 3; f++) {
                float rx = bx + bw - 3 * 22f + (f - 1) * 22f + 8f;
                float ry = by + 34f;
                shapeRenderer.setColor(0f, 0f, 0f, 1f);
                shapeRenderer.rect(rx - 7f, ry - 7f, 14f, 14f);
                shapeRenderer.setColor(f < jefe.getFase() ? new Color(0.3f, 0.3f, 0.35f, 1f)
                    : f == jefe.getFase() ? colorFase(f) : new Color(0.55f, 0.5f, 0.6f, 1f));
                shapeRenderer.rect(rx - 4f, ry - 4f, 8f, 8f);
            }
        }
        shapeRenderer.end();

        // ---- Texturas y texto ----
        batch.begin();
        // Retrato
        batch.setColor(Color.WHITE);
        batch.draw(jugador.getTexturaSelector(), panelX + 18f, panelY + 18f, 82f, 82f);

        String nombre = jugador instanceof Heroe heroe ? heroe.getNombreClase().toUpperCase() : "HÉROE";
        Recursos.texto(batch, nombre, panelX + 124f, panelY + panelH - 12f, 3f, DORADO);

        // Corazones
        float corazon = 30f;
        for (int i = 0; i < jugador.getVidasMaximas(); i++) {
            float latido = (i == jugador.getVidas() - 1 && jugador.getVidas() == 1)
                ? 1f + 0.12f * MathUtils.sin(reloj * 10f) : 1f;
            if (i < jugador.getVidas()) {
                batch.setColor(Color.WHITE);
            } else {
                batch.setColor(0.25f, 0.22f, 0.3f, 0.8f);
            }
            float t = corazon * latido;
            batch.draw(Recursos.iconoCorazon(), panelX + 124f + i * 38f - (t - corazon) / 2f,
                panelY + 44f - (t - corazon) / 2f, t, t * 0.78f);
        }
        batch.setColor(Color.WHITE);
        Recursos.texto(batch, "ENERGÍA", panelX + 124f, panelY + 44f, 1f, GRIS);

        // Íconos de power-ups activos
        px = panelX;
        if (jugador.tieneBotasActivas()) {
            batch.draw(Recursos.iconoBotas(), px + 7f, py + 11f, 32f, 32f);
            px += 54f;
        }
        if (jugador.tieneDobleSaltoActivo()) {
            batch.draw(Recursos.iconoPluma(), px + 7f, py + 11f, 32f, 32f);
            px += 54f;
        }
        if (jugador.tieneEscudoActivo()) {
            batch.draw(Recursos.iconoEscudo(), px + 7f, py + 11f, 32f, 32f);
        }

        // Teclas de las habilidades
        String[] teclas = {"CLIC IZQ", "CLIC DER", "Q"};
        float[] restante = {cooldownGolpe, cooldownAtaqueEspecial, cooldownEscudo};
        for (int i = 0; i < 3; i++) {
            float x = sx + i * (slot + 12f);
            Recursos.textoCentrado(batch, teclas[i], x + slot / 2f, sy + 16f, 1f, Color.WHITE);
            if (restante[i] > 0.05f && i == 2) {
                Recursos.textoCentrado(batch, String.valueOf((int) Math.ceil(restante[i])),
                    x + slot / 2f, sy + slot / 2f + 16f, 3f, Color.WHITE);
            }
        }

        // Nombre del mapa y enemigos restantes
        String titulo = escenario.esArenaJefe() ? escenario.getSubtitulo()
            : escenario.getSubtitulo() + " - " + NOMBRES_NIVEL[nivelActual];
        Recursos.textoCentrado(batch, titulo, w - mapaW / 2f - 16f, h - 28f, 2f, Color.WHITE);
        if (!escenario.esArenaJefe()) {
            int vivos = enemigosVivos();
            String cuenta = vivos == 0 ? "ZONA DESPEJADA" : "ENEMIGOS: " + vivos + "/" + enemigosEnNivel;
            Recursos.textoCentrado(batch, cuenta, w - mapaW / 2f - 16f, h - 16f - mapaH + 26f, 2f,
                vivos == 0 ? Color.valueOf("7dff6a") : GRIS);
        } else {
            Recursos.textoCentrado(batch, "¡SIN SALIDA!", w - mapaW / 2f - 16f, h - 16f - mapaH + 26f, 2f,
                Color.valueOf("ff6b7a"));
        }

        // Texto del indicador de salida
        boolean finalVisible = camX + w >= anchoMundo - 4f;
        if (!escenario.esArenaJefe() && finalVisible) {
            String salida = nivelActual == NIVEL_NOCHE ? "JEFE" : "SIGUIENTE";
            Recursos.textoDerecha(batch, salida, anchoMundo - camX - 14f, escenario.getAlturaPiso() + 112f, 2f,
                nivelActual == NIVEL_NOCHE ? Color.valueOf("ff6b7a") : Color.valueOf("fff3b0"));
        }

        // Nombre del jefe
        if (jefe != null && enemigos.contains(jefe) && !jefe.estaEntrando()) {
            String fase = "  -  FASE " + jefe.getFase();
            Recursos.textoCentrado(batch, jefe.getNombre() + fase, w / 2f, 40f + 46f, 2f,
                jefe.getFase() == 1 ? DORADO : colorFase(jefe.getFase()));
        }

        batch.end();
    }

    // ------------------------------------------------------------------
    // Tutorial: distinto para cada héroe
    // ------------------------------------------------------------------
    private static final String[][][] TUTORIAL = {
        {   // 1 - Guerrero
            {"CLIC IZQ", "ESPADAZO", "GOLPE FUERTE CUERPO A CUERPO (2 DE DAÑO). DESVÍA LAS BOLAS MÁGICAS."},
            {"CLIC DER", "ONDA DE ESPADA", "MEDIA LUNA QUE AVANZA Y HACE 2 DE DAÑO. RECARGA 2 SEG."},
            {"Q", "ESCUDO", "BLOQUEA EL SIGUIENTE GOLPE, INCLUSO UNA CAÍDA. RECARGA 10 SEG."},
            {"CONSEJO", "", "ACÉRCATE SIN MIEDO: ESPERA A QUE EL ENEMIGO LEVANTE EL ARMA Y GOLPEA PRIMERO."}
        },
        {   // 2 - Mago
            {"CLIC IZQ", "BOLA MÁGICA", "DISPARO A DISTANCIA EN LÍNEA RECTA (1 DE DAÑO)."},
            {"CLIC DER", "EXPLOSIÓN", "DAÑA TODO A TU ALREDEDOR (3 DE DAÑO) Y BORRA LAS BOLAS ENEMIGAS."},
            {"Q", "TELETRANSPORTE", "APARECES 120 PX ADELANTE. SIRVE PARA ESCAPAR Y CRUZAR HUECOS."},
            {"CONSEJO", "", "MANTÉN LA DISTANCIA. SI TE RODEAN, EXPLOTA Y TELETRANSPÓRTATE."}
        },
        {   // 3 - Arquero
            {"CLIC IZQ", "FLECHA", "DISPARO RÁPIDO DE LARGO ALCANCE (1 DE DAÑO)."},
            {"CLIC DER", "DISPARO TRIPLE", "TRES FLECHAS EN ABANICO: IDEAL CONTRA ENEMIGOS EN PLATAFORMAS."},
            {"Q", "DASH EVASIVO", "IMPULSO VELOZ HACIA DONDE MIRAS PARA ESQUIVAR ATAQUES."},
            {"CONSEJO", "", "DISPARA DESDE LEJOS Y USA EL DASH CUANDO UN ENEMIGO SE TE ACERQUE."}
        }
    };

    private static final String[][] CONTROLES = {
        {"A / D", "MOVER"}, {"ESPACIO", "SALTAR"}, {"SHIFT", "CORRER"},
        {"ESC", "PAUSA"}, {"N", "SONIDO"}, {"TAB", "VER AYUDA"},
        {"P", "PANTALLA COMPLETA"}
    };

    /** Panel de ayuda del héroe elegido: al empezar (hay que cerrarlo) o manteniendo TAB. */
    private void dibujarTutorial(float w, float h) {
        boolean tab = Gdx.input.isKeyPressed(Input.Keys.TAB);
        if (!tutorialAbierto && !tab) {
            return;
        }
        int heroe = MathUtils.clamp(personajeSeleccionado, 1, 3) - 1;
        Color colorHeroe = heroe == 0 ? DORADO : heroe == 1 ? Color.valueOf("b388ff") : Color.valueOf("69f0ae");
        String nombre = jugador instanceof Heroe hh ? hh.getNombreClase().toUpperCase() : "HÉROE";

        float pw = Math.min(980f, w - 60f);
        float ph = 556f;
        float px = (w - pw) / 2f;
        float py = (h - ph) / 2f;

        iniciarFormas();
        shapeRenderer.setColor(0f, 0f, 0f, 0.55f);
        shapeRenderer.rect(0, 0, w, h);
        Recursos.panel(shapeRenderer, px, py, pw, ph, 5f, new Color(0.06f, 0.05f, 0.11f, 0.96f), colorHeroe);
        // Retrato
        Recursos.panel(shapeRenderer, px + 26f, py + ph - 154f, 120f, 120f, 4f,
            new Color(0.18f, 0.16f, 0.26f, 1f), new Color(0.05f, 0.04f, 0.08f, 1f));
        // Filas de habilidades con su ícono
        for (int i = 0; i < 3; i++) {
            float fy = py + ph - 210f - i * 78f;
            Recursos.panel(shapeRenderer, px + 26f, fy - 6f, 64f, 64f, 4f, PANEL, colorHeroe);
            dibujarIconoHabilidad(shapeRenderer, i, px + 58f, fy + 30f, true);
        }
        // Separador
        shapeRenderer.setColor(colorHeroe.r, colorHeroe.g, colorHeroe.b, 0.5f);
        shapeRenderer.rect(px + 26f, py + 96f, pw - 52f, 3f);
        shapeRenderer.end();

        batch.begin();
        batch.setColor(Color.WHITE);
        batch.draw(jugador.getTexturaSelector(), px + 32f, py + ph - 148f, 108f, 108f);
        Recursos.texto(batch, "CÓMO JUGAR CON EL", px + 170f, py + ph - 40f, 2f, GRIS);
        Recursos.texto(batch, nombre, px + 170f, py + ph - 70f, 6f, colorHeroe);

        String[][] filas = TUTORIAL[heroe];
        for (int i = 0; i < 3; i++) {
            float fy = py + ph - 210f - i * 78f;
            Recursos.texto(batch, filas[i][0], px + 110f, fy + 52f, 2f, DORADO);
            Recursos.texto(batch, filas[i][1], px + 250f, fy + 52f, 3f, Color.WHITE);
            Recursos.texto(batch, filas[i][2], px + 110f, fy + 18f, 2f, GRIS);
        }
        Recursos.texto(batch, filas[3][0] + ":", px + 30f, py + 132f, 2f, colorHeroe);
        Recursos.texto(batch, filas[3][2], px + 150f, py + 132f, 2f, Color.WHITE);

        float colW = (pw - 60f) / 3f;
        for (int i = 0; i < CONTROLES.length; i++) {
            float cx = px + 30f + (i % 3) * colW;
            float cy = py + 76f - (i / 3) * 28f;
            Recursos.texto(batch, CONTROLES[i][0], cx, cy, 2f, DORADO);
            Recursos.texto(batch, CONTROLES[i][1], cx + 120f, cy, 2f, Color.WHITE);
        }
        if (tutorialAbierto) {
            float parpadeo = 0.5f + 0.5f * MathUtils.sin(reloj * 4f);
            Recursos.textoCentrado(batch, "ENTER O CLIC PARA EMPEZAR", w / 2f, py - 18f, 3f,
                new Color(1f, 1f, 1f, 0.5f + 0.5f * parpadeo));
        }
        batch.end();
    }

    private void dibujarRanuraPowerUp(float x, float y, float porcentaje, Color color) {
        Recursos.panel(shapeRenderer, x, y, 46f, 46f, 3f, PANEL, color);
        shapeRenderer.setColor(color);
        shapeRenderer.rect(x + 5f, y + 4f, 36f * Math.max(0f, Math.min(1f, porcentaje)), 4f);
    }

    /** Íconos dibujados con formas para cada habilidad de cada héroe. */
    private void dibujarIconoHabilidad(ShapeRenderer sr, int ranura, float cx, float cy, boolean listo) {
        float a = listo ? 1f : 0.6f;
        if (personajeSeleccionado == 1) {
            if (ranura == 0) {                // espada
                sr.setColor(0.85f, 0.88f, 0.95f, a);
                sr.rect(cx - 2.5f, cy - 6f, 2.5f, 6f, 5f, 26f, 1f, 1f, -45f);
                sr.setColor(1f, 0.83f, 0.3f, a);
                sr.rect(cx - 7f, cy - 6f, 7f, 1.5f, 14f, 3f, 1f, 1f, -45f);
            } else if (ranura == 1) {         // onda
                anillo(sr, cx - 8f, cy, 10f, 18f, -70f, 70f, 1f, 0.85f, 0.3f, a);
            } else {                          // escudo
                sr.setColor(0.35f, 0.55f, 1f, a);
                sr.rect(cx - 11f, cy - 4f, 22f, 16f);
                sr.triangle(cx - 11f, cy - 4f, cx + 11f, cy - 4f, cx, cy - 16f);
                sr.setColor(1f, 0.83f, 0.3f, a);
                sr.rect(cx - 2f, cy - 8f, 4f, 16f);
            }
        } else if (personajeSeleccionado == 2) {
            if (ranura == 0) {                // bola
                sr.setColor(0.37f, 0.97f, 1f, 0.4f * a);
                sr.circle(cx, cy, 14f, 16);
                sr.setColor(0.7f, 1f, 1f, a);
                sr.circle(cx, cy, 8f, 14);
            } else if (ranura == 1) {         // explosión
                for (int i = 0; i < 8; i++) {
                    float ang = i * 45f;
                    sr.setColor(0.88f, 0.25f, 0.98f, a);
                    sr.rect(cx - 2f, cy, 2f, 0f, 4f, 16f, 1f, 1f, ang);
                }
                sr.setColor(1f, 0.85f, 1f, a);
                sr.circle(cx, cy, 6f, 12);
            } else {                          // teletransporte
                anillo(sr, cx, cy, 10f, 14f, 0f, 360f, 0.7f, 0.5f, 1f, a);
                anillo(sr, cx, cy, 4f, 7f, 0f, 360f, 0.3f, 0.95f, 1f, a);
            }
        } else {
            if (ranura == 0 || ranura == 1) { // flecha / triple
                int n = ranura == 0 ? 1 : 3;
                for (int i = 0; i < n; i++) {
                    float off = (i - (n - 1) / 2f) * 9f;
                    sr.setColor(0.55f, 0.35f, 0.17f, a);
                    sr.rect(cx - 13f, cy + off - 1f, 20f, 2.5f);
                    sr.setColor(0.85f, 0.87f, 0.9f, a);
                    sr.triangle(cx + 7f, cy + off - 4f, cx + 7f, cy + off + 4.5f, cx + 14f, cy + off + 0.5f);
                    sr.setColor(0.41f, 0.94f, 0.68f, a);
                    sr.rect(cx - 15f, cy + off - 3f, 5f, 6f);
                }
            } else {                          // dash
                sr.setColor(0.41f, 0.94f, 0.68f, a);
                for (int i = 0; i < 3; i++) {
                    float x = cx - 14f + i * 10f;
                    sr.triangle(x, cy - 10f, x, cy + 10f, x + 9f, cy);
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Superposiciones: cartel de nivel, fundido, pausa, victoria
    // ------------------------------------------------------------------
    private void dibujarSuperposiciones(float w, float h) {
        iniciarFormas();
        efectos.dibujarDestello(shapeRenderer, w, h);

        float alphaBanner = 0f;
        if (tiempoBanner > 0f) {
            float total = escenario.esArenaJefe() ? 3.4f : 2.6f;
            float t = total - tiempoBanner;
            alphaBanner = Math.min(1f, Math.min(t / 0.35f, tiempoBanner / 0.5f));
            float franja = 120f * alphaBanner;
            Color medio = escenario.esArenaJefe() ? new Color(0.30f, 0.02f, 0.08f, 0.88f * alphaBanner)
                                                  : new Color(0.05f, 0.04f, 0.12f, 0.82f * alphaBanner);
            Color borde = new Color(medio.r, medio.g, medio.b, 0f);
            float yb = h * 0.62f - franja / 2f;
            shapeRenderer.rect(0, yb, w / 2f, franja, borde, medio, medio, borde);
            shapeRenderer.rect(w / 2f, yb, w / 2f, franja, medio, borde, borde, medio);
            Color linea = escenario.esArenaJefe() ? new Color(1f, 0.3f, 0.35f, alphaBanner)
                                                  : new Color(1f, 0.85f, 0.4f, alphaBanner);
            Color lineaFin = new Color(linea.r, linea.g, linea.b, 0f);
            shapeRenderer.rect(0, yb + franja - 4f, w / 2f, 4f, lineaFin, linea, linea, lineaFin);
            shapeRenderer.rect(w / 2f, yb + franja - 4f, w / 2f, 4f, linea, lineaFin, lineaFin, linea);
            shapeRenderer.rect(0, yb, w / 2f, 4f, lineaFin, linea, linea, lineaFin);
            shapeRenderer.rect(w / 2f, yb, w / 2f, 4f, linea, lineaFin, lineaFin, linea);
        }

        if (pausado || tiempoVictoria >= 0f) {
            float a = pausado ? 0.65f : Math.min(0.6f, tiempoVictoria * 0.4f);
            shapeRenderer.setColor(0f, 0f, 0f, a);
            shapeRenderer.rect(0, 0, w, h);
        }

        if (fundido > 0f) {
            shapeRenderer.setColor(0f, 0f, 0f, fundido);
            shapeRenderer.rect(0, 0, w, h);
        }
        shapeRenderer.end();

        batch.begin();
        if (alphaBanner > 0f) {
            String sub = escenario.getSubtitulo();
            String nombre = NOMBRES_NIVEL[nivelActual];
            Color c1 = escenario.esArenaJefe() ? new Color(1f, 0.4f, 0.45f, alphaBanner)
                                               : new Color(1f, 0.85f, 0.4f, alphaBanner);
            Recursos.textoCentrado(batch, sub, w / 2f, h * 0.62f + 44f, 2f, c1);
            Recursos.textoCentrado(batch, nombre, w / 2f, h * 0.62f + 18f, 5f, new Color(1f, 1f, 1f, alphaBanner));
        }
        if (pausado) {
            Recursos.textoCentrado(batch, "PAUSA", w / 2f, h * 0.62f, 7f, Color.WHITE);
            Recursos.textoCentrado(batch, "ESC  CONTINUAR", w / 2f, h * 0.62f - 90f, 3f, DORADO);
            Recursos.textoCentrado(batch, "M  MENÚ PRINCIPAL", w / 2f, h * 0.62f - 130f, 3f, GRIS);
        }
        if (tiempoVictoria >= 0f) {
            float a = Math.min(1f, tiempoVictoria);
            float escala = 8f + Math.max(0f, 1f - tiempoVictoria * 2f) * 4f;
            Recursos.textoCentrado(batch, "¡VICTORIA!", w / 2f, h * 0.6f + 40f, Math.round(escala),
                new Color(1f, 0.85f, 0.3f, a));
            Recursos.textoCentrado(batch, "EL REY SOMBRÍO HA CAÍDO", w / 2f, h * 0.6f - 50f, 3f,
                new Color(1f, 1f, 1f, a));
        }
        batch.end();
        dibujarAnuncioFase(w, h);
        dibujarTutorial(w, h);
        if (dialogo != null) {
            int heroe = MathUtils.clamp(personajeSeleccionado, 1, 3);
            Color colorHeroe = heroe == 1 ? DORADO : heroe == 2 ? Color.valueOf("b388ff") : Color.valueOf("69f0ae");
            String nombre = jugador instanceof Heroe hh ? hh.getNombreClase().toUpperCase() : "HÉROE";
            dialogo.dibujar(shapeRenderer, batch, w, h, jugador.getTexturaSelector(), nombre, colorHeroe);
        }
    }

    private static Color colorFase(int fase) {
        return fase == 1 ? Color.valueOf("c0392b") : fase == 2 ? Color.valueOf("ff2e4d") : Color.valueOf("b04dff");
    }

    /** Anuncio grande arriba de la pantalla: "FASE 2" / "FASE 3". */
    private void dibujarAnuncioFase(float w, float h) {
        if (anuncioFase == null || tiempoAnuncio <= 0f) {
            return;
        }
        float t = 3.2f - tiempoAnuncio;
        float alpha = Math.min(1f, Math.min(t / 0.25f, tiempoAnuncio / 0.6f));
        float escala = 9f + Math.max(0f, 1f - t * 3f) * 5f;
        Color c = colorFase(jefe != null ? jefe.getFase() : 2);
        iniciarFormas();
        Color medio = new Color(0.05f, 0.0f, 0.06f, 0.8f * alpha);
        Color borde = new Color(0.05f, 0.0f, 0.06f, 0f);
        float yb = h - 310f;
        shapeRenderer.rect(0, yb, w / 2f, 130f, borde, medio, medio, borde);
        shapeRenderer.rect(w / 2f, yb, w / 2f, 130f, medio, borde, borde, medio);
        shapeRenderer.setColor(c.r, c.g, c.b, alpha);
        shapeRenderer.rect(w * 0.2f, yb, w * 0.6f, 4f);
        shapeRenderer.rect(w * 0.2f, yb + 126f, w * 0.6f, 4f);
        shapeRenderer.end();
        batch.begin();
        Recursos.textoCentrado(batch, anuncioFase, w / 2f, yb + 112f, Math.round(escala),
            new Color(c.r, c.g, c.b, alpha));
        String sub = "FASE 2".equals(anuncioFase) ? "EL REY SOMBRÍO SE ENFURECE" : "¡FASE FINAL! LA OSCURIDAD TOTAL";
        Recursos.textoCentrado(batch, sub, w / 2f, yb + 30f, 2f, new Color(1f, 1f, 1f, alpha));
        batch.end();
    }

    /** Globo de texto sobre la cabeza del jefe (fase 2, invocación, derrota). */
    private void dibujarFraseJefe() {
        if (jefe == null || jefe.getFrase() == null) {
            return;
        }
        String frase = jefe.getFrase();
        float alpha = Math.min(1f, jefe.getTiempoFrase() * 3f);
        java.util.List<String> renglones = Dialogo.partirEnRenglones(frase, 340f, 2f);
        float anchoMax = 0f;
        for (String r : renglones) {
            anchoMax = Math.max(anchoMax, Recursos.medir(r, 2f));
        }
        float bw = anchoMax + 30f;
        float bh = renglones.size() * 22f + 20f;
        float bx = MathUtils.clamp(jefe.getX() + jefe.getAncho() / 2f - bw / 2f, camX + 10f,
            camX + Gdx.graphics.getWidth() - bw - 10f);
        float by = jefe.getY() + jefe.getAlto() + 40f;
        iniciarFormas();
        Recursos.panel(shapeRenderer, bx, by, bw, bh, 3f, new Color(0.95f, 0.92f, 0.88f, alpha),
            new Color(0.1f, 0.02f, 0.05f, alpha));
        float pico = jefe.getX() + jefe.getAncho() / 2f;
        shapeRenderer.setColor(0.95f, 0.92f, 0.88f, alpha);
        shapeRenderer.triangle(pico - 10f, by + 2f, pico + 10f, by + 2f, pico, by - 14f);
        shapeRenderer.end();
        batch.begin();
        float ty = by + bh - 12f;
        for (String r : renglones) {
            Recursos.textoCentrado(batch, r, bx + bw / 2f, ty, 2f, new Color(0.7f, 0.05f, 0.12f, alpha));
            ty -= 22f;
        }
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        camara.setToOrtho(false, width, height);
        matrizHud.setToOrtho2D(0, 0, width, height);
        combate.anchoPantalla = width;
        combate.altoPantalla = height;
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();

        if (jugador != null) {
            jugador.dispose();
        }
        for (Item item : items) {
            item.dispose();
        }
    }
}
