package ir.mahdi.mahdibags.ui.theme

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color

val AccentNames = listOf("Black", "Gold", "Wine", "Green", "Blue")
private val Accents = listOf(Color(0xFF4A3F35), Color(0xFFB8934A), Color(0xFF8E3B52), Color(0xFF2E7D5B), Color(0xFF0979DF))

// user's appearance settings, saved on the phone
object AppSettings {
    var dark by mutableStateOf(false)
    var accent by mutableStateOf(1)

    fun load(context: Context) {
        val p = context.getSharedPreferences("settings", 0)
        dark = p.getBoolean("dark", false)
        accent = p.getInt("accent", 1)
    }

    fun save(context: Context) {
        context.getSharedPreferences("settings", 0).edit().putBoolean("dark", dark).putInt("accent", accent).apply()
    }
}

val Blue: Color get() = Accents[AppSettings.accent] // main color of the app
val BackgroundMain: Color get() = if (AppSettings.dark) Color(0xFF141210) else Color(0xFFFFFCF7)
val SearchItemsBackground: Color get() = if (AppSettings.dark) Color(0xFF221F1C) else Color(0xFFF7F0E3)
val CardViewBackground: Color get() = Blue.copy(alpha = 0.08f)
val PriceBackground: Color get() = Blue.copy(alpha = 0.22f)
