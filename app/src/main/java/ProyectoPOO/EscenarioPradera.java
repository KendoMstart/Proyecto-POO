package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/**
 * Nivel 1: bosque encantado de día, con castillo lejano, hongos gigantes,
 * islas flotantes de pasto, una columna en ruinas y estacas.
 * Enemigos: trasgos con garrote y un chamán en la isla más alta.
 */
public class EscenarioPradera extends Escenario {

    private static final Color NUBE = Color.valueOf("ffffff");
    private static final Color NUBE_SOMBRA = new Color(0.62f, 0.78f, 0.92f, 1f);

    public EscenarioPradera() {
        super("Bosque", "3f8fd8", "bfe6ff", "3fae5a", 100f, 5);
        final ZonaEnemigo.Tipo MELEE = ZonaEnemigo.Tipo.CUERPO_A_CUERPO;
        final ZonaEnemigo.Tipo RANGO = ZonaEnemigo.Tipo.DISTANCIA;

        // ---- Tramo 1: escalera de islas flotantes (entrada tranquila) ----
        Plataforma islaBaja = agregar(new Plataforma(t(0, 0.19f),  95f, 150f, Plataforma.Estilo.PASTO));
        Plataforma islaMedia = agregar(new Plataforma(t(0, 0.33f), 185f, 150f, Plataforma.Estilo.PASTO));
        Plataforma islaAlta = agregar(new Plataforma(t(0, 0.47f), 275f, 180f, Plataforma.Estilo.PASTO));
        agregar(new Plataforma(t(0, 0.64f), 185f, 150f, Plataforma.Estilo.PASTO));
        agregar(new Plataforma(t(0, 0.78f),  95f, 150f, Plataforma.Estilo.PASTO));
        agregarZona(ZonaEnemigo.enSuelo(MELEE, t(0, 0.30f), t(0, 0.62f)));
        agregarZona(ZonaEnemigo.enPlataforma(RANGO, islaAlta));

        // ---- Tramo 2: primer foso (hay que saltar por los escalones) ----
        Plataforma mirador = platEn(t(1, 0.06f), 0f, 190f, 140f);
        Plataforma escalon = piezaFosoEscalones(t(1, 0.32f));
        agregarZona(ZonaEnemigo.enSuelo(MELEE, t(1, 0.0f), t(1, 0.32f)));
        agregarZona(ZonaEnemigo.enPlataforma(RANGO, mirador));

        // ---- Tramo 3: muro alto y cama de estacas ----
        Plataforma antesMuro = piezaMuro(t(2, 0.12f));
        Plataforma sobrePinchos = piezaPinchos(t(2, 0.50f));
        agregarZona(ZonaEnemigo.enSuelo(MELEE, t(2, 0.0f), t(2, 1.0f)));

        // ---- Tramo 4: foso con plataforma móvil ----
        Plataforma premio = piezaFosoMovil(t(3, 0.22f));
        agregarZona(ZonaEnemigo.enSuelo(MELEE, t(3, 0.0f), t(3, 0.22f)));
        agregarZona(ZonaEnemigo.enPlataforma(RANGO, premio));

        // ---- Tramo 5: ascensor y salida ----
        Plataforma ultimo = piezaFosoAscensor(t(4, 0.12f));
        agregar(new BloqueSolido(t(4, 0.905f), 0f, 40f, 80f, BloqueSolido.Estilo.COLUMNA_MUSGO));
        agregar(new Pinchos(t(4, 0.945f), 0f, 56f, 28f, Pinchos.Estilo.ESTACAS));
        agregarZona(ZonaEnemigo.enSuelo(MELEE, t(4, 0.55f), t(4, 0.9f)));

        // Lugares posibles para ítems (solo aparecen 1 o 2 al azar)
        puntoItemSobre(islaMedia);
        puntoItemSobre(islaBaja);
        puntoItemSobre(escalon);
        puntoItemSobre(antesMuro);
        puntoItemSobre(sobrePinchos);
        puntoItemSobre(premio);
        puntoItemSobre(ultimo);
        puntoItemSuelo(t(0, 0.12f));
    }

    @Override
    public String getSubtitulo() { return "NIVEL 1"; }

    @Override
    public PaletaEnemigo getPaletaEnemigos() { return PaletaEnemigo.bosque(); }

