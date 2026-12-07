package ProyectoPOO;

/**
 * Zona específica de un mapa donde aparece y patrulla un enemigo.
 * Puede estar en el suelo (entre dos fracciones del ancho de pantalla)
 * o encima de una plataforma (toda su superficie).
 */
public class ZonaEnemigo {

    public enum Tipo { CUERPO_A_CUERPO, DISTANCIA }

    private final Tipo tipo;
    private final float fraccionInicio;
    private final float fraccionFin;
    private final ElementoMapa plataforma;   // null = suelo

    private ZonaEnemigo(Tipo tipo, float fraccionInicio, float fraccionFin, ElementoMapa plataforma) {
        this.tipo = tipo;
        this.fraccionInicio = fraccionInicio;
        this.fraccionFin = fraccionFin;
        this.plataforma = plataforma;
    }

    public static ZonaEnemigo enSuelo(Tipo tipo, float fraccionInicio, float fraccionFin) {
        return new ZonaEnemigo(tipo, fraccionInicio, fraccionFin, null);
    }

    public static ZonaEnemigo enPlataforma(Tipo tipo, ElementoMapa plataforma) {
        return new ZonaEnemigo(tipo, 0f, 0f, plataforma);
    }

    /** Crea el enemigo de esta zona con las medidas actuales de la pantalla. */
    public Enemigo crear(Escenario escenario, float anchoPantalla, float alturaPiso, PaletaEnemigo paleta) {
        float izq;
        float der;
        float suelo;
        if (plataforma == null) {
            // En el suelo: recortar la zona para que no cruce fosos, pinchos ni muros
            float[] libre = escenario.segmentoLibre(fraccionInicio * anchoPantalla,
                fraccionFin * anchoPantalla, anchoPantalla, 140f);
            if (libre == null) {
                return null;
            }
            izq = libre[0];
            der = libre[1];
            suelo = alturaPiso;
        } else {
            izq = plataforma.getX(anchoPantalla);
            der = izq + plataforma.getAncho();
            suelo = alturaPiso + plataforma.getAlturaSuperior();
        }
        float centro = (izq + der) / 2f;
        if (tipo == Tipo.DISTANCIA) {
            return new EnemigoDistancia(centro - 20f, suelo, izq, der, paleta);
        }
        return new EnemigoCuerpoACuerpo(centro - 22f, suelo, izq, der, paleta);
    }
}
