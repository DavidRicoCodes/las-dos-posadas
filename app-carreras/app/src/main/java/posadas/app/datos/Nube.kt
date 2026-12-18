package posadas.app.datos

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json
import posadas.app.R
import posadas.juego.CONTENIDO_VERSION
import posadas.juego.EstadoPosada
import posadas.juego.Evento
import posadas.juego.actualizarKmOtra

/**
 * Firebase (GDD 19.2, REVISION-1 B2). La partida sigue viviendo en el móvil (`Repositorio`); la
 * nube es su espejo y el puente con la otra. Regla de oro: **cada una escribe solo lo suyo**
 * (su posada, sus carreras, su ficha); lo que va para la otra viaja por el `buzon`.
 *
 * ```
 * config/acceso   {correos: [..]}              ← lo escribe David en la consola: quién puede entrar
 * pairs/main      {miembros: [uid, uid], hucha: {botC}}
 * users/{uid}     {soyMei, nombre, comparte: MisDatos (JSON)}
 * posadas/{uid}   {soyMei, contenido, estado: EstadoPosada (JSON), kmPropios, actualizado}
 * runs/{id}       {uid, inicio, datos: CarreraGuardada (JSON, solo lo que se comparte)}
 * buzon/{id}      {tipo: "pegatina", de, para, datos: {tipo, dia}, creadoEn, aplicadoEn}
 * jardin/main     {estado: EstadoJardin (JSON)}  ← de las dos; se cambia en una transacción con la hucha
 * ```
 * Las calorías no existen en la app, así que nunca suben.
 */
object Nube {
    private const val T = "Posadas"
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val auth get() = FirebaseAuth.getInstance()
    private val db get() = FirebaseFirestore.getInstance()
    /** Una sincronización cada vez (la pantalla y el worker comparten proceso). */
    private val cerrojo = Mutex()

    val uid: String? get() = auth.currentUser?.uid

    sealed interface Entrada {
        data object Dentro : Entrada
        data object Cancelada : Entrada
        /** Su correo no está en `config/acceso`, o la pareja ya está completa. */
        data object NoEsDeLaPareja : Entrada
        data class Fallo(val porque: String) : Entrada
        /** Auditoría 3.4: ha entrado, pero no se ha podido comprobar si ya tenía posada en la nube. */
        data object SinComprobar : Entrada
    }

    /** Lo que hay en la nube para esta cuenta: no es lo mismo «no hay» que «no se ha podido leer». */
    sealed interface Recuperacion {
        data class Hay(val partida: Partida) : Recuperacion
        data object NoHay : Recuperacion
        data object Fallo : Recuperacion
    }

