package com.blooming298k.tradio.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.blooming298k.tradio.data.Station
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private const val DIGIT_EM = 0.80f
private const val DOT_EM = 0.10f

/** 每个字符的字面相对 advance 的左侧留白（Digital Numbers 实测）。 */
private val INK_LEFT = mapOf(
    '0' to 0.14f, '1' to 0.54f, '2' to 0.14f, '3' to 0.17f, '4' to 0.14f,
    '5' to 0.14f, '6' to 0.14f, '7' to 0.17f, '8' to 0.14f, '9' to 0.14f, '.' to 0f,
)

/** 字面右缘（相对 advance）：'1' 的墨迹只到 0.72em，其余数字≈0.66em。 */
private val INK_RIGHT = mapOf(
    '0' to 0.66f, '1' to 0.72f, '2' to 0.66f, '3' to 0.66f, '4' to 0.66f,
    '5' to 0.66f, '6' to 0.66f, '7' to 0.66f, '8' to 0.66f, '9' to 0.66f, '.' to 0.10f,
)

/**
 * 调谐屏是「物理显示屏」：它的字号由屏幕像素算出（LED 数码管 + 刻度），
 * 不能跟随系统字号缩放，否则数字会溢出玻璃。这里把 LocalDensity 的
 * fontScale 固定为 1，正文文本（列表 / 面板 / 标题）仍跟随系统字体设置。
 */
@Composable
fun TunerScreen(
    stationName: String,
    frequency: Double,
    buffering: Boolean,
    modifier: Modifier = Modifier,
) {
    val base = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(base.density, fontScale = 1f),
    ) {
        TunerScreenContent(stationName, frequency, buffering, modifier)
    }
}

