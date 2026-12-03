package com.zenfish.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.zenfish.app.domain.model.TapMode
import com.zenfish.app.domain.model.WoodenFishSkin
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Immutable active shockwave ring spawned on wooden fish impact.
 */
data class StageRipple(
    val id: Long,
    val createdAtMillis: Long,
    val isCrit: Boolean,
    val originFractionX: Float = 0.5f,
    val originFractionY: Float = 0.48f
)

/**
 * Immutable radial spark burst spawned on wooden fish impact.
 */
data class StageSparkBurst(
    val id: Long,
    val createdAtMillis: Long,
    val isCrit: Boolean
)

/**
 * Visual color specification for rendering a [WoodenFishSkin].
 */
data class WoodenFishSkinPalette(
    val bodyHighlight: Color,
    val bodyMid: Color,
    val bodyShadow: Color,
    val rimColor: Color,
    val cavityColor: Color,
    val cushionMain: Color,
    val cushionAccent: Color,
    val glowPrimary: Color,
    val glowSecondary: Color,
    val malletShaft: Color,
    val malletHead: Color
)

/** Resolves the curated visual palette for [skin]. */
fun resolveSkinPalette(skin: WoodenFishSkin): WoodenFishSkinPalette {
    return when (skin) {
        WoodenFishSkin.SANDALWOOD -> WoodenFishSkinPalette(
            bodyHighlight = Color(0xFFD9823B),
            bodyMid = Color(0xFF9C4A1A),
            bodyShadow = Color(0xFF4A1D08),
            rimColor = Color(0xFFF59E0B),
            cavityColor = Color(0xFF230C03),
            cushionMain = Color(0xFF991B1B),
            cushionAccent = Color(0xFFF59E0B),
            glowPrimary = Color(0xFFF59E0B),
            glowSecondary = Color(0xFFFDE68A),
            malletShaft = Color(0xFF78350F),
            malletHead = Color(0xFFD97706)
        )
        WoodenFishSkin.CYBER_NEON -> WoodenFishSkinPalette(
            bodyHighlight = Color(0xFF28385E),
            bodyMid = Color(0xFF131B31),
            bodyShadow = Color(0xFF070A14),
            rimColor = Color(0xFF22D3EE),
            cavityColor = Color(0xFF03050A),
            cushionMain = Color(0xFF1E1B4B),
            cushionAccent = Color(0xFFE879F9),
            glowPrimary = Color(0xFF22D3EE),
            glowSecondary = Color(0xFFE879F9),
            malletShaft = Color(0xFF334155),
            malletHead = Color(0xFF22D3EE)
        )
        WoodenFishSkin.JADE_LOTUS -> WoodenFishSkinPalette(
            bodyHighlight = Color(0xFF6EE7B7),
            bodyMid = Color(0xFF0D9488),
            bodyShadow = Color(0xFF064E3B),
            rimColor = Color(0xFFA7F3D0),
            cavityColor = Color(0xFF022C22),
            cushionMain = Color(0xFF134E4A),
            cushionAccent = Color(0xFF5EEAD4),
            glowPrimary = Color(0xFF2DD4BF),
            glowSecondary = Color(0xFFD1FAE5),
            malletShaft = Color(0xFF0F766E),
            malletHead = Color(0xFF99F6E4)
        )
        WoodenFishSkin.IMPERIAL_GOLD -> WoodenFishSkinPalette(
            bodyHighlight = Color(0xFFFDE047),
            bodyMid = Color(0xFFD97706),
            bodyShadow = Color(0xFF78350F),
            rimColor = Color(0xFFFEF08A),
            cavityColor = Color(0xFF3B1304),
            cushionMain = Color(0xFF7F1D1D),
            cushionAccent = Color(0xFFFACC15),
            glowPrimary = Color(0xFFFACC15),
            glowSecondary = Color(0xFFFB7185),
            malletShaft = Color(0xFF991B1B),
            malletHead = Color(0xFFFDE047)
        )
        WoodenFishSkin.NEBULA_COSMIC -> WoodenFishSkinPalette(
            bodyHighlight = Color(0xFFA78BFA),
            bodyMid = Color(0xFF4C1D95),
            bodyShadow = Color(0xFF1E103D),
            rimColor = Color(0xFFF472B6),
            cavityColor = Color(0xFF0E0521),
            cushionMain = Color(0xFF31105E),
            cushionAccent = Color(0xFF38BDF8),
            glowPrimary = Color(0xFFC084FC),
            glowSecondary = Color(0xFF38BDF8),
            malletShaft = Color(0xFF4338CA),
            malletHead = Color(0xFFF472B6)
        )
        WoodenFishSkin.PIXEL_RETRO -> WoodenFishSkinPalette(
            bodyHighlight = Color(0xFFFB923C),
            bodyMid = Color(0xFFEA580C),
            bodyShadow = Color(0xFF9A3412),
            rimColor = Color(0xFFFACC15),
            cavityColor = Color(0xFF291408),
            cushionMain = Color(0xFF1D4ED8),
            cushionAccent = Color(0xFF4ADE80),
            glowPrimary = Color(0xFF4ADE80),
            glowSecondary = Color(0xFFFACC15),
            malletShaft = Color(0xFF713F12),
            malletHead = Color(0xFFFACC15)
        )
    }
}

