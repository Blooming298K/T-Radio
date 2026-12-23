package com.blooming298k.tradio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * 1.0.5：取消凹槽，旋钮直接坐在机身上 + 柔和落影；
 * 面＝中性白 + 左亮右暗金属外圈 + 内顶/底灰带 + 细竖直拉丝（按新参考图）。
 * 圆点含义不变：橙=播放、灰=暂停、绿=音量。
 */
@Composable
fun KnobWell(
    knob: Dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.size(knob),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(knob)) {
            Canvas(Modifier.fillMaxSize()) { drawKnobFace() }
            content()
        }
    }
}

private fun DrawScope.drawKnobFace() {
    val r = size.minDimension / 2f
    val center = Offset(size.width / 2f, size.height / 2f)
    /* 2.0.0(15)（m15075①）：skill --s-shadow-knob 0 5px 16.6px rgba(0,0,0,.21)。
       用 Canvas 径向渐变自绘外落影（Modifier.shadow 的 elevation 影在软件渲染下不绘制），
       只加阴影、不改按钮尺寸。 */
    /* 2.0.2(23)：外影沿按钮圆均匀外扩 10dp（skill 播放键外圈阴影口径），无偏移 */
    /* m16492：阴影加重一丢丢——平台 alpha .165→.20、中段 .078→.10，其余口径不变 */
    val ext = 13.dp.toPx()
    val off = 0f
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0f to Color(0x40000000),
                (r / (r + ext)) to Color(0x40000000),
                ((r + ext * 0.5f) / (r + ext)) to Color(0x21000000),
                1f to Color(0x00000000),
            ),
            center = Offset(center.x, center.y + off),
            radius = r + ext,
        ),
        radius = r + ext,
        center = Offset(center.x, center.y + off),
    )
    /* 1.0.6(12)（m14420）：删除下偏侧壁灰圈——它只在底部露出，形成不对称灰描边 */
    /* 金属外圈：角向渐变，左亮右暗（sweep 0°=3 点方向、顺时针），圈厚≈3% */
    drawCircle(
        brush = Brush.sweepGradient(
            colorStops = arrayOf(
                0f to Color(0xFF565660),
                0.25f to Color(0xFFC8CDD7),
                0.5f to Color(0xFFECEAF0),
                0.75f to Color(0xFFC0C0CA),
                1f to Color(0xFF565660),
            ),
            center = center,
        ),
        radius = r,
        center = center,
    )
    /* 中性白面：球面受光（左上亮、边缘落暗），突出感 */
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0f to Color(0xFFFFFFFF),
                0.40f to Color(0xFFFAFAFA),
                0.68f to Color(0xFFF0F0F2),
                0.88f to Color(0xFFE0E0E6),
                1f to Color(0xFFCFCFD8),
            ),
            center = Offset(size.width * 0.34f, size.height * 0.26f),
            radius = r * 1.25f,
        ),
        radius = r * 0.97f,
        center = center,
    )
    /* 1.0.6（m14288）：去掉面内顶/底灰带与内倒角灰描边，只留球面受光 + 拉丝 */
    /* 细竖直拉丝：逐列 1px 明暗交替，长度按圆裁切 */
    val fr = r * 0.97f
    var x = center.x - fr * 0.92f
    var flip = false
    while (x < center.x + fr * 0.92f) {
        val dx = x - center.x
        val hh = kotlin.math.sqrt(max(0f, fr * fr - dx * dx))
        drawLine(
            color = if (flip) Color(0x05FFFFFF) else Color(0x05787882),
            start = Offset(x, center.y - hh),
            end = Offset(x, center.y + hh),
            strokeWidth = 1f,
        )
        x += 2f
        flip = !flip
    }
}

@Composable
fun KnobDot(
    angleDegrees: Float,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    radiusFactor: Float = 0.34f,
    dotFactor: Float = 0.0525f, /* 1.0.6(12)（m14420）：点尺寸回 1.0.5（图二） */
) {
    Canvas(modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * radiusFactor
        val rad = Math.toRadians(angleDegrees.toDouble())
        val cx = center.x + sin(rad).toFloat() * radius
        val cy = center.y - cos(rad).toFloat() * radius
        val dotR = size.minDimension * dotFactor
        // 落影
        drawCircle(
            color = Color(0x3D502A19),
            radius = dotR * 1.02f,
            center = Offset(cx, cy + dotR * 0.3f),
        )
        // 本体
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors.first(), colors.last()),
                center = Offset(cx, cy + dotR * 0.26f),
                radius = dotR * 1.12f,
            ),
            radius = dotR,
            center = Offset(cx, cy),
        )
        // 左上镜面高光
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x8CFFFFFF), Color(0x00FFFFFF)),
                center = Offset(cx - dotR * 0.34f, cy - dotR * 0.4f),
                radius = dotR * 1.15f,
            ),
            radius = dotR,
            center = Offset(cx, cy),
        )
        // 内圈亮边
        drawCircle(
            color = Color(0x47FFFFFF),
            radius = dotR * 0.94f,
            center = Offset(cx, cy),
            style = Stroke(max(0.6f, dotR * 0.1f)),
        )
    }
}
