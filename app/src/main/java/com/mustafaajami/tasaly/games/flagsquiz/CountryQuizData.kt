package com.mustafaajami.tasaly.games.flagsquiz

data class CountryInfo(
    val code: String,
    val nameAr: String,
    val flagEmoji: String,
    val languageAr: String,
    val capitalAr: String,
    val continentAr: String
)

enum class QuizMode(
    val title: String,
    val subtitle: String,
    val emoji: String
) {
    MIXED("مسابقة شاملة", "تحدٍّ متنوع بين أعلام الدول ولغاتها الرسمية", "🌐"),
    FLAGS("أعلام الدول", "تعرّف على أعلام دول العالم واختبر ذاكرتك البصرية", "🚩"),
    LANGUAGES("لغات العالم", "اكتشف اللغات الرسمية لمختلف الدول", "🗣️")
}

enum class QuestionKind {
    FLAG_TO_COUNTRY,
    COUNTRY_TO_FLAG,
    COUNTRY_TO_LANGUAGE,
    LANGUAGE_TO_COUNTRY
}

data class QuizOption(
    val id: String,
    val label: String,
    val isFlagOption: Boolean = false
)

data class QuizQuestion(
    val kind: QuestionKind,
    val prompt: String,
    val showcaseEmoji: String?,
    val showcaseTitle: String?,
    val options: List<QuizOption>,
    val correctOptionId: String,
    val country: CountryInfo
)

object WorldCountriesCatalog {
    val countries: List<CountryInfo> = listOf(
        CountryInfo("EG", "مصر", "🇪🇬", "العربية", "القاهرة", "أفريقيا"),
        CountryInfo("SA", "السعودية", "🇸🇦", "العربية", "الرياض", "آسيا"),
        CountryInfo("AE", "الإمارات", "🇦🇪", "العربية", "أبوظبي", "آسيا"),
        CountryInfo("MA", "المغرب", "🇲🇦", "العربية", "الرباط", "أفريقيا"),
        CountryInfo("JO", "الأردن", "🇯🇴", "العربية", "عمّان", "آسيا"),
        CountryInfo("LB", "لبنان", "🇱🇧", "العربية", "بيروت", "آسيا"),
        CountryInfo("IQ", "العراق", "🇮🇶", "العربية", "بغداد", "آسيا"),
        CountryInfo("TN", "تونس", "🇹🇳", "العربية", "تونس", "أفريقيا"),
        CountryInfo("DZ", "الجزائر", "🇩🇿", "العربية", "الجزائر", "أفريقيا"),
        CountryInfo("PS", "فلسطين", "🇵🇸", "العربية", "القدس", "آسيا"),
        CountryInfo("KW", "الكويت", "🇰🇼", "العربية", "الكويت", "آسيا"),
        CountryInfo("QA", "قطر", "🇶🇦", "العربية", "الدوحة", "آسيا"),
        CountryInfo("OM", "عُمان", "🇴🇲", "العربية", "مسقط", "آسيا"),
        CountryInfo("JP", "اليابان", "🇯🇵", "اليابانية", "طوكيو", "آسيا"),
        CountryInfo("KR", "كوريا الجنوبية", "🇰🇷", "الكورية", "سيول", "آسيا"),
        CountryInfo("CN", "الصين", "🇨🇳", "الصينية", "بكين", "آسيا"),
        CountryInfo("IN", "الهند", "🇮🇳", "الهندية", "نيودلهي", "آسيا"),
        CountryInfo("TR", "تركيا", "🇹🇷", "التركية", "أنقرة", "آسيا وأوروبا"),
        CountryInfo("IR", "إيران", "🇮🇷", "الفارسية", "طهران", "آسيا"),
        CountryInfo("ID", "إندونيسيا", "🇮🇩", "الإندونيسية", "جاكرتا", "آسيا"),
        CountryInfo("PK", "باكستان", "🇵🇰", "الأردية", "إسلام آباد", "آسيا"),
        CountryInfo("TH", "تايلاند", "🇹🇭", "التايلاندية", "بانكوك", "آسيا"),
        CountryInfo("VN", "فيتنام", "🇻🇳", "الفيتنامية", "هانوي", "آسيا"),
        CountryInfo("FR", "فرنسا", "🇫🇷", "الفرنسية", "باريس", "أوروبا"),
        CountryInfo("DE", "ألمانيا", "🇩🇪", "الألمانية", "برلين", "أوروبا"),
        CountryInfo("ES", "إسبانيا", "🇪🇸", "الإسبانية", "مدريد", "أوروبا"),
        CountryInfo("IT", "إيطاليا", "🇮🇹", "الإيطالية", "روما", "أوروبا"),
        CountryInfo("PT", "البرتغال", "🇵🇹", "البرتغالية", "لشبونة", "أوروبا"),
        CountryInfo("BR", "البرازيل", "🇧🇷", "البرتغالية", "برازيليا", "أمريكا الجنوبية"),
        CountryInfo("GB", "المملكة المتحدة", "🇬🇧", "الإنجليزية", "لندن", "أوروبا"),
        CountryInfo("US", "الولايات المتحدة", "🇺🇸", "الإنجليزية", "واشنطن", "أمريكا الشمالية"),
        CountryInfo("AU", "أستراليا", "🇦🇺", "الإنجليزية", "كانبرا", "أوقيانوسيا"),
        CountryInfo("RU", "روسيا", "🇷🇺", "الروسية", "موسكو", "أوروبا وآسيا"),
        CountryInfo("GR", "اليونان", "🇬🇷", "اليونانية", "أثينا", "أوروبا"),
        CountryInfo("SE", "السويد", "🇸🇪", "السويدية", "ستوكهولم", "أوروبا"),
        CountryInfo("NL", "هولندا", "🇳🇱", "الهولندية", "أمستردام", "أوروبا"),
        CountryInfo("PL", "بولندا", "🇵🇱", "البولندية", "وارسو", "أوروبا"),
        CountryInfo("NO", "النرويج", "🇳🇴", "النرويجية", "أوسلو", "أوروبا"),
        CountryInfo("FI", "فنلندا", "🇫🇮", "الفنلندية", "هلسنكي", "أوروبا"),
        CountryInfo("MX", "المكسيك", "🇲🇽", "الإسبانية", "مكسيكو سيتي", "أمريكا الشمالية"),
        CountryInfo("AR", "الأرجنتين", "🇦🇷", "الإسبانية", "بوينس آيرس", "أمريكا الجنوبية"),
        CountryInfo("UA", "أوكرانيا", "🇺🇦", "الأوكرانية", "كييف", "أوروبا")
    )

