package com.nbapulse.app.core.network

import com.nbapulse.app.BuildConfig
import com.nbapulse.app.core.network.dto.StatsResponse
import com.nbapulse.app.core.network.dto.TeamResponse
import com.nbapulse.app.core.network.dto.TeamsResponse
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// Estas son las dos APIs de ESPN que uso.
// La primera me da los equipos y las plantillas; la segunda, las stats de un jugador.
interface EspnSiteApi {
    @GET("sports/basketball/nba/teams")
    suspend fun teams(): TeamsResponse

    // El ?enable=roster es lo que hace que ESPN me mande también los jugadores.
    @GET("sports/basketball/nba/teams/{teamId}")
    suspend fun roster(
        @Path("teamId") teamId: Int,
        @Query("enable") enable: String = "roster"
    ): TeamResponse
}

interface EspnCommonApi {
    @GET("sports/basketball/nba/athletes/{playerId}/stats")
    suspend fun stats(@Path("playerId") playerId: Int): StatsResponse
}

private const val SITE_BASE_URL = "https://site.api.espn.com/apis/site/v2/"
private const val COMMON_BASE_URL = "https://site.web.api.espn.com/apis/common/v3/"

// Le digo al parser que ignore los campos que no uso.
// ESPN manda muchísimas cosas y yo solo necesito unas pocas.
fun createJson(): Json = Json {
    ignoreUnknownKeys = true
}

fun createOkHttpClient(): OkHttpClient {
    val builder = OkHttpClient.Builder()
        // Pongo timeouts para que una petición colgada no me deje la sincronización a medias.
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(30, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("User-Agent", "NBAPulse/1.0 (educational Android)")
                    .build()
            )
        }

    // En debug quiero ver las peticiones en Logcat; en release no.
    if (BuildConfig.DEBUG) {
        builder.addInterceptor(
            HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        )
    }

    return builder.build()
}

// Cada API vive en un host distinto, así que monto dos Retrofit.
// Comparten el mismo cliente y el mismo Json, solo cambia la URL base.
fun createSiteApi(json: Json, client: OkHttpClient): EspnSiteApi =
    createRetrofit(SITE_BASE_URL, json, client).create(EspnSiteApi::class.java)

fun createCommonApi(json: Json, client: OkHttpClient): EspnCommonApi =
    createRetrofit(COMMON_BASE_URL, json, client).create(EspnCommonApi::class.java)

private fun createRetrofit(baseUrl: String, json: Json, client: OkHttpClient): Retrofit =
    Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
