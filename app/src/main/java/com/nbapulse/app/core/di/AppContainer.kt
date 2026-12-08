package com.nbapulse.app.core.di

import android.content.Context
import androidx.room.Room
import com.nbapulse.app.core.database.NbaPulseDatabase
import com.nbapulse.app.core.network.createCommonApi
import com.nbapulse.app.core.network.createJson
import com.nbapulse.app.core.network.createOkHttpClient
import com.nbapulse.app.core.network.createSiteApi
import com.nbapulse.app.data.local.SettingsDataStore
import com.nbapulse.app.data.repository.NbaRepository

/**
 * Aquí dejo montado todo lo que se crea una sola vez y tiene que durar
 * mientras viva la app: la base de datos, la conexión con ESPN y el repositorio.
 * Lo llamo desde NbaPulseApplication al arrancar.
 */
object AppContainer {

    lateinit var repository: NbaRepository
        private set

    lateinit var settings: SettingsDataStore
        private set

    fun init(context: Context) {
        // Me quedo con el contexto de la aplicación y no con el de la Activity,
        // porque esto no se destruye nunca y no quiero arrastrar una pantalla.
        val appContext = context.applicationContext

        // El parser y el cliente HTTP se comparten entre las dos APIs de ESPN.
        val json = createJson()
        val client = createOkHttpClient()

        // La base se crea una sola vez. Los DAOs que salen de aquí
        // se los paso al repositorio.
        val database = Room.databaseBuilder(
            appContext,
            NbaPulseDatabase::class.java,
            "nba-pulse.db"
        ).build()

        repository = NbaRepository(
            siteApi = createSiteApi(json, client),       // equipos y plantillas
            commonApi = createCommonApi(json, client),   // estadísticas
            teamDao = database.teamDao(),
            playerDao = database.playerDao(),
            favoriteDao = database.favoriteDao(),
            syncMetaDao = database.syncMetaDao()
        )

        // Las preferencias (el tema) también viven toda la app.
        settings = SettingsDataStore(appContext)
    }
}
