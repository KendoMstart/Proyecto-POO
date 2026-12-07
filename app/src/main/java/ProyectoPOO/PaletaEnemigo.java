package ProyectoPOO;

import com.badlogic.gdx.graphics.Color;

/**
 * Colores de los enemigos según el mapa. Los dos tipos de enemigo son los
 * mismos en los tres niveles, pero cada mapa los "viste" distinto:
 * Bosque = trasgos y chamanes, Desierto = momias y hechiceros de arena,
 * Noche = esqueletos y nigromantes.
 */
public class PaletaEnemigo {

    public final String nombreCuerpoACuerpo;
    public final String nombreDistancia;

    public final Color piel;        // cara / manos
    public final Color ropa;        // torso / túnica
    public final Color ropaOscura;  // sombras, piernas
    public final Color acento;      // cinturón, capucha, detalles
    public final Color ojos;        // ojos brillantes
    public final Color arma;        // hoja o garrote
    public final Color magia;       // proyectiles del enemigo a distancia

    public PaletaEnemigo(String nombreCuerpoACuerpo, String nombreDistancia,
                         String piel, String ropa, String ropaOscura, String acento,
                         String ojos, String arma, String magia) {
        this.nombreCuerpoACuerpo = nombreCuerpoACuerpo;
        this.nombreDistancia = nombreDistancia;
        this.piel = Color.valueOf(piel);
        this.ropa = Color.valueOf(ropa);
        this.ropaOscura = Color.valueOf(ropaOscura);
        this.acento = Color.valueOf(acento);
        this.ojos = Color.valueOf(ojos);
        this.arma = Color.valueOf(arma);
        this.magia = Color.valueOf(magia);
    }

    public static PaletaEnemigo bosque() {
        return new PaletaEnemigo("Trasgo", "Chamán",
            "6fbf4a", "7a5230", "4a3020", "c9a227", "ffef5a", "8b5a2b", "7dff6a");
    }

    public static PaletaEnemigo desierto() {
        return new PaletaEnemigo("Momia", "Hechicero",
            "e8dcc0", "c9b791", "8f7b55", "c0392b", "ff7b29", "d6d6d6", "ff9a3c");
    }

    public static PaletaEnemigo noche() {
        return new PaletaEnemigo("Esqueleto", "Nigromante",
            "e9e6da", "3d3f5c", "26283d", "8e44ad", "4dfcff", "9aa3b5", "c86bff");
    }

    /** Siervos de sombra que invoca el jefe (se dibujan como esqueletos oscuros). */
    public static PaletaEnemigo sombra() {
        return new PaletaEnemigo("Esqueleto", "Nigromante",
            "6a5a80", "2a1f36", "17111f", "ff4d6d", "ff3b3b", "c7ccd9", "ff4d6d");
    }

    public static PaletaEnemigo jefe() {
        return new PaletaEnemigo("Rey Sombrío", "Rey Sombrío",
            "2b2433", "3b2f4a", "1b1522", "ffcf3a", "ff3b3b", "c7ccd9", "ff4d6d");
    }
}
