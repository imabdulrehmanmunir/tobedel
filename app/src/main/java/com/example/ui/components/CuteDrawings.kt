package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

// Helper: Generates a beautiful vector heart path centered in a given size
fun createHeartPath(width: Float, height: Float): Path {
    val path = Path()
    val centerX = width / 2f
    val startY = height * 0.35f
    
    path.moveTo(centerX, startY)
    
    // Left curve
    path.cubicTo(
        width * 0.15f, height * 0.05f,
        -width * 0.05f, height * 0.45f,
        centerX, height * 0.85f
    )
    
    // Right curve
    path.cubicTo(
        width * 1.05f, height * 0.45f,
        width * 0.85f, height * 0.05f,
        centerX, startY
    )
    
    path.close()
    return path
}

// ----------------------------------------------------------------------
// Screen 1: Beating & Merging Broken Heart
// ----------------------------------------------------------------------
@Composable
fun BeatingBrokenHeart(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "BeatingHeart")
    
    // Beating factor (95% to 105% scale)
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.93f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = EasyInOutInterpolator),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ScaleFactor"
    )

    // Merging animation (starts broken / split, then joins together over 4 seconds)
    val mergeTransition = remember { Animatable(18f) } // 18dp split down to 0dp
    LaunchedEffect(Unit) {
        // Soft delay, then elegantly merge the hearts
        delay(800)
        mergeTransition.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        
        val heartWidth = w * 0.55f
        val heartHeight = h * 0.55f
        val leftX = cx - heartWidth / 2f
        val topY = cy - heartHeight / 2f

        scale(scale, scale, Offset(cx, cy)) {
            // Left Half Path
            val leftHalfPath = Path().apply {
                val startY = heartHeight * 0.35f
                moveTo(heartWidth / 2f, startY)
                cubicTo(
                    heartWidth * 0.15f, startY - heartHeight * 0.3f,
                    -heartWidth * 0.05f, startY + heartHeight * 0.1f,
                    heartWidth / 2f, heartHeight * 0.85f
                )
                close()
            }

            // Right Half Path
            val rightHalfPath = Path().apply {
                val startY = heartHeight * 0.35f
                moveTo(heartWidth / 2f, startY)
                cubicTo(
                    heartWidth * 0.85f, startY - heartHeight * 0.3f,
                    heartWidth * 1.05f, startY + heartHeight * 0.1f,
                    heartWidth / 2f, heartHeight * 0.85f
                )
                close()
            }

            val splitPx = mergeTransition.value.dp.toPx()

            // Draw Left Half with split translation offset left
            withTransform({
                translate(left = -splitPx / 2, top = 0f)
                translate(left = leftX, top = topY)
            }) {
                drawPath(
                    path = leftHalfPath,
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF8595), Color(0xFFFF4963)),
                        center = Offset(heartWidth * 0.3f, heartHeight * 0.3f),
                        radius = heartWidth * 0.5f
                    )
                )
                // Draw crack border if broken
                if (splitPx > 0.5f) {
                    drawPath(
                        path = leftHalfPath,
                        color = Color(0xFF4A2528),
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            // Draw Right Half with split translation offset right
            withTransform({
                translate(left = splitPx / 2, top = 0f)
                translate(left = leftX, top = topY)
            }) {
                drawPath(
                    path = rightHalfPath,
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF9EA9), Color(0xFFFF5A79)),
                        center = Offset(heartWidth * 0.7f, heartHeight * 0.3f),
                        radius = heartWidth * 0.5f
                    )
                )
                // Draw crack border if broken
                if (splitPx > 0.5f) {
                    drawPath(
                        path = rightHalfPath,
                        color = Color(0xFF4A2528),
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
            
            // Sparkle on complete fusion
            if (splitPx < 1f) {
                val sparkleX = cx - heartWidth * 0.15f
                val sparkleY = cy - heartHeight * 0.15f
                drawCircle(
                    color = Color.White,
                    radius = 5.dp.toPx(),
                    center = Offset(sparkleX, sparkleY)
                )
                drawCircle(
                    color = Color(0xFFFFF6D1),
                    radius = 2.dp.toPx(),
                    center = Offset(sparkleX + 3.dp.toPx(), sparkleY - 3.dp.toPx())
                )
            }
        }
    }
}

private val EasyInOutInterpolator = Easing { fraction ->
    val t = fraction * 2.0f
    if (t < 1.0f) 0.5f * t * t * t else 0.5f * ((t - 2.0f) * (t - 2.0f) * (t - 2.0f) + 2.0f)
}


