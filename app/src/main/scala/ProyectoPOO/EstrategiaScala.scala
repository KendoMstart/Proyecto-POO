package ProyectoPOO

class EstrategiaScala extends EstrategiaAdaptativa {

  override def getNombre(): String = {
    "ESTRATEGIA_SCALA"
  }

  override def aplicar(jugador: Personaje): Unit = {
    println("Estrategia implementada en Scala")
  }
}
