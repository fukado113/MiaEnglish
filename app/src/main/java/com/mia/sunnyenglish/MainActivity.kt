package com.mia.sunnyenglish

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mia.sunnyenglish.audio.AudioSequencer
import com.mia.sunnyenglish.audio.AudioStep
import com.mia.sunnyenglish.audio.BgmPlayer
import com.mia.sunnyenglish.audio.NameFrequencyGuard
import com.mia.sunnyenglish.audio.OnlineVoiceService
import com.mia.sunnyenglish.audio.SfxPlayer
import com.mia.sunnyenglish.data.backup.BackupManager
import com.mia.sunnyenglish.data.content.LessonItem
import com.mia.sunnyenglish.data.content.LessonRepository
import com.mia.sunnyenglish.data.content.SmartQuestionMixer
import com.mia.sunnyenglish.data.db.AppDatabase
import com.mia.sunnyenglish.data.db.SpeechAttemptEntity
import com.mia.sunnyenglish.data.db.UserProfileEntity
import com.mia.sunnyenglish.domain.AgeStage
import com.mia.sunnyenglish.speech.AudioRecorderManager
import com.mia.sunnyenglish.speech.GradeOutcome
import com.mia.sunnyenglish.speech.KidPronunciationScorer
import com.mia.sunnyenglish.speech.SherpaSpeechEngine
import com.mia.sunnyenglish.ui.components.BearMood
import com.mia.sunnyenglish.ui.components.ParentGateDialog
import com.mia.sunnyenglish.ui.components.SunnyBearMascot
import com.mia.sunnyenglish.ui.components.TopBar
import com.mia.sunnyenglish.ui.screens.ExploreScreen
import com.mia.sunnyenglish.ui.screens.GardenScreen
import com.mia.sunnyenglish.ui.screens.HomeDestination
import com.mia.sunnyenglish.ui.screens.HomeScreen
import com.mia.sunnyenglish.ui.screens.MYSTERY_STICKERS
import com.mia.sunnyenglish.ui.screens.ParentDashboardScreen
import com.mia.sunnyenglish.ui.screens.QuizScreen
import com.mia.sunnyenglish.ui.screens.SleepOverlayScreen
import com.mia.sunnyenglish.ui.screens.SpeakScreen
import com.mia.sunnyenglish.ui.screens.StickerReward
import com.mia.sunnyenglish.ui.theme.SunnyAmber
import com.mia.sunnyenglish.ui.theme.SunnyBrown
import com.mia.sunnyenglish.ui.theme.SunnyCream
import com.mia.sunnyenglish.ui.theme.SunnyEnglishTheme
import com.mia.sunnyenglish.ui.theme.SunnyGreen
import com.mia.sunnyenglish.update.AppUpdater
import com.mia.sunnyenglish.update.UpdateCheckResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.random.Random

private enum class AppScreen {
    HOME,
    EXPLORE,
    QUIZ,
    SPEAK,
    GARDEN,
    PARENT_DASHBOARD
}

class MainActivity : ComponentActivity() {

    private lateinit var db: AppDatabase
    private lateinit var repository: LessonRepository
    private lateinit var backupManager: BackupManager
    private lateinit var audioSequencer: AudioSequencer
    private lateinit var sfxPlayer: SfxPlayer
    private lateinit var bgmPlayer: BgmPlayer
    private lateinit var onlineVoiceService: OnlineVoiceService
    private lateinit var nameGuard: NameFrequencyGuard
    private lateinit var speechEngine: SherpaSpeechEngine
    private lateinit var recorderManager: AudioRecorderManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        AppUpdater.cleanupCachedUpdates(applicationContext)

        db = AppDatabase.getInstance(applicationContext)
        repository = LessonRepository(applicationContext, db)
        backupManager = BackupManager(db)
        audioSequencer = AudioSequencer(applicationContext)
        sfxPlayer = SfxPlayer(applicationContext)
        bgmPlayer = BgmPlayer(applicationContext)
        onlineVoiceService = OnlineVoiceService(applicationContext)
        nameGuard = NameFrequencyGuard(minTurnsBetweenName = 3)
        speechEngine = SherpaSpeechEngine(applicationContext)
        recorderManager = AudioRecorderManager(applicationContext)

        setContent {
            SunnyEnglishTheme {
                MiaSunnyApp(
                    repository = repository,
                    db = db,
                    backupManager = backupManager,
                    audioSequencer = audioSequencer,
                    sfxPlayer = sfxPlayer,
                    bgmPlayer = bgmPlayer,
                    onlineVoiceService = onlineVoiceService,
                    nameGuard = nameGuard,
                    speechEngine = speechEngine,
                    recorderManager = recorderManager
                )
            }
        }
    }

    override fun onPause() {
        super.onPause()
        bgmPlayer.pause()
    }

    override fun onResume() {
        super.onResume()
        bgmPlayer.resume()
    }

    override fun onDestroy() {
        super.onDestroy()
        audioSequencer.release()
        sfxPlayer.release()
        bgmPlayer.release()
        speechEngine.release()
        recorderManager.release()
    }
}

