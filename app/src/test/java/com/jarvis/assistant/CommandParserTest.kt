package com.jarvis.assistant

import com.jarvis.assistant.ai.Command
import com.jarvis.assistant.ai.CommandParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandParserTest {
    @Test fun timer() = assertEquals(Command.Timer(300), CommandParser.parse("Hey JARVIS, set a timer for five minutes."))
    @Test fun timerWithoutDurationAsks() = assertTrue(CommandParser.parse("pasang timer") is Command.Ask)
    @Test fun openApp() = assertEquals(Command.OpenApp("youtube"), CommandParser.parse("buka YouTube"))
    @Test fun battery() = assertEquals(Command.Battery, CommandParser.parse("how much battery is left?"))
    @Test fun volume() = assertEquals(Command.Volume(true), CommandParser.parse("increase the volume"))
}
