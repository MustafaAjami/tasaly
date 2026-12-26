package com.mustafaajami.tasaly.games.flagsquiz

import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.mustafaajami.tasaly.ui.theme.CardSurface
import com.mustafaajami.tasaly.ui.theme.CoralRed
import com.mustafaajami.tasaly.ui.theme.ElectricCyan
import com.mustafaajami.tasaly.ui.theme.EmeraldGreen
import com.mustafaajami.tasaly.ui.theme.GoldAccent
import com.mustafaajami.tasaly.ui.theme.MidnightBg
import com.mustafaajami.tasaly.ui.theme.SunsetOrange
import kotlinx.coroutines.delay

private enum class QuizPhase {
    MODE_SELECT,
    PLAYING,
    RESULTS
}

private const val QUESTIONS_PER_ROUND = 10
private const val SECONDS_PER_QUESTION = 15
private const val QUIZ_PREFS_NAME = "tasaly_scores"
private const val KEY_QUIZ_BEST = "flags_quiz_best"

@Composable
fun FlagsQuizScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(QUIZ_PREFS_NAME, Context.MODE_PRIVATE) }

    var phase by remember { mutableStateOf(QuizPhase.MODE_SELECT) }
    var selectedMode by remember { mutableStateOf(QuizMode.MIXED) }
    var questions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOptionId by remember { mutableStateOf<String?>(null) }
    var timedOut by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(SECONDS_PER_QUESTION) }

    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var bestStreak by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(prefs.getInt(KEY_QUIZ_BEST, 0)) }
    var isNewRecord by remember { mutableStateOf(false) }

    fun startQuiz(mode: QuizMode) {
        selectedMode = mode
        questions = QuizQuestionGenerator.generateRound(mode, QUESTIONS_PER_ROUND)
        currentIndex = 0
        selectedOptionId = null
        timedOut = false
        secondsLeft = SECONDS_PER_QUESTION
        score = 0
        correctCount = 0
        streak = 0
        bestStreak = 0
        isNewRecord = false
        phase = QuizPhase.PLAYING
    }

    fun moveToNextQuestion() {
        if (currentIndex + 1 < questions.size) {
            currentIndex++
            selectedOptionId = null
            timedOut = false
            secondsLeft = SECONDS_PER_QUESTION
        } else {
            if (score > bestScore) {
                bestScore = score
                isNewRecord = true
                prefs.edit { putInt(KEY_QUIZ_BEST, score) }
            }
            phase = QuizPhase.RESULTS
        }
    }

    fun submitAnswer(optionId: String) {
        if (selectedOptionId != null || timedOut) return
        val q = questions.getOrNull(currentIndex) ?: return
        selectedOptionId = optionId
        if (optionId == q.correctOptionId) {
            correctCount++
            streak++
            if (streak > bestStreak) bestStreak = streak
            val speedBonus = secondsLeft * 4
            val streakBonus = ((streak - 1) * 10).coerceAtMost(40)
            score += 100 + speedBonus + streakBonus
        } else {
            streak = 0
        }
    }

    // Per-question countdown timer
    LaunchedEffect(phase, currentIndex, selectedOptionId, timedOut) {
        if (phase != QuizPhase.PLAYING || selectedOptionId != null || timedOut) return@LaunchedEffect
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
        timedOut = true
        streak = 0
    }

    // Brief auto-advance after answer reveal so gameplay flows effortlessly
    LaunchedEffect(phase, currentIndex, selectedOptionId, timedOut) {
        if (phase == QuizPhase.PLAYING && (selectedOptionId != null || timedOut)) {
            delay(1650L)
            moveToNextQuestion()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A1D24), MidnightBg, Color(0xFF070C18))
                )
            )
            .safeDrawingPadding()
    ) {
        when (phase) {
            QuizPhase.MODE_SELECT -> {
                QuizModeSelectionView(
                    bestScore = bestScore,
                    onBack = onBack,
                    onSelectMode = { startQuiz(it) }
                )
            }

            QuizPhase.PLAYING -> {
                val question = questions.getOrNull(currentIndex)
                if (question != null) {
                    QuizActiveQuestionView(
                        question = question,
                        questionNumber = currentIndex + 1,
                        totalQuestions = questions.size,
                        secondsLeft = secondsLeft,
                        score = score,
                        streak = streak,
                        selectedOptionId = selectedOptionId,
                        timedOut = timedOut,
                        onBack = { phase = QuizPhase.MODE_SELECT },
                        onChooseOption = { submitAnswer(it) },
                        onNextNow = { moveToNextQuestion() }
                    )
                }
            }

            QuizPhase.RESULTS -> {
                QuizResultsView(
                    mode = selectedMode,
                    score = score,
                    bestScore = bestScore,
                    correctCount = correctCount,
                    totalQuestions = questions.size,
                    bestStreak = bestStreak,
                    isNewRecord = isNewRecord,
                    onPlayAgain = { startQuiz(selectedMode) },
                    onChangeMode = { phase = QuizPhase.MODE_SELECT },
                    onBackHome = onBack
                )
            }
        }
    }
}

