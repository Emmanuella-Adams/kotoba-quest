package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.QuizQuestion
import com.example.ui.QuestViewModel
import com.example.ui.theme.*

// ============================================================================
// MAIN SCREEN ROUTER
// ============================================================================
@Composable
fun QuestAppContent(viewModel: QuestViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val allVocab by viewModel.allVocabulary.collectAsState()
    val progress by viewModel.userProgress.collectAsState()
    val completedLessons by viewModel.completedLessons.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
            when (screen) {
                "splash" -> SplashScreen(onGetStarted = { viewModel.navigateTo("home") })
                "home" -> HomeScreen(
                    viewModel = viewModel,
                    allVocab = allVocab,
                    progress = progress,
                    completedLessons = completedLessons
                )
                "unit_selection" -> UnitSelectionScreen(
                    viewModel = viewModel,
                    completedLessons = completedLessons
                )
                "lesson" -> LessonScreen(viewModel = viewModel)
                "quiz" -> QuizScreen(viewModel = viewModel)
                "complete" -> LessonCompleteScreen(
                    viewModel = viewModel,
                    progress = progress
                )
                "progress" -> ProgressScreen(
                    viewModel = viewModel,
                    allVocab = allVocab,
                    progress = progress
                )
                "settings" -> SettingsScreen(
                    viewModel = viewModel,
                    progress = progress
                )
                else -> HomeScreen(viewModel, allVocab, progress, completedLessons)
            }
        }
    }
}

