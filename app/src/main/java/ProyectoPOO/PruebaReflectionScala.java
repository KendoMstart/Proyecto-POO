package ProyectoPOO;

public class PruebaReflectionScala {

    public static void main(String[] args) {

        SelectorEstrategia selector = new SelectorEstrategia();

        // Solicitar la estrategia EXPERTO
        EstrategiaAdaptativa estrategia =
                selector.seleccionar("EXPERTO");

        System.out.println(
                "Clase cargada: " + estrategia.getClass().getName()
        );

        System.out.println(
                "Estrategia seleccionada: " + estrategia.getNombre()
        );

        // No necesitamos un personaje para esta prueba,
        // porque actualmente la estrategia Scala solo imprime un mensaje.
        estrategia.aplicar(null);
    }
}
