# Integration — Proyecto Final de Programación Orientada a Objetos

**Videojuego de plataformas 2D desarrollado en Java con LibGDX y un sistema de dificultad adaptativa utilizando Java Reflection, Scala y SQLite mediante JDBC.**

## 1. Descripción del proyecto

Integration es un videojuego de plataformas y combate en 2D, desarrollado como proyecto final del curso de Programación Orientada a Objetos de la Universidad Tecnológica del Perú.

El jugador puede elegir entre tres héroes: Guerrero, Mago y Arquero. Cada personaje cuenta con habilidades especiales y debe superar escenarios con plataformas, obstáculos y enemigos hasta enfrentarse al jefe final, el Rey Sombrío.

La característica principal del proyecto es un sistema adaptativo que analiza el rendimiento del jugador y selecciona automáticamente una estrategia mediante Java Reflection. Una de las estrategias está implementada en Scala y se ejecuta internamente en la misma JVM que Java.

## 2. Objetivos

- Desarrollar un videojuego 2D utilizando Java y LibGDX.
- Aplicar encapsulamiento, herencia, abstracción y polimorfismo.
- Implementar personajes, enemigos, escenarios, habilidades y potenciadores.
- Medir el rendimiento del jugador mediante estadísticas.
- Utilizar Java Reflection para cargar estrategias dinámicamente.
- Integrar componentes desarrollados en Java y Scala.
- Registrar decisiones adaptativas mediante JSON y SQLite con JDBC.
- Implementar pruebas automatizadas con JUnit 5 y medir su cobertura con JaCoCo.

## 3. Tecnologías utilizadas

| Tecnología | Función |
|---|---|
| Java 17 | Lenguaje principal del videojuego |
| Scala 2.13.18 | Implementación de la estrategia experta |
| LibGDX 1.12.1 | Desarrollo del videojuego 2D |
| Java Reflection | Carga dinámica de estrategias |
| Maven | Gestión de dependencias y compilación |
| JDBC | Comunicación con la base de datos |
| SQLite | Persistencia de decisiones adaptativas |
| JSON | Registro del historial de decisiones |
| JUnit 5 | Pruebas automatizadas |
| JaCoCo | Medición de cobertura de código |
| Git y GitHub | Control de versiones y colaboración |

## 4. Características del videojuego

### 4.1. Personajes

El juego cuenta con tres personajes jugables:

- **Guerrero:** combate cuerpo a cuerpo y defensa mediante escudo.
- **Mago:** ataques mágicos y teletransporte.
- **Arquero:** ataques a distancia y desplazamiento rápido.

### 4.2. Escenarios

El videojuego incluye los escenarios Bosque, Desierto y Noche, además de la arena del jefe final.

Los escenarios contienen plataformas, obstáculos, pinchos, fosos y enemigos.

### 4.3. Enemigos y combate

El juego incorpora enemigos cuerpo a cuerpo, enemigos a distancia y un jefe final con diferentes fases de combate.

### 4.4. Potenciadores

Durante la partida pueden aparecer objetos que proporcionan ventajas al jugador, como pociones de stamina, botas de velocidad, doble salto, escudos protectores y corazones de vida.

## 5. Sistema de dificultad adaptativa

El sistema analiza el rendimiento del jugador y selecciona una estrategia que modifica su experiencia de juego.

### 5.1. Flujo de funcionamiento

```text
Eventos de la partida
        |
        v
EstadisticasJugador
        |
        v
EvaluadorRendimiento
        |
        v
SelectorEstrategia
   (Java Reflection)
        |
        v
EstrategiaAdaptativa
        |
        +-- EstrategiaNormal (Java)
        |
        +-- EstrategiaAyuda (Java)
        |
        +-- EstrategiaScala (Scala)
        |
        v
Aplicación de la estrategia
        |
        v
Registro en JSON y SQLite
```

### 5.2. Estrategias implementadas

| Rendimiento | Condición | Comportamiento |
|---|---|---|
| NORMAL | Estado por defecto | Mantiene las condiciones normales |
| NECESITA_AYUDA | Dos o más daños recibidos | Activa un escudo automático |
| EXPERTO | Diez enemigos derrotados y menos de dos daños recibidos | Reduce la velocidad un 10 % mediante Scala |

La estrategia de ayuda tiene prioridad sobre el modo experto.

### 5.3. Java Reflection

La clase `SelectorEstrategia` permite seleccionar dinámicamente una implementación de la interfaz `EstrategiaAdaptativa`.

Para ello utiliza:

```java
Class<?> clase = Class.forName(nombreClase);
Object objeto = clase.getDeclaredConstructor().newInstance();
EstrategiaAdaptativa estrategia = (EstrategiaAdaptativa) objeto;
```

Este mecanismo permite intercambiar implementaciones sin depender directamente de una estrategia concreta.

### 5.4. Integración entre Java y Scala

La clase `EstrategiaScala.scala` implementa la interfaz Java `EstrategiaAdaptativa`.

