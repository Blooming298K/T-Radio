package com.blooming298k.tradio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.cos
import kotlin.math.sin

enum class IconKind { Watch, More, Plus, List, Playing, Info, Close, CloseThin, Back, Trash, Check, Chevron, Pencil, Skip, Theme }

/**
 * 全部图标用 Canvas 手绘，避免为几个符号引入 material-icons-extended。
 */
@Composable
fun RadioIcon(
    kind: IconKind,
    tint: Color,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    strokeScale: Float = 1f,
    mirror: Boolean = false,
    inkHeight: Float = 0f,
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        translate((size.width - s) / 2f, (size.height - s) / 2f) {
            val unit = s / 24f
            val stroke = 1.9f * unit * strokeScale
            val body: DrawScope.() -> Unit = {
                if (mirror) {
                    scale(-1f, 1f, pivot = Offset(12f * unit, 12f * unit)) {
                        drawKind(kind, tint, unit, stroke, filled)
                    }
                } else {
                    drawKind(kind, tint, unit, stroke, filled)
                }
            }
            /* 2.0.2(23)：底栏五图标墨迹等高（inkHeight/24）且垂直居中于 12/24 */
            val b = if (inkHeight > 0f) inkBounds(kind, stroke / unit) else null
            if (b != null) {
                val h = b.second - b.first
                val c = (b.first + b.second) / 2f
                val f = inkHeight / h
                translate(0f, (12f - c) * unit * f) {
                    scale(f, f, pivot = Offset(12f * unit, 12f * unit)) { body() }
                }
            } else {
                body()
            }
        }
    }
}

/** 墨迹上下界（24 视框单位，含描边半径）；null = 不做等高归一。 */
private fun inkBounds(kind: IconKind, stroke: Float): Pair<Float, Float>? = when (kind) {
    IconKind.Watch -> (3.2f - stroke / 2f) to (19.8f + stroke / 2f)
    IconKind.Skip -> (4.05f - stroke / 2f) to (19.95f + stroke / 2f)
    IconKind.Theme -> 2f to 22f
    else -> null
}


private fun DrawScope.drawKind(kind: IconKind, tint: Color, unit: Float, stroke: Float, filled: Boolean) {
    when (kind) {
        IconKind.Chevron -> drawChevron(tint, unit)
        IconKind.Skip -> drawSkip(tint, unit, stroke)
        IconKind.Watch -> drawWatch(tint, unit, stroke)
        IconKind.More -> drawMore(tint, unit)
        IconKind.Plus -> drawPlus(tint, unit, stroke)
        IconKind.List -> drawList(tint, unit, stroke)
        IconKind.Playing -> drawPlaying(tint, unit)
        IconKind.Info -> drawInfo(tint, unit, stroke)
        IconKind.Close -> drawClose(tint, unit, stroke)
        IconKind.CloseThin -> drawCloseThin(tint, unit, stroke)
        IconKind.Back -> drawBack(tint, unit, stroke)
        IconKind.Trash -> drawTrash(tint, unit, stroke)
        IconKind.Check -> drawCheck(tint, unit, stroke)
        IconKind.Pencil -> drawPencil(tint, unit, stroke)
        IconKind.Theme -> drawTheme(tint, unit, stroke)
    }
}

private fun DrawScope.drawWatch(tint: Color, u: Float, stroke: Float) {
    drawCircle(tint, radius = 6.6f * u, center = Offset(12f * u, 13.2f * u), style = Stroke(stroke))
    drawLine(tint, Offset(12f * u, 4.1f * u), Offset(12f * u, 6.6f * u), stroke, StrokeCap.Round)
    drawLine(tint, Offset(9.4f * u, 3.2f * u), Offset(14.6f * u, 3.2f * u), stroke, StrokeCap.Round)
    drawLine(tint, Offset(12f * u, 10.2f * u), Offset(12f * u, 13.2f * u), stroke, StrokeCap.Round)
    drawLine(tint, Offset(12f * u, 13.2f * u), Offset(15.2f * u, 14.8f * u), stroke, StrokeCap.Round)
}

