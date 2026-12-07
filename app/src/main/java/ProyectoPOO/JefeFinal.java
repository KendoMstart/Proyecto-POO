package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/**
 * Jefe final: el Rey Sombrío. Hereda de Enemigo pero tiene su propia
 * máquina de estados con cuatro ataques, siempre anunciados con una
 * preparación para que el jugador pueda esquivarlos:
 *
 *  - EMBESTIDA: carga con la espada por el suelo hasta chocar con la pared
 *    (súbete a una plataforma). Después queda aturdido: es el momento de atacar.
 *  - SALTO: cae sobre el jugador y lanza ondas de choque por el suelo (salta).
 *  - ORBES: abanico de bolas mágicas desde la punta de la espada.
 *  - PILARES: columnas de sombra que brotan del suelo en fila hacia el jugador.
 *  - RAYO: carga un rayo que barre la sala a la altura donde estás (cambia de altura).
 *  - SOMBRA: se desvanece, reaparece a tu espalda y lanza un tajo.
 *  - LLUVIA (solo fase 2): meteoros que caen del cielo; el suelo marca dónde.
 *  - INVOCACIÓN (solo fase 2): llama a dos siervos de sombra.
 *
 * Tiene TRES FASES, cada una con su propia barra de vida. Al vaciar la
 * barra hay un diálogo, se anuncia la nueva fase y la barra se vuelve a llenar:
 *  - Fase 1: 30 de vida.
 *  - Fase 2: 30 de vida, más rápido; añade lluvia de meteoros e invocación.
 *  - Fase 3: 75 de vida (2.5 veces más); añade tormenta de espadas, marea de
 *    sombras y orbes que persiguen, y cada 3 ataques invoca de 2 a 4 siervos.
 */
public class JefeFinal extends Enemigo {

    private enum Estado {
        ENTRADA, CAMINAR, PREP_EMBESTIDA, EMBESTIDA, ATURDIDO,
        PREP_SALTO, SALTO, PREP_ORBES, ORBES, PREP_LLUVIA, LLUVIA, RECUPERAR, RUGIDO,
        PREP_PILARES, PILARES, PREP_RAYO, RAYO, DESVANECER, OCULTO, APARECER, PREP_TAJO, TAJO, PREP_INVOCAR,
        CAMBIO_FASE, RELLENAR, PREP_TORMENTA, TORMENTA, PREP_MAREA, PREP_GUIADOS
    }

    /** Vida de cada fase (la tercera es 2.5 veces la de las otras). */
    public static final int[] VIDA_FASE = {30, 30, 75};

    private static final float U = 5f;
    private static final Color CAPA = Color.valueOf("7a1026");
    private static final Color CAPA_OSCURA = Color.valueOf("420816");
    private static final Color LAVA = Color.valueOf("ff6a2a");

    private final float anchoArena;
    private final float altoArena;

    private Estado estado = Estado.ENTRADA;
    private Estado ultimoAtaque = Estado.ORBES;
    private float tiempoEstado = 0f;
    private float duracionEstado = 0f;
    private int fase = 1;

    private float velocidadY = 0f;
    private float direccionCarga = 1f;
    private float saltoInicioX, saltoDestinoX;
    private int disparosHechos = 0;
    private int meteorosLanzados = 0;
    private boolean aterrizo = false;
    private float anguloEspada = -20f;
    private float agachar = 0f;
    private float ultimaExplosion = 0f;
    private boolean puedeEmpezar = false;   // espera a que termine el diálogo
    private int dialogoPendiente = 0;       // 2 o 3: hay que mostrar el diálogo de esa fase
    private int ataquesEnFase = 0;
    private int siervosPorInvocar = 2;
    private int rebotes = 0;
    private int espadasLanzadas = 0;

    // Nuevos ataques
    private float visibilidad = 1f;          // 0 = invisible (ataque de sombra)
    private float destinoSombra;
    private boolean tajoAplicado = false;
    private float rayoY0, rayoY1;            // franja de altura que barre el rayo
    private boolean rayoGolpeo = false;
    private int pilaresLanzados = 0;
    private final java.util.List<Enemigo> siervos = new java.util.ArrayList<>();
    private final float[] circulosInvocacion = new float[4];
    private static final int MAX_SIERVOS = 6;

    // Frase que dice durante la pelea (globo sobre la cabeza)
    private String frase = null;
    private float tiempoFrase = 0f;

    public JefeFinal(float x, float suelo, float anchoArena, float altoArena) {
        super(x, suelo, 26 * U, 35 * U, 0f, anchoArena, VIDA_FASE[0], PaletaEnemigo.jefe());
        this.anchoArena = anchoArena;
        this.altoArena = altoArena;
        this.y = suelo + altoArena;   // empieza fuera de la pantalla y cae
        this.mirandoDerecha = false;
    }

    public String getNombre() {
        return "REY SOMBRÍO";
    }

    public int getFase() {
        return fase;
    }

    public boolean estaEntrando() {
        return estado == Estado.ENTRADA;
    }

    /** 2 o 3 si el jefe espera el diálogo de cambio de fase; 0 si no. */
    public int getDialogoPendiente() {
        return dialogoPendiente;
    }

    /** Termina el diálogo de fase: la barra se vuelve a llenar y sigue la pelea. */
    public void empezarFase() {
        dialogoPendiente = 0;
        vidaMaxima = VIDA_FASE[fase - 1];
        vida = 0;
        cambiar(Estado.RELLENAR, 1.8f);
        Sonido.reproducir("jefe_rugido", 1f, false);
    }

    /** ¿La barra se está llenando? */
    public boolean rellenando() {
        return estado == Estado.RELLENAR;
    }

    /** Lo llama la pantalla cuando termina el diálogo. */
    public void empezarPelea() {
        puedeEmpezar = true;
    }

    /** Ya cayó al suelo de la arena (para empezar el diálogo). */
    public boolean haAterrizado() {
        return aterrizo;
    }

    public String getFrase() {
        return tiempoFrase > 0f ? frase : null;
    }

    public float getTiempoFrase() {
        return tiempoFrase;
    }

    private void decir(String texto, float duracion) {
        frase = texto;
        tiempoFrase = duracion;
    }

