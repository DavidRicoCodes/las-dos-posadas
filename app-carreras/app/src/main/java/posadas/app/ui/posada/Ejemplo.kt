package posadas.app.ui.posada

/** Escena de ejemplo para probar el dibujo sin el motor. */
val escenaEjemplo = EscenaUi(
    esMei = true,
    posadera = PosaderaUi("Mei", Especie.Gata, 1),
    cuartos = listOf(
        CuartoUi("h1", true, 1, 3, listOf(MuebleUi("lamparita", "Lamparita de pinza", "luz", null)), null,
            HuespedUi("g1", "Eusebio", Especie.Erizo, 0, Cara.Contento, 1, DeseoUi("una pila de libros", "lectura", "libros")), null),
        CuartoUi("h2", true, 1, 3, listOf(MuebleUi("cojin", "Cojín de retales", "textil", null), MuebleUi("libros", "Pila de libros", "lectura", null)), MuebleUi("p", "Papel de fresas", "papel", "dulce"),
            HuespedUi("g2", "Lina", Especie.Liebre, 1, Cara.Encantado, 2, null), null),
        CuartoUi("h3", false, 1, 3, emptyList(), null, null, 3.2),
        CuartoUi("h4", false, 1, 3, emptyList(), null, null, null),
        CuartoUi("h5", false, 1, 3, emptyList(), null, null, null),
        CuartoUi("h6", false, 1, 3, emptyList(), null, null, null),
    ),
    recibidor = RecibidorUi(
        banco = listOf(HuespedUi("g3", "Ramona", Especie.Raton, 2, Cara.AGusto, 0, null)),
        dePaso = null, tarroMonedas = 24, tarroLleno = .45f,
    ),
    otraEsMei = false,
)
