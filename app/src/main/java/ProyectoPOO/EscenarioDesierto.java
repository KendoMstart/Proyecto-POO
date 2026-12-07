package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/**
 * Nivel 2: desierto de ruinas antiguas, con pirámides, dunas, losas de
 * arenisca flotantes, un pilar con jeroglíficos y rocas afiladas.
 * Enemigos: momias con cimitarra y hechiceros de arena en las losas altas.
 */
public class EscenarioDesierto extends Escenario {

    public EscenarioDesierto() {
        super("Desierto", "f39c4a", "ffe0a3", "e0b872", 100f, 5);
        final ZonaEnemigo.Tipo MELEE = ZonaEnemigo.Tipo.CUERPO_A_CUERPO;
        final ZonaEnemigo.Tipo RANGO = ZonaEnemigo.Tipo.DISTANCIA;

        // ---- Tramo 1: losas en zigzag ----
        Plataforma primera = agregar(new Plataforma(t(0, 0.17f),  95f, 140f, Plataforma.Estilo.ARENA));
        Plataforma segunda = agregar(new Plataforma(t(0, 0.30f), 170f, 140f, Plataforma.Estilo.ARENA));
        Plataforma trampa = agregar(new Plataforma(t(0, 0.43f),  95f, 200f, Plataforma.Estilo.ARENA));
        Plataforma losaMedia = agregar(new Plataforma(t(0, 0.62f), 185f, 150f, Plataforma.Estilo.ARENA));
        agregar(new Plataforma(t(0, 0.76f), 270f, 150f, Plataforma.Estilo.ARENA));
        agregar(Pinchos.sobre(trampa, 65f, 70f, 30f, Pinchos.Estilo.ROCA_AFILADA));
        agregarZona(ZonaEnemigo.enSuelo(MELEE, t(0, 0.22f), t(0, 0.9f)));
        agregarZona(ZonaEnemigo.enPlataforma(RANGO, segunda));

        // ---- Tramo 2: muro del templo y foso ----
        Plataforma escalonMuro = piezaMuro(t(1, 0.08f));
        Plataforma escalonFoso = piezaFosoEscalones(t(1, 0.40f));
        agregarZona(ZonaEnemigo.enSuelo(MELEE, t(1, 0.0f), t(1, 0.4f)));

        // ---- Tramo 3: gran grieta con plataforma móvil ----
        Plataforma premio = piezaFosoMovil(t(2, 0.20f));
        agregarZona(ZonaEnemigo.enPlataforma(RANGO, premio));
        agregarZona(ZonaEnemigo.enSuelo(MELEE, t(2, 0.0f), t(2, 0.2f)));

        // ---- Tramo 4: rocas afiladas y ascensor ----
        Plataforma sobreRocas = piezaPinchos(t(3, 0.08f));
        Plataforma tras = piezaFosoAscensor(t(3, 0.48f));
        agregarZona(ZonaEnemigo.enSuelo(MELEE, t(2, 0.8f), t(3, 0.1f)));
        agregarZona(ZonaEnemigo.enPlataforma(RANGO, tras));

        // ---- Tramo 5: último foso y salida ----
        Plataforma fin = piezaFosoEscalones(t(4, 0.14f));
        agregar(new BloqueSolido(t(4, 0.905f), 0f, 40f, 100f, BloqueSolido.Estilo.PILAR_ARENA));
        agregarZona(ZonaEnemigo.enSuelo(MELEE, t(4, 0.5f), t(4, 0.9f)));

        // Lugares posibles para ítems
        puntoItemSobre(primera);
        puntoItemSobre(losaMedia);
        puntoItemSobre(escalonMuro);
        puntoItemSobre(escalonFoso);
        puntoItemSobre(premio);
        puntoItemSobre(sobreRocas);
        puntoItemSobre(fin);
        puntoItemSuelo(t(0, 0.12f));
    }

    @Override
    protected Plataforma.Estilo estiloPlataforma() { return Plataforma.Estilo.ARENA; }

    @Override
    protected BloqueSolido.Estilo estiloMuro() { return BloqueSolido.Estilo.PILAR_ARENA; }

    @Override
    protected Pinchos.Estilo estiloPinchos() { return Pinchos.Estilo.ROCA_AFILADA; }

    @Override
    public String getSubtitulo() { return "NIVEL 2"; }

    @Override
    public PaletaEnemigo getPaletaEnemigos() { return PaletaEnemigo.desierto(); }

    @Override
    protected void dibujarFondo(ShapeRenderer sr, float w, float h) {
        // Sol abrasador con halo
        astro(sr, w * 0.75f, h * 0.76f, 70, Color.valueOf("fff1b8"), Color.valueOf("ffb347"));

        // Franjas de calor en el cielo
        for (int i = 0; i < 4; i++) {
            float fy = alturaPiso + 220 + i * 46;
            float desfase = MathUtils.sin(tiempo * 0.8f + i) * 30f;
            sr.setColor(1f, 0.93f, 0.75f, 0.10f);
            sr.rect(desfase - 40, fy, w + 80, 6);
        }

        // Mesetas lejanas
        sr.setColor(Color.valueOf("e7a86a"));
        sr.rect(w * 0.55f, alturaPiso, w * 0.12f, 120);
        sr.rect(w * 0.53f, alturaPiso + 112, w * 0.16f, 14);
        sr.rect(w * 0.86f, alturaPiso, w * 0.10f, 90);
        sr.rect(w * 0.845f, alturaPiso + 84, w * 0.13f, 12);

        // Pirámides lejanas con cara iluminada y cara en sombra
        piramide(sr, w * 0.20f, alturaPiso, 190, w * 0.12f);
        piramide(sr, w * 0.34f, alturaPiso, 120, w * 0.08f);
        piramide(sr, w * 0.45f, alturaPiso, 70, w * 0.05f);

        // Dunas
        sr.setColor(Color.valueOf("e8b76a"));
        sr.circle(w * 0.18f, alturaPiso - 20, 210, 50);
        sr.circle(w * 0.70f, alturaPiso - 30, 260, 50);
        sr.setColor(Color.valueOf("d9a352"));
        sr.circle(w * 0.45f, alturaPiso - 10, 150, 44);
        sr.circle(w * 0.95f, alturaPiso - 10, 130, 44);
    }