// ----------------------------------------------------------------------
// Screen 2: Shield Protecting Little Flower
// ----------------------------------------------------------------------
@Composable
fun ShieldFlowerDrawing(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "ShieldPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Pulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Draw soft glowing aura in background
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x33FFE2D1), Color(0x00FFF9F8)),
                center = Offset(cx, cy),
                radius = w * 0.45f
            ),
            radius = w * 0.45f * pulseScale,
            center = Offset(cx, cy)
        )

        // 1. Draw the cute plant flower stem (protected behind)
        val stemPath = Path().apply {
            moveTo(cx, cy + 30.dp.toPx())
            quadraticTo(cx - 20.dp.toPx(), cy + 60.dp.toPx(), cx, cy + 90.dp.toPx())
        }
        drawPath(
            path = stemPath,
            color = Color(0xFF81D4A0),
            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
        )

        // Leaves
        drawOval(
            color = Color(0xFF81D4A0),
            topLeft = Offset(cx - 24.dp.toPx(), cy + 60.dp.toPx()),
            size = Size(18.dp.toPx(), 10.dp.toPx())
        )
        drawOval(
            color = Color(0xFF81D4A0),
            topLeft = Offset(cx + 6.dp.toPx(), cy + 70.dp.toPx()),
            size = Size(16.dp.toPx(), 9.dp.toPx())
        )

        // Blossom petals
        val blossomCenter = Offset(cx, cy + 26.dp.toPx())
        val petalRadius = 14.dp.toPx()
        for (i in 0 until 5) {
            val angle = (i * 72) * (Math.PI / 180)
            val px = blossomCenter.x + (petalRadius * Math.cos(angle)).toFloat()
            val py = blossomCenter.y + (petalRadius * Math.sin(angle)).toFloat()
            drawCircle(
                color = Color(0xFFFFADB7),
                radius = 12.dp.toPx(),
                center = Offset(px, py)
            )
        }
        // Core center yellow
        drawCircle(
            color = Color(0xFFFFF2AC),
            radius = 10.dp.toPx(),
            center = blossomCenter
        )

        // 2. Beautiful protective shield hovering over flower
        scale(pulseScale, pulseScale, Offset(cx, cy - 25.dp.toPx())) {
            val shieldCenterY = cy - 25.dp.toPx()
            val shieldWidth = w * 0.45f
            val shieldHeight = h * 0.45f
            
            val shieldPath = Path().apply {
                val sLeft = cx - shieldWidth / 2f
                val sRight = cx + shieldWidth / 2f
                val sTop = shieldCenterY - shieldHeight / 2f
                val sBottom = shieldCenterY + shieldHeight * 0.5f
                
                moveTo(cx, sTop)
                quadraticTo(cx - shieldWidth * 0.25f, sTop - 15.dp.toPx(), sLeft, sTop + shieldHeight * 0.1f)
                quadraticTo(sLeft, sTop + shieldHeight * 0.6f, cx, sBottom)
                quadraticTo(sRight, sTop + shieldHeight * 0.6f, sRight, sTop + shieldHeight * 0.1f)
                quadraticTo(cx + shieldWidth * 0.25f, sTop - 15.dp.toPx(), cx, sTop)
                close()
            }

            // Fill
            drawPath(
                path = shieldPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xE6FFF3EC), Color(0x99FFCCD3)),
                    startY = shieldCenterY - shieldHeight / 2f,
                    endY = shieldCenterY + shieldHeight * 0.5f
                )
            )

            // Outline border
            drawPath(
                path = shieldPath,
                color = Color(0xFFFFB27A),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )

            // Mini protective center heart
            val miniHeartSize = 35.dp.toPx()
            withTransform({
                translate(left = cx - miniHeartSize / 2f, top = shieldCenterY - miniHeartSize / 2f)
            }) {
                val heartPath = createHeartPath(miniHeartSize, miniHeartSize)
                drawPath(
                    path = heartPath,
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF9EA9), Color(0xFFFF6B81)),
                        center = Offset(miniHeartSize/2, miniHeartSize/3),
                        radius = miniHeartSize
                    )
                )
            }
        }
    }
}