    // ------------------------------------------------------------------
    // Inteligencia
    // ------------------------------------------------------------------
    @Override
    protected void actualizarIA(float delta, Personaje p, Combate c) {
        tiempoEstado += delta;
        tiempoFrase = Math.max(0f, tiempoFrase - delta);
        float dx = distanciaX(p);
        float objetivoEspada = -20f;
        float objetivoAgachar = 0f;
        float objetivoVisibilidad = 1f;

        // Humo de sombra que sale de la armadura todo el tiempo
        if (aterrizo && visibilidad > 0.3f && MathUtils.randomBoolean(fase == 1 ? 0.35f : 0.7f)) {
            Color humo = fase == 1 ? Color.valueOf("3a2350") : Color.valueOf("5a1a2a");
            c.efectos.particula(x + MathUtils.random(ancho * 0.2f, ancho * 0.8f), y + MathUtils.random(alto * 0.3f, alto * 0.8f),
                MathUtils.random(-20f, 20f), MathUtils.random(40f, 90f), MathUtils.random(0.6f, 1.1f),
                MathUtils.random(6f, 11f), humo, 0f, false);
        }
        if (fase >= 2 && MathUtils.randomBoolean(0.4f)) {   // chispas de la corona en llamas
            c.efectos.particula(centroX() + MathUtils.random(-14f, 14f), y + alto + 4f,
                MathUtils.random(-15f, 15f), MathUtils.random(60f, 120f), 0.4f, 4f, LAVA, 0f, true);
        }
        siervos.removeIf(Enemigo::debeEliminarse);

        switch (estado) {
            case ENTRADA:
                if (!aterrizo) {
                    velocidadY -= 1500f * delta;
                    y += velocidadY * delta;
                    if (y <= suelo) {
                        y = suelo;
                        aterrizo = true;
                        tiempoEstado = 0f;
                        c.efectos.temblar(14f, 0.5f);
                        c.efectos.polvo(centroX(), suelo, 30, Color.valueOf("6a5a7a"));
                        c.efectos.estallido(centroX(), suelo + 10, 30, LAVA, 380f, 7f);
                        Sonido.reproducir("impacto", 1f, false);
                    }
                    objetivoEspada = 150f;
                } else {
                    objetivoAgachar = tiempoEstado < 0.3f ? 1f : 0f;
                    if (tiempoEstado > 1.4f && puedeEmpezar) {
                        cambiar(Estado.CAMINAR, MathUtils.random(0.6f, 1.0f));
                    }
                }
                mirandoDerecha = dx > 0f;
                break;

            case CAMINAR: {
                mirandoDerecha = dx > 0f;
                float vel = fase == 1 ? 80f : 120f;
                if (Math.abs(dx) > 90f) {
                    x += Math.signum(dx) * vel * delta;
                }
                if (tiempoEstado >= duracionEstado) {
                    elegirAtaque(dx);
                }
                break;
            }

            case PREP_EMBESTIDA:
                mirandoDerecha = dx > 0f;
                direccionCarga = mirandoDerecha ? 1f : -1f;
                objetivoEspada = -85f;
                objetivoAgachar = 0.8f;
                x += MathUtils.sin(tiempoEstado * 70f) * 1.2f;
                if (MathUtils.randomBoolean(0.3f)) {
                    c.efectos.polvo(centroX() - direccionCarga * 30f, suelo, 1, Color.valueOf("6a5a7a"));
                }
                if (tiempoEstado >= duracionEstado) {
                    rebotes = 0;
                    cambiar(Estado.EMBESTIDA, 99f);
                    Sonido.reproducir("embestida", 1f, false);
                }
                break;

            case EMBESTIDA: {
                objetivoEspada = -92f;
                objetivoAgachar = 0.5f;
                x += direccionCarga * (fase == 1 ? 720f : 880f) * delta;
                if (MathUtils.randomBoolean(0.7f)) {
                    c.efectos.polvo(centroX() - direccionCarga * 40f, suelo, 1, Color.valueOf("6a5a7a"));
                }
                boolean choco = (direccionCarga < 0 && x <= 6f) || (direccionCarga > 0 && x + ancho >= anchoArena - 6f);
                if (choco && fase == 3 && rebotes == 0) {
                    // En la fase 3 rebota una vez y vuelve a cargar
                    rebotes = 1;
                    direccionCarga = -direccionCarga;
                    mirandoDerecha = direccionCarga > 0;
                    c.efectos.temblar(8f, 0.3f);
                    Sonido.reproducir("impacto", 0.8f, false);
                    choco = false;
                }
                if (choco) {
                    c.efectos.temblar(12f, 0.4f);
                    c.efectos.estallido(direccionCarga > 0 ? anchoArena - 10f : 10f, suelo + 60f, 30,
                        Color.valueOf("b8a0d0"), 380f, 7f);
                    cambiar(Estado.ATURDIDO, fase == 1 ? 1.4f : 1.0f);
                    Sonido.reproducir("impacto", 1f, false);
                }
                break;
            }

            case ATURDIDO:
                objetivoEspada = 60f;
                objetivoAgachar = 0.6f;
                if (tiempoEstado >= duracionEstado) {
                    cambiar(Estado.RECUPERAR, 0.3f);
                }
                break;

            case PREP_SALTO:
                mirandoDerecha = dx > 0f;
                objetivoAgachar = 1f;
                objetivoEspada = 130f;
                if (tiempoEstado >= duracionEstado) {
                    saltoInicioX = x;
                    float objetivo = p.getX() + p.getAncho() / 2f - ancho / 2f;
                    saltoDestinoX = MathUtils.clamp(objetivo, 0f, anchoArena - ancho);
                    cambiar(Estado.SALTO, fase == 1 ? 0.95f : 0.8f);
                    Sonido.reproducir("salto", 1f, false);
                }
                break;

            case SALTO: {
                float k = Math.min(1f, tiempoEstado / duracionEstado);
                x = MathUtils.lerp(saltoInicioX, saltoDestinoX, k);
                y = suelo + 4f * 330f * k * (1f - k);
                objetivoEspada = k < 0.7f ? 160f : -60f;
                if (k >= 1f) {
                    y = suelo;
                    aterrizar(c);
                    cambiar(Estado.RECUPERAR, 0.75f);
                }
                break;
            }

            case PREP_ORBES:
                mirandoDerecha = dx > 0f;
                objetivoEspada = 5f;
                if (MathUtils.randomBoolean(0.6f)) {
                    float ang = MathUtils.random(MathUtils.PI2);
                    c.efectos.particula(puntaX() + MathUtils.cos(ang) * 50f, puntaY() + MathUtils.sin(ang) * 50f,
                        -MathUtils.cos(ang) * 150f, -MathUtils.sin(ang) * 150f, 0.33f, 5f, paleta.magia, 0f, true);
                }
                if (tiempoEstado >= duracionEstado) {
                    disparosHechos = 0;
                    cambiar(Estado.ORBES, 0f);
                }
                if (tiempoEstado < 0.02f) {
                    Sonido.reproducir("carga_magica", 0.6f, false);
                }
                break;

            case ORBES: {
                mirandoDerecha = dx > 0f;
                objetivoEspada = -40f;
                int rafagas = fase == 1 ? 1 : 2;
                if (disparosHechos < rafagas && tiempoEstado >= disparosHechos * 0.45f) {
                    abanico(p, c, fase == 1 ? 5 : 7);
                    disparosHechos++;
                }
                if (disparosHechos >= rafagas && tiempoEstado > rafagas * 0.45f) {
                    cambiar(Estado.RECUPERAR, 0.6f);
                }
                break;
            }

            case PREP_LLUVIA:
                objetivoEspada = 0f;
                if (tiempoEstado < 0.05f) {
                    c.efectos.destellar(LAVA, 0.3f);
                    Sonido.reproducir("carga_magica", 0.8f, false);
                }
                if (MathUtils.randomBoolean(0.8f)) {
                    c.efectos.particula(puntaX() + MathUtils.random(-6f, 6f), puntaY(),
                        MathUtils.random(-40f, 40f), MathUtils.random(250f, 450f), 0.6f, 6f, LAVA, 0f, true);
                }
                if (tiempoEstado >= duracionEstado) {
                    meteorosLanzados = 0;
                    cambiar(Estado.LLUVIA, 1.4f);
                }
                break;

            case LLUVIA:
                objetivoEspada = 0f;
                if (meteorosLanzados < 8 && tiempoEstado >= meteorosLanzados * 0.17f) {
                    float mx = meteorosLanzados == 0
                        ? p.getX() + p.getAncho() / 2f
                        : MathUtils.random(40f, anchoArena - 40f);
                    c.proyectiles.add(new ProyectilEnemigo(ProyectilEnemigo.Tipo.METEORO,
                        mx, altoArena + 60f, MathUtils.random(-30f, 30f), -120f, 17f, LAVA, suelo));
                    meteorosLanzados++;
                }
                if (tiempoEstado >= duracionEstado) {
                    cambiar(Estado.RECUPERAR, 0.8f);
                }
                break;

            case PREP_PILARES:
                mirandoDerecha = dx > 0f;
                objetivoEspada = 150f;
                objetivoAgachar = 0.4f;
                if (tiempoEstado >= duracionEstado) {
                    // Clava la espada: una fila de pilares avanza hacia el jugador
                    float dir = mirandoDerecha ? 1f : -1f;
                    int cantidad = fase == 1 ? 6 : 8;
                    for (int i = 0; i < cantidad; i++) {
                        float px = centroX() + dir * (110f + i * 95f);
                        if (px > 20f && px < anchoArena - 20f) {
                            c.proyectiles.add(ProyectilEnemigo.pilar(px, suelo, i * 0.12f, paleta.magia));
                        }
                    }
                    if (fase >= 2) {   // y tres más justo donde está el jugador
                        float jx = p.getX() + p.getAncho() / 2f;
                        for (int i = -1; i <= 1; i++) {
                            c.proyectiles.add(ProyectilEnemigo.pilar(jx + i * 70f, suelo, 0.5f + Math.abs(i) * 0.1f, paleta.magia));
                        }
                    }
                    c.efectos.temblar(8f, 0.3f);
                    c.efectos.polvo(mundoX(22f * U), suelo, 14, Color.valueOf("6a5a7a"));
                    Sonido.reproducir("impacto", 0.8f, false);
                    cambiar(Estado.PILARES, 1.2f);
                }
                break;

            case PILARES:
                objetivoEspada = -150f;
                objetivoAgachar = 0.6f;
                if (tiempoEstado >= duracionEstado) {
                    cambiar(Estado.RECUPERAR, 0.6f);
                }
                break;

            case PREP_RAYO: {
                mirandoDerecha = dx > 0f;
                objetivoEspada = -88f;
                if (tiempoEstado < 0.02f) {
                    // Apunta a la altura donde está el jugador: hay que cambiar de nivel para esquivarlo
                    float alturaJugador = p.getY() - suelo;
                    float base;
                    if (alturaJugador < 60f) {
                        base = 8f;
                    } else if (alturaJugador < 180f) {
                        base = 125f;
                    } else if (alturaJugador < 300f) {
                        base = 235f;
                    } else {
                        base = 345f;
                    }
                    rayoY0 = suelo + base;
                    rayoY1 = rayoY0 + 50f;
                    Sonido.reproducir("carga_magica", 1f, false);
                }
                if (MathUtils.randomBoolean(0.8f)) {
                    float ang = MathUtils.random(MathUtils.PI2);
                    c.efectos.particula(puntaX() + MathUtils.cos(ang) * 60f, puntaY() + MathUtils.sin(ang) * 60f,
                        -MathUtils.cos(ang) * 200f, -MathUtils.sin(ang) * 200f, 0.3f, 5f, paleta.ojos, 0f, true);
                }
                if (tiempoEstado >= duracionEstado) {
                    rayoGolpeo = false;
                    cambiar(Estado.RAYO, 0.6f);
                    c.efectos.temblar(9f, 0.6f);
                    c.efectos.destellar(paleta.ojos, 0.25f);
                    Sonido.reproducir("explosion", 1f, false);
                    Sonido.reproducir("onda", 1f, false);
                }
                break;
            }

            case RAYO:
                objetivoEspada = -88f;
                if (!rayoGolpeo && p.getY() < rayoY1 && p.getY() + p.getAlto() > rayoY0) {
                    rayoGolpeo = c.herirJugador(p, centroX(), 380f);
                }
                if (MathUtils.randomBoolean(0.9f)) {
                    c.efectos.particula(MathUtils.random(anchoArena), MathUtils.random(rayoY0, rayoY1),
                        MathUtils.random(-200f, 200f), MathUtils.random(-40f, 40f), 0.3f, 5f, Color.WHITE, 0f, true);
                }
                if (tiempoEstado >= duracionEstado) {
                    cambiar(Estado.RECUPERAR, 0.6f);
                }
                break;

            case DESVANECER:
                objetivoVisibilidad = 0f;
                objetivoEspada = 40f;
                if (MathUtils.randomBoolean(0.9f)) {
                    c.efectos.particula(x + MathUtils.random(ancho), y + MathUtils.random(alto),
                        MathUtils.random(-30f, 30f), MathUtils.random(30f, 120f), 0.6f, 9f, Color.valueOf("2a1a3a"), 0f, false);
                }
                if (tiempoEstado >= duracionEstado) {
                    // Aparecerá a la espalda del jugador
                    float lado = p.estaMirandoDerecha() ? -1f : 1f;
                    float destino = p.getX() + p.getAncho() / 2f + lado * 150f - ancho / 2f;
                    if (destino < 0f || destino > anchoArena - ancho) {
                        destino = p.getX() + p.getAncho() / 2f - lado * 150f - ancho / 2f;
                    }
                    destinoSombra = MathUtils.clamp(destino, 0f, anchoArena - ancho);
                    cambiar(Estado.OCULTO, fase == 1 ? 0.6f : 0.4f);
                }
                break;

            case OCULTO:
                objetivoVisibilidad = 0f;
                if (tiempoEstado >= duracionEstado) {
                    x = destinoSombra;
                    y = suelo;
                    mirandoDerecha = dx > 0f || (p.getX() > x);
                    mirandoDerecha = p.getX() + p.getAncho() / 2f > x + ancho / 2f;
                    c.efectos.estallido(centroX(), y + alto / 2f, 26, Color.valueOf("4a2a6a"), 300f, 8f);
                    Sonido.reproducir("teletransporte", 1f, false);
                    cambiar(Estado.APARECER, 0.2f);
                }
                break;

            case APARECER:
                objetivoVisibilidad = 1f;
                objetivoEspada = 130f;
                if (tiempoEstado >= duracionEstado) {
                    cambiar(Estado.PREP_TAJO, fase == 1 ? 0.38f : 0.28f);
                }
                break;

            case PREP_TAJO:
                objetivoEspada = 140f;
                objetivoAgachar = 0.3f;
                if (tiempoEstado >= duracionEstado) {
                    tajoAplicado = false;
                    cambiar(Estado.TAJO, 0.22f);
                    Sonido.reproducir("espadazo", 1f, false);
                    Sonido.reproducir("embestida", 0.6f, false);
                }
                break;

            case TAJO: {
                objetivoEspada = -110f;
                if (!tajoAplicado) {
                    float hx = mirandoDerecha ? x + ancho * 0.5f : x + ancho * 0.5f - 190f;
                    boolean toca = p.getX() < hx + 190f && p.getX() + p.getAncho() > hx
                        && p.getY() < y + alto * 0.7f && p.getY() + p.getAlto() > y;
                    if (toca) {
                        tajoAplicado = c.herirJugador(p, centroX(), 520f);
                    }
                }
                if (tiempoEstado >= duracionEstado) {
                    cambiar(Estado.RECUPERAR, 0.75f);
                }
                break;
            }

            case PREP_INVOCAR:
                objetivoEspada = 0f;
                if (tiempoEstado < 0.02f) {
                    for (int i = 0; i < circulosInvocacion.length; i++) {
                        circulosInvocacion[i] = anchoArena * (0.12f + 0.76f * i / (circulosInvocacion.length - 1f));
                    }
                    decir("¡LEVÁNTENSE, MIS SIERVOS!", 2f);
                    Sonido.reproducir("carga_magica", 1f, false);
                }
                for (int i = 0; i < circulosInvocacion.length; i++) {
                    if (!circuloActivo(i)) {
                        continue;
                    }
                    float cx = circulosInvocacion[i];
                    if (MathUtils.randomBoolean(0.5f)) {
                        c.efectos.particula(cx + MathUtils.random(-40f, 40f), suelo, 0f, MathUtils.random(60f, 160f),
                            0.6f, 5f, paleta.magia, 0f, true);
                    }
                }
                if (tiempoEstado >= duracionEstado) {
                    int creados = 0;
                    for (int i = 0; i < circulosInvocacion.length && creados < siervosPorInvocar; i++) {
                        if (!circuloActivo(i) || siervos.size() >= MAX_SIERVOS) {
                            continue;
                        }
                        float cx = circulosInvocacion[i];
                        Enemigo s = (fase == 3 && creados % 2 == 1)
                            ? new EnemigoDistancia(cx - 20f, suelo, 20f, anchoArena - 20f, PaletaEnemigo.sombra())
                            : new EnemigoCuerpoACuerpo(cx - 22f, suelo, 20f, anchoArena - 20f, PaletaEnemigo.sombra());
                        siervos.add(s);
                        c.enemigosNuevos.add(s);
                        c.efectos.estallido(cx, suelo + 30f, 24, paleta.magia, 260f, 7f);
                        creados++;
                    }
                    Sonido.reproducir("portal", 1f, false);
                    cambiar(Estado.RECUPERAR, 0.6f);
                }
                break;

            case CAMBIO_FASE:
                // De rodillas, esperando a que termine el diálogo
                objetivoAgachar = 1f;
                objetivoEspada = -160f;
                if (MathUtils.randomBoolean(0.8f)) {
                    c.efectos.chispas(centroX() + MathUtils.random(-40f, 40f), y + MathUtils.random(alto),
                        1, paleta.magia, 120f);
                }
                break;

            case RELLENAR: {
                objetivoEspada = 170f;
                float k = Math.min(1f, tiempoEstado / duracionEstado);
                vida = Math.max(1, Math.round(vidaMaxima * k));
                if (MathUtils.randomBoolean(0.9f)) {
                    float ang = MathUtils.random(MathUtils.PI2);
                    c.efectos.particula(centroX() + MathUtils.cos(ang) * 160f, y + alto / 2f + MathUtils.sin(ang) * 160f,
                        -MathUtils.cos(ang) * 260f, -MathUtils.sin(ang) * 260f, 0.6f, 6f,
                        fase == 3 ? Color.valueOf("b04dff") : paleta.ojos, 0f, true);
                }
                if (k >= 1f) {
                    vida = vidaMaxima;
                    c.efectos.temblar(10f, 0.4f);
                    cambiar(Estado.CAMINAR, 0.4f);
                }
                break;
            }

            case PREP_TORMENTA:
                objetivoEspada = 0f;
                if (tiempoEstado < 0.02f) {
                    decir("¡QUE LLUEVAN ESPADAS!", 1.6f);
                    Sonido.reproducir("carga_magica", 1f, false);
                }
                if (tiempoEstado >= duracionEstado) {
                    espadasLanzadas = 0;
                    cambiar(Estado.TORMENTA, 2.2f);
                }
                break;

            case TORMENTA: {
                objetivoEspada = 0f;
                // Oleadas que cubren la sala dejando siempre un hueco libre
                int oleada = (int) (tiempoEstado / 0.7f);
                if (oleada < 3 && espadasLanzadas <= oleada) {
                    espadasLanzadas = oleada + 1;
                    float hueco = MathUtils.random(0.15f, 0.85f) * anchoArena;
                    for (float sx = 30f; sx < anchoArena - 20f; sx += 85f) {
                        if (Math.abs(sx - hueco) > 110f) {
                            c.proyectiles.add(ProyectilEnemigo.espada(sx, altoArena, suelo,
                                MathUtils.random(0f, 0.15f), Color.valueOf("b04dff")));
                        }
                    }
                    Sonido.reproducir("teletransporte", 0.6f, true);
                }
                if (tiempoEstado >= duracionEstado) {
                    cambiar(Estado.RECUPERAR, 0.5f);
                }
                break;
            }

            case PREP_MAREA:
                objetivoEspada = 150f;
                objetivoAgachar = 0.5f;
                if (tiempoEstado < 0.02f) {
                    decir("¡AHÓGATE EN LA OSCURIDAD!", 1.6f);
                }
                if (MathUtils.randomBoolean(0.6f)) {
                    c.efectos.polvo(MathUtils.random(anchoArena), suelo, 1, Color.valueOf("3a1a4a"));
                }
                if (tiempoEstado >= duracionEstado) {
                    // Una marea alta que cruza toda la sala: hay que estar en una plataforma
                    float desde = mirandoDerecha ? -60f : anchoArena + 60f;
                    float vel = mirandoDerecha ? 360f : -360f;
                    for (int i = 0; i < 4; i++) {
                        float off = (mirandoDerecha ? -1f : 1f) * i * 55f;
                        c.proyectiles.add(new ProyectilEnemigo(ProyectilEnemigo.Tipo.ONDA,
                            desde + off, suelo, vel, 0f, 68f, Color.valueOf("6a2a9a"), suelo));
                    }
                    c.efectos.temblar(10f, 1.2f);
                    Sonido.reproducir("embestida", 1f, false);
                    Sonido.reproducir("onda", 1f, false);
                    cambiar(Estado.RECUPERAR, 1.4f);
                }
                break;

            case PREP_GUIADOS:
                mirandoDerecha = dx > 0f;
                objetivoEspada = 5f;
                if (tiempoEstado >= duracionEstado) {
                    for (int i = 0; i < 3; i++) {
                        float ang = MathUtils.PI / 2f + (i - 1) * 0.6f;
                        c.proyectiles.add(new ProyectilEnemigo(ProyectilEnemigo.Tipo.ORBE, puntaX(), puntaY(),
                            MathUtils.cos(ang) * 230f, MathUtils.sin(ang) * 230f, 12f,
                            Color.valueOf("b04dff"), 0f).guiado(2.6f));
                    }
                    c.efectos.chispas(puntaX(), puntaY(), 20, Color.valueOf("b04dff"), 300f);
                    Sonido.reproducir("enemigo_disparo", 1f, false);
                    cambiar(Estado.RECUPERAR, 0.8f);
                }
                break;

            case RECUPERAR:
                if (tiempoEstado >= duracionEstado) {
                    cambiar(Estado.CAMINAR, fase == 1 ? MathUtils.random(0.9f, 1.5f) : MathUtils.random(0.5f, 0.9f));
                }
                break;

            case RUGIDO:
                objetivoEspada = 170f;
                objetivoAgachar = tiempoEstado < 0.25f ? 1f : 0f;
                if (MathUtils.randomBoolean(0.7f)) {
                    c.efectos.chispas(centroX(), y + alto * 0.6f, 2, paleta.ojos, 420f);
                }
                if (tiempoEstado >= duracionEstado) {
                    cambiar(Estado.CAMINAR, 0.4f);
                }
                break;
        }

        // Daño por contacto (excepto aturdido o entrando)
        boolean daniaContacto = estado != Estado.ATURDIDO && estado != Estado.RUGIDO
            && estado != Estado.CAMBIO_FASE && estado != Estado.RELLENAR
            && estado != Estado.DESVANECER && estado != Estado.OCULTO && estado != Estado.APARECER
            && (estado != Estado.ENTRADA || !aterrizo);
        if (daniaContacto && tocaJugador(p)) {
            float fuerza = estado == Estado.EMBESTIDA ? 650f : 420f;
            c.herirJugador(p, centroX(), fuerza);
        }

        // Suavizar la pose
        anguloEspada += (objetivoEspada - anguloEspada) * Math.min(1f, delta * 12f);
        agachar += (objetivoAgachar - agachar) * Math.min(1f, delta * 12f);
        visibilidad += (objetivoVisibilidad - visibilidad) * Math.min(1f, delta * 10f);
    }

