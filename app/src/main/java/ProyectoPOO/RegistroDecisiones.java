package ProyectoPOO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import com.badlogic.gdx.Gdx;

public class RegistroDecisiones {

    private final List<String> decisiones = new ArrayList<>();

    public void registrar(String rendimiento, String estrategia, String motivo) {

        String registro = LocalDateTime.now()
                + " | Rendimiento: " + rendimiento
                + " | Estrategia: " + estrategia
                + " | Motivo: " + motivo;

        decisiones.add(registro);

        System.out.println("Decision adaptativa: " + registro);
    }

    public List<String> getDecisiones() {
        return new ArrayList<>(decisiones);
    }
    
   // Convertir el historial a JSON estándar
    public String convertirAJson() {
        Json json = new Json();

        // Usar JSON estándar, con comillas y comas
        json.setOutputType(JsonWriter.OutputType.json);

        String[] registros = decisiones.toArray(new String[0]);

        return json.prettyPrint(registros);
    }
    
    // Guardar el historial de decisiones en un archivo JSON
    public void guardarEnArchivo() {

        String contenidoJson = convertirAJson();

        Gdx.files.local("registro_decisiones.json")
                .writeString(contenidoJson, false, "UTF-8");

        System.out.println("Historial de decisiones guardado en JSON");
    }
}
