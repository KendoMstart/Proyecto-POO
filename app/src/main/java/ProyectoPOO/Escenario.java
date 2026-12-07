package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Clase base de todos los escenarios (herencia + polimorfismo).
 * Cada escenario define su cielo, su piso, su decoración, su lista
 * de plataformas y obstáculos (colección de ElementoMapa), las zonas
 * donde aparecen sus enemigos y los ítems que se pueden recoger.
 */
public abstract class Escenario {
    protected final String nombre;
    protected final Color colorCielo;       // parte alta del cielo
    protected final Color colorHorizonte;   // parte baja del cielo
    protected final Color colorPiso;
    protected final Color colorPisoOscuro;
    protected final float alturaPiso;

    /**
     * Cuántas pantallas de ancho mide el mapa. La cámara sigue al jugador
     * y solo se ve una pantalla a la vez.
     */
    protected final int tramos;

    /** Cuánto se mueve el fondo lejano respecto a la cámara (efecto parallax). */
    private static final float PARALLAX = 0.3f;

    /** Reloj para animar nubes, estrellas, partículas del ambiente... */
    protected float tiempo = 0f;

    private final List<ElementoMapa> elementos = new ArrayList<>();
    private final List<ZonaEnemigo> zonas = new ArrayList<>();

    /** Lugares donde PUEDE aparecer un ítem (se eligen al azar al entrar). */
    private static class PuntoItem {
        final float fraccion;
        final ElementoMapa base;   // null = suelo
        PuntoItem(float fraccion, ElementoMapa base) {
            this.fraccion = fraccion;
            this.base = base;
        }
    }
    private final List<PuntoItem> puntosItem = new ArrayList<>();

    // Piedritas del suelo (posiciones fijas para que no "bailen")
    private final float[] piedraX;
    private final float[] piedraY;
    private final float[] piedraT;

    protected Escenario(String nombre, String cielo, String piso, float alturaPiso) {
        this(nombre, cielo, null, piso, alturaPiso, 1);
    }

    protected Escenario(String nombre, String cielo, String horizonte, String piso, float alturaPiso) {
        this(nombre, cielo, horizonte, piso, alturaPiso, 1);
    }

    protected Escenario(String nombre, String cielo, String horizonte, String piso, float alturaPiso, int tramos) {
        this.nombre = nombre;
        this.tramos = Math.max(1, tramos);
        piedraX = new float[40 * this.tramos];
        piedraY = new float[piedraX.length];
        piedraT = new float[piedraX.length];
        this.colorCielo = Color.valueOf(cielo);
        this.colorHorizonte = horizonte != null
            ? Color.valueOf(horizonte)
            : new Color(colorCielo).lerp(Color.WHITE, 0.35f);
        this.colorPiso = Color.valueOf(piso);
        this.colorPisoOscuro = new Color(colorPiso).mul(0.55f, 0.55f, 0.55f, 1f);
        this.alturaPiso = alturaPiso;

        Random r = new Random(nombre.hashCode());
        for (int i = 0; i < piedraX.length; i++) {
            piedraX[i] = r.nextFloat();
            piedraY[i] = 0.1f + r.nextFloat() * 0.65f;
            piedraT[i] = 4f + r.nextInt(3) * 2f;
        }
    }

    /** Ancho total del mapa en píxeles. */
    public float getAnchoMundo(float anchoPantalla) {
        return anchoPantalla * tramos;
    }

    public int getTramos() { return tramos; }

    /**
     * Posición dentro del mapa: fracción f (0..1) del tramo indicado,
     * convertida a fracción del mapa completo.
     */
    protected float t(int tramo, float f) {
        return (tramo + f) / tramos;
    }

    public String getNombre() { return nombre; }
    public Color getColorCielo() { return colorCielo; }
    public float getAlturaPiso() { return alturaPiso; }

    /** Texto corto que se muestra al entrar (por ejemplo "NIVEL 1"). */
    public String getSubtitulo() { return ""; }

    /** El mapa del jefe no tiene salida por los bordes. */
    public boolean esArenaJefe() { return false; }

    /** Colores de los enemigos de este mapa. */
    public PaletaEnemigo getPaletaEnemigos() { return PaletaEnemigo.bosque(); }

    /** Plataformas y obstáculos del escenario (solo lectura). */
    public List<ElementoMapa> getElementos() {
        return Collections.unmodifiableList(elementos);
    }

    /** Agrega una plataforma u obstáculo y lo apoya sobre el piso de este escenario. */
    protected <T extends ElementoMapa> T agregar(T elemento) {
        elemento.asignarPiso(alturaPiso);
        elementos.add(elemento);
        return elemento;
    }

    /** Marca una zona del mapa donde aparecerá un enemigo. */
    protected void agregarZona(ZonaEnemigo zona) {
        zonas.add(zona);
    }

