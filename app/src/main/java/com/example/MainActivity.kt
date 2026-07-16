package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ChildProgress
import com.example.data.LevelActivity
import com.example.ui.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val gameViewModel: GameViewModel = viewModel()
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel = gameViewModel)
                }
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: GameViewModel) {
    val progress by viewModel.progress.collectAsState()
    val activities by viewModel.activities.collectAsState()
    val activeQuizLevel by viewModel.activeQuizLevel.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (progress.name.isBlank() || (progress.name == "عمر" || progress.name == "مودي") && progress.stars == 0 && activities.isEmpty()) {
            // First time onboarding setup to capture name
            OnboardingScreen(
                currentName = progress.name,
                onNameSubmitted = { name ->
                    viewModel.changeChildName(name)
                }
            )
        } else if (activeQuizLevel != null) {
            // Active Game Level Quiz
            QuizScreen(
                levelIndex = activeQuizLevel!!,
                viewModel = viewModel
            )
        } else {
            // Standard Game Dashboard
            DashboardScreen(
                progress = progress,
                activities = activities,
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun OnboardingScreen(currentName: String, onNameSubmitted: (String) -> Unit) {
    var nameInput by remember { mutableStateOf(currentName) }
    var showError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SkyBlue, SoftOrange)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp)
                .shadow(16.dp, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "🎒 مغامرة الحروف 🎒",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = SkyBlue
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "مرحباً بك يا بطل القراءة الصغير! دعنا نبدأ مغامرتنا السحرية لتعلم الحروف العربية مع أبطالك المفضلين! ما هو اسمك الجميل؟",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.DarkGray,
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        showError = false
                    },
                    label = { Text("اكتب اسمك هنا يا بطل", fontWeight = FontWeight.Bold) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("child_name_input"),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SkyBlue,
                        unfocusedBorderColor = Color.LightGray
                    )
                )

                if (showError) {
                    Text(
                        text = "الرجاء كتابة اسمك للمتابعة!",
                        color = Color.Red,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            onNameSubmitted(nameInput)
                        } else {
                            showError = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("submit_name_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SoftOrange)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ابدأ المغامرة السحرية!",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(
    progress: ChildProgress,
    activities: List<LevelActivity>,
    viewModel: GameViewModel
) {
    val selectedChar = CharacterRegistry.getById(progress.selectedCharacter)
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showResetProgressDialog by remember { mutableStateOf(false) }
    var showAiPortal by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        selectedChar.mainColor.copy(alpha = 0.15f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Upper Dashboard Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Stars Status
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(SunnyYellow.copy(alpha = 0.2f))
                    .border(2.dp, SunnyYellow, RoundedCornerShape(50))
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "🌟", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${progress.stars} نجمة",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFFD4AF37)
                    ),
                    modifier = Modifier.testTag("stars_count")
                )
            }

            // Streak Day Tracker
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(SoftOrange.copy(alpha = 0.15f))
                    .border(1.5.dp, SoftOrange, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "🔥", fontSize = 18.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${progress.streakDays} يوم متواصل",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = SoftOrange
                    )
                )
            }
        }

        // Profile Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .shadow(4.dp, RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE0F7FA))
                            .border(2.5.dp, SoftOrange, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        MoudyAvatar(modifier = Modifier.fillMaxSize())
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "البطل الصغير: ${progress.name}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = Color.DarkGray
                            )
                        )
                        Text(
                            text = "المستوى التعليمي: ${progress.currentLevel}",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        )
                    }
                }

                IconButton(
                    onClick = { showEditNameDialog = true },
                    modifier = Modifier
                        .size(40.dp)
                        .background(SkyBlue.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(
                        Icons.Rounded.Edit,
                        contentDescription = "تعديل الاسم",
                        tint = SkyBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Character Selection Bubble Panel
        Text(
            text = "اختر بطل قصتك المفضل ليشجعك: 👇",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.Gray
            ),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Right
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CharacterRegistry.characters.forEach { char ->
                val isSelected = progress.selectedCharacter == char.id
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable {
                            viewModel.selectCharacter(char.id)
                        }
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) char.mainColor.copy(alpha = 0.15f) else Color.Transparent)
                        .border(
                            2.dp,
                            if (isSelected) char.mainColor else Color.Transparent,
                            RoundedCornerShape(16.dp)
                        )
                        .padding(8.dp)
                        .width(90.dp)
                ) {
                    Text(text = char.emoji, fontSize = 32.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = char.name,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (isSelected) char.mainColor else Color.Gray
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Character Speech Bubble
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = selectedChar.quoteBubbleColor),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "🗣️", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "البطل ${selectedChar.name} يقول لك:",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = selectedChar.mainColor
                        )
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = selectedChar.defaultGreeting,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        color = Color.DarkGray
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Learning Path
        Text(
            text = "🏰 مسارك التعليمي السحري 🏰",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = SkyBlue
            ),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Right
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Level 1 Card
        LevelPathCard(
            levelIndex = 1,
            title = "🏰 حصن الحروف السحرية",
            subtitle = "تدرّب على قراءة الحروف الهجائية وحركاتها",
            emoji = "🅰️",
            isUnlocked = true,
            isCompleted = progress.currentLevel > 1,
            mainColor = SkyBlue,
            onStartQuiz = { viewModel.startQuiz(1) }
        )

        // Level 2 Card
        LevelPathCard(
            levelIndex = 2,
            title = "🌳 وادي الكلمات السعيدة",
            subtitle = "تدرّب على تجميع وقراءة كلمات بسيطة",
            emoji = "📝",
            isUnlocked = progress.currentLevel >= 2,
            isCompleted = progress.currentLevel > 2,
            mainColor = SunnyYellow,
            onStartQuiz = { viewModel.startQuiz(2) }
        )

        // Level 3 Card
        LevelPathCard(
            levelIndex = 3,
            title = "🚀 برج الجمل الذكية",
            subtitle = "أتقن قراءة جمل تامة وممتعة",
            emoji = "📚",
            isUnlocked = progress.currentLevel >= 3,
            isCompleted = progress.completedChallengesCount > 5, // visual marker
            mainColor = SoftOrange,
            onStartQuiz = { viewModel.startQuiz(3) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // AI Portal Section (Magical AI Smart Challenge)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, BrightPurple, RoundedCornerShape(24.dp))
                .shadow(12.dp, RoundedCornerShape(24.dp))
                .clickable {
                    showAiPortal = true
                    viewModel.loadPersonalizedAiChallenge()
                },
            colors = CardDefaults.cardColors(containerColor = BackgroundDark),
            shape = RoundedCornerShape(24.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Background subtle gradients for magical effect
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🔮 بوابة التحدي الذكي الفوري 🔮",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = SunnyYellow
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "يستخدم الذكاء الاصطناعي لتحليل نقاط ضعفك وإنشاء تحدي قرائي خاص ومسلي جداً ومصمم لك خصيصاً في هذه اللحظة!",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 13.sp,
                            color = Color.LightGray,
                            lineHeight = 20.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(SunnyYellow)
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🔥 ابدأ التحدي الذكي الآن", fontWeight = FontWeight.Bold, color = BackgroundDark)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Filled.Star, contentDescription = null, tint = BackgroundDark)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Reset game button
        OutlinedButton(
            onClick = { showResetProgressDialog = true },
            border = BorderStroke(1.dp, Color.LightGray),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(0.6f)
        ) {
            Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.Gray)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "إعادة ضبط اللعبة", color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // Dialog for editing name
    if (showEditNameDialog) {
        var tempName by remember { mutableStateOf(progress.name) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = {
                Text(
                    text = "تعديل اسم البطل الصغير",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    singleLine = true,
                    label = { Text("اكتب الاسم الجديد") },
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (tempName.isNotBlank()) {
                            viewModel.changeChildName(tempName)
                        }
                        showEditNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SkyBlue)
                ) {
                    Text("حفظ الاسم", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("إلغاء", color = Color.Gray)
                }
            }
        )
    }

    // Dialog for resetting game progress
    if (showResetProgressDialog) {
        AlertDialog(
            onDismissRequest = { showResetProgressDialog = false },
            title = {
                Text(
                    text = "هل أنت متأكد؟",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    text = "سيؤدي هذا إلى إعادة تصفير نجوم ومستوى البطل مودي بالكامل. هل تريد الاستمرار؟",
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetProgress()
                        showResetProgressDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CherryRed)
                ) {
                    Text("نعم، أعد التهيئة", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetProgressDialog = false }) {
                    Text("إلغاء", color = Color.Gray)
                }
            }
        )
    }

    // Interactive AI smart challenge full-screen overlay
    if (showAiPortal) {
        AiChallengeOverlay(
            viewModel = viewModel,
            onDismiss = { showAiPortal = false }
        )
    }
}

@Composable
fun LevelPathCard(
    levelIndex: Int,
    title: String,
    subtitle: String,
    emoji: String,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    mainColor: Color,
    onStartQuiz: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .shadow(if (isUnlocked) 6.dp else 1.dp, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) Color.White else Color(0xFFF0F0F0)
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(if (isUnlocked) mainColor.copy(alpha = 0.2f) else Color.LightGray.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = if (isUnlocked) emoji else "🔒", fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = if (isUnlocked) Color.DarkGray else Color.Gray
                        )
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    )
                }
            }

            if (isUnlocked) {
                Button(
                    onClick = onStartQuiz,
                    colors = ButtonDefaults.buttonColors(containerColor = mainColor),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isCompleted) "ألعب مجدداً ✅" else "أبدأ الآن 🌟",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (mainColor == SunnyYellow) Color.DarkGray else Color.White
                        )
                    )
                }
            } else {
                Text(
                    text = "مغلق",
                    color = Color.LightGray,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

@Composable
fun QuizScreen(
    levelIndex: Int,
    viewModel: GameViewModel
) {
    val progress by viewModel.progress.collectAsState()
    val currentQuestionIndex by viewModel.currentQuestionIndex.collectAsState()
    val isAnsweredCorrectly by viewModel.isAnsweredCorrectly.collectAsState()
    val quizFeedback by viewModel.quizFeedback.collectAsState()
    val quizStarsEarned by viewModel.quizStarsEarned.collectAsState()
    val isQuizCompleted by viewModel.isQuizCompleted.collectAsState()

    val selectedChar = CharacterRegistry.getById(progress.selectedCharacter)

    val questionsList = when (levelIndex) {
        1 -> QuizData.level1Questions
        2 -> QuizData.level2Questions
        else -> QuizData.level3Questions
    }

    val currentQuestion = questionsList.getOrNull(currentQuestionIndex) ?: QuizData.level1Questions[0]

    if (isQuizCompleted) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(colors = listOf(SkyBlue, SoftOrange))),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(16.dp)
                    .shadow(16.dp, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🎉 أحسنت يا بطل! 🎉",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = SunnyYellow
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = selectedChar.emoji,
                        fontSize = 72.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "البطل ${selectedChar.name} فخور بك جداً! لقد أنهيت الحصن التعليمي بنجاح مذهل!",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(SunnyYellow.copy(alpha = 0.2f))
                            .padding(horizontal = 24.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🌟", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ربحت +$quizStarsEarned نجمة إضافية!",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = SoftOrange
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { viewModel.exitQuiz() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("finish_quiz_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GrassGreen)
                    ) {
                        Text(
                            text = "عد إلى الخريطة الرئيسية 🗺️",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                }
            }
        }
    } else {
        // Active Quiz HUD
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // HUD Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.exitQuiz() },
                    modifier = Modifier.background(Color.White, CircleShape)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "خروج", tint = Color.Gray)
                }

                // Progress Indicator
                Text(
                    text = "سؤال ${currentQuestionIndex + 1} من ${questionsList.size}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = SkyBlue
                    )
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(SunnyYellow.copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🌟", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "$quizStarsEarned", fontWeight = FontWeight.Bold, color = SoftOrange)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress bar
            LinearProgressIndicator(
                progress = { (currentQuestionIndex + 1).toFloat() / questionsList.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = SkyBlue,
                trackColor = Color.LightGray.copy(alpha = 0.3f)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Main Question Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .shadow(4.dp, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Question text (Big child friendly Arabic)
                    Text(
                        text = currentQuestion.questionText,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.DarkGray
                        ),
                        textAlign = TextAlign.Center,
                        lineHeight = 32.sp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Visual illustration clue
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(SkyBlue.copy(alpha = 0.05f))
                            .border(1.dp, SkyBlue.copy(alpha = 0.2f), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = currentQuestion.visualClue, fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "دليلك الصوتي: ${currentQuestion.audioClue}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray
                                )
                            )
                        }
                    }

                    // Options list
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        currentQuestion.options.forEachIndexed { idx, option ->
                            val isSelectedOption = isAnsweredCorrectly != null
                            val isCorrectAnswer = option == currentQuestion.correctOption

                            val buttonColor = if (isAnsweredCorrectly != null) {
                                if (isCorrectAnswer) GrassGreen else if (isSelectedOption && !isCorrectAnswer) CherryRed else Color.LightGray
                            } else {
                                when (idx) {
                                    0 -> SkyBlue
                                    1 -> SunnyYellow
                                    else -> SoftOrange
                                }
                            }

                            Button(
                                onClick = {
                                    if (isAnsweredCorrectly == null) {
                                        viewModel.submitQuizAnswer(
                                            selectedOption = option,
                                            correctOption = currentQuestion.correctOption,
                                            questionText = currentQuestion.questionText
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("quiz_option_${idx + 1}"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = buttonColor,
                                    disabledContainerColor = buttonColor
                                ),
                                enabled = isAnsweredCorrectly == null
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (buttonColor == SunnyYellow && isAnsweredCorrectly == null) Color.DarkGray else Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Character Response Box when answered
            AnimatedVisibility(
                visible = isAnsweredCorrectly != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(20.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isAnsweredCorrectly == true) GrassGreen.copy(alpha = 0.15f) else CherryRed.copy(alpha = 0.15f)
                    ),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        2.dp,
                        if (isAnsweredCorrectly == true) GrassGreen else CherryRed
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = selectedChar.emoji, fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = quizFeedback ?: "",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.DarkGray
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                viewModel.nextQuestion(questionsList.size)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("quiz_next_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isAnsweredCorrectly == true) GrassGreen else CherryRed
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "متابعة التحدي 🏹",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiChallengeOverlay(
    viewModel: GameViewModel,
    onDismiss: () -> Unit
) {
    val progress by viewModel.progress.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val aiChallenge by viewModel.aiChallenge.collectAsState()
    val aiChallengeSuccess by viewModel.aiChallengeSuccess.collectAsState()

    val selectedChar = CharacterRegistry.getById(progress.selectedCharacter)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f))
            .clickable { /* Block clicks */ },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f)
                .shadow(24.dp, RoundedCornerShape(28.dp))
                .border(2.dp, BrightPurple, RoundedCornerShape(28.dp)),
            colors = CardDefaults.cardColors(containerColor = BackgroundDark),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header of AI challenge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.background(Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "أغلق", tint = Color.White)
                    }

                    Text(
                        text = "🔮 التحدي الذكي المولد بالذكاء الاصطناعي",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = SunnyYellow
                        )
                    )

                    Text(text = "🪄", fontSize = 24.sp)
                }

                if (isAiLoading) {
                    // Loading State with animation
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = SunnyYellow, strokeWidth = 5.dp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "يقوم الذكاء الاصطناعي بتحليل سجل البطل ${progress.name} ومحاولاته الأخيرة لتصميم التحدي القرائي المثالي له الآن...",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 15.sp,
                                color = Color.White,
                                lineHeight = 24.sp
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else if (aiChallenge != null) {
                    val challenge = aiChallenge!!
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Character speech bubble
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = selectedChar.emoji, fontSize = 24.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${challenge.characterName} يحييك ويقول لك:",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            color = selectedChar.mainColor
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = challenge.characterGreeting,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = 14.sp,
                                        color = Color.White,
                                        lineHeight = 22.sp
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Challenge Question prompt
                        Text(
                            text = challenge.questionPrompt,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = SunnyYellow
                            ),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // THE MAIN ARABIC PHRASE/WORD CARD (Extremely Large, with colorful box)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(8.dp, RoundedCornerShape(24.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = challenge.targetWordOrPhrase,
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Black,
                                        color = SkyBlue
                                    ),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "طريقة التهجئة: ${challenge.soundGuidingText}",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Gray
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Reward description
                        Text(
                            text = "🎁 الجائزة: ${challenge.rewardDetails}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = SoftOrange,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (aiChallengeSuccess == null) {
                            // Yes or No response buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.submitAiChallengeAnswer(true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = GrassGreen),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("ai_success_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("قرأتُها بنجاح! 🏆", fontWeight = FontWeight.Bold, color = Color.White)
                                }

                                Button(
                                    onClick = { viewModel.submitAiChallengeAnswer(false) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CherryRed),
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .height(50.dp)
                                        .testTag("ai_fail_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("أحتاج للمساعدة 🔄", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        } else {
                            // Feedback based on result
                            val isCorrect = aiChallengeSuccess!!
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCorrect) GrassGreen.copy(alpha = 0.2f) else CherryRed.copy(alpha = 0.2f)
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (isCorrect) "رائع جداً! ربحت +15 نجمة وسجل البطل تقدّم! 🌟" else "لا تقلق يا بطل، المحاولة سر النجاح! سنحاول مجدداً مع البطل!",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = onDismiss,
                                        colors = ButtonDefaults.buttonColors(containerColor = SunnyYellow),
                                        modifier = Modifier.fillMaxWidth(0.7f)
                                    ) {
                                        Text("عد إلى لوحة المغامرة", fontWeight = FontWeight.Bold, color = BackgroundDark)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Fail to load text
                    Text(
                        text = "تعذر تحميل التحدي بالذكاء الاصطناعي، يرجى المحاولة مرة أخرى لاحقاً.",
                        color = Color.White,
                        modifier = Modifier.padding(20.dp)
                    )
                }

                // AI Watermark warning
                Text(
                    text = "مدعوم بنموذج الذكاء الاصطناعي Gemini 3.5 Flash للحصول على تخصيص فوري فائق الجودة",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun MoudyAvatar(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        
        // 1. Draw background circle gradient (sunny sky)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFE0F7FA), Color(0xFFB2EBF2))
            ),
            radius = width / 2
        )
        
        // 2. Draw neck
        val neckWidth = width * 0.15f
        val neckHeight = height * 0.15f
        drawRect(
            color = Color(0xFFFFD1A9),
            topLeft = androidx.compose.ui.geometry.Offset(width / 2 - neckWidth / 2, height * 0.6f),
            size = androidx.compose.ui.geometry.Size(neckWidth, neckHeight)
        )
        
        // 3. Draw dark blue t-shirt (Kauai surf crew)
        val shirtPath = Path().apply {
            moveTo(width * 0.2f, height)
            quadraticTo(width * 0.3f, height * 0.7f, width * 0.5f, height * 0.72f)
            quadraticTo(width * 0.7f, height * 0.7f, width * 0.8f, height)
            close()
        }
        drawPath(
            path = shirtPath,
            color = Color(0xFF0F2042) // Dark Blue / Navy
        )
        
        // Draw tiny yellow sun/star emblem on the shirt
        drawCircle(
            color = Color(0xFFFFD54F),
            radius = width * 0.04f,
            center = androidx.compose.ui.geometry.Offset(width * 0.5f, height * 0.88f)
        )
        
        // 4. Draw ears
        drawCircle(
            color = Color(0xFFFFD1A9),
            radius = width * 0.08f,
            center = androidx.compose.ui.geometry.Offset(width * 0.25f, height * 0.45f)
        )
        drawCircle(
            color = Color(0xFFFFD1A9),
            radius = width * 0.08f,
            center = androidx.compose.ui.geometry.Offset(width * 0.75f, height * 0.45f)
        )
        
        // 5. Draw head/face
        drawCircle(
            color = Color(0xFFFFE0BD), // Face skin tone
            radius = width * 0.26f,
            center = androidx.compose.ui.geometry.Offset(width * 0.5f, height * 0.43f)
        )
        
        // 6. Draw eyes (Large expressive dark eyes)
        // Left eye
        drawCircle(
            color = Color(0xFF2D1500), // Dark brown iris
            radius = width * 0.045f,
            center = androidx.compose.ui.geometry.Offset(width * 0.41f, height * 0.42f)
        )
        drawCircle(
            color = Color.White, // Shine
            radius = width * 0.015f,
            center = androidx.compose.ui.geometry.Offset(width * 0.395f, height * 0.405f)
        )
        
        // Right eye
        drawCircle(
            color = Color(0xFF2D1500),
            radius = width * 0.045f,
            center = androidx.compose.ui.geometry.Offset(width * 0.59f, height * 0.42f)
        )
        drawCircle(
            color = Color.White,
            radius = width * 0.015f,
            center = androidx.compose.ui.geometry.Offset(width * 0.575f, height * 0.405f)
        )
        
        // Cheeks (Rosy blush)
        drawCircle(
            color = Color(0xFFFF8A80).copy(alpha = 0.5f),
            radius = width * 0.035f,
            center = androidx.compose.ui.geometry.Offset(width * 0.34f, height * 0.48f)
        )
        drawCircle(
            color = Color(0xFFFF8A80).copy(alpha = 0.5f),
            radius = width * 0.035f,
            center = androidx.compose.ui.geometry.Offset(width * 0.66f, height * 0.48f)
        )
        
        // 7. Draw happy smile (mouth)
        val smilePath = Path().apply {
            moveTo(width * 0.45f, height * 0.49f)
            quadraticTo(width * 0.5f, height * 0.54f, width * 0.55f, height * 0.49f)
        }
        drawPath(
            path = smilePath,
            color = Color(0xFFD32F2F),
            style = Stroke(
                width = width * 0.012f,
                cap = StrokeCap.Round
            )
        )
        
        // 8. Draw curly hair (overlapping brown/black curls around head)
        val hairColor = Color(0xFF1E1005) // Curly hair dark brown
        val curls = listOf(
            // Top curls
            androidx.compose.ui.geometry.Offset(width * 0.5f, height * 0.16f) to width * 0.11f,
            androidx.compose.ui.geometry.Offset(width * 0.4f, height * 0.18f) to width * 0.10f,
            androidx.compose.ui.geometry.Offset(width * 0.6f, height * 0.18f) to width * 0.10f,
            androidx.compose.ui.geometry.Offset(width * 0.31f, height * 0.22f) to width * 0.09f,
            androidx.compose.ui.geometry.Offset(width * 0.69f, height * 0.22f) to width * 0.09f,
            // Side curls
            androidx.compose.ui.geometry.Offset(width * 0.24f, height * 0.3f) to width * 0.08f,
            androidx.compose.ui.geometry.Offset(width * 0.76f, height * 0.3f) to width * 0.08f,
            androidx.compose.ui.geometry.Offset(width * 0.22f, height * 0.38f) to width * 0.08f,
            androidx.compose.ui.geometry.Offset(width * 0.78f, height * 0.38f) to width * 0.08f,
            // Forehead curls/fringe (matching photo curly bangs)
            androidx.compose.ui.geometry.Offset(width * 0.45f, height * 0.26f) to width * 0.08f,
            androidx.compose.ui.geometry.Offset(width * 0.55f, height * 0.26f) to width * 0.08f,
            androidx.compose.ui.geometry.Offset(width * 0.37f, height * 0.27f) to width * 0.075f,
            androidx.compose.ui.geometry.Offset(width * 0.63f, height * 0.27f) to width * 0.075f,
            androidx.compose.ui.geometry.Offset(width * 0.5f, height * 0.28f) to width * 0.08f
        )
        
        curls.forEach { (centerOffset, radiusVal) ->
            drawCircle(
                color = hairColor,
                radius = radiusVal,
                center = centerOffset
            )
        }
    }
}
