package com.simats.codeingo.ui.practice

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.simats.codeingo.R
import com.simats.codeingo.data.model.MistakeVaultItem
import com.simats.codeingo.domain.GameManager
import com.simats.codeingo.ui.challenge.DailyCipherChallengeCard
import com.simats.codeingo.ui.dashboard.BasecampFoundationsCard
import com.simats.codeingo.ui.dashboard.DailyGoalAndStreakPill
import com.simats.codeingo.ui.dashboard.DailyRewardChestCard
import com.simats.codeingo.ui.dashboard.EthicalReengagementGreeting
import com.simats.codeingo.ui.dashboard.TodaysMissionsCarousel
import com.simats.codeingo.ui.components.motion.FlipCard
import com.simats.codeingo.ui.components.motion.CardFace
import com.simats.codeingo.ui.components.AppButton
import com.simats.codeingo.ui.components.AppButtonStyle
import com.simats.codeingo.ui.practice.viewmodel.MistakeVaultViewModel
import com.simats.codeingo.ui.phoenix.PhoenixAtmosphericBackgroundView
import com.simats.codeingo.ui.theme.AmberGold
import com.simats.codeingo.ui.theme.CardBackground
import com.simats.codeingo.ui.theme.DarkBackground
import com.simats.codeingo.ui.theme.DsaBlue
import com.simats.codeingo.ui.theme.DsaGreen
import com.simats.codeingo.ui.theme.DsaOrange
import com.simats.codeingo.ui.theme.DsaPurple
import com.simats.codeingo.ui.theme.DsaRed
import com.simats.codeingo.ui.theme.DuolingoGreen
import com.simats.codeingo.ui.theme.DuolingoGreenDark
import com.simats.codeingo.ui.theme.DuolingoRed
import com.simats.codeingo.ui.theme.InputBorder
import com.simats.codeingo.ui.theme.LocalDynamicThemeColors
import com.simats.codeingo.ui.theme.SubtextGray
import com.simats.codeingo.ui.theme.liquidGlassCard
import com.simats.codeingo.ui.theme.pressScale
import com.simats.codeingo.ui.theme.tilt3D

data class InterviewProblem(
    val title: String,
    val complexity: String,
    val difficulty: String,
    val diffColor: Color,
    val approach: String,
    val sampleCode: String
)