// ----------------------------------------------------------------------
// Screen 3: Gently Holding Hands Illustration
// ----------------------------------------------------------------------
@Composable
fun HoldingHandsDrawing(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "HandsAnim")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Wave"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Draw soft background glowing disk
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x7FFAF0EC), Color(0x00FFF9F8)),
                center = Offset(cx, cy),
                radius = w * 0.4f
            ),
            radius = w * 0.4f,
            center = Offset(cx, cy)
        )

        // Dash connection connection line
        drawLine(
            color = Color(0xFFFFADB7),
            strokeWidth = 3.dp.toPx(),
            start = Offset(cx - w * 0.35f, cy + waveOffset),
            end = Offset(cx + w * 0.35f, cy - waveOffset),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 10.dp.toPx()))
        )

        // Precalculate pixel matrices in clean Canvas Density scope
        val lHandX = cx - 110.dp.toPx() + waveOffset
        val rHandX = cx + 20.dp.toPx() - waveOffset
        val handTopPl = cy - 35.dp.toPx()
        val handTopPr = cy - 30.dp.toPx()
        
        val handW = 90.dp.toPx()
        val handH = 50.dp.toPx()
        val cornerRad = 25.dp.toPx()

        // Draw Left paw
        withTransform({
            translate(left = lHandX, top = handTopPl)
        }) {
            drawRoundRect(
                color = Color(0xFFFCE1DE),
                topLeft = Offset(0f, 0f),
                size = Size(handW, handH),
                cornerRadius = CornerRadius(cornerRad, cornerRad)
            )
            // Palm cute pink pads
            drawCircle(color = Color(0xFFFF9EA9), radius = 10.dp.toPx(), center = Offset(handW * 0.7f, handH * 0.5f))
            drawCircle(color = Color(0xFFFF9EA9), radius = 5.dp.toPx(), center = Offset(handW * 0.85f, handH * 0.25f))
            drawCircle(color = Color(0xFFFF9EA9), radius = 5.dp.toPx(), center = Offset(handW * 0.85f, handH * 0.5f))
            drawCircle(color = Color(0xFFFF9EA9), radius = 5.dp.toPx(), center = Offset(handW * 0.85f, handH * 0.75f))
        }

        // Draw Right paw
        withTransform({
            translate(left = rHandX, top = handTopPr)
        }) {
            drawRoundRect(
                color = Color(0xFFFFF3EC),
                topLeft = Offset(0f, 0f),
                size = Size(handW, handH),
                cornerRadius = CornerRadius(cornerRad, cornerRad)
            )
            // Palm cute orange-pink pads
            drawCircle(color = Color(0xFFFFB27A), radius = 10.dp.toPx(), center = Offset(handW * 0.3f, handH * 0.5f))
            drawCircle(color = Color(0xFFFFB27A), radius = 5.dp.toPx(), center = Offset(handW * 0.15f, handH * 0.25f))
            drawCircle(color = Color(0xFFFFB27A), radius = 5.dp.toPx(), center = Offset(handW * 0.15f, handH * 0.5f))
            drawCircle(color = Color(0xFFFFB27A), radius = 5.dp.toPx(), center = Offset(handW * 0.15f, handH * 0.75f))
        }

        // Central connection floating heart
        val pulseScale = 1.0f + 0.15f * sin((System.currentTimeMillis() % 1000) / 1000f * 2.0 * Math.PI).toFloat()
        val loveHeartSize = 40.dp.toPx()
        val heartPivotXPx = cx
        val heartPivotYPx = cy - 35.dp.toPx()
        val heartLeftXPx = cx - loveHeartSize / 2f
        val heartTopYPx = cy - 55.dp.toPx()
        
        withTransform({
            scale(pulseScale, pulseScale, Offset(heartPivotXPx, heartPivotYPx))
            translate(left = heartLeftXPx, top = heartTopYPx)
        }) {
            drawPath(
                path = createHeartPath(loveHeartSize, loveHeartSize),
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFF8595), Color(0xFFFF3E5C)),
                    center = Offset(loveHeartSize/2, loveHeartSize/3),
                    radius = loveHeartSize
                )
            )
        }
    }
}


// ----------------------------------------------------------------------
// Screen 4: Real-time Floating Hearts System
// ----------------------------------------------------------------------
@Stable
class FloatingHeart(
    var x: Float,
    var y: Float,
    var size: Float,
    var speed: Float,
    var sinWidth: Float,
    var sinSpeed: Float,
    var startTime: Long,
    var color: Color
)

