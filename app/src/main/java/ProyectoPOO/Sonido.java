package ProyectoPOO;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.MathUtils;
import java.util.HashMap;
import java.util.Map;

/**
 * Música y efectos de sonido del juego.
 *
 * - Efectos: assets/sonidos/NOMBRE.wav (se cargan la primera vez que se usan).
 * - Música:  assets/musica/NOMBRE.ogg (o .mp3 / .wav).
 *
 * Música del jefe: si existe assets/musica/jefe.mp3 (o jefe.ogg / jefe.wav)
 * se usa ese archivo; si no, suena jefe_respaldo.ogg.
 *
 * Si el equipo no tiene audio, todo falla en silencio y el juego sigue.
 */
public final class Sonido {

    private Sonido() {}

    private static final Map<String, Sound> efectos = new HashMap<>();
    private static final Map<String, Long> ultimoUso = new HashMap<>();
    private static Music musicaActual;
    private static String nombreMusica = "";
    private static boolean audioRoto = false;

    public static float volumenEfectos = 0.7f;
    public static float volumenMusica = 0.45f;
    private static boolean silenciado = false;

    // ------------------------------------------------------------------
    // Efectos
    // ------------------------------------------------------------------
    public static void reproducir(String nombre) {
        reproducir(nombre, 1f, true);
    }

    /**
     * @param volumen    0..1 (se multiplica por volumenEfectos)
     * @param variarTono cambia un poco el tono para que no suene repetitivo
     */
    public static void reproducir(String nombre, float volumen, boolean variarTono) {
        if (silenciado || audioRoto || Gdx.audio == null) {
            return;
        }
        // Evitar que el mismo sonido se dispare muchas veces en el mismo instante
        long ahora = System.currentTimeMillis();
        Long antes = ultimoUso.get(nombre);
        if (antes != null && ahora - antes < 40) {
            return;
        }
        ultimoUso.put(nombre, ahora);

        Sound s = obtener(nombre);
        if (s != null) {
            try {
                float tono = variarTono ? MathUtils.random(0.92f, 1.08f) : 1f;
                s.play(volumen * volumenEfectos, tono, 0f);
            } catch (Exception e) {
                audioRoto = true;
            }
        }
    }

    private static Sound obtener(String nombre) {
        if (efectos.containsKey(nombre)) {
            return efectos.get(nombre);
        }
        Sound s = null;
        try {
            FileHandle f = Gdx.files.internal("sonidos/" + nombre + ".wav");
            if (f.exists()) {
                s = Gdx.audio.newSound(f);
            } else {
                System.out.println("Sonido no encontrado: " + nombre);
            }
        } catch (Exception e) {
            System.out.println("No se pudo cargar el sonido " + nombre + ": " + e.getMessage());
        }
        efectos.put(nombre, s);   // se guarda aunque sea null para no reintentar
        return s;
    }

    // ------------------------------------------------------------------
    // Música
    // ------------------------------------------------------------------
    /** Cambia la música (en bucle). Si ya está sonando la misma, no hace nada. */
    public static void musica(String nombre) {
        musica(nombre, true);
    }

    public static void musica(String nombre, boolean enBucle) {
        if (nombre.equals(nombreMusica) && musicaActual != null) {
            return;
        }
        detenerMusica();
        nombreMusica = nombre;
        if (audioRoto || Gdx.audio == null) {
            return;
        }
        FileHandle archivo = buscarMusica(nombre);
        if (archivo == null) {
            System.out.println("Música no encontrada: " + nombre);
            return;
        }
        try {
            musicaActual = Gdx.audio.newMusic(archivo);
            musicaActual.setLooping(enBucle);
            musicaActual.setVolume(silenciado ? 0f : volumenMusica);
            musicaActual.play();
            System.out.println("Música: " + archivo.name());
        } catch (Exception e) {
            System.out.println("No se pudo reproducir " + archivo.name() + ": " + e.getMessage());
            musicaActual = null;
        }
    }

    private static FileHandle buscarMusica(String nombre) {
        String[] extensiones = {".mp3", ".ogg", ".wav"};
        for (String ext : extensiones) {
            FileHandle f = Gdx.files.internal("musica/" + nombre + ext);
            if (f.exists()) {
                return f;
            }
        }
        // Respaldo generado (por ejemplo jefe_respaldo.ogg)
        for (String ext : extensiones) {
            FileHandle f = Gdx.files.internal("musica/" + nombre + "_respaldo" + ext);
            if (f.exists()) {
                return f;
            }
        }
        return null;
    }

    public static void detenerMusica() {
        if (musicaActual != null) {
            try {
                musicaActual.stop();
                musicaActual.dispose();
            } catch (Exception ignored) {
            }
            musicaActual = null;
        }
        nombreMusica = "";
    }

    /** Baja la música (por ejemplo en la pausa). */
    public static void atenuarMusica(boolean atenuar) {
        if (musicaActual != null) {
            musicaActual.setVolume(silenciado ? 0f : (atenuar ? volumenMusica * 0.35f : volumenMusica));
        }
    }

    /** Activa o desactiva todo el sonido (tecla N). */
    public static void alternarSilencio() {
        silenciado = !silenciado;
        if (musicaActual != null) {
            musicaActual.setVolume(silenciado ? 0f : volumenMusica);
        }
    }

    public static boolean estaSilenciado() {
        return silenciado;
    }
}