    private boolean tocaJugador(Personaje p) {
        float mx = ancho * 0.2f;
        return p.getX() < x + ancho - mx && p.getX() + p.getAncho() > x + mx
            && p.getY() < y + alto * 0.65f && p.getY() + p.getAlto() > y;
    }

    private void elegirAtaque(float dx) {
        ataquesEnFase++;
        // Fase 3: después de cada 3 ataques invoca de 2 a 4 siervos
        if (fase == 3 && ataquesEnFase % 4 == 0 && siervos.size() < MAX_SIERVOS) {
            siervosPorInvocar = MathUtils.random(2, 4);
            ultimoAtaque = Estado.PREP_INVOCAR;
            cambiar(Estado.PREP_INVOCAR, 1.0f);
            return;
        }
        siervosPorInvocar = 2;
        if (fase == 3) {
            Estado[] fase3 = {Estado.PREP_EMBESTIDA, Estado.PREP_SALTO, Estado.PREP_ORBES, Estado.PREP_LLUVIA,
                Estado.PREP_PILARES, Estado.PREP_RAYO, Estado.DESVANECER,
                Estado.PREP_TORMENTA, Estado.PREP_MAREA, Estado.PREP_GUIADOS,
                Estado.PREP_TORMENTA, Estado.PREP_MAREA, Estado.PREP_GUIADOS};
            Estado e;
            do {
                e = fase3[MathUtils.random(fase3.length - 1)];
            } while (e == ultimoAtaque);
            ultimoAtaque = e;
            iniciarAtaque(e, 0.62f);
            return;
        }
        Estado[] opciones = fase == 1
            ? new Estado[] {Estado.PREP_EMBESTIDA, Estado.PREP_SALTO, Estado.PREP_ORBES,
                            Estado.PREP_PILARES, Estado.PREP_RAYO, Estado.DESVANECER}
            : new Estado[] {Estado.PREP_EMBESTIDA, Estado.PREP_SALTO, Estado.PREP_ORBES, Estado.PREP_LLUVIA,
                            Estado.PREP_PILARES, Estado.PREP_RAYO, Estado.DESVANECER, Estado.PREP_INVOCAR};
        Estado elegido;
        do {
            elegido = opciones[MathUtils.random(opciones.length - 1)];
        } while (elegido == ultimoAtaque || (elegido == Estado.PREP_INVOCAR && siervos.size() >= 2));
        ultimoAtaque = elegido;

        iniciarAtaque(elegido, fase == 1 ? 1f : 0.72f);
    }

