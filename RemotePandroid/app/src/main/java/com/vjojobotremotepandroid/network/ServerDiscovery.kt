package com.vjojobotremotepandroid.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.SocketTimeoutException

object ServerDiscovery {

    const val DISCOVERY_PORT = 8888
    private const val BROADCAST_ADDRESS = "255.255.255.255"
    private const val DISCOVERY_MESSAGE = "DISCOVER_REMOTEPC"
    private const val RESPONSE_MESSAGE = "DISCOVER_REMOTEPC_RESPONSE"
    private const val BUFFER_SIZE = 1024
    private const val DEFAULT_TIMEOUT_MILLIS = 10000L

    suspend fun discoverServer(timeoutMillis: Long = DEFAULT_TIMEOUT_MILLIS): String? =
        withContext(Dispatchers.IO) {
            DatagramSocket().use { socket ->
                socket.broadcast = true
                socket.soTimeout = timeoutMillis.toInt()

                val requestData = DISCOVERY_MESSAGE.toByteArray(Charsets.UTF_8)
                val targets = broadcastTargets()
                val deadline = System.currentTimeMillis() + timeoutMillis

                for (target in targets) {
                    val remaining = deadline - System.currentTimeMillis()
                    if (remaining <= 0) break

                    try {
                        socket.send(DatagramPacket(requestData, requestData.size, target, DISCOVERY_PORT))
                    } catch (e: IOException) {
                        continue
                    }

                    val reply = awaitReply(socket, remaining)
                    if (reply != null) return@withContext reply
                }
                null
            }
        }

    private fun awaitReply(socket: DatagramSocket, timeoutMillis: Long): String? {
        val buffer = ByteArray(BUFFER_SIZE)
        val packet = DatagramPacket(buffer, buffer.size)
        return try {
            socket.soTimeout = timeoutMillis.toInt()
            socket.receive(packet)
            val message = String(packet.data, packet.offset, packet.length, Charsets.UTF_8).trim()
            if (message.startsWith(RESPONSE_MESSAGE)) packet.address.hostAddress else null
        } catch (e: SocketTimeoutException) {
            null
        } catch (e: IOException) {
            null
        }
    }

    // Algunos dispositivos ignoran el broadcast global, así que también probamos los de subred
    private fun broadcastTargets(): List<InetAddress> {
        val targets = mutableListOf<InetAddress>()
        runCatching { InetAddress.getByName(BROADCAST_ADDRESS) }.getOrNull()?.let(targets::add)
        runCatching {
            NetworkInterface.getNetworkInterfaces()
                .asSequence()
                .filter { it.isUp && !it.isLoopback }
                .flatMap { it.interfaceAddresses.asSequence() }
                .mapNotNull { it.broadcast }
                .forEach(targets::add)
        }
        return targets.distinct()
    }
}