    /** Crea los enemigos de todas las zonas (se llama al entrar al mapa). */
    public List<Enemigo> crearEnemigos(float anchoMundo) {
        List<Enemigo> lista = new ArrayList<>();
        PaletaEnemigo paleta = getPaletaEnemigos();
        for (ZonaEnemigo z : zonas) {
            Enemigo e = z.crear(this, anchoMundo, alturaPiso, paleta);
            if (e != null) {
                lista.add(e);
            }
        }
        return lista;
    }

    // ------------------------------------------------------------------
    // Obstáculos del suelo (fosos, pinchos y muros)
    // ------------------------------------------------------------------

    /** ¿Hay un foso debajo de esta x del mapa? */
    public boolean hayFoso(float xMundo, float anchoMundo) {
        for (ElementoMapa e : elementos) {
            if (e instanceof Foso f && f.contiene(xMundo, anchoMundo)) {
                return true;
            }
        }
        return false;
    }

    /** Distancia desde x hasta el foso más cercano (muy grande si no hay). */
    public float distanciaAFoso(float xMundo, float anchoMundo) {
        float min = Float.MAX_VALUE;
        for (ElementoMapa e : elementos) {
            if (e instanceof Foso f) {
                float ini = f.getInicio(anchoMundo);
                float fin = f.getFin(anchoMundo);
                float d = xMundo < ini ? ini - xMundo : xMundo > fin ? xMundo - fin : 0f;
                min = Math.min(min, d);
            }
        }
        return min;
    }

    /** ¿El elemento bloquea el paso a ras de suelo? */
    private static boolean esObstaculoDeSuelo(ElementoMapa e) {
        return e instanceof Foso
            || ((e instanceof Pinchos || e instanceof BloqueSolido) && e.alturaSobrePiso < 1f);
    }

    /**
     * Tramo más largo dentro de [izq, der] sin fosos, pinchos ni muros en el suelo.
     * Lo usan las zonas de enemigos y los ítems para no aparecer encima de un hueco.
     * @return {inicio, fin} o null si no queda espacio suficiente
     */
    public float[] segmentoLibre(float izq, float der, float anchoMundo, float minimo) {
        List<float[]> libres = new ArrayList<>();
        libres.add(new float[] {izq, der});
        for (ElementoMapa e : elementos) {
            if (!esObstaculoDeSuelo(e)) {
                continue;
            }
            float oi = e.getX(anchoMundo) - 40f;
            float of = e.getX(anchoMundo) + e.getAncho() + 40f;
            List<float[]> nuevos = new ArrayList<>();
            for (float[] s : libres) {
                if (of <= s[0] || oi >= s[1]) {
                    nuevos.add(s);
                } else {
                    if (oi > s[0]) nuevos.add(new float[] {s[0], oi});
                    if (of < s[1]) nuevos.add(new float[] {of, s[1]});
                }
            }
            libres = nuevos;
        }
        float[] mejor = null;
        for (float[] s : libres) {
            if (s[1] - s[0] >= minimo && (mejor == null || s[1] - s[0] > mejor[1] - mejor[0])) {
                mejor = s;
            }
        }
        return mejor;
    }

    // ------------------------------------------------------------------
    // Piezas de parkour reutilizables (la x se da como fracción del mapa;
    // las medidas internas en píxeles para que el salto sea siempre igual)
    // ------------------------------------------------------------------
    protected Plataforma.Estilo estiloPlataforma() { return Plataforma.Estilo.PASTO; }
    protected BloqueSolido.Estilo estiloMuro() { return BloqueSolido.Estilo.COLUMNA_MUSGO; }
    protected Pinchos.Estilo estiloPinchos() { return Pinchos.Estilo.ESTACAS; }

    /** Plataforma a 'desp' píxeles a la derecha de la fracción dada. */
    protected Plataforma platEn(float fraccion, float desp, float altura, float ancho) {
        Plataforma p = new Plataforma(fraccion, altura, ancho, estiloPlataforma());
        p.conDesplazamiento(desp);
        return agregar(p);
    }

    protected Foso fosoEn(float fraccion, float desp, float ancho) {
        Foso f = new Foso(fraccion, ancho, colorPiso, colorPisoOscuro);
        f.conDesplazamiento(desp);
        return agregar(f);
    }

    /** Foso de 640 px que se cruza con dos escalones. Devuelve el escalón alto. */
    protected Plataforma piezaFosoEscalones(float f) {
        fosoEn(f, 0f, 640f);
        platEn(f, 165f, 80f, 120f);
        return platEn(f, 390f, 120f, 120f);
    }