    private void iniciarAtaque(Estado elegido, float rapidez) {
        switch (elegido) {
            case PREP_EMBESTIDA: cambiar(elegido, 0.85f * rapidez); break;
            case PREP_SALTO:     cambiar(elegido, 0.55f * rapidez); break;
            case PREP_ORBES:     cambiar(elegido, 0.75f * rapidez); break;
            case PREP_PILARES:   cambiar(elegido, 0.6f * rapidez); break;
            case PREP_RAYO:      cambiar(elegido, fase == 1 ? 1.15f : 0.9f); break;
            case DESVANECER:     cambiar(elegido, 0.45f); break;
            case PREP_INVOCAR:   cambiar(elegido, 1.1f); break;
            case PREP_TORMENTA:  cambiar(elegido, 0.7f); break;
            case PREP_MAREA:     cambiar(elegido, 1.1f); break;
            case PREP_GUIADOS:   cambiar(elegido, 0.7f); break;
            default:             cambiar(elegido, 0.85f); break;
        }
    }

    private void aterrizar(Combate c) {
        Color color = paleta.magia;
        float vel = fase == 1 ? 430f : 520f;
        c.proyectiles.add(new ProyectilEnemigo(ProyectilEnemigo.Tipo.ONDA,
            centroX() - 30f, suelo, -vel, 0f, 26f, color, suelo));
        c.proyectiles.add(new ProyectilEnemigo(ProyectilEnemigo.Tipo.ONDA,
            centroX() + 30f, suelo, vel, 0f, 26f, color, suelo));
        c.efectos.temblar(12f, 0.35f);
        c.efectos.polvo(centroX(), suelo, 26, Color.valueOf("6a5a7a"));
        c.efectos.estallido(centroX(), suelo + 8f, 20, color, 300f, 6f);
        Sonido.reproducir("impacto", 1f, false);
    }

