package com.blooming298k.tradio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.blooming298k.tradio.R
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import com.blooming298k.tradio.UiState
import kotlin.math.atan2
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: UiState,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onFavorite: () -> Unit,
    onTimer: () -> Unit,
    onOpenMenu: () -> Unit,
    onVolume: (Int) -> Unit,
) {
    val station = state.current
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to Palette.BodyHi,
                    0.35f to Palette.Body,
                    1f to Palette.BodyLo,
                )
            )
    ) {
        val density = LocalDensity.current
        val navInset = with(density) { WindowInsets.navigationBars.getBottom(density).toDp() }
        val statusInset = with(density) { WindowInsets.statusBars.getTop(density).toDp() }
        val s = maxWidth.value / 390f
        val transportH = (0.164f * maxWidth.value).coerceIn(56f * s, 72f * s)
        // 沉浸式：状态栏由内容自己顶上去，所以这里扣掉 statusInset / navInset
        val mainH = maxHeight.value - statusInset.value - 48f * s - transportH - navInset.value
        val topPad = 12f * s
        val bottomPad = 22f * s
        val framePad = 5.3f * s
        // 与网页 demo 一致：纸面高度 ≈ 宽度的 0.6147（329.5 → 202.5）
        val paperW = maxWidth.value - 50f * s - 2f * framePad
        val screenH = (paperW * 0.6147f).coerceIn(150f * s, 250f * s)
        val frameH = screenH + 2f * framePad
        // demo：栅条穹顶 0.824w、旋钮面 0.192w、well = knob + 14
        // m14573：两颗旋钮调大约 21%（版本号不变）
        val knob = minOf(0.232f * maxWidth.value, 0.135f * mainH, 126f * s).coerceAtLeast(64f * s)
        val knobsH = knob /* 1.0.5：凹槽取消，well 不再比旋钮大 */
        /* m14725：穹顶必须在「屏幕底 ↔ 旋钮顶」之间严格居中。
           旧写法把剩余空间全堆在穹顶一侧（Spacer(weight) 只在上面），比例一变就贴屏幕或贴旋钮。
           现在两侧各放一个等权 Spacer，留白永远对半分；穹顶尺寸再预留两侧各 16*s 的最小呼吸位。 */
        val region = mainH - topPad - bottomPad - frameH - knobsH
        val dome = minOf(0.824f * maxWidth.value, region - 32f * s).coerceAtLeast(150f * s)

        /* 16:9 / 16:9.5 / 16:10 这类矮屏（整屏高宽比 < 1.85）没有多余竖向空间，
           按设计稿改成「扬声器在左、两颗旋钮竖排在右」；18:9 及以上仍用原来的上下布局。 */
        val wide = maxHeight.value / maxWidth.value < 1.85f
        /* 矮屏上屏幕与扬声器/旋钮之间要留一口气，否则三块挤在一起 */
        val wideGap = 18f * s
        val rowH = mainH - topPad - bottomPad - frameH - wideGap
        val knobWide = (rowH * 0.5f - 24f * s)
            .coerceAtMost(0.245f * maxWidth.value)
            .coerceAtLeast(50f * s)
        val knobColW = knobWide
        val knobStackGap = (rowH * 0.9f - 2f * knobColW).coerceAtLeast(8f * s)
        val speakerColW = maxWidth.value - 50f * s - knobColW - 6f * s
        val domeWide = minOf(speakerColW, rowH - 16f * s).coerceAtLeast(120f * s)

        Column(Modifier.fillMaxSize()) {
            AppBar(onOpenMenu)
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = (25f * s).dp, end = (25f * s).dp, top = topPad.dp, bottom = bottomPad.dp)
            ) {
                TunerFrame(
                    stationName = station?.name ?: stringResource(R.string.no_station),
                    frequency = station?.frequency ?: 98.6,
                    buffering = state.buffering,
                    pad = framePad.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(frameH.dp),
                )
                if (wide) {
                    Spacer(Modifier.height(wideGap.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center,
                        ) {
                            SpeakerDome(size = domeWide.dp)
                        }
                        Spacer(Modifier.width((6f * s).dp))
                        Column(
                            Modifier.fillMaxHeight(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            PlayKnob(
                                knob = knobWide.dp,
                                playing = state.playing || state.buffering,
                                onPlayPause = onPlayPause,
                            )
                            Spacer(Modifier.height(knobStackGap.dp))
                            VolumeKnob(knob = knobWide.dp, volume = state.volume, onVolume = onVolume)
                        }
                    }
                } else {
                    Spacer(Modifier.weight(1f))
                    SpeakerDome(size = dome.dp, modifier = Modifier.align(Alignment.CenterHorizontally))
                    Spacer(Modifier.weight(1f))
                    KnobsRow(
                        knob = knob.dp,
                        gap = (dome * 0.722f - 2f * knob).coerceAtLeast(0.3f * knob).dp,
                        playing = state.playing || state.buffering,
                        volume = state.volume,
                        onPlayPause = onPlayPause,
                        onVolume = onVolume,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    )
                }
            }
            Transport(
                height = transportH.dp,
                navInset = navInset,
                liked = station?.favorite == true,
                timerEndAt = state.timerEndAt,
                onFavorite = onFavorite,
                onPrev = onPrev,
                onNext = onNext,
                onTimer = onTimer,
            )
        }

    }
}