@Composable
private fun MiaSunnyApp(
    repository: LessonRepository,
    db: AppDatabase,
    backupManager: BackupManager,
    audioSequencer: AudioSequencer,
    sfxPlayer: SfxPlayer,
    bgmPlayer: BgmPlayer,
    onlineVoiceService: OnlineVoiceService,
    nameGuard: NameFrequencyGuard,
    speechEngine: SherpaSpeechEngine,
    recorderManager: AudioRecorderManager
) {
    val scope = rememberCoroutineScope()

    var audioUnlocked by remember { mutableStateOf(false) }
    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
    var showParentGate by remember { mutableStateOf(false) }
    var isSleeping by remember { mutableStateOf(false) }

    var bearMood by remember { mutableStateOf(BearMood.IDLE) }
    var bearBubble by remember { mutableStateOf("Chào MiA! Mình cùng học tiếng Anh nhé!") }
    var bearTapIndex by remember { mutableIntStateOf(0) }

    val profileFlow = remember { db.userProfileDao().observeProfile() }
    val profileState by profileFlow.collectAsStateWithLifecycle(initialValue = null)
    val profile = profileState ?: UserProfileEntity()
    val stage = AgeStage.fromCode(profile.stage)

    val familiarCount by db.userMasteryDao().observeFamiliarCount().collectAsStateWithLifecycle(initialValue = 0)
    val todayYmd = remember { LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE) }
    val todaySession by db.sessionLogDao().observeByDate(todayYmd).collectAsStateWithLifecycle(initialValue = null)
    val recentAttempts by db.speechAttemptDao().observeRecent(20).collectAsStateWithLifecycle(initialValue = emptyList())

    val isAudioPlaying by audioSequencer.isPlaying.collectAsState()
    val isBgmMuted by bgmPlayer.isMuted.collectAsState()
    val isRecognizerReady by speechEngine.isReady.collectAsState()
    val isRecording by recorderManager.isRecording.collectAsState()
    val rmsLevel by recorderManager.rmsLevel.collectAsState()

    val smartMixer = remember {
        SmartQuestionMixer(
            allItems = repository.items,
            minCooldownTurns = 10,
            maxCooldownTurns = 15,
            retryDelayTurns = 2
        )
    }
    var srsQueue by remember { mutableStateOf<List<LessonItem>>(emptyList()) }
    var lastWavPath by remember { mutableStateOf<String?>(null) }
    var consecutiveMissesOnWord by remember { mutableIntStateOf(0) }
    var activeSessionSeconds by remember { mutableIntStateOf(0) }
    var hasUpdateAvailable by remember { mutableStateOf(false) }
    var lastOpenedSticker by remember { mutableStateOf<StickerReward?>(null) }

    val masteryList by db.userMasteryDao().observeAll().collectAsStateWithLifecycle(initialValue = emptyList())
    val masteredItemIds = remember(masteryList) {
        masteryList.filter { it.masteryLevel >= 1 }.map { it.itemId }.toSet()
    }

    val unlockedSet = remember(profile.unlockedAccessoriesJson) {
        runCatching { Json.decodeFromString<List<String>>(profile.unlockedAccessoriesJson).toSet() }
            .getOrDefault(setOf("bow_pink"))
    }
    val equippedSet = remember(profile.equippedAccessoriesJson) {
        runCatching { Json.decodeFromString<List<String>>(profile.equippedAccessoriesJson).toSet() }
            .getOrDefault(setOf("bow_pink"))
    }
    val unlockedStickersSet = remember(profile.unlockedStickersJson) {
        runCatching { Json.decodeFromString<List<String>>(profile.unlockedStickersJson).toSet() }
            .getOrDefault(emptySet())
    }

    LaunchedEffect(Unit) {
        repository.ensureProfileInitialized()
        srsQueue = repository.buildSrsQueue(25)
        speechEngine.initInBackground()
        val updateCheck = AppUpdater.checkLatestRelease()
        if (updateCheck is UpdateCheckResult.UpdateAvailable) {
            hasUpdateAvailable = true
        }
    }

    LaunchedEffect(profile.bgmVolume) {
        bgmPlayer.setBaseVolume(profile.bgmVolume)
    }

    LaunchedEffect(isAudioPlaying) {
        bgmPlayer.setDucked(isAudioPlaying)
    }

    // Eye-protection session timer
    LaunchedEffect(audioUnlocked, isSleeping, profile.sleepTimerMinutes) {
        if (!audioUnlocked || isSleeping) return@LaunchedEffect
        while (true) {
            delay(1000L)
            activeSessionSeconds++
            if (activeSessionSeconds % 15 == 0) {
                repository.addSessionDurationSeconds(15)
            }
            val limitMinutes = profile.sleepTimerMinutes
            if (limitMinutes > 0 && activeSessionSeconds >= limitMinutes * 60) {
                isSleeping = true
                sfxPlayer.playLullaby()
                audioSequencer.playSequence(
                    listOf(
                        AudioStep("audio/vi/vi_bye_1.ogg", 450L, profile.viSpeed),
                        AudioStep("audio/vi/vi_bye_2.ogg", 450L, profile.viSpeed),
                        AudioStep("audio/vi/vi_bye_3.ogg", 0L, profile.viSpeed)
                    )
                )
                break
            }
        }
    }

    var celebrateTick by remember { mutableIntStateOf(0) }
    var isCelebratingHold by remember { mutableStateOf(false) }
    var tapMiaPose by remember { mutableStateOf<String?>(null) }
    var tapMiaTick by remember { mutableIntStateOf(0) }
    var quizRetryMiaTick by remember { mutableIntStateOf(0) }
    var isQuizRetryMia by remember { mutableStateOf(false) }
    var showQuickUpdateDialog by remember { mutableStateOf(false) }
    var gateOpensQuickUpdate by remember { mutableStateOf(false) }

    LaunchedEffect(celebrateTick) {
        if (celebrateTick > 0) {
            isCelebratingHold = true
            delay(2000L)
            isCelebratingHold = false
        }
    }

    LaunchedEffect(tapMiaTick) {
        if (tapMiaTick > 0) {
            delay(2400L)
            tapMiaPose = null
        }
    }

    LaunchedEffect(quizRetryMiaTick) {
        if (quizRetryMiaTick > 0) {
            isQuizRetryMia = true
            delay(1800L)
            isQuizRetryMia = false
        }
    }

    LaunchedEffect(isAudioPlaying, isRecording, isSleeping, isCelebratingHold, currentScreen) {
        bearMood = when {
            isSleeping -> BearMood.SLEEPY
            isCelebratingHold -> BearMood.CELEBRATING
            isRecording -> BearMood.LISTENING
            isAudioPlaying -> BearMood.TALKING
            currentScreen == AppScreen.SPEAK -> BearMood.ENCOURAGING
            else -> BearMood.IDLE
        }
    }

    val companionOverrideAsset: String? = when {
        currentScreen == AppScreen.GARDEN -> null // Always show Sunny Bear with 8 equippable accessories in Wardrobe
        isCelebratingHold -> when (celebrateTick % 3) {
            0 -> "mia/mia_highfive_bear.webp"
            1 -> "mia/mia_celebrate.webp"
            else -> null // Bear jumping with A+ trophy
        }
        tapMiaPose != null -> tapMiaPose
        isQuizRetryMia -> "mia/mia_think.webp"
        currentScreen == AppScreen.SPEAK && isRecording -> "mia/mia_sing.webp"
        currentScreen == AppScreen.EXPLORE && isAudioPlaying -> "mia/mia_read_bear.webp"
        else -> null
    }

    DisposableEffect(Unit) {
        onDispose { audioSequencer.stop() }
    }

    fun triggerSleepMode() {
        isSleeping = true
        sfxPlayer.playLullaby()
        audioSequencer.playSequence(
            listOf(
                AudioStep("audio/vi/vi_bye_1.ogg", 450L, profile.viSpeed),
                AudioStep("audio/vi/vi_bye_2.ogg", 450L, profile.viSpeed),
                AudioStep("audio/vi/vi_bye_3.ogg", 0L, profile.viSpeed)
            )
        )
    }

    fun pickPraiseLine(useName: Boolean): Pair<String, String> {
        return if (useName) {
            val pool = listOf(
                "audio/vi/vi_praise_name_1.ogg" to "🌟 Oa, MiA giỏi quá đi mất!",
                "audio/vi/vi_praise_name_2.ogg" to "🎉 Hoan hô MiA nhé! Con làm đúng rồi nè.",
                "audio/vi/vi_praise_name_3.ogg" to "💡 Ồ, MiA của ba mẹ thông minh quá đi!",
                "audio/vi/vi_praise_name_4.ogg" to "💖 MiA học giỏi thế này, ba mẹ tự hào lắm luôn đó!",
                "audio/vi/vi_praise_name_5.ogg" to "🥰 Ôi, ba mẹ yêu MiA nhiều lắm! Con cố gắng học giỏi quá!",
                "audio/vi/vi_praise_name_6.ogg" to "🧸 MiA ơi, bạn Gấu thích học tiếng Anh cùng con lắm!",
                "audio/vi/vi_praise_name_7.ogg" to "🌟 MiA giỏi thật đấy! Ba mẹ chắc chắn rất tự hào về con.",
                "audio/vi/vi_praise_name_8.ogg" to "🚀 Ôi, MiA tìm đúng rồi, siêu quá đi mất!"
            )
            pool[Random.nextInt(pool.size)]
        } else {
            val pool = listOf(
                "audio/vi/vi_praise_1.ogg" to "🌟 Oa, giỏi quá đi mất thôi!",
                "audio/vi/vi_praise_2.ogg" to "👏 Đúng rồi nè! Con làm tốt lắm nha.",
                "audio/vi/vi_praise_3.ogg" to "✨ Ồ, tuyệt vời luôn nè! Con giỏi thật đấy.",
                "audio/vi/vi_praise_4.ogg" to "🎉 Hoan hô, chính xác luôn rồi!",
                "audio/vi/vi_praise_5.ogg" to "🏆 Oa, xuất sắc quá đi mất!",
                "audio/vi/vi_praise_6.ogg" to "⚡ Ồ, con tìm nhanh và chính xác thật đấy!",
                "audio/vi/vi_praise_7.ogg" to "💖 Chà, ba mẹ mà thấy là tự hào về con lắm luôn đó!",
                "audio/vi/vi_praise_8.ogg" to "🥰 Con học giỏi thế này, ba mẹ yêu con lắm nha!",
                "audio/vi/vi_praise_9.ogg" to "🧸 Chính xác rồi! Bạn Gấu vỗ tay khen con nè!",
                "audio/vi/vi_praise_10.ogg" to "💡 Ồ, con thông minh quá đi mất thôi!",
                "audio/vi/vi_praise_11.ogg" to "⭐ Đúng rồi nè! Thưởng cho con một ngôi sao lấp lánh nha.",
                "audio/vi/vi_praise_12.ogg" to "💖 Cứ thế phát huy nhé, ba mẹ sẽ vui và tự hào lắm đấy!"
            )
            pool[Random.nextInt(pool.size)]
        }
    }

    fun pickTryAgainLine(): Pair<String, String> {
        val pool = listOf(
            "audio/vi/vi_try_1.ogg" to "💛 Ưm, chưa đúng rồi nè. Không sao đâu, mình nghe lại nhé!",
            "audio/vi/vi_try_2.ogg" to "💛 Ồ, suýt nữa là đúng rồi đó! Con thử lại nha.",
            "audio/vi/vi_try_3.ogg" to "💛 Gần đúng rồi nè, mình nghe lại một chút nha con.",
            "audio/vi/vi_try_4.ogg" to "🧸 Không sao đâu, con nghe lại cùng bạn Gấu nhé!",
            "audio/vi/vi_try_5.ogg" to "🌟 Con cố gắng lắm rồi! Mình thử lại một lần nữa nha.",
            "audio/vi/vi_try_6.ogg" to "💛 Á à, nhầm một xíu thôi, con chọn lại nhé!",
            "audio/vi/vi_try_7.ogg" to "🧸 Bạn Gấu tin con làm được mà, con nghe kỹ lại nha!",
            "audio/vi/vi_try_8.ogg" to "🌸 Chậm lại một chút, rồi nghe lại cùng bạn Gấu nhé.",
            "audio/vi/vi_try_9.ogg" to "🥰 Con ngoan lắm, mình cùng nghe lại từ này nha.",
            "audio/vi/vi_try_10.ogg" to "💖 Không sao hết, ba mẹ vẫn khen con vì con chịu khó thử nè!"
        )
        return pool[Random.nextInt(pool.size)]
    }

    fun playBearTapLine() {
        sfxPlayer.playPop()
        val lines = listOf(
            "audio/vi/vi_bear_1.ogg" to "😄 Hi hi, nhột quá đi mất thôi!",
            "audio/vi/vi_bear_2.ogg" to "🧸 Bạn Gấu thích học tiếng Anh cùng con lắm đó!",
            "audio/vi/vi_bear_3.ogg" to "👆 Con chạm vào từng hình để nghe tiếng Anh nhé.",
            "audio/vi/vi_bear_4.ogg" to "🥰 MiA ơi, hôm nay con ngoan quá đi!",
            "audio/vi/vi_bear_5.ogg" to "📣 Cố lên nhé, bạn Gấu luôn cổ vũ cho con ở đây nè!",
            "audio/vi/vi_bear_6.ogg" to "⭐ Mình cùng sưu tập thật nhiều ngôi sao lấp lánh nha!",
            "audio/vi/vi_bear_7.ogg" to "💖 Con học chăm thế này, ba mẹ thương con nhất trên đời luôn!",
            "audio/vi/vi_bear_8.ogg" to "🌟 Mỗi ngày học một chút, MiA sẽ nói tiếng Anh siêu giỏi luôn đó!",
            "audio/vi/vi_bear_9.ogg" to "🧸 Bạn Gấu lúc nào cũng ở đây chơi cùng con nè!",
            "audio/vi/vi_bear_10.ogg" to "🌸 Mình cùng trồng thật nhiều bông hoa xinh trong vườn nha!"
        )
        val (path, text) = lines[bearTapIndex % lines.size]
        val tapPoses = listOf("mia/mia_hug_bear.webp", "mia/mia_wave.webp", "mia/mia_highfive_bear.webp", null)
        tapMiaPose = tapPoses[bearTapIndex % tapPoses.size]
        tapMiaTick++
        bearTapIndex++
        bearBubble = text
        audioSequencer.playSingle(path, speed = profile.viSpeed)
    }

    if (!audioUnlocked) {
        WelcomeUnlockScreen(
            equippedAccessories = equippedSet,
            onStart = {
                sfxPlayer.playChime()
                bgmPlayer.startIfNeeded()
                bgmPlayer.setBaseVolume(profile.bgmVolume)
                audioUnlocked = true
                audioSequencer.playSequence(
                    listOf(
                        AudioStep("audio/vi/vi_welcome_1.ogg", 350L, profile.viSpeed),
                        AudioStep("audio/vi/vi_welcome_2.ogg", 0L, profile.viSpeed)
                    )
                )
            }
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(SunnyCream)) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopBar(
                title = when (currentScreen) {
                    AppScreen.HOME -> "Vườn Tiếng Anh Của MiA"
                    AppScreen.EXPLORE -> "Khám phá từ vựng"
                    AppScreen.QUIZ -> "Tìm hình đúng"
                    AppScreen.SPEAK -> "Bé Tập Nói"
                    AppScreen.GARDEN -> "Vườn Hoa & Tủ Đồ"
                    AppScreen.PARENT_DASHBOARD -> "Bảng Điều Khiển Phụ Huynh"
                },
                stars = profile.stars,
                isBgmMuted = isBgmMuted,
                hasUpdateAvailable = hasUpdateAvailable,
                showBack = currentScreen != AppScreen.HOME,
                showTitleText = stage != AgeStage.STAGE_4_5 || currentScreen == AppScreen.PARENT_DASHBOARD,
                onBack = {
                    sfxPlayer.playPop()
                    audioSequencer.stop()
                    currentScreen = AppScreen.HOME
                },
                onToggleBgm = {
                    sfxPlayer.playPop()
                    bgmPlayer.toggleMute()
                },
                onUpdateClick = {
                    sfxPlayer.playPop()
                    gateOpensQuickUpdate = true
                    showParentGate = true
                },
                onGoodbyeClick = { triggerSleepMode() },
                onParentGateClick = {
                    sfxPlayer.playPop()
                    if (currentScreen == AppScreen.PARENT_DASHBOARD) {
                        currentScreen = AppScreen.HOME
                    } else {
                        gateOpensQuickUpdate = false
                        showParentGate = true
                    }
                }
            )

            // 2-Column Fixed Landscape Layout
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left Column: 290dp Sunny Bear & MiA Companion (enlarged +50% to 270dp)
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = Color(0xFFFFF1D6),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .width(290.dp)
                        .fillMaxHeight()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color.White,
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = bearBubble,
                                modifier = Modifier.padding(12.dp),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SunnyBrown,
                                textAlign = TextAlign.Center
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            SunnyBearMascot(
                                mood = bearMood,
                                equippedAccessories = equippedSet,
                                overrideAssetPath = companionOverrideAsset,
                                size = 270.dp,
                                onClick = { playBearTapLine() }
                            )
                        }

                        Button(
                            onClick = {
                                sfxPlayer.playPop()
                                scope.launch {
                                    srsQueue = repository.buildSrsQueue(25)
                                    currentScreen = AppScreen.SPEAK
                                }
                            },
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SunnyGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🎤 Nói chuyện với Gấu Sunny",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Right Column: Main Interaction Area
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    when (currentScreen) {
                        AppScreen.HOME -> HomeScreen(
                            stage = stage,
                            todayWordsPracticed = todaySession?.wordsPracticed ?: 0,
                            streakDays = profile.streakDays,
                            plantedFlowers = profile.plantedFlowers,
                            onSelect = { dest ->
                                sfxPlayer.playPop()
                                scope.launch {
                                    srsQueue = repository.buildSrsQueue(25)
                                    currentScreen = when (dest) {
                                        HomeDestination.EXPLORE -> AppScreen.EXPLORE
                                        HomeDestination.QUIZ -> AppScreen.QUIZ
                                        HomeDestination.SPEAK -> AppScreen.SPEAK
                                        HomeDestination.GARDEN -> AppScreen.GARDEN
                                    }
                                }
                            }
                        )

                        AppScreen.EXPLORE -> ExploreScreen(
                            topics = repository.topics,
                            itemsProvider = { topicId -> repository.itemsForTopic(topicId) },
                            masteredItemIds = masteredItemIds,
                            stage = stage,
                            onPlayWord = { item, speedMult ->
                                sfxPlayer.playPop()
                                bearBubble = "${item.iconEmoji} ${item.en} — ${item.vi}!"
                                scope.launch {
                                    val onlinePath = onlineVoiceService.resolveOnlineOrNull(
                                        text = item.en,
                                        langCode = "en",
                                        enabled = profile.useOnlineVoice && speedMult == 1.0f
                                    )
                                    audioSequencer.playSingle(
                                        assetPath = onlinePath ?: item.audioEn,
                                        speed = (profile.enSpeed * speedMult).coerceIn(0.6f, 1.3f),
                                        isLocalFile = onlinePath != null
                                    )
                                }
                            },
                            onPlaySentence = { item ->
                                sfxPlayer.playPop()
                                scope.launch {
                                    val onlinePath = onlineVoiceService.resolveOnlineOrNull(
                                        text = item.sentence,
                                        langCode = "en",
                                        enabled = profile.useOnlineVoice
                                    )
                                    audioSequencer.playSingle(
                                        assetPath = onlinePath ?: item.audioSentence,
                                        speed = profile.enSpeed,
                                        isLocalFile = onlinePath != null
                                    )
                                }
                            }
                        )

                        AppScreen.QUIZ -> QuizScreen(
                            allItems = repository.items,
                            mixer = smartMixer,
                            stage = stage,
                            onAskQuestionAudio = { target ->
                                val enLeads = listOf(
                                    "audio/en/en_lead_can_you_find.ogg",
                                    "audio/en/en_lead_lets_find.ogg",
                                    "audio/en/en_lead_where_is_the.ogg",
                                    "audio/en/en_lead_touch_the.ogg"
                                )
                                val bridge = "audio/vi/vi_find_bridge_${Random.nextInt(1, 4)}.ogg"
                                val lead = enLeads[Random.nextInt(enLeads.size)]
                                bearBubble = "🔍 Con hãy tìm hình ${target.en} nhé!"
                                audioSequencer.playSequence(
                                    listOf(
                                        AudioStep(bridge, 320L, profile.viSpeed),
                                        AudioStep(lead, 350L, (profile.enSpeed * 0.92f).coerceIn(0.65f, 1.2f)),
                                        AudioStep(target.audioEn, 0L, (profile.enSpeed * 0.92f).coerceIn(0.65f, 1.2f))
                                    )
                                )
                            },
                            onCorrectAnswer = { answeredItem, nextItem ->
                                sfxPlayer.playChime()
                                celebrateTick++
                                scope.launch {
                                    repository.recordPracticeResult(answeredItem.id, passed = true, score = 100, starsAwarded = 1)
                                }
                                val useName = nameGuard.shouldIncludeName()
                                val (praiseAsset, praiseBubble) = pickPraiseLine(useName)
                                val nextLeadVi = "audio/vi/vi_next_${Random.nextInt(1, 9)}.ogg"
                                val enLeads = listOf(
                                    "audio/en/en_lead_can_you_find.ogg",
                                    "audio/en/en_lead_lets_find.ogg",
                                    "audio/en/en_lead_where_is_the.ogg",
                                    "audio/en/en_lead_touch_the.ogg"
                                )
                                val enLead = enLeads[Random.nextInt(enLeads.size)]

                                bearBubble = praiseBubble
                                // Smooth natural sequence:
                                // [Praise VI] -> pauseMs -> [Next Lead VI] -> pauseMs -> [Slow EN Lead] -> 350ms -> [Word]
                                audioSequencer.playSequence(
                                    listOf(
                                        AudioStep(praiseAsset, profile.pauseMs, profile.viSpeed),
                                        AudioStep(nextLeadVi, profile.pauseMs, profile.viSpeed),
                                        AudioStep(enLead, 350L, (profile.enSpeed * 0.92f).coerceIn(0.65f, 1.2f)),
                                        AudioStep(nextItem.audioEn, 0L, (profile.enSpeed * 0.92f).coerceIn(0.65f, 1.2f))
                                    )
                                )
                            },
                            onWrongAnswer = { target ->
                                sfxPlayer.playGentle()
                                quizRetryMiaTick++
                                val (tryAsset, tryBubble) = pickTryAgainLine()
                                bearBubble = tryBubble
                                audioSequencer.playSequence(
                                    listOf(
                                        AudioStep(tryAsset, 450L, profile.viSpeed),
                                        AudioStep(target.audioEn, 0L, (profile.enSpeed * 0.85f).coerceIn(0.65f, 1.2f))
                                    )
                                )
                            },
                            onTreasureChestBonus = {
                                sfxPlayer.playChime()
                                celebrateTick++
                                bearBubble = "🎁 Mở Rương Kho Báu! Tặng MiA +3 ⭐ siêu giỏi!"
                                scope.launch {
                                    db.userProfileDao().addStars(3)
                                }
                                val (praiseAsset, _) = pickPraiseLine(useName = true)
                                audioSequencer.playSingle(praiseAsset, speed = profile.viSpeed)
                            }
                        )

                        AppScreen.SPEAK -> SpeakScreen(
                            queue = srsQueue,
                            stage = stage,
                            isRecognizerReady = isRecognizerReady,
                            isRecording = isRecording,
                            rmsLevel = rmsLevel,
                            lastWavPath = lastWavPath,
                            onPlayTargetAudio = { item, mult ->
                                val asset = if (stage == AgeStage.STAGE_8_10) item.audioSentence else item.audioEn
                                audioSequencer.playSingle(asset, speed = profile.enSpeed * mult)
                            },
                            onPlayRecordedWav = { path ->
                                audioSequencer.playSingle(path, speed = 1.0f, isLocalFile = true)
                            },
                            onRecordAndScore = { item ->
                                audioSequencer.stop()
                                sfxPlayer.playPop()
                                val recorded = recorderManager.recordUntilSilence()
                                lastWavPath = recorded.wavFilePath

                                val recognizedText = speechEngine.transcribe(recorded.samples)
                                val targetText = if (stage == AgeStage.STAGE_8_10) item.sentence else item.en
                                val grade = KidPronunciationScorer.evaluate(
                                    target = targetText,
                                    recognized = recognizedText,
                                    stage = stage,
                                    consecutiveMissesOnWord = consecutiveMissesOnWord
                                )

                                db.speechAttemptDao().insert(
                                    SpeechAttemptEntity(
                                        itemId = item.id,
                                        timestamp = System.currentTimeMillis(),
                                        recognizedText = recognizedText,
                                        score = grade.score,
                                        passed = grade.passed,
                                        wavFilePath = recorded.wavFilePath
                                    )
                                )

                                when (grade.outcome) {
                                    GradeOutcome.GREAT -> {
                                        sfxPlayer.playChime()
                                        celebrateTick++
                                        consecutiveMissesOnWord = 0
                                        repository.recordPracticeResult(item.id, passed = true, score = grade.score, starsAwarded = 2)
                                        val (praiseAsset, praiseBubble) = pickPraiseLine(nameGuard.shouldIncludeName())
                                        bearBubble = praiseBubble
                                        audioSequencer.playSingle(praiseAsset, speed = profile.viSpeed)
                                    }

                                    GradeOutcome.TRY_AGAIN -> {
                                        sfxPlayer.playGentle()
                                        consecutiveMissesOnWord++
                                        bearBubble = "💛 Nghe Gấu đọc chậm rồi thử lại nha!"
                                        val targetAudio = if (stage == AgeStage.STAGE_8_10) item.audioSentence else item.audioEn
                                        audioSequencer.playSequence(
                                            listOf(
                                                AudioStep("audio/vi/vi_speak_try_1.ogg", 450L, profile.viSpeed),
                                                AudioStep(targetAudio, 0L, 0.8f)
                                            )
                                        )
                                    }

                                    GradeOutcome.EFFORT_STAR -> {
                                        sfxPlayer.playChime()
                                        consecutiveMissesOnWord = 0
                                        repository.recordPracticeResult(item.id, passed = false, score = grade.score, starsAwarded = 1)
                                        bearBubble = "⭐ Tặng con 1 Sao Cố Gắng nè!"
                                        audioSequencer.playSingle("audio/vi/vi_effort_star.ogg", speed = profile.viSpeed)
                                    }
                                }
                                recognizedText to grade
                            },
                            onMoveNextWord = {
                                consecutiveMissesOnWord = 0
                            }
                        )

                        AppScreen.GARDEN -> GardenScreen(
                            stars = profile.stars,
                            familiarCount = familiarCount,
                            plantedFlowers = profile.plantedFlowers,
                            unlockedAccessories = unlockedSet,
                            equippedAccessories = equippedSet,
                            unlockedStickers = unlockedStickersSet,
                            lastOpenedSticker = lastOpenedSticker,
                            onPlantFlower = {
                                if (profile.stars >= 2) {
                                    sfxPlayer.playChime()
                                    bearBubble = "🌸 Hoa nở đẹp quá MiA ơi!"
                                    scope.launch {
                                        db.userProfileDao().upsert(
                                            profile.copy(
                                                stars = profile.stars - 2,
                                                plantedFlowers = profile.plantedFlowers + 1
                                            )
                                        )
                                    }
                                }
                            },
                            onUnlockOrToggleAccessory = { acc ->
                                sfxPlayer.playPop()
                                scope.launch {
                                    if (acc.id in unlockedSet) {
                                        val nextEquipped = if (acc.id in equippedSet) {
                                            equippedSet - acc.id
                                        } else {
                                            equippedSet + acc.id
                                        }
                                        db.userProfileDao().upsert(
                                            profile.copy(equippedAccessoriesJson = Json.encodeToString(nextEquipped.toList()))
                                        )
                                    } else if (profile.stars >= acc.costStars) {
                                        val nextUnlocked = unlockedSet + acc.id
                                        val nextEquipped = equippedSet + acc.id
                                        db.userProfileDao().upsert(
                                            profile.copy(
                                                stars = profile.stars - acc.costStars,
                                                unlockedAccessoriesJson = Json.encodeToString(nextUnlocked.toList()),
                                                equippedAccessoriesJson = Json.encodeToString(nextEquipped.toList())
                                            )
                                        )
                                    }
                                }
                            },
                            onOpenMysteryGiftBox = {
                                val remaining = MYSTERY_STICKERS.filter { it.id !in unlockedStickersSet }
                                if (profile.stars >= 10 && remaining.isNotEmpty()) {
                                    val prize = remaining[Random.nextInt(remaining.size)]
                                    lastOpenedSticker = prize
                                    sfxPlayer.playChime()
                                    celebrateTick++
                                    bearBubble = "🎁 Chúc mừng MiA mở được ${prize.emoji} ${prize.titleVi}!"
                                    val nextStickers = unlockedStickersSet + prize.id
                                    scope.launch {
                                        db.userProfileDao().upsert(
                                            profile.copy(
                                                stars = profile.stars - 10,
                                                unlockedStickersJson = Json.encodeToString(nextStickers.toList())
                                            )
                                        )
                                    }
                                }
                            },
                            onFlowerTap = { sfxPlayer.playPop() }
                        )

                        AppScreen.PARENT_DASHBOARD -> ParentDashboardScreen(
                            profile = profile,
                            familiarCount = familiarCount,
                            todayDurationSec = todaySession?.durationSec ?: 0,
                            recentAttempts = recentAttempts,
                            onUpdateProfile = { updated ->
                                scope.launch { db.userProfileDao().upsert(updated) }
                            },
                            onPlaySampleSequence = {
                                audioSequencer.playSequence(
                                    listOf(
                                        AudioStep("audio/vi/vi_praise_1.ogg", profile.pauseMs, profile.viSpeed),
                                        AudioStep("audio/vi/vi_next_1.ogg", profile.pauseMs, profile.viSpeed),
                                        AudioStep("audio/en/en_lead_where.ogg", 300L, profile.enSpeed),
                                        AudioStep("audio/en/apple.ogg", 0L, profile.enSpeed)
                                    )
                                )
                            },
                            onTestSleepMode = { triggerSleepMode() },
                            onPlayAttemptWav = { path ->
                                audioSequencer.playSingle(path, speed = 1.0f, isLocalFile = true)
                            },
                            onExportBackupJson = { backupManager.exportToJson() },
                            onImportBackupJson = { raw -> backupManager.importFromJson(raw) }
                        )
                    }
                }
            }
        }

        if (showParentGate) {
            ParentGateDialog(
                onDismiss = { showParentGate = false },
                onUnlocked = {
                    showParentGate = false
                    if (gateOpensQuickUpdate) {
                        showQuickUpdateDialog = true
                    } else {
                        currentScreen = AppScreen.PARENT_DASHBOARD
                    }
                }
            )
        }

        if (showQuickUpdateDialog) {
            QuickUpdateDialog(
                onDismiss = { showQuickUpdateDialog = false }
            )
        }

        if (isSleeping) {
            SleepOverlayScreen(
                equippedAccessories = equippedSet,
                onWakeUp = {
                    activeSessionSeconds = 0
                    isSleeping = false
                    sfxPlayer.playChime()
                }
            )
        }
    }
}

