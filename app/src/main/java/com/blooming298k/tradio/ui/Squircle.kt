package com.blooming298k.tradio.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * G2 连续圆角（squircle）：**真正的超椭圆**，不是「圆弧 + 贝塞尔近似」。
 *
 * 普通 RoundedCornerShape 的圆角是正圆弧，直边与圆角的接点处曲率从 0 突跳到 1/R，
 * 大圆角时肉眼能看出「折一下」。这里沿超椭圆
 *
 *     |x/a|^n + |y/b|^n = 1
 *
 * 采样每个转角（n = 2 即正圆，n 越大越「方」；Android 自适应图标 ≈ 4~5，iOS ≈ 5）。
 * 超椭圆在直边与转角交界处曲率连续地趋于 0，所以四个角与直边之间没有折角，
 * 视觉上就是 Smartisan / iOS 那种连续平滑的圆角。
 */
class SquircleShape(
    private val corner: Dp = 20.dp,
    private val exponent: Float = 4.6f,
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val w = size.width
        val h = size.height
        val r = min(with(density) { corner.toPx() }, min(w, h) / 2f)
        if (r <= 0.01f) {
            return Outline.Rectangle(Rect(0f, 0f, w, h))
        }
        val n = exponent.coerceIn(2.1f, 8f)
        val power = 2f / n
        val steps = 24
        val path = Path()

        /* 一个转角：圆心 (cx,cy)，sx/sy 是转角所在象限的方向，
           a ∈ [0°, 90°] 内 x = cx + sx·r·|cos a|^(2/n)，y = cy + sy·r·|sin a|^(2/n)。 */
        fun corner(cx: Float, cy: Float, sx: Float, sy: Float, from: Int, to: Int) {
            for (i in 0..steps) {
                val deg = from + (to - from) * i / steps
                val t = Math.toRadians(deg.toDouble())
                val dx = abs(cos(t)).toFloat().pow(power)
                val dy = abs(sin(t)).toFloat().pow(power)
                val x = cx + sx * r * dx
                val y = cy + sy * r * dy
                if (path.isEmpty) path.moveTo(x, y) else path.lineTo(x, y)
            }
        }

        path.moveTo(r, 0f)
        path.lineTo(w - r, 0f)
        corner(w - r, r, 1f, -1f, 90, 0)      // 右上：上边 → 右边
        path.lineTo(w, h - r)
        corner(w - r, h - r, 1f, 1f, 0, 90)   // 右下：右边 → 下边
        path.lineTo(r, h)
        corner(r, h - r, -1f, 1f, 90, 0)      // 左下：下边 → 左边
        path.lineTo(0f, r)
        corner(r, r, -1f, -1f, 0, 90)         // 左上：左边 → 上边
        path.close()
        return Outline.Generic(path)
    }
}