@Composable
private fun AppBar(onOpenMenu: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(48.dp)
            .padding(horizontal = 18.dp)
    ) {
        Text(
            text = "T Radio",
            modifier = Modifier.align(Alignment.Center),
            color = Color(0xFFF3F1E9),
            fontSize = 17.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.3.sp,
        )
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .size(width = 44.dp, height = 40.dp)
                .clip(RoundedCornerShape(6.dp))
                .clickable { onOpenMenu() },
            contentAlignment = Alignment.Center,
        ) {
            RadioIcon(
                kind = IconKind.More,
                tint = Color(0xE8E6EDFF),
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun TunerFrame(
    stationName: String,
    frequency: Double,
    buffering: Boolean,
    pad: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .shadow(
                3.dp,
                SquircleShape(20.dp),
                clip = false,
                ambientColor = Color(0x330A1230),
                spotColor = Color(0x550A1230),
            )
            .clip(SquircleShape(20.dp))
            .background(
                Brush.verticalGradient(
                    0f to Palette.FrameTop,
                    0.14f to Color(0xFF1D2859),
                    0.52f to Palette.FrameMid,
                    1f to Palette.FrameBottom,
                )
            )
            .drawBehind {
                drawLine(
                    Color(0x66A9BCF0),
                    Offset(8f, 0.7f),
                    Offset(size.width - 8f, 0.7f),
                    strokeWidth = 1.2f,
                )
            }
            .padding(pad)
    ) {
        TunerScreen(
            stationName = stationName,
            frequency = frequency,
            buffering = buffering,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun KnobsRow(
    knob: Dp,
    gap: Dp,
    playing: Boolean,
    volume: Int,
    onPlayPause: () -> Unit,
    onVolume: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        /* 2.0.3：两钮外缘对齐穹顶第三条镂空栅条边缘（跨距 = dome × 0.722，同中心） */
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayKnob(knob = knob, playing = playing, onPlayPause = onPlayPause)
        VolumeKnob(knob = knob, volume = volume, onVolume = onVolume)
    }
}

@Composable
private fun PlayKnob(knob: Dp, playing: Boolean, onPlayPause: () -> Unit) {
    val context = LocalContext.current
    KnobWell(knob = knob) {
        KnobDot(
            angleDegrees = 0f,
            colors = if (playing) {
                listOf(Palette.Orange, Palette.OrangeLo)
            } else {
                listOf(Color(0xFFA9A9A9), Color(0xFF777777))
            },
        )
        Box(
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .pointerInput(Unit) { detectTapGestures { Haptics.click(context); onPlayPause() } }
        )
    }
}

@Composable
private fun VolumeKnob(knob: Dp, volume: Int, onVolume: (Int) -> Unit) {
    val context = LocalContext.current
    var localVolume by remember(volume) { mutableStateOf(volume) }
    /* 1.0.6 回退 1.0.3：行程中心 12 点（0°），0% 在 -135°、100% 在 +135° */
    val angle = -135f + localVolume * 2.7f
    /* 行程累加而不是直接用绝对角度：0% 在左下（-135°）、100% 在右下（+135°），
       底部 90° 是空档。绝对角度会在 ±180° 边界从 100 瞬跳到 0；累加 + 夹紧后，
       指针走到端点就停住（限位），手指继续拧无效，回转才继续跟随。 */
    var dragAngle by remember { mutableFloatStateOf(-135f + volume * 2.7f) }
    var lastDeg by remember { mutableFloatStateOf(Float.NaN) }
    KnobWell(knob = knob) {
        KnobDot(
            angleDegrees = angle,
            colors = listOf(Palette.Green, Palette.GreenLo),
        )
        Box(
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .pointerInput(Unit) {
                    fun degAt(x: Float, y: Float): Float {
                        val dx = x - size.width / 2f
                        val dy = y - size.height / 2f
                        var d = Math.toDegrees(atan2(dx.toDouble(), -dy.toDouble())).toFloat()
                        if (d > 180f) d -= 360f
                        return d
                    }
                    detectDragGestures(
                        onDragStart = { pos ->
                            lastDeg = degAt(pos.x, pos.y)
                            dragAngle = (-135f + localVolume * 2.7f).coerceIn(-135f, 135f)
                        },
                    ) { change, _ ->
                        val deg = degAt(change.position.x, change.position.y)
                        if (lastDeg.isNaN()) lastDeg = deg
                        var delta = deg - lastDeg
                        if (delta > 180f) delta -= 360f
                        if (delta < -180f) delta += 360f
                        lastDeg = deg
                        dragAngle = (dragAngle + delta).coerceIn(-135f, 135f)
                        val value = ((dragAngle + 135f) / 2.7f).roundToInt().coerceIn(0, 100)
                        if (value != localVolume) {
                            localVolume = value
                            /* 1.0.6(12)（m14486）：音量调节不再震动 */
                            onVolume(value)
                        }
                    }
                }
        )
    }
}

@Composable
private fun Transport(
    height: Dp,
    navInset: Dp,
    liked: Boolean,
    timerEndAt: Long,
    onFavorite: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onTimer: () -> Unit,
) {
    val iconTint = Color(0xFFA8BAE4)
    Box(
        Modifier
            .fillMaxWidth()
            .height(height + navInset)
            .drawBehind {
                val band = height.toPx()
                // 2.0.3：取消底栏与旋钮之间的横线分割线（亮线 + 边界投影），
                // 色带首stop取机身在接缝处的实测色 (53,68,145)，无缝渐深
                drawRect(
                    Brush.verticalGradient(
                        0f to Color(0xFF354491),
                        0.18f to Color(0xFF344392),
                        0.44f to Color(0xFF313F8A),
                        0.63f to Color(0xFF2D3C83),
                        0.77f to Color(0xFF2B397C),
                        1f to Color(0xFF26346F),
                        startY = 0f,
                        endY = band,
                    ),
                    size = Size(size.width, band),
                )
                // 导航栏区域延续末色
                drawRect(
                    Color(0xFF26346F),
                    topLeft = Offset(0f, band),
                    size = Size(size.width, size.height - band),
                )
            }
    ) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(height)
            .padding(horizontal = 25.dp)
    ) {
        TransportKey(Modifier.weight(1f), onFavorite) {
            StarKey(liked = liked, modifier = Modifier.size(24.dp), tint = iconTint)
        }
        TransportKey(Modifier.weight(1f), onPrev) {
            RadioIcon(IconKind.Skip, iconTint, Modifier.size(24.dp), strokeScale = 1.1f, inkHeight = 18f)
        }
        TransportKey(Modifier.weight(1f), onNext) {
            RadioIcon(IconKind.Skip, iconTint, Modifier.size(24.dp), strokeScale = 1.1f, mirror = true, inkHeight = 18f)
        }
        TransportKey(Modifier.weight(1f), onTimer, haptic = false) {
            Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                RadioIcon(IconKind.Watch, iconTint, Modifier.size(24.dp), strokeScale = 1.1f, inkHeight = 18f)
                if (timerEndAt > System.currentTimeMillis()) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 1.dp, y = (-1).dp)
                            .size(6.dp)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0xFFEF7D73), Color(0xFFE56258)),
                                ),
                                CircleShape,
                            )
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun TransportKey(
    modifier: Modifier,
    onClick: () -> Unit,
    haptic: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    Box(
        modifier
            .fillMaxHeight()
            .clickable { if (haptic) Haptics.click(context); onClick() },
        contentAlignment = Alignment.Center,
    ) { content() }
}