    private void abanico(Personaje p, Combate c, int cantidad) {
        float ox = puntaX();
        float oy = puntaY();
        float tx = p.getX() + p.getAncho() / 2f;
        float ty = p.getY() + p.getAlto() / 2f;
        float base = MathUtils.atan2(ty - oy, tx - ox);
        float apertura = 60f * MathUtils.degreesToRadians;
        float vel = fase == 1 ? 290f : 340f;
        for (int i = 0; i < cantidad; i++) {
            float ang = base - apertura / 2f + apertura * i / (cantidad - 1);
            c.proyectiles.add(new ProyectilEnemigo(ProyectilEnemigo.Tipo.ORBE, ox, oy,
                MathUtils.cos(ang) * vel, MathUtils.sin(ang) * vel, 11f, paleta.magia, 0f));
        }
        c.efectos.chispas(ox, oy, 18, paleta.magia, 300f);
        Sonido.reproducir("enemigo_disparo", 1f, true);
        c.efectos.temblar(3f, 0.1f);
    }

    /** Con 2 siervos se usan los círculos de los extremos; con 3, los tres primeros; con 4, todos. */
    private boolean circuloActivo(int i) {
        if (siervosPorInvocar == 2) {
            return i == 0 || i == 3;
        }
        return i < siervosPorInvocar;
    }

    private void cambiar(Estado e, float duracion) {
        estado = e;
        tiempoEstado = 0f;
        duracionEstado = duracion;
    }

    // ------------------------------------------------------------------
    // Daño y derrota
    // ------------------------------------------------------------------
    @Override
    public boolean puedeSerGolpeado() {
        return super.puedeSerGolpeado() && estado != Estado.ENTRADA && estado != Estado.RUGIDO
            && estado != Estado.OCULTO && estado != Estado.CAMBIO_FASE && estado != Estado.RELLENAR
            && visibilidad > 0.4f;
    }

    @Override
    protected float resistenciaEmpuje() {
        return 0.08f;
    }

    @Override
    protected void alRecibirGolpe() {
        // El jefe no se aturde con golpes normales
        // Los cambios de fase se manejan en evitarDerrota()
    }

    @Override
    protected void alMorir(Efectos ef) {
        decir("IMPOSIBLE... LAS SOMBRAS... VOLVERÁN...", 3f);
        visibilidad = 1f;
        ef.temblar(10f, 1.0f);
        ef.destellar(Color.WHITE, 0.6f);
        y = suelo;
    }

    /** Al vaciar la barra de las fases 1 y 2 no muere: pasa a la siguiente fase. */
    @Override
    protected boolean evitarDerrota(Efectos ef) {
        if (fase >= 3) {
            return false;
        }
        fase++;
        dialogoPendiente = fase;
        ataquesEnFase = 0;
        visibilidad = 1f;
        y = suelo;
        tiempoFrase = 0f;
        cambiar(Estado.CAMBIO_FASE, 99f);
        ef.temblar(12f, 0.6f);
        ef.destellar(Color.WHITE, 0.6f);
        ef.estallido(centroX(), y + alto / 2f, 50, paleta.magia, 420f, 8f);
        Sonido.reproducir("impacto", 1f, false);
        Sonido.reproducir("explosion", 0.8f, false);
        return true;
    }

