package ProyectoPOO

class EstrategiaScala extends EstrategiaAdaptativa {

  override def getNombre(): String = {
    "ESTRATEGIA_SCALA"
  }

  override def aplicar(jugador: Personaje): Unit = {

    // Aumentar ligeramente el desafío para jugadores expertos
    if (jugador != null) {
      jugador.setMultiplicadorVelocidad(0.9f)
    }

    println("Estrategia EXPERTO: velocidad reducida un 10% desde Scala")
  }
}
