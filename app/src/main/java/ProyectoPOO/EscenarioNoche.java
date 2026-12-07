package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import java.util.Random;

/**
 * Nivel 3: bosque maldito de noche, con luna, torre en ruinas, fuegos fatuos,
 * piedras con runas flotantes, una lápida y cristales venenosos.
 * Enemigos: esqueletos con espada y nigromantes. Al final espera el jefe.
 */
public class EscenarioNoche extends Escenario {
    private static final int CANTIDAD_ESTRELLAS = 90;
    private final float[] estrellasX = new float[CANTIDAD_ESTRELLAS]; // 0..1
    private final float[] estrellasY = new float[CANTIDAD_ESTRELLAS]; // 0..1
    private final float[] estrellasFase = new float[CANTIDAD_ESTRELLAS];

    private final Color tmpColor = new Color();
    public EscenarioNoche() {
        super("Noche", "070b1f", "2a1f4a", "1e3d2f", 100f, 5);
        Random r = new Random(42); // semilla fija: las estrellas no cambian de lugar
        for (int i = 0; i < CANTIDAD_ESTRELLAS; i++) {
            estrellasX[i] = r.nextFloat();
            estrellasY[i] = 0.35f + r.nextFloat() * 0.65f;
            estrellasFase[i] = r.nextFloat() * 6.28f;
        }
        final ZonaEnemigo.Tipo MELEE = ZonaEnemigo.Tipo.CUERPO_A_CUERPO;
        final ZonaEnemigo.Tipo RANGO = ZonaEnemigo.Tipo.DISTANCIA;

        // ---- Tramo 1: piedras con runas ----
        Plataforma runaBaja = agregar(new Plataforma(t(0, 0.17f),  95f, 150f, Plataforma.Estilo.RUNA));
        Plataforma segunda = agregar(new Plataforma(t(0, 0.31f), 185f, 150f, Plataforma.Estilo.RUNA));
        Plataforma runaAlta = agregar(new Plataforma(t(0, 0.46f), 275f, 190f, Plataforma.Estilo.RUNA));
        Plataforma cuarta = agregar(new Plataforma(t(0, 0.64f), 185f, 150f, Plataforma.Estilo.RUNA));
        Plataforma baja = agregar(new Plataforma(t(0, 0.78f),  95f, 150f, Plataforma.Estilo.RUNA));
        agregar(BloqueSolido.sobre(runaAlta, 120f, 40f, 52f, BloqueSolido.Estilo.LAPIDA));
        agregar(Pinchos.sobre(baja, 80f, 54f, 26f, Pinchos.Estilo.CRISTAL));
        agregarZona(ZonaEnemigo.enSuelo(MELEE, t(0, 0.22f), t(0, 0.95f)));
        agregarZona(ZonaEnemigo.enPlataforma(MELEE, segunda));
        agregarZona(ZonaEnemigo.enPlataforma(RANGO, cuarta));

        // ---- Tramo 2: ascensor sobre el abismo y cristales ----
        Plataforma tras = piezaFosoAscensor(t(1, 0.10f));
        Plataforma sobreCristales = piezaPinchos(t(1, 0.60f));
        agregarZona(ZonaEnemigo.enPlataforma(RANGO, tras));
        agregarZona(ZonaEnemigo.enSuelo(MELEE, t(0, 0.95f), t(1, 0.10f)));

        // ---- Tramo 3: foso y muro del cementerio ----
        Plataforma escalon = piezaFosoEscalones(t(2, 0.06f));
        Plataforma antesMuro = piezaMuro(t(2, 0.68f));
        agregarZona(ZonaEnemigo.enSuelo(MELEE, t(2, 0.0f), t(2, 1.0f)));

        // ---- Tramo 4: abismo con plataforma móvil ----
        Plataforma premio = piezaFosoMovil(t(3, 0.14f));
        agregarZona(ZonaEnemigo.enPlataforma(RANGO, premio));
        agregarZona(ZonaEnemigo.enSuelo(MELEE, t(3, 0.0f), t(3, 0.14f)));

        // ---- Tramo 5: el camino al trono ----
        Plataforma ultimoPinchos = piezaPinchos(t(4, 0.04f));
        Plataforma ultimo = piezaFosoAscensor(t(4, 0.46f));
        agregarZona(ZonaEnemigo.enSuelo(MELEE, t(3, 0.75f), t(4, 0.04f)));

        // Lugares posibles para ítems
        puntoItemSobre(runaBaja);
        puntoItemSobre(runaAlta);
        puntoItemSobre(tras);
        puntoItemSobre(sobreCristales);
        puntoItemSobre(escalon);
        puntoItemSobre(antesMuro);
        puntoItemSobre(premio);
        puntoItemSobre(ultimoPinchos);
        puntoItemSobre(ultimo);
        puntoItemSuelo(t(0, 0.12f));
    }