@Composable
private fun TunerScreenContent(
    stationName: String,
    frequency: Double,
    buffering: Boolean,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val w = with(density) { maxWidth.toPx() }
        val h = with(density) { maxHeight.toPx() }
        val scale = w / 329.5f
        // 演示稿以 329.5dp 宽为基准：k = 1 个"演示 dp"对应的物理像素
        val k = maxWidth.value / 329.5f * density.density
        val text = Station.formatFrequency(frequency)

        /* 切台时红线平移动画，与 demo 的 .needle { transition: left .58s cubic-bezier(.22,.8,.24,1) } 一致 */
        val needleT by animateFloatAsState(
            targetValue = ((frequency - Station.MIN_FREQ) / (Station.MAX_FREQ - Station.MIN_FREQ))
                .toFloat().coerceIn(0f, 1f),
            animationSpec = tween(durationMillis = 580, easing = CubicBezierEasing(0.22f, 0.8f, 0.24f, 1f)),
            label = "needle",
        )

        val measurer = rememberTextMeasurer(cacheSize = 24)
        /* FM 徽标：按用户要求放大一档（8 → 10.5 演示 px），并让牌子顶边与数字墨迹顶对齐 */
        val railW = 33f * scale
        val railH = 24f * scale
        /* FM 牌右缘 → 数字墨迹左缘的缝：字号确定后按 .10em 留间隙（m14093） */

        /* 与网页 demo 相同口径：按最宽读数（101.7 = 4 位数字 + 小数点）定字号，
           98.6 与 101.7 用同一个字号；字号同时受屏幕高度 0.62 倍限制。 */
        val room = w - railW - 30f * scale
        val fontSizePx = max(
            40f * scale,
            min(
                min(h * 0.62f, room / (4f * DIGIT_EM + DOT_EM)),
                120f * scale,
            ),
        )
        val fontSize = fontSizePx / density.density
        val gapPx = 0.10f * fontSizePx

        val digitStyle = remember(fontSize) {
            TextStyle(
                fontFamily = DigitalNumbers,
                fontSize = with(density) { fontSizePx.toSp() },
                color = Palette.LedInk,
            )
        }
        /* demo 的 .freq-char 是固定宽度字格（数字 .8em、小数点 .1em），
           所以这里逐字测量、按字格排版，不能直接用整串的自然 advance。 */
        val charLayouts: List<TextLayoutResult> = remember(text, fontSize) {
            text.map { measurer.measure(AnnotatedString(it.toString()), digitStyle) }
        }
        /* 1.0.5：FM 两字改用 Terrarum Sans Bitmap（位图字体，免费商用） */
        val fmStyle = remember(scale) {
            TextStyle(
                fontFamily = TerrarumBitmap,
                fontSize = with(density) { (15f * k).toSp() }, /* 1.0.6（m14364）：FM 字样调大一档 */
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.sp,
                color = Color(0xFFF6F2E7),
            )
        }
        val fmLayout = remember(fmStyle) {
            measurer.measure(AnnotatedString("FM"), fmStyle)
        }
        val nameSizePx = 22.0f * k
        val stationStyle = remember(scale) {
            TextStyle(
                fontFamily = TerrarumBitmap,
                fontSize = with(density) { nameSizePx.toSp() },
                letterSpacing = 0.10.em,
                fontWeight = FontWeight.Normal,
                color = Palette.Ink.copy(alpha = 0.72f),
            )
        }
        /* 台名画在 Canvas 里（而不是压在 Canvas 上的 Text），红线才能盖在文字之上 */
        val stationLayout = remember(stationName, stationStyle) {
            measurer.measure(
                text = AnnotatedString(stationName),
                style = stationStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                constraints = Constraints(maxWidth = (w - 28f * scale).toInt().coerceAtLeast(1)),
            )
        }
        /* 数字墨迹垂直居中于「电台名墨迹底」与「刻度尺顶」之间：
           这样上方（名↔数字）与下方（数字↔刻度）的留白完全相等。 */
        /* Digital Numbers 的字形墨迹并不贴着行框：实测墨迹顶在行框顶下方 0.17em，
           墨迹高 1.02em（行框高 1.295em）。定位必须按墨迹、不能按行框，否则
           上方留白会比下方多出 0.17em，正是用户看到"数字偏下"的原因。 */
        val glyphTopOffset = 0.17f * fontSizePx
        val inkH = fontSizePx * 1.02f
        /* Terrarum Sans Bitmap 实测：ascent .80em / descent .20em，CJK 墨迹底在
           baseline 下方 0.05em。Compose 给的单行包围盒几乎贴着 glyph 框
           （实测只比墨迹底高 ~0.04em），故只补一点安全量。 */
        val nameInkBottom = h * 0.083f + inkBottom(stationLayout) - 0.15f * nameSizePx
        val tickTop = h - 8f * scale - 9f * scale
        val visualTop = max(
            nameInkBottom + 6f * scale,
            nameInkBottom + (tickTop - nameInkBottom - inkH) / 2f,
        )
        val inkTop = visualTop - glyphTopOffset

        val spin = if (buffering) {
            val s by rememberInfiniteTransition(label = "tuner-spin").animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
                label = "spin",
            )
            s
        } else 0f

        Box(
            Modifier
                .fillMaxSize()
                .clip(SquircleShape((15f * k / density.density).dp))
                .background(
                    /* demo: linear-gradient(180deg,#e3dcc7 0%,#dbd3bd 43%,#d1c8b2 78%,#cbc1ab 100%) */
                    Brush.verticalGradient(
                        0f to Color(0xFFEDE6D1),
                        0.43f to Color(0xFFDFD8C3),
                        0.78f to Color(0xFFD3C9B2),
                        1f to Color(0xFFC3B9A1),
                    )
                )
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawPaperBase(scale)
                drawScale(w, scale)
                drawFrequency(charLayouts, text, w, scale, railW, railH, gapPx, fmLayout, inkTop, fontSizePx)
                /* 台名先画，红线后画 → 指针压在文字上（用户要求台名衬在红线底下） */
                drawText(
                    textLayoutResult = stationLayout,
                    topLeft = Offset((w - stationLayout.size.width) / 2f, h * 0.083f),
                )
                drawNeedle(needleT, w, h, scale)
                drawScreenShade(w, h, scale)
                if (buffering) drawSpinner(w, h, scale, spin)
            }

        }
    }
}