/**
 * Interactive Practice Hub hosting Mistake Vault (Room + MistakeVaultViewModel),
 * Daily Spaced Repetition & Cipher Challenge, and Security Interview Prep.
 *
 * Legacy DSA world callback names map deterministically to AshCrypt CNS Arenas:
 * - [onOpenArrayKingdom] -> `ArenaRoute.CIPHER_SANCTUM`
 * - [onOpenLinkedListRoad] -> `ArenaRoute.BLOCK_CIPHER_FORGE`
 * - [onOpenStackTower] -> `ArenaRoute.KEY_EXCHANGE_CITADEL`
 * - [onOpenQueueStation] -> `ArenaRoute.INTEGRITY_FOUNDRY`
 * - [onOpenBinaryTreeForest] -> `ArenaRoute.CYBER_BASTION`
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeHubScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onStartLesson: ((unitId: Int, levelNumber: Int, totalLevelsInUnit: Int, isBoss: Boolean) -> Unit)? = null,
    onOpenArrayKingdom: (() -> Unit)? = null,
    onOpenStackTower: (() -> Unit)? = null,
    onOpenQueueStation: (() -> Unit)? = null,
    onOpenLinkedListRoad: (() -> Unit)? = null,
    onOpenBinaryTreeForest: (() -> Unit)? = null,
    viewModel: MistakeVaultViewModel = hiltViewModel()
) {
    val gameManager = GameManager.instance
    val mistakes by viewModel.mistakeVaultItems.collectAsState()
    val totalXP by gameManager.totalXP.collectAsState()
    val streakDays by gameManager.streakDays.collectAsState()
    val dailyQuests by gameManager.dailyQuests.collectAsState()
    val basecampCompletedLevels by gameManager.basecampCompletedLevels.collectAsState()
    val diagnosticTaken by gameManager.diagnosticTaken.collectAsState()
    val diagnosticRecommendedChapter by gameManager.diagnosticRecommendedChapter.collectAsState()
    val maxUnlockedChapter by gameManager.maxUnlockedChapter.collectAsState()
    val activeLevelIndex by gameManager.activeLevelIndex.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Daily Quests, 1: Mistake Vault, 2: Daily Review, 3: Interview Prep

    var repairingMistake by remember { mutableStateOf<MistakeVaultItem?>(null) }
    var selectedProblem by remember { mutableStateOf<InterviewProblem?>(null) }
    var showDiagnosticSheet by remember { mutableStateOf(false) }
    var activeMicroLab by remember { mutableStateOf<String?>(null) }

    if (onBack != null) {
        BackHandler(enabled = repairingMistake == null && selectedProblem == null) {
            onBack()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LocalDynamicThemeColors.current.background)
    ) {
        PhoenixAtmosphericBackgroundView()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = LocalDynamicThemeColors.current.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFA8000).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🛠️", fontSize = 22.sp)
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "Spaced Repetition & Repair",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = LocalDynamicThemeColors.current.textPrimary
                    )
                    val unrepairedCount = mistakes.count { !it.isRepaired }
                    Text(
                        text = "$unrepairedCount mistakes waiting in vault",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DsaOrange
                    )
                }
            }

            // Segment Tabs (matching iOS)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf(
                    Pair("Daily Quests", "🎯"),
                    Pair("Mistake Vault", "📦"),
                    Pair("Daily Review", "⚡"),
                    Pair("Interview Mode", "💼")
                )
                tabs.forEachIndexed { index, (title, icon) ->
                    val isSelected = selectedTab == index
                    val shape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(if (isSelected) DuolingoGreen else CardBackground.copy(alpha = 0.75f))
                            .border(1.5.dp, if (isSelected) DuolingoGreen else InputBorder, shape)
                            .pressScale()
                            .clickable { selectedTab = index }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = icon, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isSelected) Color.White else SubtextGray
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3D Worlds Practice Banners (matching iOS)
            WorldPracticeBanners(
                onOpenArrayKingdom = onOpenArrayKingdom,
                onOpenStackTower = onOpenStackTower,
                onOpenQueueStation = onOpenQueueStation,
                onOpenLinkedListRoad = onOpenLinkedListRoad,
                onOpenBinaryTreeForest = onOpenBinaryTreeForest
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Tab Content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (selectedTab) {
                    0 -> DailyQuestsTab(
                        totalXP = totalXP,
                        streakDays = streakDays,
                        dailyQuests = dailyQuests,
                        basecampCompletedLevels = basecampCompletedLevels,
                        diagnosticTaken = diagnosticTaken,
                        diagnosticRecommendedChapter = diagnosticRecommendedChapter,
                        onClaimQuest = { gameManager.claimQuest(it) },
                        onClaimReward = {
                            gameManager.addXP(20)
                            gameManager.addGems(15)
                        },
                        onOpenLesson = {
                            val targetChapter = maxUnlockedChapter.coerceAtLeast(1)
                            val targetLevel = activeLevelIndex.coerceAtLeast(1)
                            onStartLesson?.invoke(targetChapter, targetLevel, 5, false)
                        },
                        onStartBasecampStage = { levelNum ->
                            onStartLesson?.invoke(0, levelNum, 4, false)
                        },
                        onOpenDiagnostic = { showDiagnosticSheet = true },
                        onOpenBitLab = { activeMicroLab = "bit" },
                        onOpenModuloLab = { activeMicroLab = "modulo" },
                        onOpenXorLab = { activeMicroLab = "xor" },
                        onOpenMistakeVault = { selectedTab = 1 },
                        onOpenArena = onOpenBinaryTreeForest
                    )
                    1 -> MistakeVaultTab(
                        mistakes = mistakes,
                        onStartRepair = { mistake -> repairingMistake = mistake }
                    )
                    2 -> DailyReviewTab(
                        onCompleteReview = {
                            gameManager.awardLessonXP(baseXP = 25, accuracyPercentage = 1.0, speedSeconds = 30)
                        }
                    )
                    3 -> InterviewPrepTab(
                        onSelectProblem = { prob -> selectedProblem = prob }
                    )
                }
            }

            // Mistake Repair Bottom Sheet
            val mistakeToRepair = repairingMistake
            if (mistakeToRepair != null) {
                val item = mistakeToRepair
                ModalBottomSheet(
                    onDismissRequest = { repairingMistake = null },
                    containerColor = LocalDynamicThemeColors.current.cardBackground
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        Text(
                            text = "🛠️ Mistake Repair",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = LocalDynamicThemeColors.current.textPrimary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = item.prompt,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = LocalDynamicThemeColors.current.textPrimary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CardBackground)
                                .border(1.dp, InputBorder, RoundedCornerShape(14.dp))
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (item.conceptTag.isNotEmpty()) {
                                    Text(
                                        text = "🏷️ CONCEPT: ${item.conceptTag}${if (item.misconceptionTag.isNotEmpty()) "  •  ⚠️ PITFALL: ${item.misconceptionTag}" else ""}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DsaOrange
                                    )
                                }
                                Text(
                                    text = "EXPLANATION & WHY:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = DsaOrange
                                )
                                Text(
                                    text = item.explanation,
                                    fontSize = 13.sp,
                                    color = LocalDynamicThemeColors.current.textPrimary.copy(alpha = 0.9f),
                                    lineHeight = 18.sp
                                )
                                androidx.compose.material3.HorizontalDivider(color = InputBorder)
                                Text(
                                    text = "Correct Answer: ${item.correctAnswer}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DuolingoGreen
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        AppButton(
                            title = "MARK REPAIRED (+10 XP) ✨",
                            style = AppButtonStyle.SUCCESS_GREEN,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                viewModel.markMistakeRepaired(item.id)
                                gameManager.repairMistake(item.id)
                                repairingMistake = null
                            }
                        )

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }

            // Problem Detail Bottom Sheet
            val problemToView = selectedProblem
            if (problemToView != null) {
                val prob = problemToView
                ModalBottomSheet(
                    onDismissRequest = { selectedProblem = null },
                    containerColor = LocalDynamicThemeColors.current.cardBackground
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = prob.title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = LocalDynamicThemeColors.current.textPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(prob.diffColor.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = prob.difficulty,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = prob.diffColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = prob.complexity,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            color = if (LocalDynamicThemeColors.current.isDark) AmberGold else Color(0xFFB45309)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "KEY PATTERN & APPROACH",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = SubtextGray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = prob.approach,
                            fontSize = 13.sp,
                            color = LocalDynamicThemeColors.current.textPrimary.copy(alpha = 0.9f),
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "PYTHON IMPLEMENTATION",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = SubtextGray
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0F1720))
                                .border(1.dp, InputBorder, RoundedCornerShape(12.dp))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = prob.sampleCode,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF68D391),
                                lineHeight = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        AppButton(
                            title = "GOT IT! 👍",
                            style = AppButtonStyle.SUCCESS_GREEN,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { selectedProblem = null }
                        )

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }

        // Chapter 0: Diagnostic Placement Quiz Fullscreen Overlay
        if (showDiagnosticSheet) {
            BackHandler { showDiagnosticSheet = false }
            Box(modifier = Modifier.fillMaxSize()) {
                com.simats.codeingo.ui.exercise.DiagnosticScreen(
                    gameManager = gameManager,
                    onDismiss = { showDiagnosticSheet = false },
                    onSelectChapter = { targetChapter ->
                        showDiagnosticSheet = false
                        if (targetChapter == 1) {
                            gameManager.setActiveLevel(1)
                        }
                    }
                )
            }
        }

        // Chapter 0: Interactive Micro-Labs Fullscreen Overlays
        activeMicroLab?.let { lab ->
            BackHandler { activeMicroLab = null }
            Box(modifier = Modifier.fillMaxSize()) {
                when (lab) {
                    "bit" -> com.simats.codeingo.ui.exercise.labs.BitTogglerLab(onDismiss = { activeMicroLab = null })
                    "modulo" -> com.simats.codeingo.ui.exercise.labs.ModuloClockLab(onDismiss = { activeMicroLab = null })
                    "xor" -> com.simats.codeingo.ui.exercise.labs.XorBoardLab(onDismiss = { activeMicroLab = null })
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// 1. Mistake Vault Tab
// ──────────────────────────────────────────────
@Composable
private fun MistakeVaultTab(
    mistakes: List<MistakeVaultItem>,
    onStartRepair: (MistakeVaultItem) -> Unit
) {
    if (mistakes.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(DuolingoGreen.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = DuolingoGreen, modifier = Modifier.size(36.dp))
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "No Mistakes Recorded!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = LocalDynamicThemeColors.current.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Complete lessons and any incorrect answers will automatically be saved here for spaced repair.",
                    fontSize = 13.sp,
                    color = SubtextGray,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(mistakes) { item ->
                FlippableMistakeCard(item = item, onStartRepair = onStartRepair)
            }
        }
    }
}

// ──────────────────────────────────────────────
// 2. Daily Review Tab (Spaced Repetition Workout)
// ──────────────────────────────────────────────
@Composable
private fun DailyReviewTab(
    onCompleteReview: () -> Unit
) {
    var isReviewActive by remember { mutableStateOf(false) }
    var currentReviewIdx by remember { mutableIntStateOf(0) }
    var reviewCompleted by remember { mutableStateOf(false) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var isAnswerChecked by remember { mutableStateOf(false) }

    val drillQuestions = remember {
        listOf(
            Triple("In a Caesar Cipher with shift key K = 3, what does letter 'A' encrypt to?", listOf("D", "C", "B", "E"), 0),
            Triple("Which AES transformation provides non-linear substitution confusion in GF(2^8)?", listOf("SubBytes", "ShiftRows", "MixColumns", "AddRoundKey"), 0),
            Triple("What mathematical hardness underpins the Diffie-Hellman key agreement?", listOf("Discrete Logarithm Problem", "Prime Factorization", "Quadratic Sieve", "Lattice Reduction"), 0),
            Triple("What is the output digest length of the SHA-256 cryptographic hash function?", listOf("256 bits (32 bytes)", "128 bits (16 bytes)", "512 bits (64 bytes)", "64 bits (8 bytes)"), 0),
            Triple("In TLS 1.3, how many round trips (RTT) are required to negotiate symmetric session keys?", listOf("1-RTT", "2-RTT", "3-RTT", "4-RTT"), 0)
        )
    }

    if (reviewCompleted) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "🎉", fontSize = 64.sp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "DAILY REVIEW COMPLETE!",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = if (LocalDynamicThemeColors.current.isDark) AmberGold else Color(0xFFB45309)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "You earned +25 XP and reinforced 5 core Cryptographic Security memory traces.",
                fontSize = 13.sp,
                color = SubtextGray,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(28.dp))
            AppButton(
                title = "CONTINUE →",
                style = AppButtonStyle.SUCCESS_GREEN,
                onClick = {
                    reviewCompleted = false
                    isReviewActive = false
                    currentReviewIdx = 0
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else if (isReviewActive) {
        val q = drillQuestions[currentReviewIdx]
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "QUESTION ${currentReviewIdx + 1} OF ${drillQuestions.size}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = if (LocalDynamicThemeColors.current.isDark) AmberGold else Color(0xFFB45309)
                    )
                    Text(text = "+25 XP Workout", fontSize = 12.sp, color = DuolingoGreen, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = q.first,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = LocalDynamicThemeColors.current.textPrimary,
                    lineHeight = 24.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                q.second.forEachIndexed { idx, opt ->
                    val isSelected = selectedOption == idx
                    val isCorrect = idx == q.third
                    val shape = RoundedCornerShape(14.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(shape)
                            .background(
                                when {
                                    isAnswerChecked && isCorrect -> DuolingoGreen.copy(alpha = 0.2f)
                                    isAnswerChecked && isSelected && !isCorrect -> DuolingoRed.copy(alpha = 0.2f)
                                    isSelected -> DsaBlue.copy(alpha = 0.2f)
                                    else -> CardBackground
                                }
                            )
                            .border(
                                1.5.dp,
                                when {
                                    isAnswerChecked && isCorrect -> DuolingoGreen
                                    isAnswerChecked && isSelected && !isCorrect -> DuolingoRed
                                    isSelected -> DsaBlue
                                    else -> InputBorder
                                },
                                shape
                            )
                            .pressScale()
                            .clickable(enabled = !isAnswerChecked) { selectedOption = idx }
                            .padding(16.dp)
                    ) {
                        Text(
                            text = opt,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = LocalDynamicThemeColors.current.textPrimary
                        )
                    }
                }
            }

            AppButton(
                title = if (!isAnswerChecked) "CHECK ANSWER" else if (currentReviewIdx < drillQuestions.lastIndex) "NEXT QUESTION →" else "FINISH REVIEW 🏆",
                style = if (selectedOption != null) AppButtonStyle.SUCCESS_GREEN else AppButtonStyle.SECONDARY_GLASS,
                isEnabled = selectedOption != null || isAnswerChecked,
                onClick = {
                    if (!isAnswerChecked) {
                        if (selectedOption != null) isAnswerChecked = true
                    } else {
                        if (currentReviewIdx < drillQuestions.lastIndex) {
                            currentReviewIdx += 1
                            selectedOption = null
                            isAnswerChecked = false
                        } else {
                            onCompleteReview()
                            reviewCompleted = true
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )
        }
    } else {
        // Daily Review Overview Card
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardBackground)
                    .border(1.5.dp, DuolingoGreen.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "5 Quick Reviews",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = LocalDynamicThemeColors.current.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Optimized with AshCrypt SM-2 Spaced Repetition engine",
                                fontSize = 12.sp,
                                color = SubtextGray
                            )
                        }
                        Text(text = "🔥", fontSize = 32.sp)
                    }

                    AppButton(
                        title = "START DAILY REVIEW (+25 XP)",
                        style = AppButtonStyle.SUCCESS_GREEN,
                        onClick = { isReviewActive = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            DailyCipherChallengeCard(modifier = Modifier.fillMaxWidth())
        }
    }
}

// ──────────────────────────────────────────────
// 3. Interview Prep Tab (Real Interview Patterns)
// ──────────────────────────────────────────────
@Composable
private fun InterviewPrepTab(
    onSelectProblem: (InterviewProblem) -> Unit
) {
    val problems = remember {
        listOf(
            InterviewProblem(
                title = "Caesar & Frequency Cryptanalysis",
                complexity = "O(n) time • O(1) space",
                difficulty = "Easy",
                diffColor = DuolingoGreen,
                approach = "Count ciphertext letter frequencies. Map the most frequent letter to English 'E' to derive the modular shift key K.",
                sampleCode = "def breakCaesar(ciphertext):\n    counts = {c: 0 for c in 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'}\n    for ch in ciphertext.upper():\n        if ch in counts: counts[ch] += 1\n    top = max(counts, key=counts.get)\n    key = (ord(top) - ord('E')) % 26\n    return ''.join(chr((ord(c) - 65 - key) % 26 + 65) if c.isalpha() else c for c in ciphertext.upper())"
            ),
            InterviewProblem(
                title = "Diffie-Hellman Key Agreement (DLP)",
                complexity = "O(log exp) time • O(1) space",
                difficulty = "Easy",
                diffColor = DuolingoGreen,
                approach = "Compute modular exponentiation: Alice sends A = g^a mod p; Bob sends B = g^b mod p. Both compute s = B^a mod p = A^b mod p.",
                sampleCode = "def diffieHellman(g, p, a_priv, b_priv):\n    A_pub = pow(g, a_priv, p)\n    B_pub = pow(g, b_priv, p)\n    alice_secret = pow(B_pub, a_priv, p)\n    bob_secret = pow(A_pub, b_priv, p)\n    assert alice_secret == bob_secret\n    return alice_secret"
            ),
            InterviewProblem(
                title = "AES SubBytes State Matrix (S-Box)",
                complexity = "O(1) time • O(1) space",
                difficulty = "Medium",
                diffColor = AmberGold,
                approach = "Substitute each 8-bit byte of the 4x4 state matrix through the non-linear multiplicative inverse S-Box in GF(2^8).",
                sampleCode = "def subBytes(state, sbox):\n    # Transform 4x4 byte state matrix\n    return [[sbox[state[r][c]] for c in range(4)] for r in range(4)]"
            ),
            InterviewProblem(
                title = "HMAC Nested Authentication (SHA-256)",
                complexity = "O(m) time • O(1) space",
                difficulty = "Medium",
                diffColor = AmberGold,
                approach = "Apply inner and outer key pads: HMAC(K, m) = H((K ^ opad) || H((K ^ ipad) || m)) to resist length-extension attacks.",
                sampleCode = "import hashlib\ndef hmac_sha256(key: bytes, msg: bytes) -> bytes:\n    block_size = 64\n    if len(key) > block_size: key = hashlib.sha256(key).digest()\n    key = key.ljust(block_size, b'\\x00')\n    o_pad = bytes(x ^ 0x5c for x in key)\n    i_pad = bytes(x ^ 0x36 for x in key)\n    inner = hashlib.sha256(i_pad + msg).digest()\n    return hashlib.sha256(o_pad + inner).digest()"
            ),
            InterviewProblem(
                title = "RSA Key Generation & Totient φ(n)",
                complexity = "O(log³ n) time • O(1) space",
                difficulty = "Medium",
                diffColor = AmberGold,
                approach = "Compute modulus n = p * q, Euler's totient phi = (p - 1)*(q - 1), public exponent e = 65537, and private key d = pow(e, -1, phi).",
                sampleCode = "def generateRSA(p: int, q: int, e: int = 65537):\n    n = p * q\n    phi = (p - 1) * (q - 1)\n    d = pow(e, -1, phi)\n    return (e, n), (d, n)  # (public_key, private_key)"
            ),
            InterviewProblem(
                title = "Merkle Tree Inclusion Proof (Audit Path)",
                complexity = "O(log n) time • O(1) space",
                difficulty = "Hard",
                diffColor = DsaRed,
                approach = "Verify cryptographic membership proof by hashing sibling pairs upwards to match the expected Merkle root.",
                sampleCode = "import hashlib\ndef verifyMerkleProof(leaf: bytes, proof: list, root: bytes) -> bool:\n    curr = leaf\n    for sibling, is_left in proof:\n        if is_left:\n            curr = hashlib.sha256(sibling + curr).digest()\n        else:\n            curr = hashlib.sha256(curr + sibling).digest()\n    return curr == root"
            )
        )    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(problems) { prob ->
            val shape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(CardBackground)
                    .border(1.2.dp, InputBorder, shape)
                    .pressScale()
                    .clickable { onSelectProblem(prob) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = prob.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = LocalDynamicThemeColors.current.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = prob.complexity,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = SubtextGray
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                val isDark = LocalDynamicThemeColors.current.isDark
                val effectiveDiffColor = if (prob.diffColor == AmberGold && !isDark) Color(0xFFB45309) else prob.diffColor
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(effectiveDiffColor.copy(alpha = if (isDark) 0.2f else 0.12f))
                        .border(1.dp, effectiveDiffColor.copy(alpha = if (isDark) 0.4f else 0.3f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = prob.difficulty,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = effectiveDiffColor
                    )
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// 4. World Practice Banners (matching iOS)
// ──────────────────────────────────────────────
@Composable
private fun WorldPracticeBanners(
    onOpenArrayKingdom: (() -> Unit)?,
    onOpenStackTower: (() -> Unit)?,
    onOpenQueueStation: (() -> Unit)?,
    onOpenLinkedListRoad: (() -> Unit)?,
    onOpenBinaryTreeForest: (() -> Unit)?
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PracticeBannerCard(
                tag = "3D CIPHER SANCTUM",
                tagColor = AmberGold,
                title = "🏛️ Cipher Sanctum",
                subtitle = "Caesar & Sphinx Duel",
                emotionRes = R.drawable.phoenix_emotion_4,
                gradientColors = listOf(AmberGold, Color(0xFFFA8000)),
                onClick = { onOpenArrayKingdom?.invoke() }
            )
        }
        item {
            PracticeBannerCard(
                tag = "3D BLOCK CIPHER FORGE",
                tagColor = Color(0xFFEF4444),
                title = "⚙️ Block Cipher Forge",
                subtitle = "AES Matrix & Block Overlord",
                emotionRes = R.drawable.phoenix_emotion_4,
                gradientColors = listOf(Color(0xFFEF4444), Color(0xFFB71C1C)),
                onClick = { onOpenLinkedListRoad?.invoke() }
            )
        }
        item {
            PracticeBannerCard(
                tag = "3D KEY EXCHANGE CITADEL",
                tagColor = Color(0xFFF59E0B),
                title = "🏰 Key Exchange Citadel",
                subtitle = "Diffie-Hellman & Quantum Duel",
                emotionRes = R.drawable.phoenix_emotion_28,
                gradientColors = listOf(Color(0xFFF59E0B), Color(0xFFB45309)),
                onClick = { onOpenStackTower?.invoke() }
            )
        }
        item {
            PracticeBannerCard(
                tag = "3D INTEGRITY FOUNDRY",
                tagColor = Color(0xFFA855F7),
                title = "🛡️ Integrity Foundry",
                subtitle = "SHA-256 & Collision Beast",
                emotionRes = R.drawable.phoenix_emotion_25,
                gradientColors = listOf(Color(0xFFA855F7), Color(0xFF6B21A8)),
                onClick = { onOpenQueueStation?.invoke() }
            )
        }
        item {
            PracticeBannerCard(
                tag = "3D CYBER BASTION",
                tagColor = Color(0xFF10B981),
                title = "⚡ Cyber Bastion",
                subtitle = "TLS 1.3 & Cyber Titan",
                emotionRes = R.drawable.phoenix_emotion_13,
                gradientColors = listOf(Color(0xFF10B981), Color(0xFF047857)),
                onClick = { onOpenBinaryTreeForest?.invoke() }
            )
        }
    }
}

@Composable
private fun PracticeBannerCard(
    tag: String,
    tagColor: Color,
    title: String,
    subtitle: String,
    emotionRes: Int,
    gradientColors: List<Color>,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .width(260.dp)
            .clip(shape)
            .background(CardBackground.copy(alpha = 0.85f))
            .border(1.5.dp, tagColor.copy(alpha = 0.45f), shape)
            .pressScale()
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(gradientColors)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = emotionRes),
                contentDescription = null,
                modifier = Modifier.size(36.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = tag,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = tagColor
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(DuolingoRed)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "BOSS",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        color = LocalDynamicThemeColors.current.textPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = LocalDynamicThemeColors.current.textPrimary,
                maxLines = 1
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = SubtextGray,
                maxLines = 1
            )
        }

        Icon(
            imageVector = Icons.Default.ArrowForward,
            contentDescription = null,
            tint = tagColor,
            modifier = Modifier.size(18.dp)
        )
    }
}


@Composable
private fun FlippableMistakeCard(
    item: MistakeVaultItem,
    onStartRepair: (MistakeVaultItem) -> Unit
) {
    var cardFace by remember(item.id) { mutableStateOf(CardFace.FRONT) }
    val shape = RoundedCornerShape(16.dp)

    FlipCard(
        cardFace = cardFace,
        onFlip = { next -> cardFace = next },
        enableClickFlip = true,
        modifier = Modifier.fillMaxWidth(),
        frontContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(CardBackground)
                    .border(
                        1.5.dp,
                        if (item.isRepaired) DuolingoGreen.copy(alpha = 0.5f) else DsaOrange.copy(alpha = 0.5f),
                        shape
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(DsaOrange.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = item.conceptId.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = DsaOrange,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    if (item.isRepaired) {
                        Text(
                            text = "REPAIRED ✨",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = DuolingoGreen
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(DsaOrange)
                                .clickable { onStartRepair(item) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "REPAIR (+10 XP)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = LocalDynamicThemeColors.current.textPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = item.prompt,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = LocalDynamicThemeColors.current.textPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Vulnerability: ${item.wrongAnswerGiven}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DuolingoRed
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.conceptTag.isNotEmpty()) {
                        Text(
                            text = "🏷️ ${item.conceptTag}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = DsaOrange
                        )
                    }
                    Text(
                        text = "🔄 TAP TO FLIP PATCH",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = AmberGold
                    )
                }
            }
        },
        backContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(Color(0xFF0F172A))
                    .border(1.5.dp, DuolingoGreen, shape)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🛡️ SECURITY PATCH VERIFIED",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = DuolingoGreen
                    )
                    Text(
                        text = "🔄 FLIP",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmberGold
                    )
                }

                Text(
                    text = "Correct Principle:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SubtextGray
                )
                Text(
                    text = item.correctAnswer,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = DuolingoGreen
                )

                if (item.misconceptionTag.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "⚠️ Misconception: ${item.misconceptionTag}",
                            fontSize = 11.sp,
                            color = Color(0xFFF97316)
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun DailyQuestsTab(
    totalXP: Int,
    streakDays: Int,
    dailyQuests: List<com.simats.codeingo.data.model.DailyQuestItem>,
    basecampCompletedLevels: Set<String>,
    diagnosticTaken: Boolean,
    diagnosticRecommendedChapter: Int?,
    onClaimQuest: (String) -> Unit,
    onClaimReward: () -> Unit,
    onOpenLesson: (() -> Unit)?,
    onStartBasecampStage: ((Int) -> Unit)? = null,
    onOpenDiagnostic: () -> Unit = {},
    onOpenBitLab: () -> Unit = {},
    onOpenModuloLab: () -> Unit = {},
    onOpenXorLab: () -> Unit = {},
    onOpenMistakeVault: () -> Unit,
    onOpenArena: (() -> Unit)?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        EthicalReengagementGreeting(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        DailyGoalAndStreakPill(
            currentXp = totalXP % 50,
            targetXp = 50,
            streakDays = streakDays,
            hasStreakFreeze = true,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        TodaysMissionsCarousel(
            onOpenLesson = { onOpenLesson?.invoke() },
            onOpenMistakeVault = onOpenMistakeVault,
            onOpenArena = { onOpenArena?.invoke() },
            dailyQuests = dailyQuests.map {
                com.simats.codeingo.data.network.model.DailyQuestItem(
                    id = it.id,
                    title = it.title,
                    requirement = it.requirement,
                    targetCount = it.targetCount,
                    currentCount = it.currentCount,
                    xpReward = it.xpReward,
                    gemReward = 5,
                    isCompleted = it.isCompleted,
                    isClaimed = it.isClaimed
                )
            },
            onClaimQuest = onClaimQuest,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        DailyRewardChestCard(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            onClaimReward = onClaimReward
        )

        DailyCipherChallengeCard(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        BasecampFoundationsCard(
            completedStages = basecampCompletedLevels,
            diagnosticTaken = diagnosticTaken,
            recommendedChapter = diagnosticRecommendedChapter ?: 1,
            onOpenDiagnostic = onOpenDiagnostic,
            onOpenBitLab = onOpenBitLab,
            onOpenModuloLab = onOpenModuloLab,
            onOpenXorLab = onOpenXorLab,
            onStartStage = { levelNum, _ -> (onStartBasecampStage ?: { onOpenLesson?.invoke() }).invoke(levelNum) },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(40.dp))
    }
}
