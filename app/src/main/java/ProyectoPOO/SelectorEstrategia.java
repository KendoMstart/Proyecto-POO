
package ProyectoPOO;

public class SelectorEstrategia {

    public EstrategiaAdaptativa seleccionar(String rendimiento) {

        String nombreClase;

        switch (rendimiento) {
            case "NECESITA_AYUDA":
                nombreClase = "ProyectoPOO.EstrategiaAyuda";
                break;

            case "EXPERTO":
                nombreClase = "ProyectoPOO.EstrategiaScala";
                break;

            default:
                nombreClase = "ProyectoPOO.EstrategiaNormal";
                break;
        }

        try {
            // Buscar la clase por su nombre
            Class<?> clase = Class.forName(nombreClase);

            // Crear un objeto usando Java Reflection
            Object objeto = clase.getDeclaredConstructor().newInstance();

            // Comprobar que implementa nuestra interfaz
            return (EstrategiaAdaptativa) objeto;

        } catch (ReflectiveOperationException e) {
            System.out.println("Error al cargar estrategia: " + e.getMessage());

            return new EstrategiaNormal();
        }
    }
}