/* ---------- 纸面：底色之上的两团柔光 + 纸纹 ---------- */

private var noiseTileBrush: Brush? = null

/** 96×96 的细噪点 tile（近白灰），用 Multiply 叠在纸面上做纸纹。 */
private fun noiseBrush(): Brush {
    noiseTileBrush?.let { return it }
    val n = 96
    val px = IntArray(n * n)
    val rnd = java.util.Random(20261109L)
    for (i in px.indices) {
        // demo 的纸纹是 multiply 叠加，只会压暗纸面，几乎没有提亮的白点
        val dark = rnd.nextFloat() < 0.72f
        val a = (rnd.nextFloat() * (if (dark) 44f else 12f)).toInt()
        val c = if (dark) 0x4A4326 else 0xFFFFFF
        px[i] = (a shl 24) or c
    }
    val bmp = android.graphics.Bitmap.createBitmap(n, n, android.graphics.Bitmap.Config.ARGB_8888)
    bmp.setPixels(px, 0, n, 0, 0, n, n)
    val brush = ShaderBrush(ImageShader(bmp.asImageBitmap(), TileMode.Repeated, TileMode.Repeated))
    noiseTileBrush = brush
    return brush
}

private fun DrawScope.drawPaperBase(scale: Float) {
    /* demo: radial-gradient(ellipse 120% 80% at 18% 8%, rgba(255,255,255,.22), transparent 48%) */
    drawRect(
        Brush.radialGradient(
            listOf(Color(0x2BFFFFFF), Color(0x00FFFFFF)),
            center = Offset(size.width * 0.18f, size.height * 0.08f),
            radius = size.width * 0.56f,
        )
    )
    /* demo: radial-gradient(ellipse 90% 100% at 80% 95%, rgba(104,84,45,.14), transparent 58%) */
    drawRect(
        Brush.radialGradient(
            listOf(Color(0x2468542D), Color(0x0068542D)),
            center = Offset(size.width * 0.80f, size.height * 0.95f),
            radius = size.width * 0.55f,
        )
    )
    /* demo: repeating-linear-gradient(0deg, rgba(105,87,57,.025) 0 1px, transparent 1px 3px) */
    var y = 0f
    val step = 3f * scale
    while (y < size.height) {
        drawRect(Color(0x07695739), Offset(0f, y), Size(size.width, 1f))
        y += step
    }
    /* demo: var(--noise) 82×82, opacity .55, mix-blend-mode: multiply */
    drawRect(brush = noiseBrush())
}