/**
 * Compact preview canvas rendering a miniature wooden fish for the skin workshop.
 */
@Composable
fun WoodenFishCanvasPreview(
    skin: WoodenFishSkin,
    modifier: Modifier = Modifier
) {
    val palette = resolveSkinPalette(skin)
    Canvas(modifier = modifier) {
        val diameter = min(size.width, size.height)
        val center = Offset(size.width / 2f, size.height * 0.52f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.glowPrimary.copy(alpha = 0.28f), Color.Transparent),
                center = center,
                radius = diameter * 0.56f
            ),
            radius = diameter * 0.56f,
            center = center
        )
        drawLotusCushion(
            center = Offset(center.x, center.y + diameter * 0.26f),
            cushionWidth = diameter * 0.66f,
            cushionHeight = diameter * 0.16f,
            palette = palette
        )
        if (skin == WoodenFishSkin.PIXEL_RETRO) {
            drawPixelFish(center = center, width = diameter * 0.68f, palette = palette)
        } else {
            drawSculptedFish(
                center = center,
                fishWidth = diameter * 0.72f,
                fishHeight = diameter * 0.56f,
                skin = skin,
                palette = palette
            )
        }
    }
}

/**
 * Interactive sanctuary stage rendering the animated wooden fish, cushion, mallet,
 * mode rings, shockwaves, and spark bursts with zero-latency pointer-down triggers.
 */
