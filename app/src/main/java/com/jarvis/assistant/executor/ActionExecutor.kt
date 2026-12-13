package com.jarvis.assistant.executor

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.BatteryManager
import android.provider.AlarmClock
import android.provider.Settings
import com.jarvis.assistant.ai.Command
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ActionExecutor(private val context: Context) {
    private val id = Locale("id", "ID")

    fun execute(command: Command): String = when (command) {
        Command.Time -> "Sekarang pukul " + SimpleDateFormat("HH:mm", id).format(Date())
        Command.Date -> "Hari ini " + SimpleDateFormat("EEEE, d MMMM yyyy", id).format(Date())
        Command.Battery -> {
            val manager = context.getSystemService(BatteryManager::class.java)
            "Baterai ${manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)} persen"
        }
        Command.Settings -> start(Intent(Settings.ACTION_SETTINGS), "Membuka pengaturan")
        is Command.Volume -> {
            val audio = context.getSystemService(AudioManager::class.java)
            val direction = if (command.up) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, AudioManager.FLAG_SHOW_UI)
            if (command.up) "Volume dinaikkan" else "Volume diturunkan"
        }
        is Command.Timer -> start(
            Intent(AlarmClock.ACTION_SET_TIMER)
                .putExtra(AlarmClock.EXTRA_LENGTH, command.seconds)
                .putExtra(AlarmClock.EXTRA_SKIP_UI, false),
            "Menyiapkan timer"
        )
        is Command.OpenApp -> openApp(command.name)
        is Command.Ask -> command.question
        Command.Unknown -> "Maaf, perintah itu belum saya pahami."
    }

    private fun openApp(name: String): String {
        val pm = context.packageManager
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(launcher, 0)
            .map { it.loadLabel(pm).toString() to it.activityInfo.packageName }
        val exact = apps.filter { it.first.equals(name, ignoreCase = true) }
        val found = exact.ifEmpty { apps.filter { it.first.contains(name, ignoreCase = true) } }
        if (found.isEmpty()) return "Aplikasi $name tidak ditemukan."
        if (found.size > 1) return "Ada beberapa: " + found.joinToString { it.first } + ". Sebutkan nama lengkapnya."
        val intent = pm.getLaunchIntentForPackage(found[0].second)
            ?: return "Aplikasi itu tidak bisa dibuka."
        return start(intent, "Membuka ${found[0].first}")
    }

    private fun start(intent: Intent, success: String): String =
        runCatching { context.startActivity(intent); success }
            .getOrDefault("Perangkat tidak bisa menjalankan perintah itu.")
}
