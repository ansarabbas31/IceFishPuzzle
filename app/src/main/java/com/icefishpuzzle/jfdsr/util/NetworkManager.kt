package com.icefishpuzzle.jfdsr.util

import android.content.Context
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class NetworkManager(context: Context) {

    private val deviceInfo = DeviceInfoUtils(context)
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .cache(null)
        .build()

    fun buildServerDestination(): String {
        val baseAddress = "https://aprulestext.site/a-ice-fish-puzzle/server.php"
        val params = StringBuilder()
        params.append("?p=Jh675eYuunk85")
        params.append("&os=").append(encode(deviceInfo.getOsVersion()))
        params.append("&lng=").append(encode(deviceInfo.getLanguage()))
        params.append("&loc=").append(encode(deviceInfo.getRegion()))
        params.append("&devicemodel=").append(encode(deviceInfo.getDeviceModel()))
        params.append("&bs=").append(encode(deviceInfo.getBatteryStatus()))
        params.append("&bl=").append(encode(deviceInfo.getBatteryLevel()))
        params.append("&nc=").append(encode(deviceInfo.getNetworkCountry()))
        params.append("&sm=").append(encode(deviceInfo.getSimState()))
        return baseAddress + params.toString()
    }

    private fun encode(value: String): String {
        return try {
            URLEncoder.encode(value, "UTF-8")
        } catch (_: Exception) {
            value
        }
    }

    fun fetchServerResponse(callback: (ServerResponse) -> Unit) {
        Thread {
            try {
                val destination = buildServerDestination()
                val request = Request.Builder()
                    .url(destination)
                    .cacheControl(CacheControl.FORCE_NETWORK)
                    .header("Cache-Control", "no-cache, no-store, must-revalidate")
                    .header("Pragma", "no-cache")
                    .header("Expires", "0")
                    .build()

                val response = client.newCall(request).execute()
                val body = response.body?.string() ?: ""

                if (body.contains("#")) {
                    val parts = body.split("#", limit = 2)
                    val token = parts[0]
                    val address = if (parts.size > 1) parts[1] else ""
                    callback(ServerResponse(true, token, address, null))
                } else {
                    callback(ServerResponse(false, null, null, body))
                }
            } catch (e: Exception) {
                callback(ServerResponse(false, null, null, null))
            }
        }.start()
    }

    data class ServerResponse(
        val hasToken: Boolean,
        val token: String?,
        val contentAddress: String?,
        val privacyAddress: String?
    )
}
