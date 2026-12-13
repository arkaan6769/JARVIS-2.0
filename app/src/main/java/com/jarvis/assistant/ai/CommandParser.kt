package com.jarvis.assistant.ai

sealed interface Command {
    data object Time : Command
    data object Date : Command
    data object Battery : Command
    data object Settings : Command
    data class Volume(val up: Boolean) : Command
    data class Timer(val seconds: Int) : Command
    data class OpenApp(val name: String) : Command
    data class Ask(val question: String, val prefix: String) : Command
    data object Unknown : Command
}

object CommandParser {
    private val numbers = mapOf(
        "one" to 1, "two" to 2, "three" to 3, "four" to 4, "five" to 5, "ten" to 10,
        "satu" to 1, "dua" to 2, "tiga" to 3, "empat" to 4, "lima" to 5, "sepuluh" to 10
    )
    private val duration = Regex("\\b(\\d{1,4})\\s*(detik|seconds?|menit|minutes?|jam|hours?)\\b")

    private fun String.has(pattern: String) = Regex("\\b($pattern)\\b").containsMatchIn(this)

    fun parse(input: String): Command {
        var t = input.lowercase().trim()
            .replace(Regex("^(hey |hai )?jarvis[, ]*"), "")
            .trimEnd('.', '?', '!')
        numbers.forEach { (word, n) -> t = t.replace(Regex("\\b$word\\b"), n.toString()) }

        if (t.has("timer")) {
            val m = duration.find(t)
                ?: return Command.Ask("Berapa lama? Contoh: 5 menit.", "timer ")
            val unit = m.groupValues[2]
            val factor = when {
                unit == "jam" || unit.startsWith("hour") -> 3600
                unit == "menit" || unit.startsWith("minute") -> 60
                else -> 1
            }
            val seconds = m.groupValues[1].toInt() * factor
            return if (seconds in 1..86400) Command.Timer(seconds)
            else Command.Ask("Timer maksimal 24 jam. Berapa lama?", "timer ")
        }
        if (t.has("volume")) {
            return when {
                t.has("naikkan|besarkan|increase|up") -> Command.Volume(true)
                t.has("turunkan|kecilkan|decrease|lower|down") -> Command.Volume(false)
                else -> Command.Unknown
            }
        }
        val open = Regex("^(open|buka)\\b\\s*(.*)").find(t)
        if (open != null) {
            val name = open.groupValues[2].trim()
            return when (name) {
                "" -> Command.Ask("Aplikasi apa yang mau dibuka?", "buka ")
                "settings", "pengaturan", "setelan" -> Command.Settings
                else -> Command.OpenApp(name)
            }
        }
        return when {
            t.has("jam berapa|what time") -> Command.Time
            t.has("tanggal berapa|what date|what's the date") -> Command.Date
            t.has("baterai|battery") -> Command.Battery
            else -> Command.Unknown
        }
    }
}
