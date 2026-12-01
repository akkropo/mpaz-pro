package com.example.prueba2.model



data class AlumnoFicticio(
    val id: String,
    val nombre: String,
    val curso: String
)

object AlumnosFicticios {
    const val PRIMERO_A = "1.º Básico A"
    const val PRIMERO_B = "1.º Básico B"

    val registros: List<AlumnoFicticio> = listOf(
        AlumnoFicticio("A01", "Sofía Morales", PRIMERO_A),
        AlumnoFicticio("A02", "Benjamín Soto", PRIMERO_A),
        AlumnoFicticio("A03", "Amanda Castro", PRIMERO_A),
        AlumnoFicticio("A04", "Vicente Herrera", PRIMERO_A),
        AlumnoFicticio("A05", "Emilia Fuentes", PRIMERO_A),
        AlumnoFicticio("B01", "Martina Silva", PRIMERO_B),
        AlumnoFicticio("B02", "Tomás Riquelme", PRIMERO_B),
        AlumnoFicticio("B03", "Antonia Muñoz", PRIMERO_B),
        AlumnoFicticio("B04", "Agustín Reyes", PRIMERO_B),
        AlumnoFicticio("B05", "Isidora Navarro", PRIMERO_B)
    )
}