private fun DrawScope.drawMore(tint: Color, u: Float) {
    listOf(6.0f, 12f, 18f).forEach { drawCircle(tint, 1.55f * u, Offset(it * u, 12f * u)) }
}

private fun DrawScope.drawPlus(tint: Color, u: Float, stroke: Float) {
    drawLine(tint, Offset(12f * u, 5.6f * u), Offset(12f * u, 18.4f * u), stroke, StrokeCap.Round)
    drawLine(tint, Offset(5.6f * u, 12f * u), Offset(18.4f * u, 12f * u), stroke, StrokeCap.Round)
}

private fun DrawScope.drawList(tint: Color, u: Float, stroke: Float) {
    listOf(7.4f, 12f, 16.6f).forEach { y ->
        drawCircle(tint, 1.15f * u, Offset(5.2f * u, y * u))
        drawLine(tint, Offset(9.4f * u, y * u), Offset(19f * u, y * u), stroke, StrokeCap.Round)
    }
}

private fun DrawScope.drawInfo(tint: Color, u: Float, stroke: Float) {
    drawCircle(tint, 7.6f * u, Offset(12f * u, 12f * u), style = Stroke(stroke))
    drawLine(tint, Offset(12f * u, 10.6f * u), Offset(12f * u, 16.4f * u), stroke, StrokeCap.Round)
    drawCircle(tint, 1.05f * u, Offset(12f * u, 7.9f * u))
}

private fun DrawScope.drawClose(tint: Color, u: Float, stroke: Float) {
    drawLine(tint, Offset(6.6f * u, 6.6f * u), Offset(17.4f * u, 17.4f * u), stroke, StrokeCap.Round)
    drawLine(tint, Offset(17.4f * u, 6.6f * u), Offset(6.6f * u, 17.4f * u), stroke, StrokeCap.Round)
}

/** skill close-thin：M5 5 L19 19 / M19 5 L5 19，2px 描边（无圆底）。 */
private fun DrawScope.drawCloseThin(tint: Color, u: Float, stroke: Float) {
    drawLine(tint, Offset(5f * u, 5f * u), Offset(19f * u, 19f * u), stroke, StrokeCap.Round)
    drawLine(tint, Offset(19f * u, 5f * u), Offset(5f * u, 19f * u), stroke, StrokeCap.Round)
}

private fun DrawScope.drawBack(tint: Color, u: Float, stroke: Float) {
    val path = Path().apply {
        moveTo(15f * u, 4.8f * u)
        lineTo(7.6f * u, 12f * u)
        lineTo(15f * u, 19.2f * u)
    }
    drawPath(path, tint, style = Stroke(width = stroke * 1.15f, cap = StrokeCap.Round))
}

