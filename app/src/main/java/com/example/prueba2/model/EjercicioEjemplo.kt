package com.example.prueba2.model



data class EjercicioEjemplo(
    val pregunta: String,
    val imagen: String,
    val alternativas: List<String>
)

fun obtenerEjercicio(asignatura: String): EjercicioEjemplo = when (asignatura) {
    "Lenguaje y Comunicación" -> EjercicioEjemplo(
        "¿Cuál es la vocal A?", "🔤  A   E   I", listOf("A", "E", "I")
    )
    "Matemática" -> EjercicioEjemplo(
        "¿Cuántas manzanas hay?", "🍎 🍎\n🍎 🍎", listOf("3", "4", "5")
    )
    "Ciencias Naturales" -> EjercicioEjemplo(
        "¿Cuál de estos es un ser vivo?", "🌳    🚗    🪑",
        listOf("Árbol", "Auto", "Silla")
    )
    "Historia" -> EjercicioEjemplo(
        "¿Quién ayuda a apagar incendios?", "🚒  👩‍🚒",
        listOf("Bomberos", "Dentistas", "Panaderos")
    )
    else -> EjercicioEjemplo("Selecciona una respuesta", "📚", listOf("A", "B", "C"))
}

fun obtenerObjetivo(asignatura: String): String = when (asignatura) {
    "Lenguaje y Comunicación" -> "Reconocer e identificar las vocales."
    "Matemática" -> "Reconocer y contar números del 1 al 10."
    "Ciencias Naturales" -> "Identificar seres vivos del entorno."
    "Historia" -> "Reconocer personas que ayudan a la comunidad."
    else -> "Contenido de demostración."
}