    /** El jefe usa la barra grande de la interfaz, no la pequeña. */
    @Override
    protected void dibujarBarraVida(ShapeRenderer sr) {
    }

    @Override
    protected float duracionMuerte() {
        return 2.6f;
    }

    @Override
    protected void actualizarMuerte(float delta, float t, Combate c) {
        tiempoFrase = Math.max(0f, tiempoFrase - delta);
        // Los siervos se desvanecen con su amo
        for (Enemigo s : siervos) {
            if (s.puedeSerGolpeado()) {
                s.recibirGolpe(99, centroX(), -1, c.efectos);
            }
        }
        if (t - ultimaExplosion > 0.12f && t < 2.2f) {
            ultimaExplosion = t;
            float ex = x + MathUtils.random(ancho);
            float ey = y + MathUtils.random(alto);
            c.efectos.estallido(ex, ey, 14, MathUtils.randomBoolean() ? LAVA : paleta.magia, 300f, 7f);
            c.efectos.chispas(ex, ey, 6, Color.WHITE, 200f);
            c.efectos.temblar(6f, 0.12f);
            Sonido.reproducir("explosion", 0.6f, true);
        }
        if (t >= 2.2f && t - delta < 2.2f) {
            c.efectos.estallido(centroX(), y + alto / 2f, 80, LAVA, 600f, 9f);
            c.efectos.estallido(centroX(), y + alto / 2f, 50, paleta.acento, 500f, 7f);
            c.efectos.destellar(Color.WHITE, 0.9f);
            c.efectos.temblar(16f, 0.6f);
            Sonido.reproducir("impacto", 1f, false);
        }
    }

    // ------------------------------------------------------------------
    // Dibujo pixel-art (26 x 35 "pixeles" de 4 px)
    // ------------------------------------------------------------------
    private float puntaX() {
        float px = 20f * U;
        float py = 13f * U - agachar * 2f * U;
        float largo = 26f * U;
        float dir = mirandoDerecha ? 1f : -1f;
        return mundoX(px) - dir * MathUtils.sinDeg(anguloEspada) * largo;
    }

    private float puntaY() {
        float py = 13f * U - agachar * 2f * U;
        return y + py + MathUtils.cosDeg(anguloEspada) * 26f * U;
    }

