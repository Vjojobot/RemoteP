package com.vjojobotremotepandroid.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object ServerResolver {

    // Nombre del host en MagicDNS de Tailscale (fallback cuando no hay broadcast local)
    private const val TAILSCALE_HOSTNAME = "mypc"
    private const val HEALTH_PATH = "audio/devices"
    private const val PROBE_TIMEOUT_MILLIS = 2500

    suspend fun resolveBaseUrl(): String? {
        // 1) Descubrimiento por broadcast en la red local
        val ip = ServerDiscovery.discoverServer()
        if (ip != null) return RetrofitClient.buildBaseUrl(ip)

        // 2) Fallback: MagicDNS de Tailscale
        val tailscaleUrl = RetrofitClient.buildBaseUrl(TAILSCALE_HOSTNAME)
        return if (isReachable(tailscaleUrl)) tailscaleUrl else null
    }

    private suspend fun isReachable(baseUrl: String): Boolean = withContext(Dispatchers.IO) {
        val connection = URL(baseUrl + HEALTH_PATH).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = PROBE_TIMEOUT_MILLIS
            connection.readTimeout = PROBE_TIMEOUT_MILLIS
            connection.responseCode in 200..299
        } catch (e: IOException) {
            false
        } finally {
            connection.disconnect()
        }
    }
}