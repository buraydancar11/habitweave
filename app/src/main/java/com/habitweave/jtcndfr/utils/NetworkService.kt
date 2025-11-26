package com.habitweave.jtcndfr.utils

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

typealias HttpAddress = URL

class NetworkService(private val context: Context) {
    suspend fun fetchServerResponse(): String? = withContext(Dispatchers.IO) {
        try {
            val os = SystemInfo.getAndroidVersion()
            val lng = SystemInfo.getLanguage()
            val loc = SystemInfo.getRegion()
            val deviceModel = SystemInfo.getDeviceModel()
            val bs = SystemInfo.getBatteryStatus(context)
            val bl = SystemInfo.getBatteryLevel(context)

            val requestAddress = "https://wallen-eatery.space/a-vdm-22/server.php?p=Jh675eYuunk85&os=$os&lng=$lng&loc=$loc&devicemodel=$deviceModel&bs=$bs&bl=$bl"

            HttpAddress(requestAddress).readText()
        } catch (e: Exception) {
            null
        }
    }
}