    @Override
    protected void dibujarFondo(ShapeRenderer sr, float w, float h) {
        // Sol con halo
        astro(sr, w * 0.86f, h * 0.84f, 52, Color.valueOf("fff3a0"), Color.valueOf("fff6c8"));

        // Montañas lejanas azuladas
        sr.setColor(Color.valueOf("8fb8de"));
        sr.triangle(-w * 0.05f, alturaPiso, w * 0.12f, alturaPiso + 300, w * 0.30f, alturaPiso);
        sr.triangle(w * 0.55f, alturaPiso, w * 0.74f, alturaPiso + 330, w * 0.95f, alturaPiso);
        sr.setColor(Color.valueOf("a4c8e8"));
        sr.triangle(w * 0.20f, alturaPiso, w * 0.40f, alturaPiso + 250, w * 0.62f, alturaPiso);
        sr.triangle(w * 0.80f, alturaPiso, w * 0.98f, alturaPiso + 260, w * 1.15f, alturaPiso);
        sr.setColor(Color.valueOf("eef6ff"));                       // nieve en las cimas
        sr.triangle(w * 0.105f, alturaPiso + 270, w * 0.12f, alturaPiso + 300, w * 0.138f, alturaPiso + 270);
        sr.triangle(w * 0.722f, alturaPiso + 296, w * 0.74f, alturaPiso + 330, w * 0.758f, alturaPiso + 296);

        // Nubes que se desplazan
        nubeAnimada(sr, 0.10f, h * 0.80f, 1.2f, 12f, w, NUBE, NUBE_SOMBRA);
        nubeAnimada(sr, 0.48f, h * 0.88f, 0.9f, 8f, w, NUBE, NUBE_SOMBRA);
        nubeAnimada(sr, 0.70f, h * 0.70f, 1.4f, 15f, w, NUBE, NUBE_SOMBRA);

        // Bosque de fondo (siluetas de pinos)
        sr.setColor(Color.valueOf("4fa86a"));
        for (int i = 0; i < 14; i++) {
            float px = w * (i / 13f) + (i % 2) * 20f;
            float alto = 70f + (i * 37 % 50);
            sr.triangle(px - 26, alturaPiso, px, alturaPiso + alto, px + 26, alturaPiso);
        }

        // Colinas en dos tonos (la mitad inferior queda tapada por el piso)
        sr.setColor(Color.valueOf("7fd08f"));
        sr.circle(w * 0.25f, alturaPiso, 200, 48);
        sr.circle(w * 0.78f, alturaPiso, 250, 48);
        sr.setColor(Color.valueOf("5fc078"));
        sr.circle(w * 0.52f, alturaPiso, 140, 40);
        sr.circle(w * 0.98f, alturaPiso, 120, 40);

        // Castillo lejano
        castillo(sr, w * 0.36f, alturaPiso);

    }

    @Override
    protected void dibujarDecoracion(ShapeRenderer sr, float w, float h) {
        // Franja de pasto con briznas
        sr.setColor(Color.valueOf("2f9a4a"));
        sr.rect(0, alturaPiso - 14, w, 14);
        sr.setColor(Color.valueOf("6fd36f"));
        sr.rect(0, alturaPiso - 4, w, 4);
        sr.setColor(Color.valueOf("4cc25f"));
        for (float px = 0; px < w; px += 12) {
            if (!libre(px, 4f)) {
                continue;
            }
            float alto = 6f + ((int) (px * 7) % 5);
            sr.rect(px, alturaPiso, 4, alto);
        }

        // Arbustos
        sr.setColor(Color.valueOf("1e8449"));
        arbusto(sr, w * 0.20f, alturaPiso);
        arbusto(sr, w * 0.62f, alturaPiso);
        sr.setColor(Color.valueOf("27a35a"));
        if (libre(w * 0.20f - 22f, 100f)) {
            sr.circle(w * 0.20f + 22, alturaPiso + 12, 14);
        }
        if (libre(w * 0.62f - 22f, 100f)) {
            sr.circle(w * 0.62f + 22, alturaPiso + 12, 14);
        }

        // Flores
        flores(sr, w);

        // Hongos gigantes
        hongo(sr, w * 0.07f, alturaPiso, 1.0f);
        hongo(sr, w * 0.55f, alturaPiso, 1.4f);
        hongo(sr, w * 0.84f, alturaPiso, 0.8f);
    }

    @Override
    public void dibujarAmbiente(ShapeRenderer sr, float w, float h) {
        // Polen y mariposas que flotan
        for (int i = 0; i < 18; i++) {
            float bx = (i * 0.137f + tiempo * 0.012f * (1 + i % 3)) % 1f;
            float by = 0.25f + (i * 0.211f % 0.6f);
            float px = bx * w + MathUtils.sin(tiempo * 1.3f + i) * 25f;
            float py = by * h + MathUtils.sin(tiempo * 2f + i * 2f) * 12f;
            if (i % 6 == 0) {
                float ala = Math.abs(MathUtils.sin(tiempo * 14f + i)) * 5f + 1f;
                sr.setColor(Color.valueOf(i % 12 == 0 ? "ffd23f" : "ff8fd8"));
                sr.rect(px - ala - 1, py, ala, 5);
                sr.rect(px + 1, py, ala, 5);
                sr.setColor(0.2f, 0.1f, 0.1f, 1f);
                sr.rect(px - 1, py - 1, 2, 7);
            } else {
                sr.setColor(1f, 1f, 0.85f, 0.55f);
                sr.rect(px, py, 3, 3);
            }
        }
    }