Cuando el sistema detecta rendimiento EXPERTO, establece el multiplicador de velocidad del personaje en `0.9f`.

La integración es interna: ambos lenguajes se ejecutan dentro de una misma Máquina Virtual de Java (JVM), sin iniciar procesos externos.

## 6. Registro y persistencia de datos

El sistema registra las decisiones adaptativas mediante dos mecanismos:

- **JSON:** el archivo `registro_decisiones.json` almacena el historial de decisiones.
- **SQLite:** la base de datos `registro_adaptativo.db` almacena las decisiones mediante JDBC.

La tabla `decisiones_adaptativas` contiene los siguientes campos:

| Campo | Descripción |
|---|---|
| id | Identificador único |
| fecha | Fecha y hora de la decisión |
| rendimiento | Nivel de rendimiento detectado |
| estrategia | Estrategia seleccionada |
| motivo | Justificación de la decisión |

## 7. Aplicación de Programación Orientada a Objetos

| Concepto | Aplicación |
|---|---|
| Encapsulamiento | Atributos privados o protegidos y métodos de acceso |
| Herencia | Jerarquías de personajes, enemigos, escenarios e ítems |
| Abstracción | Clases abstractas e interfaces |
| Polimorfismo | Estrategias intercambiables y comportamientos específicos |
| Composición | Escenarios y componentes que contienen otros objetos |
| Colecciones y genéricos | Listas de enemigos, elementos y decisiones |
| Programación funcional | Operaciones sobre colecciones y referencias a métodos |

Entre las clases e interfaces principales se encuentran `Personaje`, `Heroe`, `Enemigo`, `Escenario`, `Item`, `HabilidadEspecial` y `EstrategiaAdaptativa`.

## 8. Instalación y ejecución

### Requisitos

- JDK 17
- Apache Maven
- Git
- Sistema compatible con LibGDX/LWJGL3

### Clonar el repositorio

```bash
git clone https://github.com/KendoMstart/Proyecto-POO.git
cd Proyecto-POO
```

### Compilar el proyecto

```bash
.\mvnw.cmd clean compile
```

### Ejecutar el videojuego

```bash
.\mvnw.cmd -pl app exec:java "-Dexec.mainClass=ProyectoPOO.App"
```

### Probar Java Reflection y Scala

```bash
.\mvnw.cmd -pl app compile exec:java "-Dexec.mainClass=ProyectoPOO.PruebaReflectionScala"
```

### Consultar los registros SQLite

```bash
.\mvnw.cmd -pl app compile exec:java "-Dexec.mainClass=ProyectoPOO.ConexionBD"
```

Maven es el sistema principal de compilación utilizado para integrar Java, Scala y SQLite.

## 9. Pruebas y cobertura de código

Se implementaron pruebas automatizadas utilizando JUnit 5 y Maven Surefire.

Para ejecutar las pruebas y generar el reporte de cobertura:

```bash
.\mvnw.cmd clean verify
```

### Resultados

| Métrica | Resultado |
|---|---|
| Pruebas automatizadas | 3 |
| Pruebas aprobadas | 3 |
| Fallos | 0 |
| Errores | 0 |
| Resultado de Maven | BUILD SUCCESS |
| Cobertura de instrucciones del método `evaluar()` | 100 % |
| Cobertura global de instrucciones | 0,41 % aproximadamente |

La cobertura general es reducida porque las pruebas automatizadas actuales se concentran en el evaluador del sistema adaptativo.

### Evidencias

- [Reporte de pruebas](docs/reporte_pruebas.md)
- [Evidencia de compilación](docs/evidencias/prueba_compilacion.txt)
- [Evidencia de Reflection y Scala](docs/evidencias/prueba_reflection_scala.txt)
- [Evidencia de JDBC y SQLite](docs/evidencias/prueba_jdbc_sqlite.txt)
- [Reporte de cobertura JaCoCo](docs/evidencias/jacoco/index.html)

## 10. Integrantes del proyecto

**Mario Andrés Carrasco Bustos**

Desarrollo de escenarios, plataformas, elementos del mapa y animación de personajes.

**Jeremy Huanca Choque**

Desarrollo de habilidades, potenciadores, sistema de stamina y sistema adaptativo con Java Reflection, Scala y JDBC.

**Jim Walter Huamani Huanca**

Desarrollo de la estructura inicial, selección de personajes, enemigos, jefe final y elementos audiovisuales.

El proyecto se desarrolló colaborativamente mediante Git y GitHub, utilizando ramas, commits y Pull Requests.

## 11. Documentación

El repositorio incluye un reporte de pruebas, evidencias de compilación, pruebas de integración y un informe de cobertura de código.

La documentación de arquitectura y los diagramas UML complementan la descripción de las principales clases y relaciones del sistema.

## 12. Información académica

**Universidad:** Universidad Tecnológica del Perú

**Curso:** Programación Orientada a Objetos

**Proyecto:** Integration

**Año:** 2026

---

**Integration — Proyecto académico de Programación Orientada a Objetos.**