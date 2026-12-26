package com.mustafaajami.tasaly.games.lettershooter

import androidx.compose.ui.graphics.Color

data class ArabicLetter(
    val glyph: String,
    val name: String,
    val ttsText: String,
    val orbColor: Color
)

object ArabicAlphabet {
    private val palette = listOf(
        Color(0xFF38BDF8), // Sky
        Color(0xFFA855F7), // Purple
        Color(0xFFFB7185), // Rose
        Color(0xFF34D399), // Emerald
        Color(0xFFFBBF24), // Amber
        Color(0xFF60A5FA), // Blue
        Color(0xFFF472B6), // Pink
        Color(0xFF2DD4BF)  // Teal
    )

    val letters: List<ArabicLetter> = listOf(
        ArabicLetter("أ", "ألف", "أَلِف", palette[0]),
        ArabicLetter("ب", "باء", "بَاء", palette[1]),
        ArabicLetter("ت", "تاء", "تَاء", palette[2]),
        ArabicLetter("ث", "ثاء", "ثَاء", palette[3]),
        ArabicLetter("ج", "جيم", "جِيم", palette[4]),
        ArabicLetter("ح", "حاء", "حَاء", palette[5]),
        ArabicLetter("خ", "خاء", "خَاء", palette[6]),
        ArabicLetter("د", "دال", "دَال", palette[7]),
        ArabicLetter("ذ", "ذال", "ذَال", palette[0]),
        ArabicLetter("ر", "راء", "رَاء", palette[1]),
        ArabicLetter("ز", "زاي", "زَاي", palette[2]),
        ArabicLetter("س", "سين", "سِين", palette[3]),
        ArabicLetter("ش", "شين", "شِين", palette[4]),
        ArabicLetter("ص", "صاد", "صَاد", palette[5]),
        ArabicLetter("ض", "ضاد", "ضَاد", palette[6]),
        ArabicLetter("ط", "طاء", "طَاء", palette[7]),
        ArabicLetter("ظ", "ظاء", "ظَاء", palette[0]),
        ArabicLetter("ع", "عين", "عَيْن", palette[1]),
        ArabicLetter("غ", "غين", "غَيْن", palette[2]),
        ArabicLetter("ف", "فاء", "فَاء", palette[3]),
        ArabicLetter("ق", "قاف", "قَاف", palette[4]),
        ArabicLetter("ك", "كاف", "كَاف", palette[5]),
        ArabicLetter("ل", "لام", "لَام", palette[6]),
        ArabicLetter("م", "ميم", "مِيم", palette[7]),
        ArabicLetter("ن", "نون", "نُون", palette[0]),
        ArabicLetter("هـ", "هاء", "هَاء", palette[1]),
        ArabicLetter("و", "واو", "وَاو", palette[2]),
        ArabicLetter("ي", "ياء", "يَاء", palette[3])
    )
}
