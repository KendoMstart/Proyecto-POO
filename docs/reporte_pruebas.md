# Reporte de pruebas — Integration

**Proyecto:** Integration — Videojuego 2D con sistema adaptativo  
**Curso:** Programación Orientada a Objetos  
**Fecha:** 7 de diciembre de 2026  
**Tecnologías:** Java 17, Scala 2.13.18, LibGDX, Maven, Java Reflection, SQLite y JDBC.

## 1. Objetivo

Comprobar el funcionamiento de los principales componentes del videojuego, especialmente la compilación conjunta de Java y Scala, la selección dinámica de estrategias mediante Reflection y la persistencia de decisiones adaptativas mediante JDBC y SQLite.

## 2. Entorno de pruebas

- **Sistema operativo:** Windows.
- **JDK:** Java 17.
- **Compilador y gestor de dependencias:** Maven.
- **Lenguajes:** Java y Scala.
- **Base de datos:** SQLite.
- **Tipo de pruebas realizadas:** pruebas manuales de integración y ejecuciones de clases de prueba mediante Maven.

## 3. Resultados

| ID | Prueba | Resultado | Evidencia |
|---|---|---|---|
| P01 | Compilación conjunta de Java y Scala | APROBADA | `evidencias/prueba_compilacion.txt` |
| P02 | Carga dinámica de una estrategia Scala mediante Reflection | APROBADA | `evidencias/prueba_reflection_scala.txt` |
| P03 | Conexión JDBC y consulta de registros SQLite | APROBADA | `evidencias/prueba_jdbc_sqlite.txt` |
| P04 | Registro de enemigos derrotados durante una partida | APROBADA | Salida de consola observada |
| P05 | Cambio de NORMAL a NECESITA_AYUDA al recibir dos daños | APROBADA | Salida de consola y registros SQLite |
| P06 | Activación automática del escudo de ayuda | APROBADA | Salida de consola observada |
| P07 | Activación de Scala durante una partida | APROBADA CON CONDICIÓN TEMPORAL | Registro SQLite ID 29 |

## 4. Detalle de las pruebas

### P01 — Compilación conjunta

**Comando:**

```powershell
.\mvnw.cmd clean compile
```

**Resultado:** Maven compiló correctamente 59 fuentes Java y 1 fuente Scala.

**Salida relevante:**

```text
compiling 1 Scala source and 59 Java sources
BUILD SUCCESS
```

### P02 — Java Reflection y Scala

**Comando:**

```powershell
.\mvnw.cmd -pl app compile exec:java "-Dexec.mainClass=ProyectoPOO.PruebaReflectionScala"
```

**Objetivo:** Simular el rendimiento EXPERTO y comprobar que `SelectorEstrategia` carga `EstrategiaScala` mediante Reflection.

**Salida relevante:**

```text
Rendimiento detectado: EXPERTO
Clase cargada: ProyectoPOO.EstrategiaScala
Estrategia seleccionada: ESTRATEGIA_SCALA
Estrategia EXPERTO: velocidad reducida un 10% desde Scala
BUILD SUCCESS
```

**Resultado:** APROBADA.

### P03 — JDBC y SQLite

**Comando:**

```powershell
.\mvnw.cmd -pl app compile exec:java "-Dexec.mainClass=ProyectoPOO.ConexionBD"
```

**Objetivo:** Comprobar la conexión con SQLite y recuperar las decisiones persistidas en la tabla `decisiones_adaptativas`.

**Resultado:** APROBADA. La consulta mostró 29 registros, incluidos los estados NORMAL, NECESITA_AYUDA y EXPERTO.

La decisión con identificador 29 corresponde a la ejecución de la estrategia Scala durante una prueba temporal del juego.

### P04 — Registro de enemigos derrotados

**Procedimiento:** Ejecutar el videojuego, seleccionar el Arquero y derrotar enemigos utilizando sus ataques.

**Salida observada:**

```text
Enemigo derrotado. Total: 1
Rendimiento del jugador: NORMAL
```

**Resultado:** APROBADA. Se verificó que la derrota de un enemigo actualiza las estadísticas utilizadas por el sistema adaptativo.

### P05 y P06 — Estrategia de ayuda

**Procedimiento:** Durante una partida, permitir que el personaje reciba dos daños.

**Salida observada:**

```text
Daños recibidos: 2
Rendimiento del jugador: NECESITA_AYUDA
Estrategia AYUDA: escudo protector activado
```

**Resultado:** APROBADAS. El sistema seleccionó la estrategia de ayuda y activó el esc

## 8. Pruebas automatizadas con JUnit 5

Se implementaron tres pruebas automatizadas en la clase `EvaluadorRendimientoTest.java`, utilizando JUnit 5 y Maven Surefire.

Las pruebas verifican los tres niveles de rendimiento:

| Prueba | Resultado esperado | Estado |
|---|---|---|
| `jugadorNormal()` | NORMAL | APROBADA |
| `jugadorNecesitaAyuda()` | NECESITA_AYUDA | APROBADA |
| `jugadorExperto()` | EXPERTO | APROBADA |

**Comando utilizado:**

```powershell
.\mvnw.cmd clean verify
```

**Resultado obtenido:**

```text
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Los resultados automáticos se generan en `app/target/surefire-reports/`, dentro del módulo Maven `integration-app`.

## 9. Cobertura de código con JaCoCo

Se configuró JaCoCo 0.8.13 para medir la cobertura de las pruebas automatizadas.

**Resultados generales del proyecto:**

| Métrica | Resultado |
|---|---:|
| Clases analizadas | 71 |
| Instrucciones cubiertas | 153 de 37 035 (0,41 %) |
| Ramas cubiertas | 5 de 2 506 (0,20 %) |

**Resultados de `EvaluadorRendimiento`:**

| Elemento | Instrucciones | Ramas |
|---|---:|---:|
| Método `evaluar()` | 100 % | 83 % |
| Constructor | 100 % | No aplica |
| Método `main()` | 0 % | 0 % |
| Total de la clase | 44 % | 62 % |

El método `evaluar()` alcanzó un 100 % de cobertura de instrucciones, demostrando que las pruebas ejecutan su lógica principal.

La cobertura global es reducida porque todavía no existen pruebas automatizadas para la mayoría de las clases del videojuego.

**Evidencia:** `docs/evidencias/jacoco/index.html`.

## 10. Estado de validación

Las pruebas automatizadas y las ejecuciones manuales demuestran el funcionamiento de los principales componentes del sistema adaptativo.

Se confirma la ejecución correcta de las pruebas JUnit, la integración Java–Scala, la selección dinámica de estrategias mediante Reflection y el almacenamiento de decisiones mediante JDBC y SQLite.

La cobertura global obtenida no representa una validación exhaustiva de todas las funcionalidades del videojuego. Se recomienda ampliar las pruebas automatizadas para mejorarla.