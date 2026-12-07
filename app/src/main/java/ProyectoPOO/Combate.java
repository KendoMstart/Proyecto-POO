package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Lo que los enemigos necesitan del mundo durante un cuadro: dónde dejar
 * sus proyectiles, los efectos visuales, el tamaño de la pantalla y la forma
 * común de herir al jugador.
 */
public class Combate {

    private static final Color ROJO = Color.valueOf("ff4d4d");
    private static final Color AZUL = Color.valueOf("7fb2ff");

    public final List<ProyectilEnemigo> proyectiles = new ArrayList<>();
    /** Enemigos que aparecen durante la pelea (los siervos que invoca el jefe). */
    public final List<Enemigo> enemigosNuevos = new ArrayList<>();
    public final Efectos efectos;
    public float anchoPantalla;
    public float altoPantalla;
    public float alturaPiso;

    // Centro del jugador (para los orbes que lo persiguen)
    public float jugadorX, jugadorY;

    // Parte visible del mapa (para no oír enemigos que están fuera de la pantalla)
    public float camX = 0f;
    public float anchoVista = 99999f;

    /** Reproduce un sonido solo si ocurre cerca de lo que se ve. */
    public void sonar(String nombre, float x, float volumen) {
        if (x >= camX - 150f && x <= camX + anchoVista + 150f) {
            Sonido.reproducir(nombre, volumen, true);
        }
    }

    public Combate(Efectos efectos) {
        this.efectos = efectos;
    }

    /**
     * Hiere al jugador desde la posición origenX (lo empuja en sentido contrario).
     * Respeta la invulnerabilidad y el escudo.
     * @return true si el golpe se aplicó (aunque lo haya bloqueado el escudo)
     */
    public boolean herirJugador(Personaje p, float origenX, float fuerzaEmpuje) {
        if (p.esInvulnerable() || !p.estaVivo()) {
            return false;
        }
        int vidasAntes = p.getVidas();
        p.recibirDanio();

        float centroX = p.getX() + p.getAncho() / 2f;
        float centroY = p.getY() + p.getAlto() / 2f;
        float dir = centroX >= origenX ? 1f : -1f;
        p.aplicarEmpuje(dir * fuerzaEmpuje, 260f);

        if (p.getVidas() < vidasAntes) {
            efectos.estallido(centroX, centroY, 18, ROJO, 260f, 6f);
            efectos.texto("-1", centroX, p.getY() + p.getAlto() + 30f, ROJO, 4f);
            efectos.temblar(7f, 0.25f);
            efectos.destellar(ROJO, 0.35f);
            Sonido.reproducir("herido", 0.9f, false);
        } else {
            efectos.chispas(centroX, centroY, 16, AZUL, 280f);
            efectos.texto("¡BLOQUEO!", centroX, p.getY() + p.getAlto() + 30f, AZUL, 3f);
            efectos.temblar(3f, 0.12f);
            Sonido.reproducir("bloqueo");
        }
        return true;
    }
}