    /** Foso de 720 px con una plataforma que va de lado a lado. */
    protected Plataforma piezaFosoMovil(float f) {
        fosoEn(f, 0f, 720f);
        PlataformaMovil m = new PlataformaMovil(f, 70f, 140f, estiloPlataforma(), 170f, 0f, 4.2f);
        m.conDesplazamiento(290f);
        agregar(m);
        return platEn(f, 290f, 180f, 140f);   // plataforma alta (se alcanza desde la móvil)
    }

    /** Foso de 620 px con un ascensor que sube y baja, y un último escalón. */
    protected Plataforma piezaFosoAscensor(float f) {
        fosoEn(f, 0f, 620f);
        PlataformaMovil m = new PlataformaMovil(f, 120f, 130f, estiloPlataforma(), 0f, 75f, 3.6f);
        m.conDesplazamiento(170f);
        agregar(m);
        return platEn(f, 400f, 150f, 110f);
    }

    /** Cama de pinchos de 480 px con dos plataformas por encima. */
    protected Plataforma piezaPinchos(float f) {
        Pinchos p = new Pinchos(f, 0f, 480f, 28f, estiloPinchos());
        p.conDesplazamiento(0f);
        agregar(p);
        platEn(f, 40f, 95f, 130f);
        return platEn(f, 290f, 130f, 140f);
    }

    /** Muro alto (más que un salto) con un escalón delante para treparlo. */
    protected Plataforma piezaMuro(float f) {
        Plataforma escalon = platEn(f, 0f, 100f, 120f);
        BloqueSolido muro = new BloqueSolido(f, 0f, 56f, 190f, estiloMuro());
        muro.conDesplazamiento(190f);
        agregar(muro);
        return escalon;
    }

    /** Lugar posible para un ítem sobre el suelo (fracción del mapa completo). */
    protected void puntoItemSuelo(float fraccionMapa) {
        puntosItem.add(new PuntoItem(fraccionMapa, null));
    }

    /** Lugar posible para un ítem en el centro de una plataforma. */
    protected void puntoItemSobre(ElementoMapa plataforma) {
        puntosItem.add(new PuntoItem(0f, plataforma));
    }

    /** Cuántos ítems aparecen al entrar: casi siempre 1, a veces 2. */
    protected int cantidadItems() {
        return MathUtils.randomBoolean(0.3f) ? 2 : 1;
    }

    /** Ítems de ayuda: tipo y lugar al azar entre los puntos posibles del mapa. */
    public List<Item> crearItems(float anchoMundo) {
        List<PuntoItem> libres = new ArrayList<>(puntosItem);
        Collections.shuffle(libres);
        List<Item> items = new ArrayList<>();
        int n = Math.min(cantidadItems(), libres.size());
        for (int i = 0; i < n; i++) {
            PuntoItem p = libres.get(i);
            float x;
            float y;
            if (p.base == null) {
                x = p.fraccion * anchoMundo;
                y = alturaPiso;
                if (segmentoLibre(x - 40f, x + 40f, anchoMundo, 80f) == null) {
                    continue;   // justo encima de un foso o pinchos: no se usa
                }
            } else {
                x = p.base.getX(anchoMundo) + p.base.getAncho() / 2f;
                y = sobre(p.base);
            }
            items.add(Item.aleatorio(x - 16f, y));
        }
        return items;
    }

    /** Altura (en px de pantalla) de la superficie de una plataforma. */
    protected float sobre(ElementoMapa e) {
        return alturaPiso + e.getAlturaSuperior();
    }

    /**
     * Llamar cada frame justo después de jugador.actualizar(...).
     * Cada elemento decide qué hacerle al personaje (sostenerlo, frenarlo, dañarlo).
     */
    public final void resolverColisiones(Personaje jugador, float xAnterior, float yAnterior, float anchoMundo) {
        for (ElementoMapa e : elementos) {
            e.alColisionar(jugador, anchoMundo, xAnterior, yAnterior);
        }
    }

    public void actualizar(float delta) {
        tiempo += delta;
        for (ElementoMapa e : elementos) {
            e.actualizar(delta);
        }
    }

    // Tramo que se está dibujando (para que la decoración no quede flotando sobre un foso)
    private float inicioTramoDibujo = 0f;
    private float anchoMundoDibujo = 1f;

