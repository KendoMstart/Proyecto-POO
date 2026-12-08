# Arquitectura del proyecto Integration

## 1. Introducción

Integration es un videojuego de plataformas 2D desarrollado en Java con LibGDX como proyecto final del curso de Programación Orientada a Objetos.

La arquitectura está organizada mediante clases, interfaces, herencia, composición y polimorfismo. Además, incluye un sistema de dificultad adaptativa que utiliza Java Reflection para intercambiar estrategias desarrolladas en Java y Scala.

## 2. Arquitectura general

El proyecto se divide en los siguientes componentes:

| Componente | Responsabilidad |
|---|---|
| Pantallas y control | Gestionar el menú, selección de personaje, partida y resultados |
| Personajes | Administrar movimiento, salud, stamina, ataques y habilidades |
| Escenarios | Gestionar mapas, plataformas, obstáculos y zonas de enemigos |
| Enemigos | Implementar comportamientos de combate y jefe final |
| Ítems | Proporcionar potenciadores y recuperación de recursos |
| Sistema adaptativo | Analizar el rendimiento y seleccionar estrategias |
| Persistencia | Registrar decisiones en JSON y SQLite |

La clase `PantallaJuego` coordina gran parte de la ejecución durante una partida.

## 3. Jerarquía de personajes

La arquitectura de los personajes utiliza la siguiente relación de herencia:

```text
Personaje
   |
   +-- Heroe
         |
         +-- PRS1 (Guerrero)
         +-- PRS2 (Mago)
         +-- PRS3 (Arquero)
```

`Personaje` contiene las características compartidas, como posición, movimiento, vidas, stamina, salto y defensa.

`Heroe` amplía esas funcionalidades con características visuales y animaciones.

Las clases `PRS1`, `PRS2` y `PRS3` representan a los personajes jugables.

Las habilidades especiales se organizan mediante la interfaz `HabilidadEspecial`, que permite implementar comportamientos específicos para cada personaje.

## 4. Jerarquía de enemigos

Los enemigos se organizan utilizando una clase abstracta:

```text
Enemigo
   |
   +-- EnemigoCuerpoACuerpo
   +-- EnemigoDistancia
   +-- JefeFinal
```

`Enemigo` define atributos y comportamientos compartidos, como salud, posición, movimiento y recepción de daño.

Las clases hijas implementan sus propias características de ataque e inteligencia artificial.

El jefe final incorpora un sistema de combate dividido en fases.

Esta organización demuestra herencia, abstracción y polimorfismo.

## 5. Escenarios y elementos del mapa

Los escenarios comparten una clase base denominada `Escenario`.

```text
Escenario
   |
   +-- EscenarioPradera
   +-- EscenarioDesierto
   +-- EscenarioNoche
   +-- EscenarioJefe
```

Cada escenario define su distribución de plataformas, obstáculos, zonas de enemigos y elementos visuales.

Los objetos del mapa se organizan mediante la clase base `ElementoMapa`.

```text
ElementoMapa
   |
   +-- Plataforma
   |      |
   |      +-- PlataformaMovil
   +-- BloqueSolido
   +-- Pinchos
   +-- Foso
```

Cada elemento puede responder de forma diferente a las interacciones y colisiones con el jugador.

## 6. Sistema de ítems

La clase abstracta `Item` permite representar objetos que proporcionan efectos al jugador.

Entre las implementaciones se encuentran:

- `PocionStamina`
- `BotasVelocidad`
- `PlumaDobleSalto`
- `EscudoProtector`
- `CorazonVida`

Cada ítem implementa su propio comportamiento al ser recogido, aplicando polimorfismo.

## 7. Sistema de dificultad adaptativa

El sistema adaptativo permite modificar determinados comportamientos según el desempeño del jugador.

### 7.1. Componentes

| Clase | Responsabilidad |
|---|---|
| `EstadisticasJugador` | Registrar daños recibidos y enemigos derrotados |
| `EvaluadorRendimiento` | Clasificar el rendimiento |
| `SelectorEstrategia` | Seleccionar y cargar estrategias mediante Reflection |
| `EstrategiaAdaptativa` | Definir el contrato común |
| `EstrategiaNormal` | Mantener el comportamiento normal |
| `EstrategiaAyuda` | Activar un escudo protector |
| `EstrategiaScala` | Reducir la velocidad del personaje un 10 % |
| `RegistroDecisiones` | Registrar decisiones y exportarlas a JSON |
| `ConexionBD` | Guardar decisiones en SQLite mediante JDBC |