    private void flores(ShapeRenderer sr, float w) {
        String[] colores = {"ff6b9a", "ffe14d", "ffffff", "b48cff"};
        for (int i = 0; i < 16; i++) {
            float fx = w * ((i * 0.0637f + 0.03f) % 1f);
            if (!libre(fx - 4f, 10f)) {
                continue;
            }
            float tallo = 8f + (i % 3) * 3f;
            float meneo = MathUtils.sin(tiempo * 2f + i) * 1.5f;
            sr.setColor(Color.valueOf("2e8b47"));
            sr.rect(fx, alturaPiso, 2, tallo);
            sr.setColor(Color.valueOf(colores[i % colores.length]));
            sr.rect(fx - 3 + meneo, alturaPiso + tallo, 8, 6);
            sr.setColor(Color.valueOf("ffcf3a"));
            sr.rect(fx + meneo, alturaPiso + tallo + 1, 2, 3);
        }
    }

    private void castillo(ShapeRenderer sr, float x, float y) {
        sr.setColor(Color.valueOf("9fb2c6"));
        sr.rect(x, y, 150, 120);                       // muro central
        sr.rect(x - 40, y, 44, 170);                   // torre izquierda
        sr.rect(x + 146, y, 44, 200);                  // torre derecha
        sr.setColor(Color.valueOf("8a9db2"));          // sombra de las torres
        sr.rect(x - 40, y, 12, 170);
        sr.rect(x + 146, y, 12, 200);
        sr.setColor(Color.valueOf("9fb2c6"));          // almenas del muro
        for (int i = 0; i < 6; i++) {
            sr.rect(x + 6 + i * 25, y + 120, 14, 12);
        }
        sr.setColor(Color.valueOf("c0392b"));          // techos rojos
        sr.triangle(x - 46, y + 170, x - 18, y + 215, x + 10, y + 170);
        sr.triangle(x + 140, y + 200, x + 168, y + 250, x + 196, y + 200);
        sr.setColor(Color.valueOf("962d22"));
        sr.triangle(x - 18, y + 170, x - 18, y + 215, x + 10, y + 170);
        sr.triangle(x + 168, y + 200, x + 168, y + 250, x + 196, y + 200);
        // Banderas ondeando
        float ondea = MathUtils.sin(tiempo * 5f) * 3f;
        sr.setColor(Color.valueOf("5d6d7e"));
        sr.rect(x - 19, y + 215, 2, 22);
        sr.rect(x + 167, y + 250, 2, 24);
        sr.setColor(Color.valueOf("ffd23f"));
        sr.triangle(x - 17, y + 237, x - 17, y + 227, x + 2, y + 232 + ondea);
        sr.triangle(x + 169, y + 274, x + 169, y + 264, x + 188, y + 269 + ondea);
        sr.setColor(Color.valueOf("5d6d7e"));          // puerta y ventanas
        sr.rect(x + 62, y, 26, 44);
        sr.circle(x + 75, y + 44, 13);
        sr.setColor(Color.valueOf("ffe9a8"));
        sr.rect(x - 24, y + 110, 12, 20);
        sr.rect(x + 162, y + 140, 12, 20);
    }

    private void arbusto(ShapeRenderer sr, float x, float y) {
        if (!libre(x - 22f, 100f)) {
            return;
        }
        sr.circle(x, y, 22);
        sr.circle(x + 26, y + 6, 28);
        sr.circle(x + 54, y, 22);
    }

    private void hongo(ShapeRenderer sr, float x, float y, float e) {
        if (!libre(x - 30f * e, 60f * e)) {
            return;
        }
        sr.setColor(Color.valueOf("f5e6c8"));
        sr.rect(x - 7 * e, y, 14 * e, 34 * e);                // tallo
        sr.setColor(Color.valueOf("d9c8a6"));
        sr.rect(x - 7 * e, y, 4 * e, 34 * e);
        sr.setColor(Color.valueOf("c0392b"));
        sr.circle(x, y + 42 * e, 28 * e);                     // sombrero
        sr.setColor(Color.valueOf("e74c3c"));
        sr.circle(x + 4 * e, y + 46 * e, 20 * e);
        sr.setColor(Color.WHITE);                             // lunares
        sr.circle(x - 12 * e, y + 46 * e, 5 * e);
        sr.circle(x + 8 * e, y + 54 * e, 6 * e);
        sr.circle(x + 15 * e, y + 40 * e, 4 * e);
    }
}