// ============================================================================
// 1. SPLASH SCREEN
// ============================================================================
@Composable
fun SplashScreen(onGetStarted: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(listOf(Color.White, OffWhite))),
        contentAlignment = Alignment.Center
    ) {
        // Decorative background Japanese Sun accent
        Canvas(modifier = Modifier.size(300.dp)) {
            drawCircle(
                color = JapanRed.copy(alpha = 0.04f),
                radius = size.minDimension / 2
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Authentic Red Emblem
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(JapanRed)
                    .border(3.dp, CharcoalSlate, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ことば",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "KOTOBA QUEST",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CharcoalSlate,
                letterSpacing = 2.sp
            )

            Text(
                text = "言葉クエスト",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = JapanRed,
                letterSpacing = 6.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Master Japanese vocabularies through structured bites and interactive quizzes. Completely offline, zero ads.",
                fontSize = 15.sp,
                color = CharcoalSlate.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = onGetStarted,
                colors = ButtonDefaults.buttonColors(containerColor = JapanRed),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(54.dp)
                    .border(2.dp, CharcoalSlate, RoundedCornerShape(16.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "START ADVENTURE",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 15.sp,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Get Started",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

// ============================================================================
// 2. HOME SCREEN
// ============================================================================
@Composable
fun HomeScreen(
    viewModel: QuestViewModel,
    allVocab: List<Vocabulary>,
    progress: UserProgress?,
    completedLessons: List<CompletedLesson>
) {
    val totalWords = allVocab.size
    val learnedWords = allVocab.count { it.isLearned }
    val xp = progress?.totalXp ?: 0
    val streak = progress?.currentStreak ?: 0

    Scaffold(
        bottomBar = { HomeBottomNavigation(activeTab = "home", viewModel = viewModel) },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(OffWhite)
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                // Clean Minimal Brand Header Section matching Mock HTML exactly
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Kotoba ",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = CharcoalSlate,
                                letterSpacing = (-0.5).sp
                            )
                            Text(
                                text = "Quest",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = JapanRed,
                                letterSpacing = (-0.5).sp
                            )
                        }
                        Text(
                            text = "LEVEL: BEGINNER I",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MutedText,
                            letterSpacing = 1.5.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    // JD Rounded User profile bubble
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ActivePill)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "JD",
                            color = Color(0xFF21005D),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // High Quality Metrics Row matching bg-[#F3F3F1] and border-[#E6E6E3]
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = "Streak",
                        value = "$streak Days",
                        icon = "🔥",
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Words",
                        value = "$learnedWords / $totalWords",
                        icon = "🪙",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Continue Learning Core Card using PurpleAccent and Mock HTML layouts
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(32.dp))
                        .background(PurpleAccent)
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            text = "CURRENT FOCUS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.8f),
                            letterSpacing = 1.5.sp
                        )

                        // Identify next uncompleted unit
                        var nextUnit = 1
                        var nextLesson = 1
                        outer@ for (u in 1..8) {
                            for (l in 1..3) {
                                val isDone = completedLessons.any { it.unitId == u && it.lessonId == l }
                                if (!isDone) {
                                    nextUnit = u
                                    nextLesson = l
                                    break@outer
                                }
                            }
                        }

                        val catName = viewModel.getUnitCategoryName(nextUnit)

                        Text(
                            text = "Unit $nextUnit: $catName",
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = Color.White,
                            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Lesson $nextLesson of 3",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.9f)
                            )

                            val overallCompleted = completedLessons.count { it.unitId == nextUnit }
                            val percent = ((overallCompleted * 100) / 3)
                            Text(
                                text = "$percent% Complete",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val progressRatio = (completedLessons.count { it.unitId == nextUnit }.toFloat() / 3f).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = progressRatio,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.2f)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { viewModel.continueLearning() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = PurpleAccent
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Text(
                                "CONTINUE LEARNING",
                                fontWeight = FontWeight.Bold,
                                color = PurpleAccent,
                                fontSize = 14.sp,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }

            // Upcoming Units Section matching Mock HTML perfectly
            item {
                Text(
                    text = "UPCOMING UNITS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MutedText,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(2) { index ->
                var nextUnit = 1
                outer@ for (u in 1..8) {
                    for (l in 1..3) {
                        val isDone = completedLessons.any { it.unitId == u && it.lessonId == l }
                        if (!isDone) {
                            nextUnit = u
                            break@outer
                        }
                    }
                }

                val displayUnitId = ((nextUnit + index) % 8) + 1
                val categoryName = viewModel.getUnitCategoryName(displayUnitId)
                val unitDesc = getUnitDetails(displayUnitId)
                val completionInUnit = completedLessons.count { it.unitId == displayUnitId }
                val ratio = completionInUnit / 3f
                val unitEmoji = when (displayUnitId) {
                    1 -> "👋"
                    2 -> "🔢"
                    3 -> "👨‍👩‍👧"
                    4 -> "🏫"
                    5 -> "🍣"
                    6 -> "✈️"
                    7 -> "🛍️"
                    8 -> "📅"
                    else -> "🇯🇵"
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.navigateTo("unit_selection") }
                        .border(1.dp, PlatinumGray, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0xFFFEF7FF), RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFFE7E0EC), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = unitEmoji, fontSize = 20.sp)
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Unit $displayUnitId: $categoryName",
                                fontWeight = FontWeight.Bold,
                                color = CharcoalSlate,
                                fontSize = 15.sp
                            )
                            Text(
                                text = unitDesc,
                                color = MutedText,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .border(1.dp, PlatinumGray, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${(ratio * 100).toInt()}%",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MutedText
                            )
                        }
                    }
                }
            }

            // Daily Goal Progress Tracker Card
            item {
                val dailyGoal = progress?.dailyGoalWords ?: 10
                val wordsStudiedToday = progress?.studyWordsToday ?: 0
                val ratio = if (dailyGoal > 0) (wordsStudiedToday.toFloat() / dailyGoal).coerceIn(0f, 1f) else 1f

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, PlatinumGray, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "DAILY STUDY GOAL",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MossGreen,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "Learned Today: $wordsStudiedToday / $dailyGoal words",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CharcoalSlate
                                )
                            }
                            if (ratio >= 1f) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Completed Goal",
                                    tint = MossGreen,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LinearProgressIndicator(
                            progress = ratio,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = MossGreen,
                            trackColor = StreakBg
                        )
                    }
                }
            }

            // Fun Tip Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CharcoalSlate),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Tip",
                            tint = SunGold,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Did you know?",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SunGold
                            )
                            Text(
                                text = "Vocabulary repetition builds long-term recall. Try returning daily to solidify your streak and master all 8 units!",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.85f),
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(StreakBg, RoundedCornerShape(16.dp))
            .border(1.dp, StreakBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = icon,
            fontSize = 24.sp
        )
        Column {
            Text(
                text = title.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MutedText,
                lineHeight = 12.sp,
                letterSpacing = 0.5.sp
            )
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = CharcoalSlate,
                lineHeight = 18.sp
            )
        }
    }
}