@Composable
fun WoodenFishStageCanvas(
    skin: WoodenFishSkin,
    tapMode: TapMode,
    squashProgress: Float,
    malletStrikeProgress: Float,
    auraPhaseDegrees: Float,
    breathCycleProgress: Float,
    feverIntensity: Float,
    isGoldenBlessingActive: Boolean,
    goalProgress: Int,
    goalTarget: Int,
    ripples: List<StageRipple>,
    sparks: List<StageSparkBurst>,
    frameClockMillis: Long,
    isReducedMotion: Boolean,
    onStrike: (Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = resolveSkinPalette(skin)

    Box(
        modifier = modifier
            .semantics(mergeDescendants = true) {
                contentDescription = "敲击木鱼"
                role = Role.Button
                onClick(label = "敲击木鱼") {
                    onStrike(Offset(0.5f, 0.5f))
                    true
                }
            }
            .pointerInput(onStrike) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val normX = (down.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val normY = (down.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onStrike(Offset(normX, normY))
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = min(size.width, size.height)
            val stageCenter = Offset(size.width * 0.48f, size.height * 0.54f)
            val fishWidth = minDim * 0.54f
            val fishHeight = minDim * 0.42f

            drawStageAura(
                center = stageCenter,
                radius = minDim * 0.48f,
                palette = palette,
                feverIntensity = feverIntensity,
                isGoldenBlessing = isGoldenBlessingActive,
                rotationDegrees = if (isReducedMotion) 0f else auraPhaseDegrees
            )

            when (tapMode) {
                TapMode.GOAL_108 -> drawRosaryRing(
                    center = stageCenter,
                    radius = minDim * 0.41f,
                    progress = goalProgress,
                    target = goalTarget,
                    palette = palette
                )
                TapMode.BREATH_RHYTHM -> drawBreathGuideRing(
                    center = stageCenter,
                    maxRadius = minDim * 0.44f,
                    breathProgress = breathCycleProgress,
                    palette = palette
                )
                else -> Unit
            }

            drawImpactRipples(
                ripples = ripples,
                nowMillis = frameClockMillis,
                canvasSize = size,
                palette = palette,
                isReducedMotion = isReducedMotion
            )

            drawLotusCushion(
                center = Offset(stageCenter.x, stageCenter.y + fishHeight * 0.58f),
                cushionWidth = fishWidth * 1.06f,
                cushionHeight = fishHeight * 0.28f,
                palette = palette
            )

            val scaleX = 1f + squashProgress * 0.085f
            val scaleY = 1f - squashProgress * 0.095f
            val pivot = Offset(stageCenter.x, stageCenter.y + fishHeight * 0.35f)

            scale(scaleX = scaleX, scaleY = scaleY, pivot = pivot) {
                if (skin == WoodenFishSkin.PIXEL_RETRO) {
                    drawPixelFish(center = stageCenter, width = fishWidth, palette = palette)
                } else {
                    drawSculptedFish(
                        center = stageCenter,
                        fishWidth = fishWidth,
                        fishHeight = fishHeight,
                        skin = skin,
                        palette = palette
                    )
                }
            }

            drawSparkBursts(
                sparks = sparks,
                nowMillis = frameClockMillis,
                impactCenter = Offset(stageCenter.x, stageCenter.y - fishHeight * 0.25f),
                maxRadius = minDim * 0.36f,
                palette = palette,
                isReducedMotion = isReducedMotion
            )

            drawMallet(
                fishCenter = stageCenter,
                fishWidth = fishWidth,
                fishHeight = fishHeight,
                strikeProgress = malletStrikeProgress,
                palette = palette
            )
        }
    }
}

private fun DrawScope.drawStageAura(
    center: Offset,
    radius: Float,
    palette: WoodenFishSkinPalette,
    feverIntensity: Float,
    isGoldenBlessing: Boolean,
    rotationDegrees: Float
) {
    val activeGlow = if (isGoldenBlessing) Color(0xFFFBBF24) else palette.glowPrimary
    val boostAlpha = (0.18f + feverIntensity * 0.26f + if (isGoldenBlessing) 0.16f else 0f)
        .coerceIn(0.15f, 0.58f)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                activeGlow.copy(alpha = boostAlpha),
                palette.glowSecondary.copy(alpha = boostAlpha * 0.45f),
                Color.Transparent
            ),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )

    rotate(degrees = rotationDegrees, pivot = center) {
        val ringRadius = radius * 0.78f
        drawCircle(
            color = activeGlow.copy(alpha = 0.20f + feverIntensity * 0.25f),
            radius = ringRadius,
            center = center,
            style = Stroke(width = 2.2f)
        )
        val dotCount = 12
        for (idx in 0 until dotCount) {
            val angle = (2.0 * PI * idx) / dotCount
            val dotPos = Offset(
                x = center.x + (cos(angle) * ringRadius).toFloat(),
                y = center.y + (sin(angle) * ringRadius).toFloat()
            )
            drawCircle(
                color = palette.glowSecondary.copy(alpha = 0.45f),
                radius = if (idx % 3 == 0) 4.5f else 2.5f,
                center = dotPos
            )
        }
    }
}

private fun DrawScope.drawRosaryRing(
    center: Offset,
    radius: Float,
    progress: Int,
    target: Int,
    palette: WoodenFishSkinPalette
) {
    val visibleBeads = target.coerceIn(9, 36)
    val litCount = if (target <= 0) 0 else ((progress.toFloat() / target) * visibleBeads).toInt()
    for (beadIndex in 0 until visibleBeads) {
        val angle = -PI / 2.0 + (2.0 * PI * beadIndex) / visibleBeads
        val beadPos = Offset(
            x = center.x + (cos(angle) * radius).toFloat(),
            y = center.y + (sin(angle) * radius).toFloat()
        )
        val isLit = beadIndex < litCount
        drawCircle(
            color = if (isLit) palette.glowPrimary else palette.rimColor.copy(alpha = 0.22f),
            radius = if (isLit) 7f else 4.5f,
            center = beadPos
        )
    }
}

