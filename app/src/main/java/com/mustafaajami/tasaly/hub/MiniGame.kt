package com.mustafaajami.tasaly.hub

import androidx.compose.ui.graphics.Color

enum class MiniGameId {
    LETTER_SHOOTER,
    CONNECT_FOUR,
    FLAGS_QUIZ,
    TIC_TAC_TOE
}

data class MiniGameDescriptor(
    val id: MiniGameId,
    val title: String,
    val subtitle: String,
    val badge: String,
    val gradientStart: Color,
    val gradientEnd: Color,
    val accentColor: Color
)

object MiniGamesCatalog {
    val games: List<MiniGameDescriptor> = listOf(
        MiniGameDescriptor(
            id = MiniGameId.LETTER_SHOOTER,
            title = "صائد الحروف",
            subtitle = "أحرف عربية بالصوت",
            badge = "صوت وحركة",
            gradientStart = Color(0xFF4F46E5),
            gradientEnd = Color(0xFF0EA5E9),
            accentColor = Color(0xFF38BDF8)
        ),
        MiniGameDescriptor(
            id = MiniGameId.CONNECT_FOUR,
            title = "الأربعة تربح",
            subtitle = "4 أقراص متتالية",
            badge = "استراتيجية",
            gradientStart = Color(0xFFDC2626),
            gradientEnd = Color(0xFFF59E0B),
            accentColor = Color(0xFFFBBF24)
        ),
        MiniGameDescriptor(
            id = MiniGameId.FLAGS_QUIZ,
            title = "أعلام ولغات",
            subtitle = "مسابقة دول العالم",
            badge = "مسابقة",
            gradientStart = Color(0xFF059669),
            gradientEnd = Color(0xFF14B8A6),
            accentColor = Color(0xFF34D399)
        ),
        MiniGameDescriptor(
            id = MiniGameId.TIC_TAC_TOE,
            title = "إكس أو",
            subtitle = "تحدي XO الكلاسيكي",
            badge = "ذكاء سريع",
            gradientStart = Color(0xFF7C3AED),
            gradientEnd = Color(0xFFDB2777),
            accentColor = Color(0xFFF472B6)
        )
    )
}