@Composable
private fun QuizModeSelectionView(
    bestScore: Int,
    onBack: () -> Unit,
    onSelectMode: (QuizMode) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "العودة",
                        tint = Color.White
                    )
                }
                Text(
                    text = "أعلام ولغات",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }

            if (bestScore > 0) {
                Surface(
                    color = GoldAccent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.border(1.dp, GoldAccent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$bestScore",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldAccent
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Hero Banner
        Surface(
            color = Color(0xFF102A33),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, EmeraldGreen.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "🌍 🇪🇬 🇯🇵 🇫🇷 🇧🇷", fontSize = 34.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "مسابقة أعلام الدول ولغاتها",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "10 أسئلة مشوّقة في كل جولة مع مؤقّت وسلسلة نقاط إضافية",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "اختر نوع المسابقة",
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFFCBD5E1),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val modeGradients = listOf(
            listOf(Color(0xFF059669), Color(0xFF0D9488)),
            listOf(Color(0xFF2563EB), Color(0xFF06B6D4)),
            listOf(Color(0xFF7C3AED), Color(0xFFEC4899))
        )

        QuizMode.entries.forEachIndexed { idx, mode ->
            val colors = modeGradients[idx]
            val shape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .clip(shape)
                    .background(Brush.horizontalGradient(colors))
                    .border(1.dp, Color.White.copy(alpha = 0.2f), shape)
                    .clickable { onSelectMode(mode) }
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = mode.emoji, fontSize = 30.sp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = mode.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = mode.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizActiveQuestionView(
    question: QuizQuestion,
    questionNumber: Int,
    totalQuestions: Int,
    secondsLeft: Int,
    score: Int,
    streak: Int,
    selectedOptionId: String?,
    timedOut: Boolean,
    onBack: () -> Unit,
    onChooseOption: (String) -> Unit,
    onNextNow: () -> Unit
) {
    val isRevealed = selectedOptionId != null || timedOut
    val timerRatio = (secondsLeft.toFloat() / SECONDS_PER_QUESTION.toFloat()).coerceIn(0f, 1f)
    val timerColor = when {
        secondsLeft <= 4 -> CoralRed
        secondsLeft <= 8 -> GoldAccent
        else -> EmeraldGreen
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "العودة",
                    tint = Color.White
                )
            }

            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "السؤال $questionNumber / $totalQuestions",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (streak >= 2) {
                    Surface(
                        color = SunsetOrange.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = SunsetOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "$streak",
                                style = MaterialTheme.typography.labelLarge,
                                color = SunsetOrange
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = "$score نقطة",
                    style = MaterialTheme.typography.titleMedium,
                    color = ElectricCyan
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Timer Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = null,
                tint = timerColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF1A2540))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(timerRatio)
                        .height(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(timerColor)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${secondsLeft}ث",
                style = MaterialTheme.typography.labelLarge,
                color = timerColor,
                modifier = Modifier.width(34.dp),
                textAlign = TextAlign.End
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Question Showcase Card
        Surface(
            color = CardSurface,
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.2.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = question.prompt,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFCBD5E1),
                    textAlign = TextAlign.Center
                )
                if (question.showcaseEmoji != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = question.showcaseEmoji,
                        fontSize = if (question.kind == QuestionKind.LANGUAGE_TO_COUNTRY) 52.sp else 84.sp
                    )
                }
                if (question.showcaseTitle != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = question.showcaseTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Answer Options
        if (question.kind == QuestionKind.COUNTRY_TO_FLAG) {
            // 2x2 Flag Grid
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                question.options.chunked(2).forEach { rowOptions ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowOptions.forEach { option ->
                            QuizOptionButton(
                                option = option,
                                isRevealed = isRevealed,
                                isCorrect = option.id == question.correctOptionId,
                                isSelected = option.id == selectedOptionId,
                                onClick = { onChooseOption(option.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(104.dp)
                            )
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                question.options.forEach { option ->
                    QuizOptionButton(
                        option = option,
                        isRevealed = isRevealed,
                        isCorrect = option.id == question.correctOptionId,
                        isSelected = option.id == selectedOptionId,
                        onClick = { onChooseOption(option.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Reveal Educational Fact Banner
        if (isRevealed) {
            Spacer(modifier = Modifier.height(14.dp))
            val isCorrectAnswer = selectedOptionId == question.correctOptionId
            val bannerColor = if (isCorrectAnswer) EmeraldGreen else CoralRed
            Surface(
                color = bannerColor.copy(alpha = 0.16f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, bannerColor.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                    .clickable { onNextNow() }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = when {
                            timedOut -> "⏰ انتهى الوقت!"
                            isCorrectAnswer -> "✅ إجابة صحيحة! أحسنت"
                            else -> "❌ إجابة غير صحيحة"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = bannerColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${question.country.flagEmoji} ${question.country.nameAr} • العاصمة: ${question.country.capitalAr} • اللغة: ${question.country.languageAr}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizOptionButton(
    option: QuizOption,
    isRevealed: Boolean,
    isCorrect: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val targetBg = when {
        !isRevealed -> CardSurface
        isCorrect -> EmeraldGreen.copy(alpha = 0.28f)
        isSelected && !isCorrect -> CoralRed.copy(alpha = 0.28f)
        else -> CardSurface.copy(alpha = 0.55f)
    }
    val targetBorder = when {
        !isRevealed -> Color.White.copy(alpha = 0.14f)
        isCorrect -> EmeraldGreen
        isSelected && !isCorrect -> CoralRed
        else -> Color.Transparent
    }

    val bgColor by animateColorAsState(targetValue = targetBg, label = "optionBg")
    val borderColor by animateColorAsState(targetValue = targetBorder, label = "optionBorder")
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(1.5.dp, borderColor, shape)
            .clickable(enabled = !isRevealed, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = if (option.isFlagOption) 10.dp else 15.dp),
        contentAlignment = Alignment.Center
    ) {
        if (option.isFlagOption) {
            Text(
                text = option.label,
                fontSize = 54.sp,
                textAlign = TextAlign.Center
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                if (isRevealed && isCorrect) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldGreen
                    )
                } else if (isRevealed && isSelected && !isCorrect) {
                    Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = null,
                        tint = CoralRed
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizResultsView(
    mode: QuizMode,
    score: Int,
    bestScore: Int,
    correctCount: Int,
    totalQuestions: Int,
    bestStreak: Int,
    isNewRecord: Boolean,
    onPlayAgain: () -> Unit,
    onChangeMode: () -> Unit,
    onBackHome: () -> Unit
) {
    val accuracy = if (totalQuestions > 0) (correctCount * 100) / totalQuestions else 0
    val stars = when {
        accuracy >= 85 -> 3
        accuracy >= 55 -> 2
        accuracy >= 25 -> 1
        else -> 0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = CardSurface,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, EmeraldGreen.copy(alpha = 0.4f), RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isNewRecord) {
                    Surface(
                        color = GoldAccent.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "🎉 رقم قياسي جديد!",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldAccent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Stars Row
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { idx ->
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (idx < stars) GoldAccent else Color(0xFF334155),
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = when (stars) {
                        3 -> "أداء رائع جداً!"
                        2 -> "نتيجة ممتازة!"
                        1 -> "محاولة جيدة!"
                        else -> "حاول مرة أخرى!"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ResultMetric("النقاط", "$score", ElectricCyan)
                    ResultMetric("الصحيحة", "$correctCount/$totalQuestions", EmeraldGreen)
                    ResultMetric("أطول سلسلة", "$bestStreak", SunsetOrange)
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "أعلى نتيجة مسجلة: $bestScore نقطة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GoldAccent
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onPlayAgain,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreen,
                        contentColor = Color(0xFF032318)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = "العب مجدداً",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onChangeMode,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF24325B),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("تغيير الوضع")
                    }
                    Button(
                        onClick = onBackHome,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1A2442),
                            contentColor = Color(0xFFCBD5E1)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("الرئيسية")
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.16f))
                .border(1.2.dp, color.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 12.sp,
            color = Color(0xFF94A3B8)
        )
    }
}
