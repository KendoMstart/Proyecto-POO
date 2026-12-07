# Cambios: enemigos, niveles, jefe final y apartado visual

## Cómo se juega ahora
Bosque → Desierto → Noche → Arena del jefe.
Al llegar al **borde derecho** de un mapa (manteniendo D) apareces en el **borde izquierdo** del siguiente.
En la arena del jefe los bordes no llevan a ningún lado: solo queda derrotar al **Rey Sombrío**.

| Tecla | Acción |
|---|---|
| A / D, Espacio, Shift | Moverse, saltar, correr |
| Clic izq / Clic der / Q | Ataque, especial, defensa (igual que antes) |
| ESC o P | Pausa (M en la pausa = menú principal) |
| TAB | Mostrar controles |
| 1 / 2 / 3 / 4 | Atajos de prueba: saltar a Bosque / Desierto / Noche / Jefe |
| H | Prueba de daño (como antes) |

## 1. Enemigos (2 tipos)
- `Enemigo` (clase abstracta): vida, zona de patrulla, retroceso, destello al ser golpeado, muerte animada.
- `EnemigoCuerpoACuerpo`: patrulla, persigue al verte, **levanta el arma (aviso)** y golpea.
- `EnemigoDistancia`: flota, carga su báculo y dispara bolas mágicas dirigidas; retrocede si te acercas.
- `ZonaEnemigo`: cada escenario marca **zonas específicas** (en el suelo o sobre una plataforma).
- `PaletaEnemigo`: los mismos dos tipos se visten distinto en cada mapa (trasgo/chamán, momia/hechicero, esqueleto/nigromante).
- Los ataques del jugador ya dañan: espadazo 2, onda 2, bola 1, explosión 3, flecha 1.
  El espadazo y la explosión **desvían** las bolas enemigas.
- Cada enemigo derrotado llama a `estadisticas.registrarEnemigoDerrotado()`, así que el **sistema adaptativo** ya recibe datos reales.

| Mapa | Cuerpo a cuerpo | A distancia |
|---|---|---|
| Bosque | 2 en el suelo | 1 en la isla más alta |
| Desierto | 2 en el suelo | 2 en losas altas |
| Noche | 2 en el suelo + 1 en plataforma | 1 en plataforma + 1 en el suelo |

## 2 y 3. Transición de mapas y jefe final
- `PantallaJuego.cargarNivel(...)` crea escenario, enemigos e ítems de cada mapa, con fundido y cartel de nivel.
- `EscenarioJefe`: sala volcánica con 5 plataformas de obsidiana en 3 alturas.
- `JefeFinal` (hereda de `Enemigo`), 40 de vida, ataques siempre anunciados:
  - **Embestida** (súbete a una plataforma); después queda aturdido = momento de atacar.
  - **Salto aplastante** con ondas de choque por el suelo (salta para esquivarlas).
  - **Abanico de orbes** desde la espada.
  - **Fase 2** (mitad de vida): ruge, es más rápido y añade **lluvia de meteoros** (el suelo marca dónde caen).
- `PantallaVictoria` con resumen (enemigos, golpes recibidos, tiempo).
- Game Over → "Reintentar" vuelve **al mapa donde caíste**.

## 4. Apartado visual
- Fuente pixel-art propia (`assets/pixel.fnt` + `pixel.png`, con contorno) para todo el texto.
- `Recursos`: texturas compartidas, íconos pixel-art de los power-ups, paneles y barras.
- `Efectos`: partículas, números de daño, temblor de cámara y destellos.
- Escenarios con cielo degradado y animación: nubes que se mueven, mariposas, arena al viento, estrellas que titilan, niebla, fuegos fatuos, murciélagos y brasas.
- Ataques dibujados de verdad: arco del espadazo, media luna dorada, flechas con punta y plumas, orbes brillantes, anillo de explosión, burbuja de escudo.
- Nuevo HUD: retrato, corazones, barra de energía, habilidades con recarga, power-ups activos, progreso del recorrido, barra del jefe.
- Menú principal, selector de héroe (con estadísticas y habilidades), Game Over y Victoria rediseñados.

## Otros cambios pequeños
- `Personaje`: `aplicarEmpuje`, `colocarEn`, `esInvulnerable`, `estaEnSuelo`.
- `Flecha` y `ProyectilMagico`: getters de dirección.
- `Item.dibujarFlotando(...)`: todos los ítems flotan con brillo.

---

# Segunda entrega: sonido, mapas con cámara e ítems aleatorios

## Sonido (`Sonido.java`)
- **Efectos** en `assets/sonidos/*.wav` para casi todo: salto y doble salto, cada ataque y habilidad de los 3 héroes,
  golpes, enemigo derrotado, jugador herido, escudo que bloquea, recoger ítem, ataques y disparos enemigos,
  rugido, embestida, aterrizaje y meteoros del jefe, paso de mapa, menús, Game Over y Victoria.
- **Música** en `assets/musica/`: `menu`, `bosque`, `desierto`, `noche` y `jefe_respaldo` (chiptune original
  generada con `herramientas/genaudio.py`, sin derechos de terceros).
- **Música del jefe:** copia tu archivo como `app/assets/musica/jefe.mp3` (también vale `.ogg` o `.wav`).
  Si existe, el juego lo usa en la pelea; si no, suena `jefe_respaldo.ogg`.
- Tecla **N**: silenciar / activar el sonido. En la pausa la música baja de volumen.
- Los enemigos que están fuera de la pantalla no se oyen.