private fun DrawScope.drawBreathGuideRing(
    center: Offset,
    maxRadius: Float,
    breathProgress: Float,
    palette: WoodenFishSkinPalette
) {
    val sweetSpotRadius = maxRadius * 0.66f
    drawCircle(
        color = palette.glowSecondary.copy(alpha = 0.35f),
        radius = sweetSpotRadius,
        center = center,
        style = Stroke(width = 3f)
    )
    val pulseRadius = maxRadius * (0.48f + 0.42f * breathProgress)
    val isAligned = kotlin.math.abs(pulseRadius - sweetSpotRadius) <= maxRadius * 0.075f
    drawCircle(
        color = if (isAligned) Color(0xFF34D399) else palette.glowPrimary.copy(alpha = 0.72f),
        radius = pulseRadius,
        center = center,
        style = Stroke(width = if (isAligned) 7f else 4.5f)
    )
}

private fun DrawScope.drawLotusCushion(
    center: Offset,
    cushionWidth: Float,
    cushionHeight: Float,
    palette: WoodenFishSkinPalette
) {
    val left = center.x - cushionWidth / 2f
    val top = center.y - cushionHeight / 2f

    drawOval(
        color = Color.Black.copy(alpha = 0.26f),
        topLeft = Offset(left + cushionWidth * 0.06f, top + cushionHeight * 0.35f),
        size = Size(cushionWidth * 0.88f, cushionHeight * 0.9f)
    )

    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(palette.cushionMain, palette.bodyShadow),
            startY = top,
            endY = top + cushionHeight
        ),
        topLeft = Offset(left, top),
        size = Size(cushionWidth, cushionHeight),
        cornerRadius = CornerRadius(cushionHeight * 0.5f, cushionHeight * 0.5f)
    )

    drawRoundRect(
        color = palette.cushionAccent.copy(alpha = 0.65f),
        topLeft = Offset(left + 4f, top + 3f),
        size = Size(cushionWidth - 8f, cushionHeight - 6f),
        cornerRadius = CornerRadius(cushionHeight * 0.48f, cushionHeight * 0.48f),
        style = Stroke(width = 2.4f)
    )
}

private fun DrawScope.drawSculptedFish(
    center: Offset,
    fishWidth: Float,
    fishHeight: Float,
    skin: WoodenFishSkin,
    palette: WoodenFishSkinPalette
) {
    val left = center.x - fishWidth * 0.5f
    val top = center.y - fishHeight * 0.5f
    val right = left + fishWidth
    val bottom = top + fishHeight

    val bodyPath = Path().apply {
        moveTo(left + fishWidth * 0.08f, center.y + fishHeight * 0.02f)
        cubicTo(
            left + fishWidth * 0.06f, top + fishHeight * 0.14f,
            left + fishWidth * 0.28f, top,
            center.x + fishWidth * 0.04f, top + fishHeight * 0.02f
        )
        cubicTo(
            left + fishWidth * 0.80f, top + fishHeight * 0.04f,
            right, center.y - fishHeight * 0.16f,
            right - fishWidth * 0.03f, center.y + fishHeight * 0.16f
        )
        cubicTo(
            right - fishWidth * 0.08f, bottom - fishHeight * 0.04f,
            left + fishWidth * 0.30f, bottom,
            left + fishWidth * 0.10f, center.y + fishHeight * 0.32f
        )
        cubicTo(
            left + fishWidth * 0.07f, center.y + fishHeight * 0.20f,
            left + fishWidth * 0.07f, center.y + fishHeight * 0.10f,
            left + fishWidth * 0.08f, center.y + fishHeight * 0.02f
        )
        close()
    }

    drawPath(
        path = bodyPath,
        brush = Brush.radialGradient(
            colors = listOf(palette.bodyHighlight, palette.bodyMid, palette.bodyShadow),
            center = Offset(center.x - fishWidth * 0.08f, top + fishHeight * 0.28f),
            radius = fishWidth * 0.72f
        )
    )

    drawSkinPattern(
        left = left,
        top = top,
        fishWidth = fishWidth,
        fishHeight = fishHeight,
        skin = skin,
        palette = palette
    )

    drawPath(
        path = bodyPath,
        color = palette.rimColor.copy(alpha = 0.75f),
        style = Stroke(width = 3.2f)
    )

    drawSoundCavityAndEye(
        left = left,
        top = top,
        center = center,
        fishWidth = fishWidth,
        fishHeight = fishHeight,
        palette = palette
    )
}

