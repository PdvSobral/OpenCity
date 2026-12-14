package com.example.opencity.data

import android.app.Application
import android.content.Context
import androidx.room3.Room
import com.example.opencity.network.ServerAPI
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import android.util.Log


class OpenCityApplication : Application() {
    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate();
        container = AppContainer(this)
    }
}

class AppContainer(context: Context) {
    // Miscellaneous values
    private val database = Room.databaseBuilder(context,AppDatabase::class.java, "opencity.db").build()
    private var currentBaseUrl = parseBaseUrl("https://fakestoreapi.com/")
    private val okHttpClient = OkHttpClient.Builder().addInterceptor { chain ->
        val request = chain.request()
        val base = currentBaseUrl
        // The placeholder Retrofit base URL has only a root path, so append the request path to the currently selected base URL.
        val requestPath = request.url.encodedPath
        val basePath = base.encodedPath.trimEnd('/')
        val newPath = "$basePath$requestPath"
        val updatedRequest = request.newBuilder()
            .url(request.url.newBuilder()
                .scheme(base.scheme)
                .host(base.host)
                .port(base.port)
                .encodedPath(newPath)
                .build()
            ).build()
        Log.d("AppContainer", "Hitting URL: ${updatedRequest.url}")
        chain.proceed(updatedRequest)
    }.connectTimeout(10, TimeUnit.SECONDS).readTimeout(15, TimeUnit.SECONDS).build()
    private val jsonParser = Json { ignoreUnknownKeys = true }
    private val retrofit = Retrofit.Builder().baseUrl("https://placeholder.invalid/").client(okHttpClient).addConverterFactory(jsonParser.asConverterFactory("application/json".toMediaType())).build()


    // API
    private val serverApiService: ServerAPI by lazy { retrofit.create(ServerAPI::class.java) }


    // Repositories
    val serverRepository: ServerRepository by lazy { ServerRepository(serverApiService) }
    val settingsRepository: AppSettingsInterface by lazy { AppSettingsRepository(context.applicationContext) }
    val languageRepository: LanguageRepositoryInterface by lazy { LanguageRepository() }
    val reportsRepository: ReportsRepositoryInterface by lazy { ReportsRepository(database.reportsDao()) }


    // Functions
    private fun parseBaseUrl(value: String): HttpUrl {
        val parsed = requireNotNull(value.toHttpUrlOrNull()) { "Invalid base URL: $value" }
        require(parsed.query == null && parsed.fragment == null) { "Base URL must not contain a query or fragment" }
        val normalizedPath = parsed.encodedPath.trimEnd('/') + "/"
        return parsed.newBuilder().encodedPath(normalizedPath).build()
    }

    // Will have to return errors if invalid or success if success
    fun changeBaseUrl(url: String) {
        currentBaseUrl = parseBaseUrl(url)
        Log.i("AppContainer", "Base URL changed to ${currentBaseUrl.scheme}://${currentBaseUrl.host}:${currentBaseUrl.port}${currentBaseUrl.encodedPath}")
    }
}