@Composable
fun FloatingHeartsLayer(modifier: Modifier = Modifier) {
    var hearts by remember { mutableStateOf(listOf<FloatingHeart>()) }
    
    LaunchedEffect(Unit) {
        val colors = listOf(
            Color(0xFFFFADB7),
            Color(0xFFFF8595),
            Color(0xFFFFB27A),
            Color(0xFFFFD9C5),
            Color(0xFFFFEBEE)
        )
        // Seed initial hearts spread out
        val initialList = List(15) {
            FloatingHeart(
                x = Random.nextFloat(),
                y = Random.nextFloat() * 1.2f,
                size = Random.nextFloat() * 12f + 8f,
                speed = Random.nextFloat() * 0.08f + 0.04f,
                sinWidth = Random.nextFloat() * 25f + 10f,
                sinSpeed = Random.nextFloat() * 0.0015f + 0.0008f,
                startTime = System.currentTimeMillis() - Random.nextLong(10000),
                color = colors.random()
            )
        }
        hearts = initialList

        // Frame loop
        while (true) {
            hearts = hearts.map { heart ->
                var newY = heart.y - heart.speed * 0.015f
                var newX = heart.x
                if (newY < -0.1f) {
                    newY = 1.1f
                    newX = Random.nextFloat()
                }
                heart.y = newY
                heart.x = newX
                heart
            }
            delay(16)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val currTime = System.currentTimeMillis()

        hearts.forEach { heart ->
            val py = heart.y * h
            val timeOffset = currTime - heart.startTime
            val sway = sin(timeOffset * heart.sinSpeed) * heart.sinWidth.dp.toPx()
            val px = (heart.x * w) + sway

            val hSize = heart.size.dp.toPx()
            
            if (px in -hSize..(w + hSize) && py in -hSize..(h + hSize)) {
                withTransform({
                    translate(left = px - hSize / 2f, top = py - hSize / 2f)
                }) {
                    drawPath(
                        path = createHeartPath(hSize, hSize),
                        color = heart.color.copy(alpha = 0.55f)
                    )
                }
            }
        }
    }
}


// ----------------------------------------------------------------------
// Screen 5: Adorable Pleading Emoji Chibi Face
// ----------------------------------------------------------------------
@Composable
fun PleadingEmojiDrawing(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "EmojiBreathing")
    val breatheY by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BreatheY"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f + breatheY.dp.toPx()

        val faceRadius = w * 0.35f

        // 1. Chibi Yellow Peach Face
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF2D1), Color(0xFFFFDAB6)),
                center = Offset(cx, cy - faceRadius * 0.2f),
                radius = faceRadius
            ),
            radius = faceRadius,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color(0xFF4A2528),
            radius = faceRadius,
            center = Offset(cx, cy),
            style = Stroke(width = 3.dp.toPx())
        )

        // 2. Rosy cheeks
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF9EA9).copy(alpha = 0.8f), Color.Transparent),
                center = Offset(cx - faceRadius * 0.55f, cy + faceRadius * 0.15f),
                radius = 24.dp.toPx()
            ),
            radius = 24.dp.toPx(),
            center = Offset(cx - faceRadius * 0.55f, cy + faceRadius * 0.15f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF9EA9).copy(alpha = 0.8f), Color.Transparent),
                center = Offset(cx + faceRadius * 0.55f, cy + faceRadius * 0.15f),
                radius = 24.dp.toPx()
            ),
            radius = 24.dp.toPx(),
            center = Offset(cx + faceRadius * 0.55f, cy + faceRadius * 0.15f)
        )

        // 3. Eyes
        val eyeRadius = faceRadius * 0.35f
        val leftEyeCenter = Offset(cx - faceRadius * 0.42f, cy - faceRadius * 0.05f)
        val rightEyeCenter = Offset(cx + faceRadius * 0.42f, cy - faceRadius * 0.05f)

        fun drawPleadingEye(center: Offset) {
            drawCircle(color = Color(0xFF201213), radius = eyeRadius, center = center)
            drawCircle(color = Color(0xFF4A2528), radius = eyeRadius, center = center, style = Stroke(width = 3.dp.toPx()))
            
            // Bright sparkling reflections
            drawCircle(
                color = Color.White,
                radius = eyeRadius * 0.55f,
                center = Offset(center.x - eyeRadius * 0.25f, center.y - eyeRadius * 0.25f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = eyeRadius * 0.25f,
                center = Offset(center.x + eyeRadius * 0.45f, center.y + eyeRadius * 0.45f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.8f),
                radius = eyeRadius * 0.15f,
                center = Offset(center.x - eyeRadius * 0.45f, center.y + eyeRadius * 0.45f)
            )
        }

        drawPleadingEye(leftEyeCenter)
        drawPleadingEye(rightEyeCenter)

        // 4. Sad Eyebrows
        val browPathL = Path().apply {
            moveTo(leftEyeCenter.x - eyeRadius * 1.1f, leftEyeCenter.y - eyeRadius * 1.3f)
            quadraticTo(
                leftEyeCenter.x - eyeRadius * 0.5f, leftEyeCenter.y - eyeRadius * 1.7f,
                leftEyeCenter.x + eyeRadius * 0.3f, leftEyeCenter.y - eyeRadius * 1.1f
            )
        }
        val browPathR = Path().apply {
            moveTo(rightEyeCenter.x + eyeRadius * 1.1f, rightEyeCenter.y - eyeRadius * 1.3f)
            quadraticTo(
                rightEyeCenter.x + eyeRadius * 0.5f, rightEyeCenter.y - eyeRadius * 1.7f,
                rightEyeCenter.x - eyeRadius * 0.3f, rightEyeCenter.y - eyeRadius * 1.1f
            )
        }
        drawPath(path = browPathL, color = Color(0xFF4A2528), style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round))
        drawPath(path = browPathR, color = Color(0xFF4A2528), style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round))

        // 5. Downward dual curved cat mouth
        val mouthPath = Path().apply {
            val mY = cy + faceRadius * 0.38f
            moveTo(cx - 15.dp.toPx(), mY + 6.dp.toPx())
            quadraticTo(cx - 7.dp.toPx(), mY, cx, mY + 6.dp.toPx())
            quadraticTo(cx + 7.dp.toPx(), mY, cx + 15.dp.toPx(), mY + 6.dp.toPx())
        }
        drawPath(
            path = mouthPath,
            color = Color(0xFF4A2528),
            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}