    @Override
    protected void dibujarCuerpo(ShapeRenderer sr, float a) {
        float baja = agachar * 2f * U;
        float respiro = (estado == Estado.CAMINAR || estado == Estado.RECUPERAR)
            ? MathUtils.sin(reloj * 3f) * 0.5f * U : 0f;
        float paso = estado == Estado.CAMINAR ? MathUtils.sin(reloj * 8f) : 0f;
        float by = 9f * U - baja + respiro;   // base del torso

        // Efectos del mundo (no dependen de hacia dónde mira ni de la visibilidad)
        if (!modoContorno) {
            dibujarEfectosDeAtaque(sr);
        }
        a *= visibilidad;
        if (a < 0.02f) {
            return;
        }

        // Tentáculos de sombra a sus pies
        if (aterrizo) {
            for (int i = 0; i < 7; i++) {
                float tx = x + ancho * (0.05f + i * 0.15f);
                float alturaT = 18f + 14f * MathUtils.sin(reloj * 3f + i * 1.3f);
                float inclina = MathUtils.sin(reloj * 2f + i) * 10f;
                colorDirecto(sr, 0.12f, 0.04f, 0.18f, 0.75f * a);
                sr.triangle(tx - 7f, suelo, tx + 7f, suelo, tx + inclina, suelo + alturaT);
            }
        }

        // Aura de la fase 2
        if (fase >= 2 || estado == Estado.RUGIDO || estado == Estado.RELLENAR) {
            float pul = 0.5f + 0.5f * MathUtils.sin(reloj * 6f);
            colorDirecto(sr, 1f, 0.15f, 0.2f, (0.10f + 0.10f * pul) * a);
            sr.ellipse(x - 20f, y - 10f, ancho + 40f, alto + 40f);
            colorDirecto(sr, 1f, 0.3f, 0.2f, 0.08f * a);
            sr.ellipse(x - 45f, y - 25f, ancho + 90f, alto + 70f);
        }

        // Fase 3: alas de sombra que baten detrás
        if (fase == 3) {
            float batir = MathUtils.sin(reloj * 3f) * 1.5f * U;
            for (int lado = 0; lado < 2; lado++) {
                float base = lado == 0 ? 6f * U : 20f * U;
                float punta = lado == 0 ? -10f * U : 36f * U;
                colorDirecto(sr, 0.10f, 0.02f, 0.16f, 0.9f * a);
                trianguloLocal(sr, base, by + 9f * U, base, by + 4f * U, punta, by + 22f * U + batir);
                trianguloLocal(sr, base, by + 9f * U, punta, by + 22f * U + batir, punta * 0.7f + base * 0.3f, by + 2f * U);
                colorDirecto(sr, 0.69f, 0.3f, 1f, 0.7f * a);
                trianguloLocal(sr, base, by + 9f * U, base, by + 8f * U, punta, by + 22f * U + batir);
            }
        }

        // Capa ondeando (detrás)
        for (int i = 0; i < 6; i++) {
            float onda = MathUtils.sin(reloj * 4f + i * 0.8f) * U * (0.6f + i * 0.15f);
            if (estado == Estado.EMBESTIDA) {
                onda -= i * U * 0.9f;
            }
            colorMezcla(sr, CAPA, CAPA_OSCURA, i / 6f, a);
            rectLocal(sr, 2.5f * U + onda, by + 12f * U - i * 3.2f * U, 12f * U, 3.4f * U);
        }

        // Piernas
        float alturaPierna = 9f * U - baja;
        colorOscuro(sr, paleta.ropaOscura, 1f, a);
        rectLocal(sr, 7f * U, Math.max(0f, paso) * U, 5f * U, alturaPierna);
        rectLocal(sr, 14f * U, Math.max(0f, -paso) * U, 5f * U, alturaPierna);
        color(sr, paleta.ropa, a);
        rectLocal(sr, 6.5f * U, Math.max(0f, paso) * U, 6f * U, 1.5f * U);
        rectLocal(sr, 13.5f * U, Math.max(0f, -paso) * U, 6.5f * U, 1.5f * U);
        color(sr, paleta.acento, a);
        rectLocal(sr, 7.5f * U, alturaPierna * 0.55f, 4f * U, 1.5f * U);
        rectLocal(sr, 14.5f * U, alturaPierna * 0.55f, 4f * U, 1.5f * U);

        // Brazo trasero
        colorOscuro(sr, paleta.ropa, 0.7f, a);
        rectLocal(sr, 4.5f * U, by + 3f * U, 3.5f * U, 7f * U);

        // Torso
        color(sr, paleta.ropa, a);
        rectLocal(sr, 6f * U, by, 14f * U, 12f * U);
        colorOscuro(sr, paleta.ropa, 0.7f, a);
        rectLocal(sr, 6f * U, by, 3f * U, 12f * U);
        colorOscuro(sr, paleta.ropa, 1.35f, a);
        rectLocal(sr, 16f * U, by + 2f * U, 3f * U, 9f * U);
        color(sr, paleta.acento, a);
        rectLocal(sr, 6f * U, by, 14f * U, 1.5f * U);
        rectLocal(sr, 12.2f * U, by - 0.5f * U, 2.5f * U, 2.5f * U);
        rectLocal(sr, 6f * U, by + 10.5f * U, 14f * U, 1f * U);

        // Runas que laten en el peto
        float runa = 0.5f + 0.5f * MathUtils.sin(reloj * 3f);
        colorDirecto(sr, paleta.magia.r, paleta.magia.g, paleta.magia.b, (0.35f + 0.5f * runa) * a);
        rectLocal(sr, 7.5f * U, by + 3f * U, 2.5f * U, 0.5f * U);
        rectLocal(sr, 8.5f * U, by + 3f * U, 0.5f * U, 2.5f * U);
        rectLocal(sr, 17f * U, by + 6f * U, 2f * U, 0.5f * U);
        rectLocal(sr, 17.7f * U, by + 5f * U, 0.5f * U, 2.5f * U);

        // Fase 2: grietas de lava en la armadura
        if (fase >= 2) {
            float lava = 0.6f + 0.4f * MathUtils.sin(reloj * 7f);
            colorDirecto(sr, 1f, 0.45f + 0.25f * lava, 0.1f, a);
            rectLocal(sr, 10f * U, by + 8f * U, 2f * U, 0.5f * U);
            rectLocal(sr, 11.5f * U, by + 7f * U, 0.5f * U, 1.5f * U);
            rectLocal(sr, 11.5f * U, by + 7f * U, 2.5f * U, 0.5f * U);
            rectLocal(sr, 15.5f * U, by + 2f * U, 0.5f * U, 3f * U);
            rectLocal(sr, 15.5f * U, by + 2f * U, 2f * U, 0.5f * U);
            rectLocal(sr, 8.5f * U, alturaPierna * 0.3f, 2f * U, 0.5f * U);
            rectLocal(sr, 15.5f * U, alturaPierna * 0.75f, 2f * U, 0.5f * U);
            colorDirecto(sr, 1f, 0.5f, 0.1f, 0.25f * lava * a);
            rectLocal(sr, 9f * U, by + 6.5f * U, 6f * U, 3f * U);
        }

        // Núcleo de energía en el pecho
        float latido = 0.6f + 0.4f * MathUtils.sin(reloj * (fase == 1 ? 4f : 9f));
        float nx = mundoX(13.5f * U);
        float ny = y + by + 6.5f * U;
        colorDirecto(sr, paleta.ojos.r, paleta.ojos.g, paleta.ojos.b, 0.3f * latido * a);
        sr.circle(nx, ny, 4.5f * U, 20);
        color(sr, paleta.ojos, a);
        sr.circle(nx, ny, 2f * U * (0.8f + 0.2f * latido), 14);
        colorDirecto(sr, 1f, 0.9f, 0.9f, a);
        sr.circle(nx - U * 0.5f, ny + U * 0.5f, 0.7f * U, 8);

        // Hombreras con pinchos
        dibujarHombrera(sr, 3.5f * U, by + 9f * U, a, 0.75f);
        dibujarHombrera(sr, 16.5f * U, by + 9f * U, a, 1f);

        // Cabeza / yelmo
        float hy = by + 12f * U;
        color(sr, paleta.piel, a);
        rectLocal(sr, 9f * U, hy, 8f * U, 8f * U);
        colorOscuro(sr, paleta.piel, 0.6f, a);
        rectLocal(sr, 9f * U, hy, 2f * U, 8f * U);
        colorOscuro(sr, paleta.piel, 1.6f, a);
        rectLocal(sr, 15f * U, hy + 1f * U, 1.2f * U, 6f * U);
        // Visera con ojos
        colorDirecto(sr, 0.02f, 0.0f, 0.03f, a);
        rectLocal(sr, 11.5f * U, hy + 3.5f * U, 5.5f * U, 1.6f * U);
        float ojosBrillo = (estado == Estado.PREP_EMBESTIDA || estado == Estado.RUGIDO) ? 1.6f : 1f;
        colorDirecto(sr, paleta.ojos.r, paleta.ojos.g, paleta.ojos.b, 0.35f * a * ojosBrillo);
        rectLocal(sr, 11.5f * U, hy + 2.8f * U, 6f * U, 3f * U);
        color(sr, paleta.ojos, a);
        rectLocal(sr, 12.5f * U, hy + 3.8f * U, 1.2f * U, 1f * U);
        rectLocal(sr, 15f * U, hy + 3.8f * U, 1.2f * U, 1f * U);
        // Cuernos
        colorOscuro(sr, Color.valueOf("e8dcc0"), 0.9f, a);
        trianguloLocal(sr, 9f * U, hy + 6f * U, 10f * U, hy + 7.5f * U, 5f * U, hy + 11f * U);
        trianguloLocal(sr, 17f * U, hy + 6f * U, 16f * U, hy + 7.5f * U, 20.5f * U, hy + 11.5f * U);
        // Corona
        color(sr, paleta.acento, a);
        rectLocal(sr, 9f * U, hy + 7.5f * U, 8f * U, 1.2f * U);
        trianguloLocal(sr, 9.5f * U, hy + 8.7f * U, 11.5f * U, hy + 8.7f * U, 10.5f * U, hy + 11f * U);
        trianguloLocal(sr, 12f * U, hy + 8.7f * U, 14f * U, hy + 8.7f * U, 13f * U, hy + 11.8f * U);
        trianguloLocal(sr, 14.5f * U, hy + 8.7f * U, 16.5f * U, hy + 8.7f * U, 15.5f * U, hy + 11f * U);
        color(sr, paleta.ojos, a);
        rectLocal(sr, 12.6f * U, hy + 7.7f * U, 0.8f * U, 0.8f * U);

        // Fase 2: la corona arde
        if (fase >= 2) {
            for (int i = 0; i < 4; i++) {
                float lx = 9.6f * U + i * 2f * U;
                float llama = (2.5f + 1.5f * MathUtils.sin(reloj * 14f + i * 2f)) * U;
                colorDirecto(sr, 1f, 0.4f, 0.1f, 0.9f * a);
                trianguloLocal(sr, lx, hy + 9f * U, lx + 1.6f * U, hy + 9f * U, lx + 0.8f * U, hy + 9f * U + llama);
                colorDirecto(sr, 1f, 0.9f, 0.4f, a);
                trianguloLocal(sr, lx + 0.4f * U, hy + 9f * U, lx + 1.2f * U, hy + 9f * U, lx + 0.8f * U, hy + 9f * U + llama * 0.55f);
            }
        }

        // Espada (detrás del brazo delantero)
        dibujarEspada(sr, 20f * U, 13f * U - baja, a);

        // Brazo delantero
        color(sr, paleta.ropa, a);
        rectLocal(sr, 17.5f * U, by + 3.5f * U, 4f * U, 6.5f * U);
        color(sr, paleta.acento, a);
        rectLocal(sr, 17.5f * U, by + 3.5f * U, 4f * U, 1.2f * U);

        // Estrellas de aturdimiento
        if (estado == Estado.ATURDIDO) {
            for (int i = 0; i < 4; i++) {
                float ang = reloj * 5f + i * MathUtils.PI / 2f;
                float sx = centroX() + MathUtils.cos(ang) * 34f;
                float sy = y + hy + 13f * U + MathUtils.sin(ang) * 8f;
                colorDirecto(sr, 1f, 0.9f, 0.2f, a);
                sr.rect(sx - 4f, sy - 1.5f, 8f, 3f);
                sr.rect(sx - 1.5f, sy - 4f, 3f, 8f);
            }
        }
    }

