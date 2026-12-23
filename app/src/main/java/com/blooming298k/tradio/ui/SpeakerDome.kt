package com.blooming298k.tradio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.max

/** 16 行胶囊条的宽度比（相对穹顶宽），与网页 demo 完全一致。 */
private val SLAT_PROFILE = floatArrayOf(
    0.314f, 0.573f, 0.722f, 0.826f, 0.902f, 0.952f, 0.984f, 1f,
    1f, 0.984f, 0.952f, 0.902f, 0.826f, 0.722f, 0.573f, 0.314f,
)
private const val SLAT_H = 0.029f
private const val SLAT_STEP = 0.061f
private const val SLAT_TOP = 0.026941f
private const val REF_DOME = 329.8f

/**
 * 扬声器穹顶：亮蓝机身上 16 根深蓝镂空金属条。
 *
 * 穿孔面用「一个 tile 贴图 + ImageShader 平铺」的方式绘制：
 * 每根条只需一次 drawRoundRect，而不是几千个 drawCircle。
 * 这样既保住了 demo 的细密点阵观感，又把单帧绘制调用从约 3 万次降到 16 次。
 */
@Composable
fun SpeakerDome(size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        drawSlats(this.size.width)
    }
}

private fun DrawScope.drawSlats(s: Float) {
    val u = s / REF_DOME
    val barH = s * SLAT_H
    val step = s * SLAT_STEP
    val top = s * SLAT_TOP
    val pitchX = 4f * u
    val pitchY = 3f * u
    val dotR = 1.05f * u
    val radius = barH / 2f
    val perf = perfBrush(pitchX, pitchY, dotR)

    /* 1.0.6(12)（m14420）：去掉径向暗晕——它在画布四边截断，实拍下呈现一圈灰线 */
    for (i in SLAT_PROFILE.indices) {
        val barW = s * SLAT_PROFILE[i]
        val left = (s - barW) / 2f
        val barTop = top + i * step

        // 条身：深海军蓝渐变
        drawRoundRect(
            brush = Brush.verticalGradient(
                 0f to Color(0xFF141F62),
                0.32f to Color(0xFF202A74),
                0.66f to Color(0xFF2A3587),
                1f to Color(0xFF2E3A8C),
                startY = barTop,
                endY = barTop + barH,
            ),
            topLeft = Offset(left, barTop),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(radius, radius),
        )

        // 穿孔面：一层 tile 贴图，几何上被胶囊圆角裁掉
        drawRoundRect(
            brush = perf,
            topLeft = Offset(left, barTop),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(radius, radius),
        )

        /* 1.0.6(12)（m14420）：去掉条上缘暗线——实拍下与条底亮边一起构成"灰色描边" */
    }
}

/* ---------- 穿孔 tile 缓存 ---------- */

private var tileKey: Float = -1f
private var tileBrush: Brush? = null

private fun perfBrush(
    pitchX: Float,
    pitchY: Float,
    dotR: Float,
): Brush {
    val key = pitchX * 1000f + pitchY
    tileBrush?.let { if (tileKey == key) return it }
    val w = max(2, Math.round(pitchX))
    val h = max(2, Math.round(pitchY))
    val tile = ImageBitmap(w, h)
    val canvas = androidx.compose.ui.graphics.Canvas(tile)
    val cx = w / 2f
    val cy = h / 2f
    CanvasDrawScope().draw(
        Density(1f),
        LayoutDirection.Ltr,
        canvas,
        Size(w.toFloat(), h.toFloat()),
    ) {
        // 深孔（demo 里孔就是干净的小黑点，没有亮边）
        drawCircle(Color(0xFF070C24), dotR, Offset(cx, cy))
    }
    val brush = ShaderBrush(ImageShader(tile, TileMode.Repeated, TileMode.Repeated))
    tileKey = key
    tileBrush = brush
    return brush
}
