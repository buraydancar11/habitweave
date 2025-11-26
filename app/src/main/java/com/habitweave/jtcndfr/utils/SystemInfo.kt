package com.habitweave.jtcndfr.utils

import android.content.Context
import android.os.BatteryManager
import android.os.Build
import java.util.Locale

object SystemInfo {
    fun getAndroidVersion(): String {
        val version = Build.VERSION.RELEASE
        val versionCode = Build.VERSION.SDK_INT
        val versionName = when (versionCode) {
            21, 22 -> "5"
            23 -> "6"
            24, 25 -> "7"
            26, 27 -> "8"
            28 -> "9"
            29 -> "10"
            30 -> "11"
            31 -> "12"
            32, 33 -> "13"
            34 -> "14"
            35 -> "15"
            36 -> "16"
            else -> version
        }
        return "Android $versionName"
    }

    fun getLanguage(): String {
        return Locale.getDefault().language.uppercase()
    }

    fun getRegion(): String {
        return Locale.getDefault().country.uppercase()
    }

    fun getDeviceModel(): String {
        return Build.MODEL
    }

    fun getBatteryStatus(context: Context): String {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val intent = android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED).let { filter ->
            context.registerReceiver(null, filter)
        }
        val status = intent?.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, -1) ?: -1
        return when (status) {
            BatteryManager.BATTERY_STATUS_UNKNOWN -> "Unknown"
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "NotCharging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            else -> "Unknown"
        }
    }

    fun getBatteryLevel(context: Context): String {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val intent = android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED).let { filter ->
            context.registerReceiver(null, filter)
        }
        val level = intent?.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1) ?: 0
        val scale = intent?.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, -1) ?: 100
        val batteryPct = level.toDouble() / scale.toDouble()
        return if (batteryPct == 1.0) {
            "1"
        } else {
            batteryPct.toString()
        }
    }
}