private fun DrawScope.drawSoundCavityAndEye(
    left: Float,
    top: Float,
    center: Offset,
    fishWidth: Float,
    fishHeight: Float,
    palette: WoodenFishSkinPalette
) {
    val slitPath = Path().apply {
        moveTo(left + fishWidth * 0.14f, center.y + fishHeight * 0.12f)
        quadraticTo(
            center.x - fishWidth * 0.04f, center.y + fishHeight * 0.27f,
            center.x + fishWidth * 0.17f, center.y + fishHeight * 0.13f
        )
    }
    drawPath(
        path = slitPath,
        color = palette.cavityColor,
        style = Stroke(width = fishHeight * 0.095f, cap = StrokeCap.Round)
    )
    drawCircle(
        color = palette.cavityColor,
        radius = fishHeight * 0.09f,
        center = Offset(center.x + fishWidth * 0.18f, center.y + fishHeight * 0.11f)
    )

    val eyeCenter = Offset(left + fishWidth * 0.30f, top + fishHeight * 0.36f)
    drawCircle(
        color = palette.rimColor.copy(alpha = 0.85f),
        radius = fishHeight * 0.085f,
        center = eyeCenter,
        style = Stroke(width = 3f)
    )
    drawCircle(
        color = palette.cavityColor,
        radius = fishHeight * 0.036f,
        center = eyeCenter
    )
}

private fun DrawScope.drawSkinPattern(
    left: Float,
    top: Float,
    fishWidth: Float,
    fishHeight: Float,
    skin: WoodenFishSkin,
    palette: WoodenFishSkinPalette
) {
    when (skin) {
        WoodenFishSkin.SANDALWOOD, WoodenFishSkin.IMPERIAL_GOLD -> {
            for (ring in 0..2) {
                val inset = 0.16f + ring * 0.08f
                drawArc(
                    color = palette.rimColor.copy(alpha = 0.22f),
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(left + fishWidth * inset, top + fishHeight * inset),
                    size = Size(fishWidth * (1f - inset * 2f), fishHeight * 0.55f),
                    style = Stroke(width = 2.2f)
                )
            }
        }
        WoodenFishSkin.CYBER_NEON -> {
            val circuitColor = palette.glowPrimary.copy(alpha = 0.65f)
            val y1 = top + fishHeight * 0.35f
            val y2 = top + fishHeight * 0.55f
            drawLine(
                color = circuitColor,
                start = Offset(left + fishWidth * 0.45f, y1),
                end = Offset(left + fishWidth * 0.78f, y1),
                strokeWidth = 2.5f
            )
            drawLine(
                color = palette.glowSecondary.copy(alpha = 0.65f),
                start = Offset(left + fishWidth * 0.50f, y2),
                end = Offset(left + fishWidth * 0.82f, y2),
                strokeWidth = 2.5f
            )
            drawCircle(color = circuitColor, radius = 4.5f, center = Offset(left + fishWidth * 0.78f, y1))
            drawCircle(
                color = palette.glowSecondary,
                radius = 4.5f,
                center = Offset(left + fishWidth * 0.82f, y2)
            )
        }
        WoodenFishSkin.JADE_LOTUS -> {
            drawOval(
                color = Color.White.copy(alpha = 0.18f),
                topLeft = Offset(left + fishWidth * 0.26f, top + fishHeight * 0.12f),
                size = Size(fishWidth * 0.42f, fishHeight * 0.18f)
            )
        }
        WoodenFishSkin.NEBULA_COSMIC -> {
            val starOffsets = listOf(
                0.48f to 0.24f,
                0.66f to 0.34f,
                0.58f to 0.58f,
                0.76f to 0.48f
            )
            starOffsets.forEach { (fx, fy) ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.78f),
                    radius = 3.2f,
                    center = Offset(left + fishWidth * fx, top + fishHeight * fy)
                )
            }
        }
        WoodenFishSkin.PIXEL_RETRO -> Unit
    }
}

