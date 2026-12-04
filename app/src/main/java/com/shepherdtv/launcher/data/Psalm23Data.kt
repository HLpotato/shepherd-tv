package com.shepherdtv.launcher.data

data class ScriptureVerse(
    val reference: String,
    val text: String
)

object Psalm23Data {
    val kjv: List<ScriptureVerse> = listOf(
        ScriptureVerse("Psalm 23:1", "The LORD is my shepherd; I shall not want."),
        ScriptureVerse("Psalm 23:2", "He maketh me to lie down in green pastures: he leadeth me beside the still waters."),
        ScriptureVerse("Psalm 23:3", "He restoreth my soul: he leadeth me in the paths of righteousness for his name's sake."),
        ScriptureVerse("Psalm 23:4", "Yea, though I walk through the valley of the shadow of death, I will fear no evil: for thou art with me; thy rod and thy staff they comfort me."),
        ScriptureVerse("Psalm 23:5", "Thou preparest a table before me in the presence of mine enemies: thou anointest my head with oil; my cup runneth over."),
        ScriptureVerse("Psalm 23:6", "Surely goodness and mercy shall follow me all the days of my life: and I will dwell in the house of the LORD for ever.")
    )

    val web: List<ScriptureVerse> = listOf(
        ScriptureVerse("Psalm 23:1", "Yahweh is my shepherd; I shall lack nothing."),
        ScriptureVerse("Psalm 23:2", "He makes me lie down in green pastures. He leads me beside still waters."),
        ScriptureVerse("Psalm 23:3", "He restores my soul. He guides me in the paths of righteousness for his name's sake."),
        ScriptureVerse("Psalm 23:4", "Even though I walk through the valley of the shadow of death, I will fear no evil, for you are with me. Your rod and your staff, they comfort me."),
        ScriptureVerse("Psalm 23:5", "You prepare a table before me in the presence of my enemies. You anoint my head with oil. My cup runs over."),
        ScriptureVerse("Psalm 23:6", "Surely goodness and loving kindness shall follow me all the days of my life, and I will dwell in Yahweh's house forever.")
    )

    fun resolveVerses(translation: String, customLines: String): List<ScriptureVerse> {
        return when (translation.uppercase()) {
            "WEB" -> web
            "CUSTOM" -> {
                val parsed = customLines
                    .lines()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .mapIndexed { idx, line ->
                        ScriptureVerse("Psalm 23:${idx + 1}", line)
                    }
                parsed.ifEmpty { kjv }
            }
            else -> kjv
        }
    }
}
