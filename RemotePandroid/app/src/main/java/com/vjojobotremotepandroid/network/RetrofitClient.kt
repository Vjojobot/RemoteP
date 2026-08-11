package com.vjojobotremotepandroid.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val SERVER_PORT = 5000

    @Volatile
    private var apiInstance: RemotePcApi? = null

    @Volatile
    private var baseUrl: String? = null

    val api: RemotePcApi
        get() = checkNotNull(apiInstance) { "Servidor no configurado. Ejecuta la búsqueda primero." }

    val apiOrNull: RemotePcApi?
        get() = apiInstance

    val currentBaseUrl: String?
        get() = baseUrl

    fun configure(hostOrUrl: String): RemotePcApi {
        val url = buildBaseUrl(hostOrUrl)
        val instance = Retrofit.Builder()
            .baseUrl(url)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RemotePcApi::class.java)
        apiInstance = instance
        baseUrl = url
        return instance
    }

    fun buildBaseUrl(hostOrUrl: String): String {
        val normalized = if (hostOrUrl.startsWith("http://") || hostOrUrl.startsWith("https://")) {
            hostOrUrl
        } else {
            "http://$hostOrUrl:$SERVER_PORT/"
        }
        return if (normalized.endsWith("/")) normalized else "$normalized/"
    }
}