private fun DrawScope.drawPixelFish(
    center: Offset,
    width: Float,
    palette: WoodenFishSkinPalette
) {
    val gridCols = 10
    val cell = width / gridCols
    val startX = center.x - width * 0.5f
    val startY = center.y - cell * 3.5f

    val rows = listOf(
        "..XXXXXX..",
        ".XXXXXXXX.",
        "XXOXXXXXXX",
        "XXXX....XX",
        "XXXXXXXXXX",
        ".XXXXXXXX.",
        "..XXXXXX.."
    )

    rows.forEachIndexed { rowIdx, pattern ->
        pattern.forEachIndexed { colIdx, token ->
            if (token != '.') {
                val color = when {
                    token == 'O' -> palette.rimColor
                    rowIdx <= 1 -> palette.bodyHighlight
                    rowIdx >= 5 -> palette.bodyShadow
                    else -> palette.bodyMid
                }
                drawRect(
                    color = color,
                    topLeft = Offset(startX + colIdx * cell, startY + rowIdx * cell),
                    size = Size(cell * 0.94f, cell * 0.94f)
                )
            }
        }
    }
}

private fun DrawScope.drawMallet(
    fishCenter: Offset,
    fishWidth: Float,
    fishHeight: Float,
    strikeProgress: Float,
    palette: WoodenFishSkinPalette
) {
    val pivot = Offset(
        x = fishCenter.x + fishWidth * 0.62f,
        y = fishCenter.y - fishHeight * 0.58f
    )
    val restAngle = 24f
    val strikeAngle = -8f
    val currentAngle = restAngle + (strikeAngle - restAngle) * strikeProgress

    rotate(degrees = currentAngle, pivot = pivot) {
        val shaftEnd = Offset(pivot.x - fishWidth * 0.46f, pivot.y + fishHeight * 0.14f)
        drawLine(
            color = palette.malletShaft,
            start = pivot,
            end = shaftEnd,
            strokeWidth = 14f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = palette.malletShaft,
            radius = fishHeight * 0.045f,
            center = pivot
        )
        drawCircle(
            color = palette.malletHead,
            radius = fishHeight * 0.11f,
            center = shaftEnd
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.28f),
            radius = fishHeight * 0.045f,
            center = Offset(shaftEnd.x - 4f, shaftEnd.y - 4f)
        )
    }
}

private fun DrawScope.drawImpactRipples(
    ripples: List<StageRipple>,
    nowMillis: Long,
    canvasSize: Size,
    palette: WoodenFishSkinPalette,
    isReducedMotion: Boolean
) {
    if (isReducedMotion) return
    val durationMs = 680f
    val maxRadius = min(canvasSize.width, canvasSize.height) * 0.44f
    ripples.forEach { ripple ->
        val elapsed = (nowMillis - ripple.createdAtMillis).coerceAtLeast(0L)
        val fraction = (elapsed / durationMs).coerceIn(0f, 1f)
        if (fraction < 1f) {
            val alpha = (1f - fraction) * if (ripple.isCrit) 0.85f else 0.55f
            val center = Offset(
                x = canvasSize.width * ripple.originFractionX,
                y = canvasSize.height * ripple.originFractionY
            )
            drawCircle(
                color = (if (ripple.isCrit) Color(0xFFFBBF24) else palette.glowPrimary)
                    .copy(alpha = alpha),
                radius = maxRadius * (0.28f + fraction * 0.72f),
                center = center,
                style = Stroke(width = if (ripple.isCrit) 5.5f else 3.2f)
            )
        }
    }
}

private fun DrawScope.drawSparkBursts(
    sparks: List<StageSparkBurst>,
    nowMillis: Long,
    impactCenter: Offset,
    maxRadius: Float,
    palette: WoodenFishSkinPalette,
    isReducedMotion: Boolean
) {
    if (isReducedMotion) return
    val durationMs = 540f
    sparks.forEach { burst ->
        val elapsed = (nowMillis - burst.createdAtMillis).coerceAtLeast(0L)
        val fraction = (elapsed / durationMs).coerceIn(0f, 1f)
        if (fraction < 1f) {
            val count = if (burst.isCrit) 12 else 6
            val alpha = (1f - fraction)
            val color = if (burst.isCrit) Color(0xFFFDE047) else palette.glowSecondary
            for (idx in 0 until count) {
                val angle = -PI * 0.9 + (PI * 0.8 * idx) / (count - 1).coerceAtLeast(1)
                val dist = maxRadius * (0.2f + fraction * 0.8f)
                val pos = Offset(
                    x = impactCenter.x + (cos(angle) * dist).toFloat(),
                    y = impactCenter.y + (sin(angle) * dist).toFloat()
                )
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = (1f - fraction * 0.5f) * if (burst.isCrit) 6f else 4f,
                    center = pos
                )
            }
        }
    }
}
