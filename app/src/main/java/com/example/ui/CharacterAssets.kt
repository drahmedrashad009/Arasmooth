package com.example.ui

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

data class Character(
    val id: String,
    val name: String,
    val description: String,
    val mainColor: Color,
    val accentColor: Color,
    val emoji: String,
    val defaultGreeting: String,
    val quoteBubbleColor: Color
)

object CharacterRegistry {
    val characters = listOf(
        Character(
            id = "ماريو",
            name = "سوبر ماريو",
            description = "بطل المغامرة والقفز فوق الصعاب!",
            mainColor = CherryRed,
            accentColor = SunnyYellow,
            emoji = "🍄",
            defaultGreeting = "إتس مي، ماريو! ياهووو! هيا نقفز معاً ونجمع نجوم القراءة السحرية! 🌟",
            quoteBubbleColor = Color(0xFFFFECEF)
        ),
        Character(
            id = "مون نايت",
            name = "مون نايت الشجاع",
            description = "فارس الليل وحامي الأبطال الصغار!",
            mainColor = BrightPurple,
            accentColor = SkyBlue,
            emoji = "🌙",
            defaultGreeting = "أنا مون نايت، حامي فرسان الليل! أنت لست طفلاً عادياً، بل أنت بطل الضوء الشجاع بقراءتك الذكية! 🛡️",
            quoteBubbleColor = Color(0xFFF5EFFF)
        ),
        Character(
            id = "مايكل جاكسون",
            name = "مايكل جاكسون",
            description = "ملك النغم والرقصات الحماسية المبهجة!",
            mainColor = SoftOrange,
            accentColor = SunnyYellow,
            emoji = "🕺",
            defaultGreeting = "أووو! (Hee-Hee!) أهلاً بك في حفل القراءة الإيقاعي! قراءتك صحيحة تجعلني أرقص الـ Moonwalk حماساً لك! 🎶",
            quoteBubbleColor = Color(0xFFFFF6EE)
        )
    )

    fun getById(id: String): Character {
        return characters.find { it.id == id } ?: characters[0]
    }
}