    val allDistinctLanguages: List<String> = countries.map { it.languageAr }.distinct()
}

object QuizQuestionGenerator {

    fun generateRound(mode: QuizMode, totalQuestions: Int = 10): List<QuizQuestion> {
        val pool = WorldCountriesCatalog.countries.shuffled()
        val chosenCountries = pool.take(totalQuestions)

        return chosenCountries.mapIndexed { index, country ->
            val kind = when (mode) {
                QuizMode.FLAGS -> if (index % 3 == 2) QuestionKind.COUNTRY_TO_FLAG else QuestionKind.FLAG_TO_COUNTRY
                QuizMode.LANGUAGES -> if (index % 3 == 2) QuestionKind.LANGUAGE_TO_COUNTRY else QuestionKind.COUNTRY_TO_LANGUAGE
                QuizMode.MIXED -> when (index % 4) {
                    0 -> QuestionKind.FLAG_TO_COUNTRY
                    1 -> QuestionKind.COUNTRY_TO_LANGUAGE
                    2 -> QuestionKind.COUNTRY_TO_FLAG
                    else -> QuestionKind.LANGUAGE_TO_COUNTRY
                }
            }
            buildQuestion(kind, country)
        }
    }

    private fun buildQuestion(kind: QuestionKind, target: CountryInfo): QuizQuestion {
        val all = WorldCountriesCatalog.countries
        return when (kind) {
            QuestionKind.FLAG_TO_COUNTRY -> {
                val distractors = all.filter { it.code != target.code }.shuffled().take(3)
                val options = (distractors + target).shuffled().map {
                    QuizOption(id = it.code, label = it.nameAr)
                }
                QuizQuestion(
                    kind = kind,
                    prompt = "ما اسم الدولة صاحبة هذا العلم؟",
                    showcaseEmoji = target.flagEmoji,
                    showcaseTitle = null,
                    options = options,
                    correctOptionId = target.code,
                    country = target
                )
            }

            QuestionKind.COUNTRY_TO_FLAG -> {
                val distractors = all.filter { it.code != target.code }.shuffled().take(3)
                val options = (distractors + target).shuffled().map {
                    QuizOption(id = it.code, label = it.flagEmoji, isFlagOption = true)
                }
                QuizQuestion(
                    kind = kind,
                    prompt = "اختر علم الدولة التالية:",
                    showcaseEmoji = null,
                    showcaseTitle = target.nameAr,
                    options = options,
                    correctOptionId = target.code,
                    country = target
                )
            }

            QuestionKind.COUNTRY_TO_LANGUAGE -> {
                val wrongLanguages = WorldCountriesCatalog.allDistinctLanguages
                    .filter { it != target.languageAr }
                    .shuffled()
                    .take(3)
                val options = (wrongLanguages + target.languageAr).shuffled().map { lang ->
                    QuizOption(id = lang, label = lang)
                }
                QuizQuestion(
                    kind = kind,
                    prompt = "ما هي اللغة الرسمية في هذه الدولة؟",
                    showcaseEmoji = target.flagEmoji,
                    showcaseTitle = target.nameAr,
                    options = options,
                    correctOptionId = target.languageAr,
                    country = target
                )
            }

            QuestionKind.LANGUAGE_TO_COUNTRY -> {
                // Ensure none of the distractors share the same official language as target
                val distractors = all
                    .filter { it.languageAr != target.languageAr }
                    .shuffled()
                    .take(3)
                val options = (distractors + target).shuffled().map {
                    QuizOption(id = it.code, label = "${it.flagEmoji}  ${it.nameAr}")
                }
                QuizQuestion(
                    kind = kind,
                    prompt = "أي من هذه الدول لغتها الرسمية هي:",
                    showcaseEmoji = "🗣️",
                    showcaseTitle = target.languageAr,
                    options = options,
                    correctOptionId = target.code,
                    country = target
                )
            }
        }
    }
}