    /** ¿Se puede poner decoración en [xLocal, xLocal + ancho] del tramo que se dibuja? */
    protected boolean libre(float xLocal, float ancho) {
        float a = inicioTramoDibujo + xLocal;
        for (ElementoMapa e : elementos) {
            if (e instanceof Foso f) {
                if (a < f.getFin(anchoMundoDibujo) + 10f && a + ancho > f.getInicio(anchoMundoDibujo) - 10f) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Se llama con el ShapeRenderer ya iniciado en modo Filled y la cámara
     * del mundo puesta. camX = borde izquierdo de lo que se ve.
     */
    public final void dibujar(ShapeRenderer sr, float anchoVista, float alto, float camX, float anchoMundo) {
        // Cielo: fijo en la pantalla
        sr.identity();
        sr.translate(camX, 0f, 0f);
        Recursos.degradado(sr, 0, alturaPiso, anchoVista, alto - alturaPiso, colorHorizonte, colorCielo);

        // Fondo lejano: se mueve más despacio que la cámara (parallax)
        float anchoFondo = anchoVista + (anchoMundo - anchoVista) * PARALLAX;
        sr.identity();
        sr.translate(camX * (1f - PARALLAX), 0f, 0f);
        dibujarFondo(sr, anchoFondo, alto);     // sol, colinas, montañas...

        // Suelo, decoración y plataformas: en coordenadas del mapa
        sr.identity();
        dibujarSuelo(sr, anchoMundo);           // piso con capas y piedritas
        float anchoTramo = anchoMundo / tramos;
        for (int i = 0; i < tramos; i++) {
            if ((i + 1) * anchoTramo < camX - 200f || i * anchoTramo > camX + anchoVista + 200f) {
                continue;                       // tramo fuera de la vista
            }
            sr.identity();
            sr.translate(i * anchoTramo, 0f, 0f);
            inicioTramoDibujo = i * anchoTramo;
            anchoMundoDibujo = anchoMundo;
            dibujarDecoracion(sr, anchoTramo, alto);   // arbustos, cactus, árboles...
        }
        sr.identity();
        for (ElementoMapa e : elementos) {      // plataformas y obstáculos
            e.dibujar(sr, anchoMundo);
        }
    }

    /** Capa delantera (luciérnagas, polvo, niebla), encima de los personajes. */
    public final void dibujarCapaAmbiente(ShapeRenderer sr, float anchoVista, float alto, float camX) {
        sr.identity();
        sr.translate(camX, 0f, 0f);
        dibujarAmbiente(sr, anchoVista, alto);
        sr.identity();
    }

    /** Se dibuja en coordenadas de pantalla (0..anchoVista). */
    protected void dibujarAmbiente(ShapeRenderer sr, float ancho, float alto) {
    }

    protected void dibujarSuelo(ShapeRenderer sr, float ancho) {
        Recursos.degradado(sr, 0, 0, ancho, alturaPiso, colorPisoOscuro, colorPiso);
        for (int i = 0; i < piedraX.length; i++) {
            float t = piedraT[i];
            sr.setColor(colorPisoOscuro.r, colorPisoOscuro.g, colorPisoOscuro.b, 0.8f);
            sr.rect(piedraX[i] * ancho, piedraY[i] * (alturaPiso - 20f), t, t * 0.75f);
            sr.setColor(colorPiso.r * 1.15f, colorPiso.g * 1.15f, colorPiso.b * 1.15f, 0.7f);
            sr.rect(piedraX[i] * ancho, piedraY[i] * (alturaPiso - 20f) + t * 0.75f, t, 2f);
        }
    }

    protected abstract void dibujarFondo(ShapeRenderer sr, float ancho, float alto);
    protected abstract void dibujarDecoracion(ShapeRenderer sr, float ancho, float alto);

    /** Nube hecha con círculos, reutilizable por los escenarios. */
    protected void nube(ShapeRenderer sr, float x, float y, float escala) {
        sr.circle(x, y, 28 * escala);
        sr.circle(x + 30 * escala, y + 12 * escala, 34 * escala);
        sr.circle(x + 62 * escala, y, 28 * escala);
        sr.rect(x, y - 28 * escala, 62 * escala, 28 * escala);
    }

    /** Nube con sombra inferior que se desplaza lentamente y reaparece por el otro lado. */
    protected void nubeAnimada(ShapeRenderer sr, float fraccionX, float y, float escala,
                               float velocidad, float ancho, Color luz, Color sombra) {
        float recorrido = ancho + 220 * escala;
        float x = ((fraccionX * ancho + tiempo * velocidad) % recorrido) - 110 * escala;
        sr.setColor(sombra);
        nube(sr, x + 4 * escala, y - 6 * escala, escala);
        sr.setColor(luz);
        nube(sr, x, y, escala);
    }

    /** Sol o luna con halos concéntricos. */
    protected void astro(ShapeRenderer sr, float x, float y, float radio, Color centro, Color halo) {
        for (int i = 4; i >= 1; i--) {
            sr.setColor(halo.r, halo.g, halo.b, 0.07f * (5 - i));
            sr.circle(x, y, radio + i * radio * 0.35f, 40);
        }
        sr.setColor(centro);
        sr.circle(x, y, radio, 40);
    }
}