private fun DrawScope.drawFrequency(
    charLayouts: List<TextLayoutResult>,
    text: String,
    w: Float,
    scale: Float,
    railW: Float,
    railH: Float,
    gapPx: Float,
    fmLayout: TextLayoutResult,
    inkTopTarget: Float,
    fontSizePx: Float,
) {
    /* demo 的 .freq-char 是固定宽度字格：数字 .8em、小数点 .1em。
       DigitNumbers 的自然 advance 略宽（实测整串宽 3.7%），按字格排版才能对齐。 */
    val cellW = 0.80f * fontSizePx
    val dotW = 0.10f * fontSizePx
    val cells = FloatArray(charLayouts.size)
    var cursor = 0f
    for (i in charLayouts.indices) {
        cells[i] = cursor
        cursor += if (text[i] == '.') dotW else cellW
    }
    /* 1.0.5：墨迹左右缘改用实测字面表（getBoundingBox 对 '1' 不收紧，
       会让 1XX.X 时 FM 牌与数字之间多出≈0.4em 的缝）。 */
    var inkL = Float.MAX_VALUE
    var inkR = -Float.MAX_VALUE
    var inkT = Float.MAX_VALUE
    for (i in charLayouts.indices) {
        val leftEm = INK_LEFT[text[i]] ?: 0.14f
        val rightEm = INK_RIGHT[text[i]] ?: 0.66f
        inkL = min(inkL, cells[i] + leftEm * fontSizePx)
        inkR = max(inkR, cells[i] + rightEm * fontSizePx)
        inkT = min(inkT, inkTop(charLayouts[i]))
    }
    val inkWidth = inkR - inkL
    val groupW = railW + gapPx + inkWidth
    val startX = (w - groupW) / 2f
    val inkX = startX + railW + gapPx
    val drawY = inkTopTarget - inkT

    for (i in charLayouts.indices) {
        val x = inkX - inkL + cells[i]
        drawText(
            charLayouts[i],
            color = Palette.LedInk.copy(alpha = 0.14f),
            topLeft = Offset(x, drawY + 1.1f * scale),
        )
    }
    for (i in charLayouts.indices) {
        val x = inkX - inkL + cells[i]
        drawText(charLayouts[i], color = Palette.LedInk, topLeft = Offset(x, drawY))
    }

    /* FM 牌顶边与数字墨迹顶齐平（用户要求图一黄线那种上对齐） */
    val railY = inkTopTarget + 0.17f * fontSizePx
    val railSize = Size(railW, railH)
    val corner = CornerRadius(2.6f * scale, 2.6f * scale)
    drawRoundRect(
        Brush.verticalGradient(
            listOf(Color(0xFF5B5549), Color(0xFF37322A)),
            startY = railY,
            endY = railY + railH,
        ),
        topLeft = Offset(startX, railY),
        size = railSize,
        cornerRadius = corner,
    )
    drawRoundRect(
        Color(0x33FFFFFF),
        topLeft = Offset(startX, railY),
        size = railSize,
        cornerRadius = corner,
        style = Stroke(0.9f * scale),
    )
    drawText(
        fmLayout,
        topLeft = Offset(
            startX + (railW - fmLayout.size.width) / 2f,
            railY + (railH - fmLayout.size.height) / 2f,
        ),
    )
}

private fun DrawScope.drawScale(w: Float, scale: Float) {
    /* 与 demo 一致：左右各内缩 7%，只画刻度、不标数字，
       每 0.5MHz 一根 1px × 9px 的细条，全部等长等粗 */
    val left = w * 0.07f
    val right = w - w * 0.07f
    val span = right - left
    val tickBottom = size.height - 8f * scale
    val tickH = 9f * scale
    val tickW = max(1f, 1f * scale)
    val steps = 42 // 87..108 每 0.5MHz → 43 根
    val tickColor = Color(0xC7544A37)
    for (i in 0..steps) {
        val x = left + i / steps.toFloat() * span
        drawLine(
            color = tickColor,
            start = Offset(x, tickBottom - tickH),
            end = Offset(x, tickBottom),
            strokeWidth = tickW,
        )
    }
}

private fun DrawScope.drawNeedle(t: Float, w: Float, h: Float, scale: Float) {
    val left = w * 0.07f
    val right = w - w * 0.07f
    val x = left + t * (right - left)
    drawLine(
        Brush.verticalGradient(
            colorStops = arrayOf(
                0f to Color(0x29E43729),
                0.04f to Color(0xB3E43729),
                0.09f to Color(0xFFE43729),
                0.91f to Color(0xFFE43729),
                1f to Color(0x80E43729),
            ),
            startY = 0f,
            endY = h,
        ),
        start = Offset(x, 0f),
        end = Offset(x, h),
        strokeWidth = 2f * scale,
    )
}