// ============================================================================
// 3. UNIT SELECTION SCREEN
// ============================================================================
@Composable
fun UnitSelectionScreen(
    viewModel: QuestViewModel,
    completedLessons: List<CompletedLesson>
) {
    Scaffold(
        bottomBar = { HomeBottomNavigation(activeTab = "units", viewModel = viewModel) },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(OffWhite)
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "COURSE UNIT MAP",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = CharcoalSlate
                )
                Text(
                    text = "Choose a Unit category and launch specific bite-sized lessons",
                    fontSize = 13.sp,
                    color = CharcoalSlate.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            items(8) { index ->
                val unitId = index + 1
                val categoryName = viewModel.getUnitCategoryName(unitId)

                // Calculate completed count for this unit
                val completionInUnit = completedLessons.count { it.unitId == unitId }
                // Since each unit has exactly 3 lessons
                val ratio = completionInUnit / 3f

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (ratio >= 1f) 2.dp else 1.5.dp,
                            color = if (ratio >= 1f) MossGreen else PlatinumGray,
                            shape = RoundedCornerShape(18.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = if (ratio >= 1f) MossGreen.copy(alpha = 0.15f) else JapanRed.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "UNIT $unitId",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ratio >= 1f) MossGreen else JapanRed,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = categoryName,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CharcoalSlate
                                )
                            }

                            // Completion circle
                            Box(contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(
                                    progress = ratio,
                                    modifier = Modifier.size(46.dp),
                                    color = if (ratio >= 1f) MossGreen else JapanRed,
                                    trackColor = PlatinumGray,
                                    strokeWidth = 4.dp
                                )
                                Text(
                                    text = "${completionInUnit}/3",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CharcoalSlate
                                )
                            }
                        }

                        // Short description of the categories to assist beginners
                        val description = getUnitDetails(unitId)
                        Text(
                            text = description,
                            fontSize = 12.sp,
                            color = CharcoalSlate.copy(alpha = 0.5f),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        Divider(color = PlatinumGray, modifier = Modifier.padding(vertical = 10.dp))

                        // Render lessons inside this unit
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (l in 1..3) {
                                val isLessonDone = completedLessons.any { it.unitId == unitId && it.lessonId == l }
                                val isActive = !isLessonDone && (l == 1 || completedLessons.any { it.unitId == unitId && it.lessonId == (l - 1) })

                                Button(
                                    onClick = { viewModel.startLesson(unitId, l) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = when {
                                            isLessonDone -> MossGreen
                                            isActive -> JapanRed
                                            else -> CharcoalSlate.copy(alpha = 0.15f)
                                        }
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .border(
                                            width = 1.dp,
                                            color = if (isLessonDone || isActive) CharcoalSlate else Color.Transparent,
                                            shape = RoundedCornerShape(10.dp)
                                        ),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isLessonDone) Icons.Default.Check else Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            tint = if (isLessonDone || isActive) Color.White else CharcoalSlate.copy(alpha = 0.4f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "L$l",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isLessonDone || isActive) Color.White else CharcoalSlate.copy(alpha = 0.5f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// ============================================================================
// 4. LESSON SCREEN (Word-By-Word)
// ============================================================================
@Composable
fun LessonScreen(viewModel: QuestViewModel) {
    val activeWords by viewModel.activeLessonWords.collectAsState()
    val activeWordIndex by viewModel.activeWordIndex.collectAsState()
    val unitId by viewModel.selectedUnitId.collectAsState()
    val lessonId by viewModel.selectedLessonId.collectAsState()

    val word = activeWords.getOrNull(activeWordIndex)

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.navigateTo("units") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Exit lesson",
                            tint = CharcoalSlate
                        )
                    }

                    Text(
                        text = "Unit $unitId • Lesson $lessonId",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = CharcoalSlate
                    )

                    // Spacer mirroring close
                    Spacer(modifier = Modifier.width(48.dp))
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Progress Indicator
                val progressRatio = if (activeWords.isNotEmpty()) (activeWordIndex.toFloat() / activeWords.size) else 0f
                LinearProgressIndicator(
                    progress = progressRatio,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = JapanRed,
                    trackColor = PlatinumGray
                )
            }
        }
    ) { innerPadding ->
        if (word != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OffWhite)
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Focus Vocabulary Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 16.dp)
                        .border(2.dp, PlatinumGray, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Category pill
                        Box(
                            modifier = Modifier
                                .background(JapanRed.copy(alpha = 0.08f), CircleShape)
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "VOCABULARY",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = JapanRed,
                                letterSpacing = 1.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(30.dp))

                        // Large Japanese Text
                        Text(
                            text = word.japanese,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Black,
                            color = CharcoalSlate,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Reading
                        Text(
                            text = "Reading: ${word.hiragana}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = JapanRed,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // English Meaning
                        Text(
                            text = word.english,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CharcoalSlate,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(30.dp))
                        Divider(color = PlatinumGray, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(24.dp))

                        // Example Sentence block
                        Text(
                            text = "EXAMPLE SENTENCE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalSlate.copy(alpha = 0.5f),
                            letterSpacing = 1.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = word.exampleSentence,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalSlate,
                            textAlign = TextAlign.Center,
                            lineHeight = 28.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = word.exampleTranslation,
                            fontSize = 14.sp,
                            color = CharcoalSlate.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }

                // Bottom Action buttons
                Button(
                    onClick = { viewModel.nextWord() },
                    colors = ButtonDefaults.buttonColors(containerColor = JapanRed),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .border(2.dp, CharcoalSlate, RoundedCornerShape(16.dp))
                ) {
                    Text(
                        text = if (activeWordIndex == activeWords.size - 1) "PROCEED TO QUIZ!" else "GOT IT!",
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontSize = 16.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

// ============================================================================
// 5. QUIZ SCREEN
// ============================================================================
@Composable
fun QuizScreen(viewModel: QuestViewModel) {
    val questions by viewModel.quizQuestions.collectAsState()
    val index by viewModel.quizQuestionIndex.collectAsState()
    val correctCount by viewModel.quizCorrectCount.collectAsState()

    val question = questions.getOrNull(index)

    // User selection state
    var selectedOption by remember(index) { mutableStateOf<String?>(null) }
    var hasCheckedAnswer by remember(index) { mutableStateOf(false) }
    var isAnswerCorrect by remember(index) { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.navigateTo("home") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Exit Quiz",
                            tint = CharcoalSlate
                        )
                    }

                    Text(
                        text = "Practice Quiz",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = CharcoalSlate
                    )

                    // Correct score count
                    Box(
                        modifier = Modifier
                            .background(MossGreen.copy(alpha = 0.1f), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Score: $correctCount",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MossGreen
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val progressRatio = if (questions.isNotEmpty()) (index.toFloat() / questions.size) else 0f
                LinearProgressIndicator(
                    progress = progressRatio,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = MossGreen,
                    trackColor = PlatinumGray
                )
            }
        }
    ) { innerPadding ->
        if (question != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OffWhite)
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Dynamic contents based on the exercise subtype
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    when (question) {
                        is QuizQuestion.MultipleChoice -> {
                            StandardExerciseContent(
                                questionTitle = question.question,
                                optionalContent = null,
                                options = question.options,
                                selectedOption = selectedOption,
                                hasCheckedAnswer = hasCheckedAnswer,
                                correctAnswer = question.correctAnswer,
                                onOptionSelected = { if (!hasCheckedAnswer) selectedOption = it }
                            )
                        }
                        is QuizQuestion.ReverseTranslation -> {
                            StandardExerciseContent(
                                questionTitle = question.question,
                                optionalContent = null,
                                options = question.options,
                                selectedOption = selectedOption,
                                hasCheckedAnswer = hasCheckedAnswer,
                                correctAnswer = question.correctAnswer,
                                onOptionSelected = { if (!hasCheckedAnswer) selectedOption = it }
                            )
                        }
                        is QuizQuestion.SentenceUnderstanding -> {
                            StandardExerciseContent(
                                questionTitle = question.question,
                                optionalContent = question.sentence,
                                options = question.options,
                                selectedOption = selectedOption,
                                hasCheckedAnswer = hasCheckedAnswer,
                                correctAnswer = question.correctAnswer,
                                onOptionSelected = { if (!hasCheckedAnswer) selectedOption = it }
                            )
                        }
                        is QuizQuestion.Matching -> {
                            // Render Tactile Grid Matching game
                            MatchingExerciseContent(
                                question = question,
                                onMatchingFinished = {
                                    selectedOption = "MATCHED_OK"
                                    isAnswerCorrect = true
                                    hasCheckedAnswer = true
                                }
                            )
                        }
                    }
                }

                // Check or continue button
                if (question is QuizQuestion.Matching) {
                    // Matching answers auto checking
                    if (hasCheckedAnswer) {
                        Button(
                            onClick = { viewModel.submitQuizAnswer(true) },
                            colors = ButtonDefaults.buttonColors(containerColor = MossGreen),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .border(1.5.dp, CharcoalSlate, RoundedCornerShape(16.dp))
                        ) {
                            Text("CONTINUE", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                } else {
                    // Standard checking action controls
                    Column {
                        if (hasCheckedAnswer) {
                            val alertColor = if (isAnswerCorrect) MossGreen else JapanRed
                            val bannerBg = if (isAnswerCorrect) MossGreen.copy(alpha = 0.12f) else JapanRed.copy(alpha = 0.08f)
                            
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .border(1.5.dp, alertColor, RoundedCornerShape(14.dp)),
                                colors = CardDefaults.cardColors(containerColor = bannerBg)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isAnswerCorrect) Icons.Default.CheckCircle else Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = alertColor,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = if (isAnswerCorrect) "Excellent! Correct (+5 XP)" else "Incorrect Answer",
                                            fontWeight = FontWeight.Bold,
                                            color = alertColor,
                                            fontSize = 15.sp
                                        )
                                        if (!isAnswerCorrect) {
                                            val correctString = getCorrectAnswerString(question)
                                            Text(
                                                text = "Correct: $correctString",
                                                fontSize = 13.sp,
                                                color = CharcoalSlate.copy(alpha = 0.75f)
                                            )
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    viewModel.submitQuizAnswer(isAnswerCorrect)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = alertColor),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .border(1.5.dp, CharcoalSlate, RoundedCornerShape(16.dp))
                            ) {
                                Text(
                                    text = "CONTINUE",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    letterSpacing = 1.sp
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (selectedOption != null) {
                                        val correctStr = getCorrectAnswerString(question)
                                        isAnswerCorrect = (selectedOption == correctStr)
                                        hasCheckedAnswer = true
                                    }
                                },
                                enabled = selectedOption != null,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = JapanRed,
                                    disabledContainerColor = CharcoalSlate.copy(alpha = 0.15f)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (selectedOption != null) CharcoalSlate else Color.Transparent,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                            ) {
                                Text(
                                    text = "CHECK ANSWER",
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedOption != null) Color.White else CharcoalSlate.copy(alpha = 0.4f),
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// STANDARD OPTIONS EXERCISE LAYOUT
// ============================================================================
@Composable
fun StandardExerciseContent(
    questionTitle: String,
    optionalContent: String?,
    options: List<String>,
    selectedOption: String?,
    hasCheckedAnswer: Boolean,
    correctAnswer: String,
    onOptionSelected: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, PlatinumGray, RoundedCornerShape(18.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = questionTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = CharcoalSlate,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                if (optionalContent != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = optionalContent,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = JapanRed,
                        textAlign = TextAlign.Center,
                        lineHeight = 31.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Options lists
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { option ->
                val isSelected = (selectedOption == option)
                val isCorrect = (option == correctAnswer)

                val cardBg = when {
                    hasCheckedAnswer && isSelected && isCorrect -> MossGreen.copy(alpha = 0.15f)
                    hasCheckedAnswer && isSelected && !isCorrect -> JapanRed.copy(alpha = 0.08f)
                    hasCheckedAnswer && isCorrect -> MossGreen.copy(alpha = 0.15f)
                    isSelected -> CharcoalSlate.copy(alpha = 0.08f)
                    else -> Color.White
                }

                val borderTint = when {
                    hasCheckedAnswer && isSelected && isCorrect -> MossGreen
                    hasCheckedAnswer && isSelected && !isCorrect -> JapanRed
                    hasCheckedAnswer && isCorrect -> MossGreen
                    isSelected -> CharcoalSlate
                    else -> PlatinumGray
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOptionSelected(option) }
                        .border(
                            width = if (isSelected) 2.dp else 1.5.dp,
                            color = borderTint,
                            shape = RoundedCornerShape(14.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = cardBg)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = option,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalSlate,
                            modifier = Modifier.weight(1f)
                        )

                        // Visual indicator icons
                        if (hasCheckedAnswer) {
                            if (isCorrect) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Correct",
                                    tint = MossGreen
                                )
                            } else if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Incorrect",
                                    tint = JapanRed
                                )
                            }
                        } else {
                            RadioButton(
                                selected = isSelected,
                                onClick = { onOptionSelected(option) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = CharcoalSlate,
                                    unselectedColor = PlatinumGray
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// TACTILE GRID MATCHING GAME GRAPHICS
// ============================================================================
@Composable
fun MatchingExerciseContent(
    question: QuizQuestion.Matching,
    onMatchingFinished: () -> Unit
) {
    // Game selection arrays
    var activeJpSelection by remember { mutableStateOf<String?>(null) }
    var activeEnSelection by remember { mutableStateOf<String?>(null) }

    // Matches concluded map
    val solvedPairs = remember { mutableStateMapOf<String, String>() }

    // Handle check
    LaunchedEffect(activeJpSelection, activeEnSelection) {
        val jp = activeJpSelection
        val en = activeEnSelection
        if (jp != null && en != null) {
            val correctEn = question.correctPairs[jp]
            if (correctEn == en) {
                // Correct Match
                solvedPairs[jp] = en
                // Check if all matched
                if (solvedPairs.size == question.correctPairs.size) {
                    onMatchingFinished()
                }
            } else {
                // Incorrect match, resets selection
            }
            activeJpSelection = null
            activeEnSelection = null
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, PlatinumGray, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "MATCHING GAME",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MossGreen,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tap a Japanese word, then tap its English translation meaning to match them up!",
                    fontSize = 14.sp,
                    color = CharcoalSlate.copy(alpha = 0.61f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Japanese Left Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Japanese",
                    fontWeight = FontWeight.Bold,
                    color = CharcoalSlate,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )

                question.jpOptions.forEach { jpWord ->
                    val isSolved = solvedPairs.containsKey(jpWord)
                    val isSelected = activeJpSelection == jpWord

                    val cardColor = when {
                        isSolved -> MossGreen.copy(alpha = 0.12f)
                        isSelected -> JapanRed.copy(alpha = 0.1f)
                        else -> Color.White
                    }

                    val borderColor = when {
                        isSolved -> MossGreen
                        isSelected -> JapanRed
                        else -> PlatinumGray
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isSolved) { activeJpSelection = jpWord }
                            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = cardColor)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = jpWord,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSolved) MossGreen else CharcoalSlate,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // English Right Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Meaning",
                    fontWeight = FontWeight.Bold,
                    color = CharcoalSlate,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )

                question.enOptions.forEach { enOption ->
                    val isSolved = solvedPairs.containsValue(enOption)
                    val isSelected = activeEnSelection == enOption

                    val cardColor = when {
                        isSolved -> MossGreen.copy(alpha = 0.12f)
                        isSelected -> JapanRed.copy(alpha = 0.1f)
                        else -> Color.White
                    }

                    val borderColor = when {
                        isSolved -> MossGreen
                        isSelected -> JapanRed
                        else -> PlatinumGray
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isSolved) { activeEnSelection = enOption }
                            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = cardColor)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = enOption,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSolved) MossGreen else CharcoalSlate,
                                textAlign = TextAlign.Center,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// 6. LESSON COMPLETE SCREEN
// ============================================================================
@Composable
fun LessonCompleteScreen(
    viewModel: QuestViewModel,
    progress: UserProgress?
) {
    val xpEarned by viewModel.xpEarned.collectAsState()
    val streak = progress?.currentStreak ?: 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhite),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Trophy Circle Celebration
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(SunGold.copy(alpha = 0.15f))
                    .border(2.dp, SunGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Star, // Gold Star achievement trophy
                    contentDescription = "Well done",
                    tint = SunGold,
                    modifier = Modifier.size(64.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "よくできました！",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = JapanRed
            )

            Text(
                text = "LESSON COMPLETED",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CharcoalSlate,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Congratulations! You completed the study unit terms and aced the checking quiz.",
                fontSize = 15.sp,
                color = CharcoalSlate.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Stats Cards
            Row(
                modifier = Modifier.fillMaxWidth(0.9f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.5.dp, PlatinumGray, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "XP Earned",
                            fontSize = 11.sp,
                            color = CharcoalSlate.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "+$xpEarned",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = SunGold
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.5.dp, PlatinumGray, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Activity Streak",
                            fontSize = 11.sp,
                            color = CharcoalSlate.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$streak Days 🔥",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = BrightRed
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = { viewModel.navigateTo("home") },
                colors = ButtonDefaults.buttonColors(containerColor = JapanRed),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(54.dp)
                    .border(2.dp, CharcoalSlate, RoundedCornerShape(16.dp))
            ) {
                Text(
                    text = "BACK TO DASHBOARD",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 15.sp,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

// ============================================================================
// 7. PROGRESS SCREEN (Dictionary and Mastery stats)
// ============================================================================
@Composable
fun ProgressScreen(
    viewModel: QuestViewModel,
    allVocab: List<Vocabulary>,
    progress: UserProgress?
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTabFilter by remember { mutableStateOf("all") } // all, learned, mastered

    val filteredVocab = allVocab.filter { word ->
        val matchesSearch = word.japanese.contains(searchQuery, ignoreCase = true) ||
                word.hiragana.contains(searchQuery, ignoreCase = true) ||
                word.english.contains(searchQuery, ignoreCase = true)

        val matchesTab = when (selectedTabFilter) {
            "learned" -> word.isLearned
            "mastered" -> word.masteryLevel >= 3
            else -> true
        }

        matchesSearch && matchesTab
    }

    Scaffold(
        bottomBar = { HomeBottomNavigation(activeTab = "progress", viewModel = viewModel) },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(OffWhite)
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = "STUDY DICTIONARY",
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = CharcoalSlate
            )
            Text(
                text = "Review all words database, check mastery and unlock levels",
                fontSize = 13.sp,
                color = CharcoalSlate.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search word, kana, or english...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = CharcoalSlate) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CharcoalSlate,
                    unfocusedBorderColor = PlatinumGray
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Filtering Tab buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("all" to "Dictionary", "learned" to "Unlocked", "mastered" to "Mastered (L3)").forEach { (tag, label) ->
                    val isSelected = selectedTabFilter == tag
                    Button(
                        onClick = { selectedTabFilter = tag },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) CharcoalSlate else Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .border(1.dp, if (isSelected) CharcoalSlate else PlatinumGray, RoundedCornerShape(10.dp)),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else CharcoalSlate
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Words list
            if (filteredVocab.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Search, // Safe lookup dictionary icon
                            contentDescription = "Empty",
                            tint = CharcoalSlate.copy(alpha = 0.25f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No words found fitting criteria.",
                            color = CharcoalSlate.copy(alpha = 0.5f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredVocab) { word ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, PlatinumGray, RoundedCornerShape(12.dp))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = word.japanese,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CharcoalSlate
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(CharcoalSlate.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = word.category,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CharcoalSlate
                                                )
                                            }
                                        }
                                        Text(
                                            text = word.hiragana,
                                            fontSize = 14.sp,
                                            color = JapanRed,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = word.english,
                                            fontSize = 14.sp,
                                            color = CharcoalSlate.copy(alpha = 0.8f),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    // Mastery Level Rating Indicator
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = if (word.isLearned) "Level ${word.masteryLevel}" else "Locked",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (word.isLearned) MossGreen else CharcoalSlate.copy(alpha = 0.4f)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            for (star in 1..3) {
                                                Icon(
                                                    imageVector = if (word.isLearned && word.masteryLevel >= star) Icons.Default.Star else Icons.Outlined.Star,
                                                    contentDescription = null,
                                                    tint = if (word.isLearned && word.masteryLevel >= star) SunGold else PlatinumGray,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (word.isLearned) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Divider(color = PlatinumGray, thickness = 0.5.dp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = word.exampleSentence,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = CharcoalSlate
                                    )
                                    Text(
                                        text = word.exampleTranslation,
                                        fontSize = 11.sp,
                                        color = CharcoalSlate.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// 8. SETTINGS SCREEN
// ============================================================================
@Composable
fun SettingsScreen(
    viewModel: QuestViewModel,
    progress: UserProgress?
) {
    var showDialog by remember { mutableStateOf(false) }
    val currentGoal = progress?.dailyGoalWords ?: 10

    Scaffold(
        bottomBar = { HomeBottomNavigation(activeTab = "settings", viewModel = viewModel) },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(OffWhite)
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "APPLICATION SETTINGS",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = CharcoalSlate
                )
                Text(
                    text = "Adjust daily goals or wipe database progression history",
                    fontSize = 13.sp,
                    color = CharcoalSlate.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Profile card summary
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, PlatinumGray, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(JapanRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "User",
                                tint = Color.White,
                                modifier = Modifier.size(31.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Kotoba Quest Student",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = CharcoalSlate
                            )
                            Text(
                                text = "Current Streak: ${progress?.currentStreak ?: 0} Days",
                                fontSize = 13.sp,
                                color = BrightRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Daily Goal selector header
                Text(
                    text = "Daily Words Limit Goal",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = CharcoalSlate,
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                )

                // Selectable Cards goals
                listOf(
                    5 to "Casual (5 Words / day)",
                    10 to "Regular (10 Words / day)",
                    20 to "Insane (20 Words / day)"
                ).forEach { (valInt, label) ->
                    val isSelected = currentGoal == valInt
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clickable { viewModel.updateDailyGoal(valInt) }
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) JapanRed else PlatinumGray,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) JapanRed.copy(alpha = 0.06f) else Color.White
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                fontWeight = FontWeight.SemiBold,
                                color = CharcoalSlate,
                                fontSize = 14.sp
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Active",
                                    tint = JapanRed
                                )
                            }
                        }
                    }
                }
            }

            // RED Reset Button
            Column(modifier = Modifier.padding(bottom = 20.dp)) {
                Divider(color = PlatinumGray, modifier = Modifier.padding(bottom = 20.dp))

                Button(
                    onClick = { showDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = BrightRed),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .border(1.5.dp, CharcoalSlate, RoundedCornerShape(14.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete, // Safe core clean icon
                        contentDescription = "Reset Progress",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "RESET ALL OFFLINE PROGRESS",
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }

    // Modal Confirmation Dialog
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = {
                Text(
                    "Are you absolutely sure?",
                    fontWeight = FontWeight.Black,
                    color = CharcoalSlate
                )
            },
            text = {
                Text("This action will completely wipe out your streak count, completed lesson stars and overall mastered words database. This is local and irreversible!")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetProgress()
                        showDialog = false
                    }
                ) {
                    Text("YES, WIPE EVERYTHING", color = BrightRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("CANCEL", color = CharcoalSlate)
                }
            },
            containerColor = Color.White
        )
    }
}

// ============================================================================
// CONVENIENT MODERN BOTTOM NAV BAR
// ============================================================================
@Composable
fun HomeBottomNavigation(
    activeTab: String,
    viewModel: QuestViewModel
) {
    NavigationBar(
        containerColor = BottomNavBg,
        modifier = Modifier.border(width = 1.dp, color = PlatinumGray),
        windowInsets = WindowInsets.navigationBars
    ) {
        NavigationBarItem(
            selected = activeTab == "home",
            onClick = { viewModel.navigateTo("home") },
            icon = { Icon(imageVector = if (activeTab == "home") Icons.Default.Home else Icons.Outlined.Home, contentDescription = "Home") },
            label = { Text("Home", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PurpleAccent,
                selectedTextColor = PurpleAccent,
                indicatorColor = ActivePill,
                unselectedIconColor = MutedText,
                unselectedTextColor = MutedText
            )
        )

        NavigationBarItem(
            selected = activeTab == "units",
            onClick = { viewModel.navigateTo("unit_selection") },
            icon = { Icon(imageVector = if (activeTab == "units") Icons.Default.List else Icons.Outlined.List, contentDescription = "Units") },
            label = { Text("Lessons", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PurpleAccent,
                selectedTextColor = PurpleAccent,
                indicatorColor = ActivePill,
                unselectedIconColor = MutedText,
                unselectedTextColor = MutedText
            )
        )

        NavigationBarItem(
            selected = activeTab == "progress",
            onClick = { viewModel.navigateTo("progress") },
            icon = { Icon(imageVector = if (activeTab == "progress") Icons.Default.Search else Icons.Outlined.Search, contentDescription = "Progress") },
            label = { Text("Dictionary", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PurpleAccent,
                selectedTextColor = PurpleAccent,
                indicatorColor = ActivePill,
                unselectedIconColor = MutedText,
                unselectedTextColor = MutedText
            )
        )

        NavigationBarItem(
            selected = activeTab == "settings",
            onClick = { viewModel.navigateTo("settings") },
            icon = { Icon(imageVector = if (activeTab == "settings") Icons.Default.Settings else Icons.Outlined.Settings, contentDescription = "Settings") },
            label = { Text("Settings", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PurpleAccent,
                selectedTextColor = PurpleAccent,
                indicatorColor = ActivePill,
                unselectedIconColor = MutedText,
                unselectedTextColor = MutedText
            )
        )
    }
}

// ============================================================================
// COMPILATION HELPERS & UTILITIES
// ============================================================================
fun getUnitDetails(unitId: Int): String {
    return when (unitId) {
        1 -> "Essential introductory greetings, farewells and basic terms to kickstart your communication."
        2 -> "Master core digits, general item classifiers, Currency, and quantity measurements."
        3 -> "Introduce relationships, speak about your family members, and establish context of social links."
        4 -> "Stationery essentials, education systems, scholastic subjects, classes data, and common school dialogs."
        5 -> "Learn words for delicious foods, refreshing drinks, tastes, dining setups, and eating."
        6 -> "Navigate transport systems, airport terms, cities navigation, tickets and luggage terminology."
        7 -> "Shopping vocabulary: currencies, wallets, clothes styles, stores, and price indicators."
        8 -> "Master calendars, weeks calendar cycle, days of week, timing scales, and month schedules."
        else -> "Japanese learning nodes."
    }
}

private fun getCorrectAnswerString(question: QuizQuestion): String {
    return when (question) {
        is QuizQuestion.MultipleChoice -> question.correctAnswer
        is QuizQuestion.ReverseTranslation -> question.correctAnswer
        is QuizQuestion.SentenceUnderstanding -> question.correctAnswer
        is QuizQuestion.Matching -> ""
    }
}

