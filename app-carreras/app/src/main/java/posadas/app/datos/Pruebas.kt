package posadas.app.datos

/**
 * Auditoría 3.7: ¿es la versión de pruebas? En la de entrega no hay panel de pruebas, ni carreras
 * simuladas, ni otra posada simulada, ni días adelantados: solo lo que pasa de verdad.
 */
object Pruebas {
    val activas: Boolean get() = posadas.app.BuildConfig.PRUEBAS
}