private fun DrawScope.drawTrash(tint: Color, u: Float, stroke: Float) {
    /* 用户参考图（m16476）：盖 + 矩形提手 + 圆底桶身，桶内无任何竖线 */
    drawLine(tint, Offset(4.6f * u, 6.6f * u), Offset(19.4f * u, 6.6f * u), stroke, StrokeCap.Round)
    val handle = Path().apply {
        moveTo(9.5f * u, 6.6f * u)
        lineTo(9.5f * u, 4.4f * u)
        lineTo(14.5f * u, 4.4f * u)
        lineTo(14.5f * u, 6.6f * u)
    }
    drawPath(handle, tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    val path = Path().apply {
        moveTo(6.5f * u, 6.6f * u)
        lineTo(7.4f * u, 18.4f * u)
        quadraticBezierTo(7.5f * u, 19.6f * u, 8.7f * u, 19.6f * u)
        lineTo(15.3f * u, 19.6f * u)
        quadraticBezierTo(16.5f * u, 19.6f * u, 16.6f * u, 18.4f * u)
        lineTo(17.5f * u, 6.6f * u)
        /* m16645：桶身顶边闭合与盖线重合，消除描边内细白缝 */
        close()
    }
    drawPath(path, tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** 与 smartisan-ui-skill 的 si-confirm 完全一致：M5 11.706 L9.846 17 L19 7，2px 描边。 */
private fun DrawScope.drawCheck(tint: Color, u: Float, stroke: Float) {
    val path = Path().apply {
        /* 2.0.2(23)：与 close-thin 同墨迹盒（5..19 + 描边半径），定时头左右等大 */
        moveTo(4.8f * u, 12.9f * u)
        lineTo(9.8f * u, 19f * u)
        lineTo(19.2f * u, 5f * u)
    }
    drawPath(path, tint, style = Stroke(width = stroke))
}

/* 星形：与 demo 实测一致——高 18px 时宽 15px，所以横向压到 0.79 倍 */
private fun starPath(u: Float): Path {
    val cx = 12f * u
    val cy = 12.7f * u
    val outer = 9.5f * u
    val inner = 4.25f * u
    return Path().apply {
        for (i in 0 until 10) {
            val radius = if (i % 2 == 0) outer else inner
            val angle = Math.toRadians(-90.0 + i * 36.0)
            val x = cx + cos(angle).toFloat() * radius * 0.88f
            val y = cy + sin(angle).toFloat() * radius
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

/** 与 demo 的 icon-pencil（24 视框、描边 1.5）逐点一致。 */
private fun DrawScope.drawPencil(tint: Color, u: Float, stroke: Float) {
    val body = Path().apply {
        moveTo(15.7f * u, 3.8f * u)
        lineTo(20.2f * u, 8.3f * u)
        lineTo(8.5f * u, 20f * u)
        lineTo(4f * u, 20f * u)
        lineTo(4f * u, 15.5f * u)
        close()
    }
    val seam = Path().apply {
        moveTo(13.8f * u, 5.7f * u)
        lineTo(18.3f * u, 10.2f * u)
    }
    val style = Stroke(width = 1.5f * u * (stroke / (1.9f * u)), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawPath(body, tint, style = style)
    drawPath(seam, tint, style = style)
}

/** 上/下曲：双空心三角、尖角相接、无竖 bar（默认左指＝上一首，mirror 后右指＝下一首）。 */
private fun DrawScope.drawSkip(tint: Color, u: Float, stroke: Float) {
    val style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
    /* 2.0.2(22)：按用户细描边图——双空心三角、尖角相接、无竖 bar */
    /* 2.0.2(23)：三角加高到墨迹 18/24，与星/时钟等高 */
    val t1 = Path().apply {
        moveTo(4.6f * u, 12f * u)
        lineTo(12f * u, 4.05f * u)
        lineTo(12f * u, 19.95f * u)
        close()
    }
    val t2 = Path().apply {
        moveTo(12f * u, 12f * u)
        lineTo(19.4f * u, 4.05f * u)
        lineTo(19.4f * u, 19.95f * u)
        close()
    }
    drawPath(t1, tint, style = style)
    drawPath(t2, tint, style = style)
}

/** 界面主题：skill assets/icons/game-filled.svg 原路径（24 视框，EvenOdd 挖眼孔）。 */
private fun DrawScope.drawTheme(tint: Color, u: Float, stroke: Float) {
    val p = Path().apply {
        fillType = PathFillType.EvenOdd
        moveTo(12f * u, 2f * u)
        cubicTo(13.4822f * u, 1.99849f * u, 14.9462f * u, 2.32717f * u, 16.2856f * u, 2.96216f * u)
        cubicTo(17.6249f * u, 3.59715f * u, 18.806f * u, 4.52251f * u, 19.743f * u, 5.671f * u)
        lineTo(13.414f * u, 12f * u)
        lineTo(19.743f * u, 18.329f * u)
        cubicTo(18.806f * u, 19.4775f * u, 17.6249f * u, 20.4028f * u, 16.2856f * u, 21.0378f * u)
        cubicTo(14.9462f * u, 21.6728f * u, 13.4822f * u, 22.0015f * u, 12f * u, 22f * u)
        cubicTo(6.477f * u, 22f * u, 2f * u, 17.523f * u, 2f * u, 12f * u)
        cubicTo(2f * u, 6.477f * u, 6.477f * u, 2f * u, 12f * u, 2f * u)
        close()
        moveTo(12f * u, 5f * u)
        cubicTo(11.6022f * u, 5f * u, 11.2206f * u, 5.15804f * u, 10.9393f * u, 5.43934f * u)
        cubicTo(10.658f * u, 5.72064f * u, 10.5f * u, 6.10218f * u, 10.5f * u, 6.5f * u)
        cubicTo(10.5f * u, 6.89782f * u, 10.658f * u, 7.27936f * u, 10.9393f * u, 7.56066f * u)
        cubicTo(11.2206f * u, 7.84197f * u, 11.6022f * u, 8f * u, 12f * u, 8f * u)
        cubicTo(12.3978f * u, 8f * u, 12.7794f * u, 7.84197f * u, 13.0607f * u, 7.56066f * u)
        cubicTo(13.342f * u, 7.27936f * u, 13.5f * u, 6.89782f * u, 13.5f * u, 6.5f * u)
        cubicTo(13.5f * u, 6.10218f * u, 13.342f * u, 5.72064f * u, 13.0607f * u, 5.43934f * u)
        cubicTo(12.7794f * u, 5.15804f * u, 12.3978f * u, 5f * u, 12f * u, 5f * u)
        close()
    }
    drawPath(p, tint)
}

private fun DrawScope.drawChevron(tint: Color, u: Float) {
    val path = Path().apply {
        moveTo(15f * u, 5f * u)
        lineTo(8f * u, 12f * u)
        lineTo(15f * u, 19f * u)
    }
    drawPath(path, tint, style = Stroke(width = 2.6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/**
 * 底栏收藏键：已收藏 = 实心红；未收藏 = 与旁边三个键同一套描边
 * （单色淡蓝、圆角接头、线宽约 1.8dp），不再用金属渐变，避免视觉上比邻居更扎眼。
 */
@Composable
fun StarKey(
    liked: Boolean,
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFFA8BAE4),
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        translate((size.width - s) / 2f, (size.height - s) / 2f) {
            val u = s / 24f
            val path = starPath(u)
            /* 2.0.2(23)：星形墨迹归一到 18/24 高、居中 12/24，与底栏其余四键等高 */
            val st = 2.1f * u
            val top = 3.2f * u - if (liked) 0f else st / 2f
            val bot = 20.386f * u + if (liked) 0f else st / 2f
            val f = 18f * u / (bot - top)
            val c = (top + bot) / 2f
            translate(0f, (12f * u - c) * f) {
                scale(f, f, pivot = Offset(12f * u, 12f * u)) {
                    if (liked) {
                        drawPath(path, Color(0xFFDE5B4F))
                    } else {
                        drawPath(
                            path = path,
                            color = tint,
                            style = Stroke(width = st, join = StrokeJoin.Round, cap = StrokeCap.Round),
                        )
                    }
                }
            }
        }
    }
}


/**
 * 菜单「自动播放」图标：smartisan-ui-skill 的 playing.svg（20 视框双音符），
 * 原样搬过来（实心音符），颜色跟随菜单图标色。
 */
private fun DrawScope.drawPlaying(tint: Color, u: Float) {
    val k = (24f / 20f) * u
    fun cx(v: Float) = (v - 10f) * k + 12f * u
    fun cy(v: Float) = (v - 10f) * k + 12f * u
    val path = Path().apply {
        moveTo(cx(17.5f), cy(2.5f))
        lineTo(cx(17.5f), cy(12.9167f))
        cubicTo(cx(17.5f), cy(13.6902f), cx(17.1927f), cy(14.4321f), cx(16.6458f), cy(14.9791f))
        cubicTo(cx(16.0988f), cy(15.526f), cx(15.3569f), cy(15.8333f), cx(14.5834f), cy(15.8333f))
        cubicTo(cx(13.8098f), cy(15.8333f), cx(13.0679f), cy(15.526f), cx(12.521f), cy(14.9791f))
        cubicTo(cx(11.974f), cy(14.4321f), cx(11.6667f), cy(13.6902f), cx(11.6667f), cy(12.9167f))
        cubicTo(cx(11.6667f), cy(12.1431f), cx(11.974f), cy(11.4013f), cx(12.521f), cy(10.8543f))
        cubicTo(cx(13.0679f), cy(10.3073f), cx(13.8098f), cy(10f), cx(14.5834f), cy(10f))
        cubicTo(cx(15.0334f), cy(10f), cx(15.4584f), cy(10.1f), cx(15.8334f), cy(10.2833f))
        lineTo(cx(15.8334f), cy(5.39167f))
        lineTo(cx(7.50002f), cy(7.16667f))
        lineTo(cx(7.50002f), cy(14.5833f))
        cubicTo(cx(7.5f), cy(15.3569f), cx(7.19273f), cy(16.0987f), cx(6.64575f), cy(16.6457f))
        cubicTo(cx(6.09877f), cy(17.1927f), cx(5.3569f), cy(17.5f), cx(4.58335f), cy(17.5f))
        cubicTo(cx(3.80981f), cy(17.5f), cx(3.06794f), cy(17.1927f), cx(2.52096f), cy(16.6457f))
        cubicTo(cx(1.97398f), cy(16.0987f), cx(1.66669f), cy(15.3569f), cx(1.66669f), cy(14.5833f))
        cubicTo(cx(1.66669f), cy(13.8098f), cx(1.97398f), cy(13.0679f), cx(2.52096f), cy(12.5209f))
        cubicTo(cx(3.06794f), cy(11.974f), cx(3.80981f), cy(11.6667f), cx(4.58335f), cy(11.6667f))
        cubicTo(cx(5.03335f), cy(11.6667f), cx(5.45835f), cy(11.7667f), cx(5.83335f), cy(11.95f))
        lineTo(cx(5.83335f), cy(5f))
        close()
    }
    drawPath(path, tint)
}

/** 列表行星标：filled 复刻 demo 的 si-star-fill（28 视框实心星），未收藏复刻 si-star（24 视框星形环带）。 */
@Composable
fun ListStar(filled: Boolean, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        translate((size.width - s) / 2f, (size.height - s) / 2f) {
            if (filled) {
                val u = s / 28f
                val path = Path().apply {
                    moveTo(8.43326f * u, 23.4594f * u)
                    lineTo(9.90994f * u, 16.0778f * u)
                    lineTo(4.99998f * u, 11.115f * u)
                    lineTo(11.4676f * u, 10.462f * u)
                    lineTo(14.0006f * u, 3.49999f * u)
                    lineTo(16.5336f * u, 10.4606f * u)
                    lineTo(23f * u, 11.1136f * u)
                    lineTo(18.09f * u, 16.0764f * u)
                    lineTo(19.5679f * u, 23.458f * u)
                    lineTo(14.0006f * u, 19.54f * u)
                    close()
                }
                drawPath(path, tint)
            } else {
                val u = s / 24f
                val path = Path().apply {
                    fillType = PathFillType.EvenOdd
                    // 内环（小星）
                    moveTo(9.48f * u, 16.4842f * u)
                    lineTo(12f * u, 14.8842f * u)
                    lineTo(14.52f * u, 16.5053f * u)
                    lineTo(13.86f * u, 13.4737f * u)
                    lineTo(16.08f * u, 11.4526f * u)
                    lineTo(13.16f * u, 11.1789f * u)
                    lineTo(12f * u, 8.31579f * u)
                    lineTo(10.84f * u, 11.1579f * u)
                    lineTo(7.92f * u, 11.4316f * u)
                    lineTo(10.14f * u, 13.4737f * u)
                    close()
                    // 外轮廓（大星）
                    moveTo(7.06f * u, 20f * u)
                    lineTo(8.36f * u, 14.0842f * u)
                    lineTo(4f * u, 10.1053f * u)
                    lineTo(9.76f * u, 9.57895f * u)
                    lineTo(12f * u, 4f * u)
                    lineTo(14.24f * u, 9.57895f * u)
                    lineTo(20f * u, 10.1053f * u)
                    lineTo(15.64f * u, 14.0842f * u)
                    lineTo(16.94f * u, 20f * u)
                    lineTo(12f * u, 16.8632f * u)
                    close()
                }
                drawPath(path, tint)
            }
        }
    }
}