    /** «Entrar con Google» (Credential Manager) y apuntarse a la pareja. [actividad] debe ser una Activity. */
    suspend fun entrar(actividad: Context): Entrada {
        try {
            val opcion = GetSignInWithGoogleOption.Builder(actividad.getString(R.string.default_web_client_id)).build()
            val res = CredentialManager.create(actividad)
                .getCredential(actividad, GetCredentialRequest.Builder().addCredentialOption(opcion).build())
            val c = res.credential
            if (c !is CustomCredential || c.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) return Entrada.Fallo("credencial inesperada")
            val token = GoogleIdTokenCredential.createFrom(c.data).idToken
            auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        } catch (e: GetCredentialCancellationException) {
            return Entrada.Cancelada
        } catch (e: Exception) {
            Log.w(T, "No se pudo entrar con Google", e)
            return Entrada.Fallo(e.message ?: e.javaClass.simpleName)
        }
        return try {
            apuntarse(uid!!); Entrada.Dentro
        } catch (e: FirebaseFirestoreException) {
            Log.w(T, "No se pudo entrar en la pareja", e)
            auth.signOut()
            if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) Entrada.NoEsDeLaPareja else Entrada.Fallo(e.message ?: "Firestore")
        }
    }

    /** Se añade a `pairs/main` (lo crea la primera que entra). Devuelve la otra, si ya está. */
    private suspend fun apuntarse(yo: String): String? {
        val ref = db.document("pairs/main")
        return db.runTransaction { tx ->
            val par = tx.get(ref)
            @Suppress("UNCHECKED_CAST")
            val miembros = (par.get("miembros") as? List<String>).orEmpty()
            when {
                !par.exists() -> tx.set(ref, mapOf("miembros" to listOf(yo), "hucha" to mapOf("botC" to 0L)))
                yo !in miembros -> tx.update(ref, "miembros", FieldValue.arrayUnion(yo))
            }
            miembros.firstOrNull { it != yo }
        }.await()
    }

    /** Al entrar en un móvil nuevo: la partida que ya tenía en la nube, o null si es la primera vez. */
    suspend fun recuperar(): Recuperacion = try {
        recuperarDentro()
    } catch (e: Exception) {
        if (e is kotlinx.coroutines.CancellationException) throw e
        Recuperacion.Fallo
    }

    private suspend fun recuperarDentro(): Recuperacion {
        val yo = uid ?: return Recuperacion.Fallo
        val doc = db.document("posadas/$yo").get(com.google.firebase.firestore.Source.SERVER).await()
        if (!doc.exists()) return Recuperacion.NoHay
        // Existe pero no se entiende: no es «no hay» (no se debe escribir encima).
        val estado = doc.getString("estado")?.let { runCatching { json.decodeFromString(EstadoPosada.serializer(), it) }.getOrNull() } ?: return Recuperacion.Fallo
        val soyMei = doc.getBoolean("soyMei") ?: return Recuperacion.Fallo
        val ficha = db.document("users/$yo").get().await()
        val misDatos = ficha.getString("comparte")?.let { runCatching { json.decodeFromString(MisDatos.serializer(), it) }.getOrNull() } ?: MisDatos()
        val mias = carrerasDe(yo)
        val hucha = (db.document("pairs/main").get().await().get("hucha.botC") as? Number)?.toLong() ?: 0L
        return Recuperacion.Hay(Partida(
            soyMei = soyMei, posada = posadas.juego.ponerAlDia(estado), carreras = mias, misDatos = misDatos, huchaC = hucha,
            nube = EnNube(uid = yo, huchaSincronizadaC = hucha, subidas = mias.associate { it.carrera.id to 0 }),
        ))
    }

    private suspend fun carrerasDe(quien: String): List<CarreraGuardada> =
        db.collection("runs").whereEqualTo("uid", quien).get().await().documents
            .mapNotNull { d -> d.getString("datos")?.let { runCatching { json.decodeFromString(CarreraGuardada.serializer(), it) }.getOrNull() } }
            .sortedBy { it.carrera.inicio }

    /**
     * Lo que sube de una carrera: el día (inicio) siempre; la distancia y el tiempo, si «lo ve la otra»
     * los deja; del detalle, solo los parciales y el pulso si se comparten. Lo que no tiene casilla
     * (título, reloj, pasos, cadencia, desnivel, potencia, pausas) y la ruta no salen nunca del móvil
     * (repaso de privacidad del lote 37).
     */
    fun paraCompartir(c: CarreraGuardada, m: MisDatos): CarreraGuardada {
        val distancia = m.veDistancia(true)
        val tiempo = m.veTiempo(true)
        // Lote 40: con las vueltas y la velocidad se deducen la distancia y el tiempo; si alguno está oculto, no viajan.
        val parciales = m.veParciales(true) && distancia && tiempo
        return c.copy(
            carrera = c.carrera.copy(
                distanciaM = if (distancia) c.carrera.distanciaM else 0,
                tiempoMovS = if (tiempo) c.carrera.tiempoMovS else 0,
                fin = if (tiempo) c.carrera.fin else c.carrera.inicio,
            ),
            kmContados = if (distancia) c.kmContados else 0.0,
            detalle = c.detalle?.let { d ->
                Detalle(
                    velocidad = if (parciales) d.velocidad else emptyList(),
                    vueltas = if (parciales) d.vueltas else emptyList(),
                    pulso = if (m.pulso && m.compartirPulso) d.pulso else emptyList(),
                )
            },
        )
    }

    /** Lo que trajo una sincronización, para avisar. */
    data class Sincro(
        val eventos: List<Evento> = emptyList(),
        val carrerasNuevasDeElla: List<CarreraGuardada> = emptyList(),
        val pegatinasNuevas: List<PegatinaDejada> = emptyList(),
        /** Lo que la otra ha puesto en el jardín desde la última vez. */
        val jardinNuevas: List<posadas.juego.PiezaJardin> = emptyList(),
        /** Lote 32: la etapa que acaba de estrenar su bota, si ha crecido desde la última vez. */
        val etapaOtra: Int? = null,
    )

    /**
     * Sube lo mío y baja lo suyo. Sin sesión no hace nada. Los fallos de red no rompen el juego:
     * se reintenta en la siguiente (al volver a la app, tras cada cambio o cada 15 minutos).
     */
    suspend fun sincronizar(contexto: Context): Sincro = cerrojo.withLock {
        // Sin red, las escrituras de Firestore esperan al servidor: se corta y se reintenta luego.
        kotlinx.coroutines.withTimeoutOrNull(45_000) { sincronizarDentro(contexto) } ?: Sincro()
    }

    private suspend fun sincronizarDentro(contexto: Context): Sincro {
        val yo = uid ?: return Sincro()
        val repo = Repositorio.de(contexto)
        if (repo.partida.value == null) repo.cargar()
        val p0 = repo.partida.value ?: return Sincro()
        // Auditoría 3.4: una partida de este móvil que aún no se ha unido a esta cuenta no sube nada hasta saber
        // qué hay en la nube. Si no se puede leer, no se sube (se reintenta luego). Si hay una con más carreras
        // (o las mismas), se queda esa; si la de aquí tiene más, se sube, y la de la nube se guarda aparte.
        if (p0.nube.uid != yo) {
            when (val r = recuperar()) {
                Recuperacion.Fallo -> return Sincro()
                is Recuperacion.Hay -> if (r.partida.carreras.size >= p0.carreras.size) {
                    repo.guardarCopia("partida.local-anterior.json", p0)
                    repo.avanzar { _ -> r.partida.copy(ultimoAviso = "Tu posada estaba esperándote en la nube.") to Unit }
                    return Sincro()
                } else repo.guardarCopia("partida.nube-anterior.json", r.partida)
                Recuperacion.NoHay -> Unit
            }
        }
        return try {
            val otra = apuntarse(yo)
            // --- Subir lo mío ---
            db.document("posadas/$yo").set(
                mapOf(
                    "soyMei" to p0.soyMei, "contenido" to CONTENIDO_VERSION,
                    "estado" to json.encodeToString(EstadoPosada.serializer(), p0.posada),
                    "kmPropios" to p0.posada.cordones.kmPropios, "actualizado" to FieldValue.serverTimestamp(),
                ),
            ).await()
            db.document("users/$yo").set(
                mapOf("soyMei" to p0.soyMei, "nombre" to if (p0.soyMei) "Mei" else "Cristina", "comparte" to json.encodeToString(MisDatos.serializer(), p0.misDatos)),
                SetOptions.merge(),
            ).await()
            val subidas = mutableMapOf<String, Int>()
            for (c in p0.carreras) {
                val datos = json.encodeToString(CarreraGuardada.serializer(), paraCompartir(c, p0.misDatos))
                val huella = datos.hashCode()
                if (p0.nube.subidas[c.carrera.id] == huella) continue
                db.document("runs/${idSeguro(c.carrera.id)}").set(mapOf("uid" to yo, "inicio" to c.carrera.inicio, "datos" to datos)).await()
                subidas[c.carrera.id] = huella
            }
            val enviadas = mutableSetOf<String>()
            // Solo las de esta semana: las dejadas en la posada simulada no viajan de golpe al conectar.
            val hoy = Repositorio.diaDeHoy(p0)
            if (otra != null) for (pg in p0.pegatinas.filter { it.dia >= hoy - 6 }) {
                val id = "$yo-${pg.dia}-${pg.tipo}"
                if (id in p0.nube.pegatinasEnviadas) continue
                runCatching { db.document("buzon/$id").set(
                    mapOf("tipo" to "pegatina", "de" to yo, "para" to otra, "datos" to mapOf("tipo" to pg.tipo, "dia" to pg.dia),
                        "creadoEn" to FieldValue.serverTimestamp(), "aplicadoEn" to null),
                ).await() }.onFailure { e ->
                    // Si ya existe (se envió y se cortó antes de apuntarlo), las reglas no dejan reescribirlo: ya salió.
                    if ((e as? FirebaseFirestoreException)?.code != FirebaseFirestoreException.Code.PERMISSION_DENIED) throw e
                }
                enviadas += id
            }
            // --- La hucha de las dos: lo que ha cambiado aquí se suma allí, una sola vez (auditoría 3.5) ---
            val huchaAntes = p0.huchaC
            val aporte = aportacion(repo, p0)
            val huchaNube = db.runTransaction { tx ->
                val ref = db.document("pairs/main")
                aplicarAportacion(tx, ref, yo, aporte, tx.get(ref))
            }.await()

            // --- El jardín de las dos: si aún no existe en la nube, se sube el de aquí ---
            val jardinNube = db.runTransaction { tx ->
                val ref = db.document("jardin/main")
                val j = tx.get(ref).getString("estado")?.let { runCatching { json.decodeFromString(posadas.juego.EstadoJardin.serializer(), it) }.getOrNull() }
                if (j == null) tx.set(ref, mapOf("estado" to json.encodeToString(posadas.juego.EstadoJardin.serializer(), p0.jardin)))
                j ?: p0.jardin
            }.await()

            // --- Bajar lo suyo ---
            var suya: EstadoPosada? = null
            var suyas: List<CarreraGuardada> = emptyList()
            var comparte: MisDatos? = null
            val recibidas = mutableListOf<Pair<String, PegatinaDejada>>()
            if (otra != null) {
                suya = db.document("posadas/$otra").get().await().getString("estado")
                    ?.let { runCatching { json.decodeFromString(EstadoPosada.serializer(), it) }.getOrNull() }
                comparte = db.document("users/$otra").get().await().getString("comparte")
                    ?.let { runCatching { json.decodeFromString(MisDatos.serializer(), it) }.getOrNull() }
                suyas = carrerasDe(otra)
                db.collection("buzon").whereEqualTo("para", yo).whereEqualTo("aplicadoEn", null).get().await().documents.forEach { d ->
                    val tipo = d.getString("datos.tipo"); val dia = (d.get("datos.dia") as? Number)?.toInt()
                    if (d.getString("tipo") == "pegatina" && tipo != null && dia != null) recibidas += d.id to PegatinaDejada(dia, tipo)
                }
            }

            // --- Juntarlo con la partida (puede haber cambiado mientras tanto) ---
            val r = repo.avanzar { p ->
                if (p == null) return@avanzar null to Sincro()
                var q = p.copy(
                    huchaC = AportacionHucha.huchaLocal(huchaNube, p.huchaC, aporte, huchaAntes),
                    nube = p.nube.copy(
                        uid = yo, otraUid = otra, subidas = p.nube.subidas + subidas, huchaSincronizadaC = huchaNube, aportacion = null,
                        pegatinasEnviadas = p.nube.pegatinasEnviadas + enviadas,
                    ),
                )
                val ev = mutableListOf<Evento>()
                var nuevas = emptyList<CarreraGuardada>()
                var etapaOtra: Int? = null
                if (otra != null && suya != null) {
                    val primeraVez = !p.nube.conectada
                    p.otra?.takeIf { !primeraVez && suya.etapa > it.etapa }?.let { etapaOtra = suya.etapa }
                    nuevas = if (primeraVez) emptyList() else suyas.filter { it.carrera.id !in p.nube.avisadas && it.descartada == null }
                    q = q.copy(otra = suya, carrerasOtra = suyas, datosOtra = comparte ?: q.datosOtra,
                        nube = q.nube.copy(avisadas = suyas.map { it.carrera.id }.toSet()))
                    // Auditoría 3.3: un mismo ilustre en las dos posadas (llegó a las dos sin conexión): se resuelve igual en los dos móviles.
                    val repetidos = posadas.juego.resolverIlustresRepetidos(q.posada, suya, p.soyMei)
                    if (repetidos.eventos.isNotEmpty()) { q = q.copy(posada = repetidos.estado); ev += repetidos.eventos }
                    // Sus km suben mis cordones (un cuarto, lo decide el motor). La primera vez se toma su cifra real.
                    val suyos = suya.cordones.kmPropios
                    if (primeraVez || suyos > q.kmOtra + 1e-6) {
                        val res = actualizarKmOtra(q.posada, suyos)
                        q = q.copy(posada = res.estado, huchaC = q.huchaC + res.aHuchaC, kmOtra = suyos); ev += res.eventos
                    }
                }
                val nuevasPeg = recibidas.map { it.second }.filter { it !in q.pegatinasRecibidas }
                q = q.copy(pegatinasRecibidas = (q.pegatinasRecibidas + nuevasPeg).takeLast(40))
                // El jardín: manda la nube. Se avisa de lo que ha puesto ella (la primera vez, de nada).
                val ella = if (p.soyMei) "cristina" else "mei"
                val jardinNuevas = if (p.nube.jardinVisto.isEmpty()) emptyList()
                else jardinNube.piezas.filter { it.de == ella && it.n !in p.nube.jardinVisto }
                q = q.copy(jardin = jardinNube, nube = q.nube.copy(jardinVisto = jardinNube.piezas.map { it.n }.toSet() + 0L))
                q to Sincro(ev, nuevas, nuevasPeg, jardinNuevas, etapaOtra)
            }
            // Marcar el buzón como aplicado, ya guardado aquí.
            for ((id, _) in recibidas) runCatching { db.document("buzon/$id").update("aplicadoEn", FieldValue.serverTimestamp()).await() }
            r
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(T, "Sincronización a medias; se reintentará", e)
            Sincro()
        }
    }

    /**
     * Auditoría 3.5: la aportación pendiente. Si ya había una sin confirmar, la misma (mismo id); si no, una nueva
     * con lo que ha cambiado aquí, que se guarda en el móvil ANTES de enviarla.
     */
    private suspend fun aportacion(repo: Repositorio, p0: Partida): AportacionHucha? {
        p0.nube.aportacion?.let { return it }
        val delta = p0.huchaC - p0.nube.huchaSincronizadaC
        if (delta == 0L) return null
        val a = AportacionHucha(java.util.UUID.randomUUID().toString(), delta, p0.huchaC)
        repo.avanzar { p -> p?.copy(nube = p.nube.copy(aportacion = a)) to Unit }
        return a
    }

    /** Aplica la aportación en la transacción, si la nube no la tiene ya apuntada como la última de [yo]. */
    private fun aplicarAportacion(
        tx: com.google.firebase.firestore.Transaction, ref: com.google.firebase.firestore.DocumentReference,
        yo: String, a: AportacionHucha?, doc: com.google.firebase.firestore.DocumentSnapshot,
    ): Long {
        val bote = (doc.get("hucha.botC") as? Number)?.toLong() ?: 0L
        val tras = AportacionHucha.boteTras(bote, doc.getString("hucha.ultima_$yo"), a)
        if (a != null && tras != bote) tx.update(ref, mapOf("hucha.botC" to tras, "hucha.ultima_$yo" to a.id))
        return tras
    }

    /**
     * Cambia el jardín de las dos en una transacción con la hucha: comprueba el saldo y el sitio con
     * lo que hay en la nube en ese momento, cobra y escribe. Si la otra acaba de ocupar la casilla,
     * no se cobra nada. Sin red no se cambia: así las dos ven siempre el mismo jardín.
     */
    suspend fun cambiarJardin(contexto: Context, op: (posadas.juego.EstadoJardin, Long) -> posadas.juego.Plantado): posadas.juego.Plantado = cerrojo.withLock {
        val sinRed = posadas.juego.Plantado.No("Ahora no hay conexión. El jardín se decora con conexión, para que las dos lo veáis igual.")
        val repo = Repositorio.de(contexto)
        val p0 = repo.partida.value ?: return@withLock sinRed
        try {
            kotlinx.coroutines.withTimeoutOrNull(20_000) {
                val huchaAntes = p0.huchaC
                val yo = uid ?: return@withTimeoutOrNull sinRed
                val aporte = aportacion(repo, p0)
                val r = db.runTransaction { tx ->
                    val refPar = db.document("pairs/main")
                    val refJardin = db.document("jardin/main")
                    val par = tx.get(refPar)
                    val bote = (par.get("hucha.botC") as? Number)?.toLong() ?: 0L
                    val conAporte = AportacionHucha.boteTras(bote, par.getString("hucha.ultima_$yo"), aporte)
                    val j = tx.get(refJardin).getString("estado")?.let { runCatching { json.decodeFromString(posadas.juego.EstadoJardin.serializer(), it) }.getOrNull() } ?: p0.jardin
                    val res = op(j, conAporte)
                    if (res is posadas.juego.Plantado.Hecho) {
                        tx.update(refPar, aporte?.let { mapOf("hucha.botC" to res.huchaC, "hucha.ultima_$yo" to it.id) } ?: mapOf<String, Any>("hucha.botC" to res.huchaC))
                        tx.set(refJardin, mapOf("estado" to json.encodeToString(posadas.juego.EstadoJardin.serializer(), res.jardin)))
                    }
                    res
                }.await()
                if (r is posadas.juego.Plantado.Hecho) repo.avanzar { p ->
                    if (p == null) return@avanzar null to Unit
                    p.copy(
                        jardin = r.jardin, huchaC = AportacionHucha.huchaLocal(r.huchaC, p.huchaC, aporte, huchaAntes),
                        nube = p.nube.copy(huchaSincronizadaC = r.huchaC, aportacion = null, jardinVisto = p.nube.jardinVisto + r.jardin.piezas.map { it.n } + 0L),
                    ) to Unit
                }
                r
            } ?: sinRed
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(T, "No se pudo cambiar el jardín", e)
            sinRed
        }
    }

    /** Los ids de Firestore no admiten «/». */
    private fun idSeguro(id: String) = id.replace('/', '_')
}