    private void piramide(ShapeRenderer sr, float cx, float base, float alto, float mitad) {
        sr.setColor(Color.valueOf("d6a05a"));
        sr.triangle(cx - mitad, base, cx, base + alto, cx + mitad, base);
        sr.setColor(Color.valueOf("b07a3a"));
        sr.triangle(cx, base, cx, base + alto, cx + mitad, base);
        sr.setColor(Color.valueOf("c08a4a"));
        for (int i = 1; i < 6; i++) {
            float k = i / 6f;
            float yy = base + alto * k;
            float m = mitad * (1f - k);
            sr.rect(cx - m, yy, m * 2f, 2f);
        }
    }

    @Override
    protected void dibujarDecoracion(ShapeRenderer sr, float w, float h) {
        sr.setColor(Color.valueOf("c8923f"));
        sr.rect(0, alturaPiso - 12, w, 12);
        sr.setColor(Color.valueOf("f3d08f"));
        sr.rect(0, alturaPiso - 3, w, 3);
        // Ondas de arena en el suelo
        sr.setColor(Color.valueOf("cfa25c"));
        for (int i = 0; i < 12; i++) {
            float ox = w * ((i * 0.083f + 0.02f) % 1f);
            float oy = 20f + (i * 23 % 50);
            sr.rect(ox, oy, 40, 3);
            sr.rect(ox + 10, oy + 3, 22, 3);
        }

        cactus(sr, w * 0.25f, alturaPiso, 120);
        cactus(sr, w * 0.55f, alturaPiso, 90);
        cactus(sr, w * 0.955f, alturaPiso, 110);

        // Rocas
        if (libre(w * 0.40f - 26f, 70f)) {
        sr.setColor(Color.valueOf("7e5f3a"));
        sr.circle(w * 0.40f, alturaPiso, 24);
        sr.circle(w * 0.40f + 26, alturaPiso, 16);
        sr.setColor(Color.valueOf("9a7a4f"));
        sr.circle(w * 0.40f - 6, alturaPiso + 8, 10);
        }
        if (!libre(w * 0.08f - 36f, 72f)) {
            return;
        }

        // Cráneo de bestia semienterrado
        sr.setColor(Color.valueOf("efe6d2"));
        sr.circle(w * 0.08f, alturaPiso + 6, 20);
        sr.rect(w * 0.08f - 12, alturaPiso - 8, 24, 10);
        sr.setColor(Color.valueOf("3b2a14"));
        sr.circle(w * 0.08f - 7, alturaPiso + 9, 5);
        sr.circle(w * 0.08f + 7, alturaPiso + 9, 5);
        sr.setColor(Color.valueOf("efe6d2"));
        sr.triangle(w * 0.08f - 18, alturaPiso + 18, w * 0.08f - 34, alturaPiso + 34, w * 0.08f - 12, alturaPiso + 24);
        sr.triangle(w * 0.08f + 18, alturaPiso + 18, w * 0.08f + 34, alturaPiso + 34, w * 0.08f + 12, alturaPiso + 24);
    }

    @Override
    public void dibujarAmbiente(ShapeRenderer sr, float w, float h) {
        // Granos de arena arrastrados por el viento
        for (int i = 0; i < 40; i++) {
            float vel = 0.05f + (i % 5) * 0.025f;
            float px = ((i * 0.071f + tiempo * vel) % 1.1f) * w - 0.05f * w;
            float py = alturaPiso + (i * 37 % 260) + MathUtils.sin(tiempo * 3f + i) * 8f;
            sr.setColor(1f, 0.9f, 0.65f, 0.45f);
            sr.rect(px, py, i % 3 == 0 ? 6 : 3, 2);
        }
    }

    private void cactus(ShapeRenderer sr, float x, float y, float alto) {
        if (!libre(x - 24f, 70f)) {
            return;
        }
        sr.setColor(Color.valueOf("1e8449"));
        sr.rect(x, y, 22, alto);                      // tronco
        sr.circle(x + 11, y + alto, 11);              // punta
        sr.rect(x - 22, y + alto * 0.45f, 22, 12);    // brazo izquierdo
        sr.rect(x - 22, y + alto * 0.45f, 12, alto * 0.30f);
        sr.rect(x + 22, y + alto * 0.30f, 22, 12);    // brazo derecho
        sr.rect(x + 32, y + alto * 0.30f, 12, alto * 0.35f);
        sr.setColor(Color.valueOf("27ae60"));         // luz
        sr.rect(x + 4, y, 5, alto);
        sr.setColor(Color.valueOf("145a32"));         // sombra y espinas
        sr.rect(x + 16, y, 6, alto);
        for (float yy = y + 10; yy < y + alto - 6; yy += 16) {
            sr.rect(x - 2, yy, 2, 2);
            sr.rect(x + 22, yy + 8, 2, 2);
        }
    }
}