    @Override
    protected Plataforma.Estilo estiloPlataforma() { return Plataforma.Estilo.RUNA; }

    @Override
    protected BloqueSolido.Estilo estiloMuro() { return BloqueSolido.Estilo.LAPIDA; }

    @Override
    protected Pinchos.Estilo estiloPinchos() { return Pinchos.Estilo.CRISTAL; }

    @Override
    public String getSubtitulo() { return "NIVEL 3"; }

    @Override
    public PaletaEnemigo getPaletaEnemigos() { return PaletaEnemigo.noche(); }

    @Override
    protected void dibujarFondo(ShapeRenderer sr, float w, float h) {
        // Estrellas que titilan
        for (int i = 0; i < CANTIDAD_ESTRELLAS; i++) {
            float brillo = 0.45f + 0.55f * Math.abs(MathUtils.sin(tiempo * 1.5f + estrellasFase[i]));
            float t = (i % 7 == 0) ? 4f : 2f;
            sr.setColor(1f, 1f, 0.95f, brillo);
            sr.rect(estrellasX[i] * w, estrellasY[i] * h, t, t);
            if (i % 7 == 0) {
                sr.setColor(1f, 1f, 1f, brillo * 0.35f);
                sr.rect(estrellasX[i] * w - 3, estrellasY[i] * h + 1, 10, 2);
                sr.rect(estrellasX[i] * w + 1, estrellasY[i] * h - 3, 2, 10);
            }
        }

        // Luna creciente con halo
        astro(sr, w * 0.80f, h * 0.80f, 50, Color.valueOf("f4f1de"), Color.valueOf("9fb4ff"));
        float t = (h * 0.80f + 10 - alturaPiso) / (h - alturaPiso);
        sr.setColor(Recursos.mezclar(colorHorizonte, colorCielo, t, tmpColor));
        sr.circle(w * 0.80f + 20, h * 0.80f + 10, 42, 40);

        // Montañas en dos capas
        sr.setColor(Color.valueOf("1f2650"));
        sr.triangle(w * 0.00f, alturaPiso, w * 0.20f, h * 0.45f, w * 0.42f, alturaPiso);
        sr.triangle(w * 0.30f, alturaPiso, w * 0.55f, h * 0.55f, w * 0.80f, alturaPiso);
        sr.triangle(w * 0.65f, alturaPiso, w * 0.85f, h * 0.40f, w * 1.05f, alturaPiso);
        sr.setColor(Color.valueOf("171c3c"));
        sr.triangle(w * 0.20f, alturaPiso, w * 0.20f, h * 0.45f, w * 0.42f, alturaPiso);
        sr.triangle(w * 0.55f, alturaPiso, w * 0.55f, h * 0.55f, w * 0.80f, alturaPiso);
        sr.triangle(w * 0.85f, alturaPiso, w * 0.85f, h * 0.40f, w * 1.05f, alturaPiso);

        // Torre en ruinas sobre la montaña del centro
        float tx = w * 0.53f;
        sr.setColor(Color.valueOf("141b30"));
        sr.rect(tx, h * 0.45f, 46, 120);
        sr.rect(tx - 6, h * 0.45f + 120, 14, 18);     // almenas
        sr.rect(tx + 16, h * 0.45f + 120, 14, 18);
        sr.rect(tx + 38, h * 0.45f + 120, 10, 10);    // almena rota
        float luz = 0.7f + 0.3f * MathUtils.sin(tiempo * 7f) * MathUtils.sin(tiempo * 3.1f);
        sr.setColor(0.96f, 0.82f, 0.25f, 0.25f * luz);
        sr.circle(tx + 22, h * 0.45f + 78, 22);
        sr.setColor(0.96f, 0.82f, 0.25f, luz);         // ventana encendida
        sr.rect(tx + 17, h * 0.45f + 70, 10, 16);

        // Murciélagos cruzando la luna
        for (int i = 0; i < 3; i++) {
            float bx = ((tiempo * 0.06f + i * 0.33f) % 1.2f) * w - 0.1f * w;
            float by = h * (0.70f + i * 0.05f) + MathUtils.sin(tiempo * 2f + i) * 15f;
            float ala = MathUtils.sin(tiempo * 16f + i) * 5f;
            sr.setColor(Color.valueOf("05060f"));
            sr.rect(bx - 2, by - 2, 5, 5);
            sr.triangle(bx, by, bx - 12, by + ala, bx - 6, by - 2);
            sr.triangle(bx + 2, by, bx + 14, by + ala, bx + 8, by - 2);
        }
    }