// ----------------------------------------------------------------------
// Screen 6: Beautiful Falling Confetti Multi-color Particles
// ----------------------------------------------------------------------
@Stable
class ConfettiParticle(
    var x: Float,
    var y: Float,
    var targetX: Float,
    val size: Float,
    val speed: Float,
    val color: Color,
    val rotationSpeed: Float,
    var rotation: Float,
    var windFreq: Float,
    var windAmp: Float
)

@Composable
fun ConfettiRainLayer(modifier: Modifier = Modifier) {
    var particles by remember { mutableStateOf(listOf<ConfettiParticle>()) }

    LaunchedEffect(Unit) {
        val colors = listOf(
            Color(0xFF81D4A0),
            Color(0xFFFF8595),
            Color(0xFFFFADB7),
            Color(0xFFFFD28E),
            Color(0xFF8AD1FF),
            Color(0xFFD6A7FF),
            Color(0xFFFFF7AC)
        )

        val list = List(45) {
            ConfettiParticle(
                x = Random.nextFloat(),
                y = -Random.nextFloat() * 1.0f,
                targetX = Random.nextFloat(),
                size = Random.nextFloat() * 6f + 6f,
                speed = Random.nextFloat() * 0.04f + 0.03f,
                color = colors.random(),
                rotationSpeed = Random.nextFloat() * 6.5f + 1.5f,
                rotation = Random.nextFloat() * 360f,
                windFreq = Random.nextFloat() * 0.003f + 0.001f,
                windAmp = Random.nextFloat() * 18f + 8f
            )
        }
        particles = list

        while (true) {
            val currTime = System.currentTimeMillis()
            particles = particles.map { p ->
                var newY = p.y + p.speed * 0.22f
                var newX = p.x
                
                val sway = sin(currTime * p.windFreq) * (p.windAmp / 1000f)
                newX += sway.toFloat()

                if (newX < -0.1f) newX = 1.1f
                if (newX > 1.1f) newX = -0.1f

                if (newY > 1.1f) {
                    newY = -0.1f
                    newX = Random.nextFloat()
                }

                p.y = newY
                p.x = newX
                p.rotation = (p.rotation + p.rotationSpeed) % 360f
                p
            }
            delay(16)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        particles.forEach { p ->
            val px = p.x * w
            val py = p.y * h
            val pSize = p.size.dp.toPx()

            withTransform({
                translate(left = px, top = py)
                rotate(degrees = p.rotation, pivot = Offset(pSize / 2f, pSize / 2f))
            }) {
                if (p.hashCode() % 2 == 0) {
                    drawRect(
                        color = p.color,
                        topLeft = Offset(0f, 0f),
                        size = Size(pSize, pSize * 0.6f)
                    )
                } else {
                    drawOval(
                        color = p.color,
                        topLeft = Offset(0f, 0f),
                        size = Size(pSize * 0.75f, pSize)
                    )
                }
            }
        }
    }
}
