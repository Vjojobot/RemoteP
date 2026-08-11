package com.vjojobotremotepandroid.network

import com.vjojobotremotepandroid.model.DeviceRequest
import com.vjojobotremotepandroid.model.VolumeRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface RemotePcApi {

    @POST("media/playpause")
    suspend fun playPause(): Response<Unit>

    @POST("media/next")
    suspend fun next(): Response<Unit>

    @POST("media/previous")
    suspend fun previous(): Response<Unit>

    @POST("audio/volume")
    suspend fun setVolume(@Body request: VolumeRequest): Response<Unit>

    @POST("audio/device")
    suspend fun setDevice(@Body request: DeviceRequest): Response<Unit>

    @GET("audio/devices")
    suspend fun getDevices(): List<String>
}