    /** Rayo, marcas de reaparición y círculos de invocación (coordenadas del mundo). */
    private void dibujarEfectosDeAtaque(ShapeRenderer sr) {
        // Rayo: aviso parpadeante y luego el haz
        if (estado == Estado.PREP_RAYO) {
            float k = tiempoEstado / Math.max(0.01f, duracionEstado);
            float parp = (int) (tiempoEstado * (6f + 14f * k)) % 2 == 0 ? 1f : 0.4f;
            float medio = (rayoY0 + rayoY1) / 2f;
            sr.setColor(1f, 0.2f, 0.25f, (0.15f + 0.35f * k) * parp);
            sr.rect(0, rayoY0, anchoArena, rayoY1 - rayoY0);
            sr.setColor(1f, 0.4f, 0.4f, 0.9f * parp);
            sr.rect(0, medio - 1.5f, anchoArena, 3f);
        } else if (estado == Estado.RAYO) {
            float k = tiempoEstado / Math.max(0.01f, duracionEstado);
            float grosor = (rayoY1 - rayoY0) * (k < 0.15f ? k / 0.15f : k > 0.8f ? (1f - k) / 0.2f : 1f);
            float medio = (rayoY0 + rayoY1) / 2f;
            float vib = MathUtils.sin(reloj * 60f) * 3f;
            sr.setColor(paleta.ojos.r, paleta.ojos.g, paleta.ojos.b, 0.35f);
            sr.rect(0, medio - grosor * 0.9f - vib, anchoArena, grosor * 1.8f + vib * 2f);
            sr.setColor(paleta.magia);
            sr.rect(0, medio - grosor / 2f, anchoArena, grosor);
            sr.setColor(1f, 0.92f, 0.95f, 1f);
            sr.rect(0, medio - grosor * 0.18f, anchoArena, grosor * 0.36f);
        }

        // Marca donde reaparecerá (sombra en el suelo)
        if (estado == Estado.OCULTO) {
            float k = tiempoEstado / Math.max(0.01f, duracionEstado);
            float cx = destinoSombra + ancho / 2f;
            sr.setColor(0.25f, 0.05f, 0.35f, 0.4f + 0.4f * k);
            sr.ellipse(cx - 70f * k - 10f, suelo - 8f, (70f * k + 10f) * 2f, 16f);
            sr.setColor(1f, 0.2f, 0.3f, 0.8f * k);
            sr.rect(cx - 2f, suelo, 4f, 40f * k);
        }

        // Círculos de invocación
        if (estado == Estado.PREP_INVOCAR) {
            float k = Math.min(1f, tiempoEstado / Math.max(0.01f, duracionEstado));
            for (int i = 0; i < circulosInvocacion.length; i++) {
                if (!circuloActivo(i)) {
                    continue;
                }
                float cx = circulosInvocacion[i];
                sr.setColor(paleta.magia.r, paleta.magia.g, paleta.magia.b, 0.25f + 0.3f * k);
                sr.ellipse(cx - 60f * k - 10f, suelo - 10f, (60f * k + 10f) * 2f, 20f);
                sr.setColor(paleta.magia.r, paleta.magia.g, paleta.magia.b, 0.15f * k);
                sr.rect(cx - 30f, suelo, 60f, 160f * k);
            }
        }
    }

    private void dibujarHombrera(ShapeRenderer sr, float lx, float ly, float a, float luz) {
        colorOscuro(sr, paleta.ropa, luz * 1.1f, a);
        rectLocal(sr, lx, ly, 6f * U, 4.5f * U);
        color(sr, paleta.acento, a);
        rectLocal(sr, lx, ly, 6f * U, 1f * U);
        // Gema que brilla
        float brilloGema = 0.6f + 0.4f * MathUtils.sin(reloj * 4f + lx);
        colorDirecto(sr, paleta.ojos.r, paleta.ojos.g, paleta.ojos.b, 0.35f * brilloGema * a);
        rectLocal(sr, lx + 1.6f * U, ly + 1.2f * U, 2.8f * U, 2.6f * U);
        color(sr, paleta.ojos, a);
        rectLocal(sr, lx + 2.4f * U, ly + 1.9f * U, 1.2f * U, 1.2f * U);
        colorOscuro(sr, Color.valueOf("c7ccd9"), luz, a);
        trianguloLocal(sr, lx + 0.5f * U, ly + 4.5f * U, lx + 2.5f * U, ly + 4.5f * U, lx + 1.5f * U, ly + 7.5f * U);
        trianguloLocal(sr, lx + 3.5f * U, ly + 4.5f * U, lx + 5.5f * U, ly + 4.5f * U, lx + 4.5f * U, ly + 7f * U);
    }

    private void dibujarEspada(ShapeRenderer sr, float pivX, float pivY, float a) {
        float ang = anguloEspada;
        // Brillo de las runas cuando carga magia
        boolean cargando = estado == Estado.PREP_ORBES || estado == Estado.PREP_LLUVIA || estado == Estado.LLUVIA;
        if (cargando || fase >= 2) {
            colorDirecto(sr, paleta.magia.r, paleta.magia.g, paleta.magia.b, 0.25f * a);
            rectGiradoLocal(sr, pivX, pivY, 6f * U, 2f * U, 25f * U, ang);
        }
        // Empuñadura y guarda
        colorOscuro(sr, paleta.ropaOscura, 1.2f, a);
        rectGiradoLocal(sr, pivX, pivY, 1.4f * U, -2.5f * U, 4.5f * U, ang);
        color(sr, paleta.acento, a);
        rectGiradoLocal(sr, pivX, pivY, 1.8f * U, -3.2f * U, 1.2f * U, ang);
        rectGiradoLocal(sr, pivX, pivY, 8f * U, 1.6f * U, 1.4f * U, ang);
        // Hoja
        color(sr, paleta.arma, a);
        rectGiradoLocal(sr, pivX, pivY, 3f * U, 3f * U, 21f * U, ang);
        rectGiradoLocal(sr, pivX, pivY, 1.6f * U, 24f * U, 1.8f * U, ang);
        rectGiradoLocal(sr, pivX, pivY, 0.6f * U, 25.5f * U, 0.8f * U, ang);
        colorOscuro(sr, paleta.arma, 0.65f, a);
        rectGiradoLocal(sr, pivX, pivY, 1f * U, 3f * U, 21f * U, ang);
        // Runas
        colorDirecto(sr, paleta.magia.r, paleta.magia.g, paleta.magia.b, (cargando ? 1f : 0.7f) * a);
        for (int i = 0; i < 4; i++) {
            rectGiradoLocal(sr, pivX, pivY, 0.8f * U, (6f + i * 4.5f) * U, 1.5f * U, ang);
        }
        // Destello en la punta mientras carga
        if (cargando) {
            float r = 10f + 6f * MathUtils.sin(reloj * 20f);
            colorDirecto(sr, paleta.magia.r, paleta.magia.g, paleta.magia.b, 0.4f * a);
            sr.circle(puntaX(), puntaY(), r * 2f, 16);
            colorDirecto(sr, 1f, 0.9f, 0.9f, 0.9f * a);
            sr.circle(puntaX(), puntaY(), r * 0.6f, 12);
        }
    }

    private final Color mezcla = new Color();

    private void colorMezcla(ShapeRenderer sr, Color a1, Color a2, float t, float alpha) {
        mezcla.set(a1).lerp(a2, t);
        color(sr, mezcla, alpha);
    }
}