### 7.2. Flujo

```text
PantallaJuego
     |
     v
EstadisticasJugador
     |
     v
EvaluadorRendimiento
     |
     v
SelectorEstrategia
     |
     v
Java Reflection
     |
     v
EstrategiaAdaptativa
     |
     +-- EstrategiaNormal (Java)
     +-- EstrategiaAyuda (Java)
     +-- EstrategiaScala (Scala)
     |
     v
Personaje
     |
     v
RegistroDecisiones y ConexionBD
```

### 7.3. Reglas de adaptación

| Rendimiento | Condición | Estrategia |
|---|---|---|
| NORMAL | Caso por defecto | Comportamiento normal |
| NECESITA_AYUDA | Dos o más daños recibidos | Escudo automático |
| EXPERTO | Diez enemigos derrotados y menos de dos daños recibidos | Reducción de velocidad mediante Scala |

La estrategia de ayuda tiene prioridad cuando el jugador acumula dos o más daños.

## 8. Java Reflection e integración con Scala

La interfaz Java `EstrategiaAdaptativa` define los métodos:

```java
String getNombre();
void aplicar(Personaje jugador);
```

`SelectorEstrategia` utiliza Reflection para localizar y crear implementaciones en tiempo de ejecución:

```java
Class<?> clase = Class.forName(nombreClase);
Object objeto = clase.getDeclaredConstructor().newInstance();
return (EstrategiaAdaptativa) objeto;
```

La estrategia experta está implementada en `EstrategiaScala.scala`, que cumple el mismo contrato Java.

Java y Scala se compilan a bytecode y se ejecutan dentro de la misma JVM. Por tanto, la integración es interna y no requiere ejecutar procesos externos.

## 9. Registro y persistencia

Cada cambio de rendimiento puede generar un registro con la fecha, el nivel detectado, la estrategia seleccionada y el motivo.

El sistema utiliza dos mecanismos:

- `RegistroDecisiones`: exportación del historial a `registro_decisiones.json`.
- `ConexionBD`: almacenamiento en la tabla `decisiones_adaptativas` de SQLite mediante JDBC y `PreparedStatement`.

La tabla contiene las columnas `id`, `fecha`, `rendimiento`, `estrategia` y `motivo`.

## 10. Principios de Programación Orientada a Objetos

| Principio | Aplicación |
|---|---|
| Encapsulamiento | Atributos privados o protegidos y métodos de acceso |
| Herencia | Jerarquías de personajes, enemigos, escenarios e ítems |
| Abstracción | Clases abstractas e interfaces |
| Polimorfismo | Estrategias y comportamientos diferentes bajo contratos comunes |

También se utilizan relaciones de composición, colecciones, genéricos y operaciones funcionales para organizar los elementos del videojuego.

## 11. Pruebas y calidad

La arquitectura adaptativa se verificó mediante pruebas manuales de integración y pruebas automatizadas con JUnit 5.

Las pruebas JUnit verifican los estados NORMAL, NECESITA_AYUDA y EXPERTO.

JaCoCo se utiliza para generar informes de cobertura.

Para ejecutar las pruebas y generar el reporte:

```bash
mvn clean verify
```

Los resultados y evidencias se encuentran en:

- [Reporte de pruebas](reporte_pruebas.md)
- [Evidencias de ejecución](evidencias/)
- [Reporte JaCoCo](evidencias/jacoco/index.html)

## 12. Conclusión

La arquitectura de Integration permite organizar y reutilizar las funcionalidades del videojuego mediante Programación Orientada a Objetos.

El sistema adaptativo incorpora selección dinámica de estrategias con Java Reflection, interoperabilidad Java–Scala dentro de una misma JVM y persistencia de decisiones mediante JSON y JDBC.

Esta estructura facilita la incorporación de nuevas estrategias y funcionalidades sin reemplazar la lógica principal del juego.