private fun DrawScope.drawScreenShade(w: Float, h: Float, scale: Float) {
    /* 纸面内凹：照 demo 的 inset 阴影做（上 10px/24px .4、下 8px/16px .2、两侧 .12） */
    val topH = 20f * scale
    drawRect(
        Brush.verticalGradient(
            colorStops = arrayOf(
                0f to Color(0xFF3A2A12).copy(alpha = 0.34f),
                0.5f to Color(0xFF3A2A12).copy(alpha = 0.13f),
                1f to Color(0xFF3A2A12).copy(alpha = 0f),
            ),
            startY = 0f,
            endY = topH,
        ),
        topLeft = Offset(0f, 0f),
        size = Size(w, topH),
    )
    val botH = 16f * scale
    drawRect(
        Brush.verticalGradient(
            colorStops = arrayOf(
                0f to Color(0xFF46361C).copy(alpha = 0f),
                0.45f to Color(0xFF46361C).copy(alpha = 0.09f),
                1f to Color(0xFF46361C).copy(alpha = 0.22f),
            ),
            startY = h - botH,
            endY = h,
        ),
        topLeft = Offset(0f, h - botH),
        size = Size(w, botH),
    )
    val sideW = 14f * scale
    drawRect(
        Brush.horizontalGradient(
            listOf(Color(0xFF3A2A12).copy(alpha = 0.26f), Color(0xFF3A2A12).copy(alpha = 0f)),
            startX = 0f,
            endX = sideW,
        ),
        topLeft = Offset(0f, 0f),
        size = Size(sideW, h),
    )
    drawRect(
        Brush.horizontalGradient(
            listOf(Color(0xFF3A2A12).copy(alpha = 0f), Color(0xFF3A2A12).copy(alpha = 0.26f)),
            startX = w - sideW,
            endX = w,
        ),
        topLeft = Offset(w - sideW, 0f),
        size = Size(sideW, h),
    )
    /* demo ::after：顶部 14% 的玻璃反光 + 底部 16% 的暖暗 + 四周暗角 */
    drawRect(
        Brush.verticalGradient(
            0f to Color(0x29FFFFFF),
            0.14f to Color(0x00FFFFFF),
            0.84f to Color(0x004E3E23),
            1f to Color(0x244E3E23),
        )
    )
    drawRect(
        Brush.radialGradient(
            colorStops = arrayOf(
                0f to Color(0x004F3F24),
                0.58f to Color(0x004F3F24),
                1f to Color(0x1F4F3F24),
            ),
            center = Offset(w / 2f, h / 2f),
            radius = max(w, h) * 0.62f,
        )
    )
    /* 玻璃与机身之间的一圈暗缝 + 上沿一道高光 */
    drawRect(Color(0x6B070D26), style = Stroke(1f))
    drawLine(Color(0x8CFFFFFF), Offset(0f, 0.5f), Offset(w, 0.5f), strokeWidth = 1f)
}

private fun DrawScope.drawSpinner(w: Float, h: Float, scale: Float, rotation: Float) {
    val cx = w - 20f * scale
    val cy = h * 0.083f + 6f * scale
    drawArc(
        color = Palette.Ink.copy(alpha = 0.16f),
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(cx - 5f * scale, cy - 5f * scale),
        size = Size(10f * scale, 10f * scale),
        style = Stroke(1.5f * scale),
    )
    drawArc(
        color = Palette.Ink.copy(alpha = 0.8f),
        startAngle = rotation,
        sweepAngle = 90f,
        useCenter = false,
        topLeft = Offset(cx - 5f * scale, cy - 5f * scale),
        size = Size(10f * scale, 10f * scale),
        style = Stroke(1.5f * scale, cap = StrokeCap.Round),
    )
}

private inline fun inkBounds(layout: TextLayoutResult, pick: (androidx.compose.ui.geometry.Rect) -> Float, min: Boolean): Float {
    val length = layout.layoutInput.text.length
    if (length == 0) return 0f
    var value = if (min) Float.MAX_VALUE else -Float.MAX_VALUE
    for (i in 0 until length) {
        val v = pick(layout.getBoundingBox(i))
        value = if (min) kotlin.math.min(value, v) else kotlin.math.max(value, v)
    }
    if (value == Float.MAX_VALUE || value == -Float.MAX_VALUE) return 0f
    return value
}

private fun inkLeft(layout: TextLayoutResult): Float = inkBounds(layout, { it.left }, true)

private fun inkRight(layout: TextLayoutResult): Float = inkBounds(layout, { it.right }, false)

private fun inkTop(layout: TextLayoutResult): Float = inkBounds(layout, { it.top }, true)

private fun inkBottom(layout: TextLayoutResult): Float = inkBounds(layout, { it.bottom }, false)