    @Override
    protected void dibujarDecoracion(ShapeRenderer sr, float w, float h) {
        sr.setColor(Color.valueOf("16301f"));
        sr.rect(0, alturaPiso - 12, w, 12);
        sr.setColor(Color.valueOf("2f5e45"));
        sr.rect(0, alturaPiso - 3, w, 3);

        arbol(sr, w * 0.12f, alturaPiso, 1.0f);
        arbol(sr, w * 0.33f, alturaPiso, 1.4f);
        arbol(sr, w * 0.58f, alturaPiso, 1.1f);
        arbol(sr, w * 0.88f, alturaPiso, 1.5f);

        // Tumbas pequeñas
        sr.setColor(Color.valueOf("4b5068"));
        if (libre(w * 0.26f, 16f)) {
            sr.rect(w * 0.26f, alturaPiso, 16, 24);
            sr.circle(w * 0.26f + 8, alturaPiso + 24, 8);
        }
        if (libre(w * 0.70f, 18f)) {
            sr.rect(w * 0.70f, alturaPiso, 18, 28);
            sr.circle(w * 0.70f + 9, alturaPiso + 28, 9);
        }
    }

    @Override
    public void dibujarAmbiente(ShapeRenderer sr, float w, float h) {
        // Niebla baja que se mueve
        for (int i = 0; i < 6; i++) {
            float fx = ((i * 0.21f + tiempo * 0.015f) % 1.3f) * w - 0.2f * w;
            sr.setColor(0.55f, 0.6f, 0.85f, 0.07f);
            sr.ellipse(fx, alturaPiso - 20 + (i % 3) * 10, w * 0.35f, 50);
        }
        // Fuegos fatuos que flotan
        for (int i = 0; i < 9; i++) {
            float fx = w * (0.08f + i * 0.105f) + MathUtils.sin(tiempo * 0.9f + i * 1.7f) * 30f;
            float fy = alturaPiso + 50f + (i * 53 % 180) + MathUtils.sin(tiempo * 1.6f + i) * 18f;
            float b = 0.5f + 0.5f * MathUtils.sin(tiempo * 4f + i * 2f);
            sr.setColor(0.49f, 0.98f, 1f, 0.15f * b);
            sr.circle(fx, fy, 14, 14);
            sr.setColor(0.49f, 0.98f, 1f, 0.5f + 0.5f * b);
            sr.rect(fx - 3, fy - 3, 6, 6);
        }
    }

    private void arbol(ShapeRenderer sr, float x, float y, float e) {
        if (!libre(x - 50f * e, 100f * e)) {
            return;
        }
        sr.setColor(Color.valueOf("3a2818"));
        sr.rect(x - 8 * e, y, 16 * e, 50 * e);                 // tronco
        sr.setColor(Color.valueOf("0f3d2a"));
        sr.triangle(x - 50 * e, y + 40 * e, x, y + 130 * e, x + 50 * e, y + 40 * e);
        sr.triangle(x - 40 * e, y + 90 * e, x, y + 170 * e, x + 40 * e, y + 90 * e);
        sr.setColor(Color.valueOf("0a2a1d"));
        sr.triangle(x, y + 40 * e, x, y + 130 * e, x + 50 * e, y + 40 * e);
        sr.triangle(x, y + 90 * e, x, y + 170 * e, x + 40 * e, y + 90 * e);
    }
}
