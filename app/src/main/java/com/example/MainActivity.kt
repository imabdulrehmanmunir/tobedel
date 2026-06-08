package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlin.math.roundToInt
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold { innerPadding ->
                    StoryBackground(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun StoryBackground(modifier: Modifier = Modifier) {
    var currentScreen by remember { mutableIntStateOf(0) }
    
    // Custom alpha fade for the texts in individual screens
    val textAlpha = remember { Animatable(0f) }
    LaunchedEffect(currentScreen) {
        textAlpha.snapTo(0f)
        textAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(700, delayMillis = 180, easing = EaseOutQuad)
        )
    }

    // Dodging position coordinates for Screen 5 No button
    var noButtonOffsetX by remember { mutableFloatStateOf(0f) }
    var noButtonOffsetY by remember { mutableFloatStateOf(0f) }
    
    // Popup alert dialog state
    var showNoDialog by remember { mutableStateOf(false) }

    // Reset dodge offset whenever they navigate away/into the screen 5
    LaunchedEffect(currentScreen) {
        if (currentScreen == 4) {
            noButtonOffsetX = 0f
            noButtonOffsetY = 0f
        }
    }

    Box(
        modifier = modifier
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(LightPeachBg, CreamBackground),
                    startY = 0f,
                    endY = Float.POSITIVE_INFINITY
                )
            )
    ) {
        // Overlay floating particle background on screens with romantic theme
        // Screen 4 is specifically about pure affection, and Screen 6 is happy ending
        if (currentScreen == 3) {
            FloatingHeartsLayer(modifier = Modifier.fillMaxSize())
        }
        if (currentScreen == 5) {
            ConfettiRainLayer(modifier = Modifier.fillMaxSize())
        }

        // Dynamic, adaptive vertical layout with header and centered card
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Elegant custom Header Bar based on Natural Tones theme
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. circular back button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .clickable(enabled = currentScreen > 0) {
                            currentScreen = (currentScreen - 1).coerceAtLeast(0)
                        }
                        .shadow(2.dp, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "←",
                        color = RomanticPink,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.offset(y = (-1).dp)
                    )
                }

                // 2. elegant title
                Text(
                    text = "For My Zuha",
                    color = Color(0xFF7C5A5A),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    letterSpacing = 0.8.sp
                )

                // 3. active pink indicator dot in safe background circle
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(CutePink),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(RomanticPink)
                    )
                }
            }

            // Main adaptive container holding the narrative content card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                        .wrapContentHeight()
                        .shadow(
                            elevation = 16.dp,
                            shape = RoundedCornerShape(32.dp),
                            clip = false,
                            ambientColor = SoftShadow,
                            spotColor = SoftShadow
                        ),
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    // Inside content wrapper
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                    // Multi-screen storyteller animations
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            when {
                                // Screen 2 -> 3 (slide left transition relative to 0-based indices 1 -> 2)
                                initialState == 1 && targetState == 2 -> {
                                    slideInHorizontally(
                                        animationSpec = tween(550, easing = EaseInOutCubic)
                                    ) { width -> width } + fadeIn(animationSpec = tween(500)) togetherWith
                                    slideOutHorizontally(
                                        animationSpec = tween(550, easing = EaseInOutCubic)
                                    ) { width -> -width } + fadeOut(animationSpec = tween(400))
                                }
                                // Screen 3 -> 4 (fade transition relative to 0-based indices 2 -> 3)
                                initialState == 2 && targetState == 3 -> {
                                    fadeIn(
                                        animationSpec = tween(650, easing = FastOutSlowInEasing)
                                    ) togetherWith fadeOut(animationSpec = tween(450, easing = FastOutSlowInEasing))
                                }
                                // Default Forward Transition (slide left push style)
                                initialState < targetState -> {
                                    slideInHorizontally(
                                        animationSpec = tween(500, easing = EaseOutQuad)
                                    ) { width -> width / 2 } + fadeIn(animationSpec = tween(400)) togetherWith
                                    slideOutHorizontally(
                                        animationSpec = tween(500, easing = EaseOutQuad)
                                    ) { width -> -width / 2 } + fadeOut(animationSpec = tween(300))
                                }
                                // Backward Transition
                                else -> {
                                    slideInHorizontally(
                                        animationSpec = tween(500, easing = EaseOutQuad)
                                    ) { width -> -width / 2 } + fadeIn(animationSpec = tween(400)) togetherWith
                                    slideOutHorizontally(
                                        animationSpec = tween(500, easing = EaseOutQuad)
                                    ) { width -> width / 2 } + fadeOut(animationSpec = tween(300))
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(weight = 1f, fill = false),
                        label = "StoryNavigator"
                    ) { screenId ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Graphics module holder
                            Box(
                                modifier = Modifier
                                    .size(190.dp)
                                    .padding(bottom = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                when (screenId) {
                                    0 -> BeatingBrokenHeart(modifier = Modifier.fillMaxSize())
                                    1 -> ShieldFlowerDrawing(modifier = Modifier.fillMaxSize())
                                    2 -> HoldingHandsDrawing(modifier = Modifier.fillMaxSize())
                                    3 -> {
                                        // Dynamic heart pulsing layer custom sized
                                        val pulseDuration = remember { Animatable(1f) }
                                        LaunchedEffect(Unit) {
                                            pulseDuration.animateTo(
                                                targetValue = 1.08f,
                                                animationSpec = infiniteRepeatable(
                                                    animation = tween(600, easing = LinearOutSlowInEasing),
                                                    repeatMode = RepeatMode.Reverse
                                                )
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(125.dp)
                                                .background(CutePink, RoundedCornerShape(100))
                                                .alpha(0.85f),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Favorite,
                                                contentDescription = "Affection Icon",
                                                tint = SoftHeartColor,
                                                modifier = Modifier
                                                    .size(64.dp)
                                                    .alpha(pulseDuration.value)
                                            )
                                        }
                                    }
                                    4 -> PleadingEmojiDrawing(modifier = Modifier.fillMaxSize())
                                    5 -> {
                                        // Large happy heart layout
                                        val pulseScale = rememberInfiniteTransition().animateFloat(
                                            initialValue = 0.94f,
                                            targetValue = 1.06f,
                                            animationSpec = infiniteRepeatable(
                                                animation = tween(700, easing = EaseInOutCubic),
                                                repeatMode = RepeatMode.Reverse
                                            )
                                        )
                                        Box(
                                            modifier = Modifier.size(140.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Favorite,
                                                contentDescription = "Happy Heart",
                                                tint = Color(0xFFFF4963),
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .alpha(pulseScale.value)
                                            )
                                        }
                                    }
                                }
                            }

                            // Elegant Tag Pill (Natural Tones Design HTML)
                            Box(
                                modifier = Modifier
                                    .padding(bottom = 12.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(CutePink)
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "APOLOGY FLOW: PART ${screenId + 1}/6",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftHeartColor,
                                    letterSpacing = 1.2.sp
                                )
                            }

                            // Narration Text block with fade-in animation
                            Text(
                                text = when (screenId) {
                                    0 -> "I am so sorry, Meri Jaan. 🥺"
                                    1 -> "Mera bilkul bhi wo matlab nahi tha jo tum samjhi. Tumhein us shadi par rokne ki wajah sirf meri fikar thi. Main thora possessive hoon kyunke main nahi chahta ke koi aur tumhe us nazar se dekhe. Tum sirf meri ho, mere bache."
                                    2 -> "Aur wo paison wali baat... Jo tumne socha waisa bilkul nahi tha. Mujhe aisa laga ke jaise tum unhein 'naa' nahi kar pa rahi thi, ye soch kar ke wo kya sochenge. Mera maqsad tumhein bura feel karwana nahi tha, bas tumhe us awkwardness se nikalna tha."
                                    3 -> "Mujhe pata hai mera gussa aur mera tareeqa galat tha. Lekin meri niyat mein sirf tumhare liye pyaar aur hifazat thi. Tum mere liye sab kuch ho."
                                    4 -> "Kya tum apne is pagal ko maaf karogi? 🥺"
                                    else -> "Yayyy! I love you so much, Meri Jaan! Ab jaldi se smile karo. ❤️"
                                },
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = if (screenId == 0 || screenId == 4 || screenId == 5) 20.sp else 16.sp,
                                    lineHeight = if (screenId == 0 || screenId == 4 || screenId == 5) 30.sp else 24.sp,
                                    fontWeight = if (screenId == 0 || screenId == 4 || screenId == 5) FontWeight.Bold else FontWeight.Normal,
                                    color = CustomTextDark,
                                    fontFamily = FontFamily.SansSerif,
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(textAlpha.value)
                                    .padding(vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Buttons Action Panel
                    when (currentScreen) {
                        0 -> {
                            // Screen 1: Gentle bounce animations for Next button
                            val bounceTransition = rememberInfiniteTransition()
                            val bounceY by bounceTransition.animateFloat(
                                initialValue = 0f,
                                targetValue = -10f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(650, easing = EaseInOutQuad),
                                    repeatMode = RepeatMode.Reverse
                                )
                            )

                            Button(
                                onClick = { currentScreen = 1 },
                                modifier = Modifier
                                    .offset(y = bounceY.dp)
                                    .fillMaxWidth(0.82f)
                                    .height(56.dp)
                                    .testTag("next_button_1"),
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RomanticPink,
                                    contentColor = Color.White
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                            ) {
                                Text(
                                    "Next ",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("👆", fontSize = 16.sp)
                            }
                        }
                        in 1..3 -> {
                            // Screen 2, 3, 4: Elegant direct forward Next Button
                            Button(
                                onClick = { currentScreen = currentScreen + 1 },
                                modifier = Modifier
                                    .fillMaxWidth(0.82f)
                                    .height(56.dp)
                                    .testTag("next_button_${currentScreen + 1}"),
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RomanticPink,
                                    contentColor = Color.White
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                            ) {
                                Text(
                                    text = "Next ➜",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        4 -> {
                            // Screen 5: The Interactive Forgiveness Dual Button Layout (Yes / No)
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val boxWidth = maxWidth
                                val boxHeight = maxHeight
                                
                                val minInteractiveSize = 100.dp

                                val interactionSource = remember { MutableInteractionSource() }

                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // 1. Large beautiful YES Button (pink styling)
                                    Button(
                                        onClick = { currentScreen = 5 }, // Moves to Screen 6 (Happy Ending)
                                        modifier = Modifier
                                            .width(135.dp)
                                            .height(58.dp)
                                            .testTag("yes_button"),
                                        shape = RoundedCornerShape(22.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = SuccessGreen,
                                            contentColor = Color.White
                                        ),
                                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                                    ) {
                                        Text(
                                            "Yes! 😍",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.width(28.dp))

                                    // Let No button be placed inside a helper container so it operates with relative offsets securely
                                    Box(
                                        modifier = Modifier
                                            .size(width = 120.dp, height = 58.dp)
                                            .offset {
                                                IntOffset(
                                                    x = noButtonOffsetX.dp.toPx().roundToInt(),
                                                    y = noButtonOffsetY.dp.toPx().roundToInt()
                                                )
                                            }
                                    ) {
                                        // 2. Playful dodging NO Button
                                        Button(
                                            onClick = { 
                                                // If they manage to touch/click, display the adorable warning
                                                showNoDialog = true 
                                            },
                                            interactionSource = interactionSource,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .testTag("no_button")
                                                .pointerInput(noButtonOffsetX, noButtonOffsetY) {
                                                    awaitPointerEventScope {
                                                        while (true) {
                                                            val event = awaitPointerEvent()
                                                            val anyPressOrMove = event.type == PointerEventType.Press || 
                                                                                 event.type == PointerEventType.Move || 
                                                                                 event.type == PointerEventType.Enter
                                                            if (anyPressOrMove) {
                                                                // Instantly relocate offsets! Playfully dodge.
                                                                // Random moves that keep it inside beautiful visible ranges
                                                                val signX = if (Random.nextBoolean()) 1f else -1f
                                                                val signY = if (Random.nextBoolean()) 1f else -1f
                                                                noButtonOffsetX = (noButtonOffsetX + signX * (90f + Random.nextFloat() * 80f))
                                                                    .coerceIn(-130f, 130f)
                                                                noButtonOffsetY = (noButtonOffsetY + signY * (75f + Random.nextFloat() * 75f))
                                                                    .coerceIn(-130f, 75f)
                                                            }
                                                        }
                                                    }
                                                },
                                            shape = RoundedCornerShape(18.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ErrorRed,
                                                contentColor = Color(0xFFA08E8E)
                                            ),
                                            border = androidx.compose.foundation.BorderStroke(2.dp, CutePink),
                                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp)
                                        ) {
                                            Text(
                                                "No 🥺",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        5 -> {
                            // Screen 6: Happy Ending! Button to replay or close
                            Button(
                                onClick = { 
                                    // Reset story back to beginning with smooth transition
                                    currentScreen = 0
                                },
                                modifier = Modifier
                                    .fillMaxWidth(0.82f)
                                    .height(56.dp)
                                    .testTag("restart_button"),
                                shape = RoundedCornerShape(22.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SoftHeartColor,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    "Love You Forever! ❤️",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Progress Indicators (Adaptive pill-shape and dots from Natural Tones theme HTML)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0..5) {
                            val active = i == currentScreen
                            val dotWidth = if (active) 32.dp else 6.dp
                            Box(
                                modifier = Modifier
                                    .size(width = dotWidth, height = 6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(
                                        if (active) RomanticPink else Color(0xFFFFCCD3)
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

    // Playful Warning Dialog if they click No successfully
    if (showNoDialog) {
        Dialog(
            onDismissRequest = { showNoDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .widthIn(max = 380.dp)
                    .padding(16.dp)
                    .shadow(12.dp, RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(CutePink, RoundedCornerShape(36)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🥺", fontSize = 36.sp)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "Aise nahi karo, Yes par click karo na meri jaan! 🥺",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 18.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.Medium,
                            color = CustomTextDark,
                            fontFamily = FontFamily.SansSerif,
                            textAlign = TextAlign.Center
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Button(
                        onClick = { showNoDialog = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RomanticPink,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Thik Hai ❤️", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