@Composable
private fun QuickUpdateDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var result by remember { mutableStateOf<UpdateCheckResult?>(null) }
    var isChecking by remember { mutableStateOf(true) }
    var isDownloading by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isChecking = true
        result = AppUpdater.checkLatestRelease()
        isChecking = false
    }

    Dialog(onDismissRequest = { if (!isDownloading) onDismiss() }) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🔄 Cập Nhật Trực Tiếp",
                    style = MaterialTheme.typography.titleLarge,
                    color = SunnyBrown
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Bản hiện tại: v${BuildConfig.VERSION_NAME} • Không lưu thừa file trong Downloads",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))

                when (val r = result) {
                    null -> Text("Đang kiểm tra phiên bản mới trên GitHub...", color = SunnyBrown)
                    is UpdateCheckResult.UpToDate -> {
                        Text("✅ Ứng dụng đang ở bản mới nhất (${r.currentVersion})!", color = SunnyGreen, fontWeight = FontWeight.Bold)
                    }
                    is UpdateCheckResult.Error -> {
                        Text("ℹ️ ${r.message}", color = Color.Gray, textAlign = TextAlign.Center)
                    }
                    is UpdateCheckResult.UpdateAvailable -> {
                        Text("✨ Đã có bản mới ${r.latestTag}!", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SunnyGreen)
                        Spacer(modifier = Modifier.height(12.dp))
                        if (isDownloading) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Đang tải vào bộ nhớ tạm: ${(progress * 100).toInt()}%", color = SunnyBrown)
                        } else {
                            Button(
                                onClick = {
                                    scope.launch {
                                        isDownloading = true
                                        errorMsg = null
                                        val res = AppUpdater.downloadAndInstall(
                                            context = context,
                                            downloadUrl = r.downloadUrl,
                                            onProgress = { p -> progress = p }
                                        )
                                        isDownloading = false
                                        res.onFailure { errorMsg = "Lỗi tải: ${it.message}" }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SunnyAmber)
                            ) {
                                Text("⬇️ Cài đặt bản ${r.latestTag} ngay", color = SunnyBrown, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errorMsg!!, color = Color.Red, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (!isDownloading) {
                        TextButton(onClick = onDismiss) {
                            Text("Đóng")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeUnlockScreen(
    equippedAccessories: Set<String>,
    onStart: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SunnyCream),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SunnyBearMascot(
                mood = BearMood.CELEBRATING,
                equippedAccessories = equippedAccessories,
                overrideAssetPath = "mia/mia_hug_bear.webp",
                size = 260.dp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "MiA's Sunny English 🌻",
                style = MaterialTheme.typography.displaySmall,
                color = SunnyBrown
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Vườn Tiếng Anh 100% Offline Của Bé MiA",
                fontSize = 20.sp,
                color = SunnyBrown.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(26.dp))
            Button(
                onClick = onStart,
                shape = RoundedCornerShape(32.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SunnyAmber),
                modifier = Modifier.height(72.dp)
            ) {
                Text(
                    text = "🌞 Chạm để bắt đầu chơi!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SunnyBrown,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        }
    }
}