## Mapas más grandes con cámara
- Bosque, Desierto y Noche ahora miden **3 pantallas** de ancho (3 "tramos" con plataformas nuevas).
- La cámara sigue al jugador y se detiene en los bordes del mapa; al llegar al borde derecho se pasa al siguiente.
- Fondo lejano con efecto parallax (se mueve más lento que el suelo).
- La arena del jefe sigue siendo de una sola pantalla.
- Más enemigos repartidos: Bosque 6, Desierto 6, Noche 7.
- En el panel de arriba a la derecha, un triángulo blanco marca cuánto llevas recorrido del mapa.

## Ítems aleatorios y menos frecuentes
- Cada mapa define **lugares posibles** (`puntoItemSuelo` / `puntoItemSobre`), pero al entrar solo aparecen
  **1 ítem (30% de probabilidad de 2)**, en un lugar y de un tipo al azar (`Item.aleatorio`).
- En la arena del jefe aparece 1 solo ítem al azar.
- Los enemigos normales tienen un **12%** de probabilidad de soltar un ítem al morir.

---

# Tercera entrega: parkour, tutorial por héroe y jefe mejorado

## Mapas más grandes con parkour obligatorio
- Bosque, Desierto y Noche miden ahora **5 pantallas** de ancho.
- Nuevos elementos de mapa:
  - `Foso`: hueco sin fondo. Si caes pierdes una vida y reapareces en el último lugar seguro del suelo.
    Es demasiado ancho para saltarlo de una vez: hay que usar las plataformas.
  - `PlataformaMovil`: va de lado a lado o sube y baja, y te lleva encima.
- "Piezas" de parkour reutilizables en `Escenario` (se combinan distinto en cada mapa):
  `piezaFosoEscalones`, `piezaFosoMovil`, `piezaFosoAscensor`, `piezaPinchos` (cama de pinchos con plataformas)
  y `piezaMuro` (muro más alto que un salto, con un escalón delante).
- El primer tramo de cada mapa sigue siendo tranquilo; los otros cuatro tienen parkour obligatorio.
- Las zonas de enemigos del suelo se recortan solas para no quedar encima de un foso, pinchos o muro
  (`Escenario.segmentoLibre`), y la decoración no flota sobre los huecos.

## Tutorial distinto para cada héroe
- Al empezar una partida aparece un panel "CÓMO JUGAR CON EL GUERRERO / MAGO / ARQUERO" con sus 3 habilidades
  (ícono, tecla, nombre y qué hace), un consejo propio y los controles comunes. ENTER o clic para empezar.
- Manteniendo **TAB** se vuelve a ver en cualquier momento.

## Jefe final
- **Nuevos ataques:**
  - **Pilares de sombra:** clava la espada y brotan columnas en fila hacia ti (en fase 2 también bajo tus pies).
    Cada pilar avisa con una mancha que parpadea.
  - **Rayo:** apunta a la altura donde estás y barre toda la sala; hay que cambiar de nivel (suelo / plataformas).
  - **Ataque de sombra:** se desvanece, aparece a tu espalda (marca en el suelo) y lanza un tajo.
  - **Invocación** (fase 2): llama a dos siervos de sombra.
- **Visual:** más grande, humo de sombra constante, tentáculos a sus pies, runas que laten, gemas en las hombreras;
  en fase 2 grietas de lava en la armadura y corona en llamas. La barra de vida marca la mitad (inicio de la fase 2).
- **Diálogo** (`Dialogo.java`): al entrar a la sala, el jefe cae y habla. Cada héroe responde distinto
  y el jefe le contesta según quién sea. ENTER avanza, ESC salta.
- Frases durante la pelea en un globo: al entrar en fase 2, al invocar y al ser derrotado.

---

# Cuarta entrega: alcance de proyectiles, jefe de 3 fases y pantalla completa

## Alcance de los proyectiles
- La bola mágica (520 px), las flechas (650 px) y la onda de espada (560 px) ahora tienen un **alcance máximo**
  y desaparecen con un pequeño efecto al llegar al final.
- Además se borran en cuanto salen de lo que se ve en pantalla: ya no matan enemigos desde el otro lado del mapa.

## Jefe con 3 fases
- Cada fase tiene **su propia barra de vida**: fase 1 = 30, fase 2 = 30, fase 3 = 75 (2.5 veces más).
- Al vaciar la barra: el jefe cae de rodillas, hay un **diálogo** (distinto para cada héroe),
  aparece arriba el anuncio **FASE 2 / FASE 3** y la barra **se vuelve a llenar**.
- Se quitó la línea de la mitad de la barra; ahora hay tres rombos que muestran en qué fase va.
- **Fase 3** (fase final): alas de sombra, pantalla con bordes violetas y ataques nuevos:
  - **Tormenta de espadas:** 3 oleadas de espadas espectrales caen del cielo dejando un hueco libre.
  - **Marea de sombras:** una ola alta cruza toda la sala; hay que estar sobre una plataforma.
  - **Orbes guiados:** tres orbes que te persiguen durante unos segundos.
  - La **embestida rebota** en la pared y vuelve.
  - **Cada 3 ataques invoca de 2 a 4 siervos** (guerreros y lanzadores de sombra, máximo 6 a la vez).

## Pantalla completa
- Tecla **P** en cualquier pantalla: entra o sale de pantalla completa.
- La pausa ahora es solo con **ESC**.
