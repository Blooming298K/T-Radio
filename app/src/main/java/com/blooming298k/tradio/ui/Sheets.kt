package com.blooming298k.tradio.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.blooming298k.tradio.BuildConfig
import com.blooming298k.tradio.R
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue

private val SheetHair: Color @Composable get() = if (LocalNight.current) Night.Hair else Color(0xFFEDEDED)
private val SheetInk: Color @Composable get() = if (LocalNight.current) Night.Ink else Color(0xFF333333)
private val SheetSub: Color @Composable get() = if (LocalNight.current) Night.Sub else Color(0xFF8C8C8C)
private val SheetBody: Color @Composable get() = if (LocalNight.current) Night.Sheet else Color.White
private val SheetTitle: Color @Composable get() = if (LocalNight.current) Night.Title else Color(0xFF636363)
private val SheetIcon: Color @Composable get() = if (LocalNight.current) Night.Sub else Color(0xFF8C8C8C)
private val SheetFaint: Color @Composable get() = if (LocalNight.current) Night.Faint else Color(0xFFB2B2B2)
private val SheetCell: Color @Composable get() = if (LocalNight.current) Night.Cell else Color(0xFFEDEDED)
private val SheetHeader: Color @Composable get() = if (LocalNight.current) Night.Header else Color(0xFFFBFBFB)

private val MenuTopShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)

@Composable
fun MenuSheet(
    stationCount: Int,
    autoPlay: Boolean,
    onAutoPlay: (Boolean) -> Unit,
    onList: () -> Unit,
    onAdd: () -> Unit,
    onTheme: () -> Unit,
    onAbout: () -> Unit,
    onCancel: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 24.dp,
                shape = MenuTopShape,
                clip = false,
                ambientColor = Color(0x61000000),
                spotColor = Color(0x61000000),
            )
            .clip(MenuTopShape)
            .background(SheetBody)
    ) {
        /* 2.0.2(22)：居中文字 + 右侧 skill close-thin（无圆底、无 grabber、无底部取消键） */
        Box(Modifier.fillMaxWidth().height(48.dp)) {
            Text(
                stringResource(R.string.menu_title),
                Modifier.align(Alignment.Center).padding(bottom = 1.dp),
                color = SheetTitle,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.4.sp,
            )
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 14.dp)
                    .size(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onCancel() },
                contentAlignment = Alignment.Center,
            ) {
                RadioIcon(IconKind.CloseThin, SheetIcon, Modifier.size(20.dp), strokeScale = 1.1f)
            }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, bottom = 12.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(SheetBody)
            ) {
                MenuRow(IconKind.Playing, stringResource(R.string.menu_autoplay), onClick = { onAutoPlay(!autoPlay) }) {
                    SmartisanSwitch(checked = autoPlay) { onAutoPlay(it) }
                }
                MenuRow(IconKind.List, stringResource(R.string.menu_list), stringResource(R.string.count_n, stationCount), onList)
                /* 用频道列表右上角的加号，墨水宽 12.8/24；放到 24dp 槽位后与
                   邻居（列表 15.2/24、信息圈 15.2/24、音符）视觉等大 */
                MenuRow(IconKind.Plus, stringResource(R.string.menu_add), "›", onAdd, iconSize = 24.dp)
                /* game-filled 墨迹 20/24，归一到 15.2/24 与列表/信息圈视觉等大 */
                MenuRow(IconKind.Theme, stringResource(R.string.menu_theme), "›", onTheme, inkHeight = 15.2f)
                MenuRow(IconKind.Info, stringResource(R.string.menu_about), "›", onAbout, divider = false)
            }
        }
    }
}

@Composable
private fun MenuRow(
    kind: IconKind,
    label: String,
    accessory: String? = null,
    onClick: () -> Unit,
    iconSize: Dp = 20.dp,
    inkHeight: Float = 0f,
    divider: Boolean = true,
    trailing: @Composable (() -> Unit)? = null,
) {
    val dividerInk = if (LocalNight.current) Night.Hair else Color(0xFFF0F0F0)
    Row(
        Modifier
            .fillMaxWidth()
            .height(55.dp)
            .clickable { onClick() }
            .drawBehind {
                if (divider) {
                    val h = 0.8.dp.toPx()
                    drawRect(dividerInk, topLeft = Offset(0f, size.height - h), size = Size(size.width, h))
                }
            }
            .padding(start = 4.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(27.dp), contentAlignment = Alignment.Center) {
            RadioIcon(kind, SheetIcon, Modifier.size(iconSize), inkHeight = inkHeight)
        }
        Spacer(Modifier.width(13.dp))
        Text(label, color = SheetInk, fontSize = 14.sp, letterSpacing = 0.35.sp)
        Spacer(Modifier.weight(1f))
        if (trailing != null) {
            trailing()
        } else if (accessory != null) {
            Text(accessory, color = SheetFaint, fontSize = 13.sp, letterSpacing = 0.26.sp)
        }
    }
}

/**
 * smartisan-ui-skill 的 .s-switch：52×24 白胶囊（内阴影 + 0.5dp 描边），
 * 24dp 白瓷圆钮带投影，另一端一颗 9.6dp 指示点（关=灰、开=蓝渐变）。
 */
@Composable
private fun SmartisanSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val pos by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 90, easing = LinearEasing),
        label = "switch",
    )
    val thumbX = lerp((-0.4).dp, 28.4.dp, pos)
    val dotX = lerp(34.5.dp, 7.9.dp, pos)
    val n = LocalNight.current
    val trackOff = if (n) Night.Hair else Color(0xFFF4F4F4)
    val trackBorder = if (n) Color(0xFF4A4F55) else Color(0xFFC6C6C6)
    val dotBorderOff = if (n) Color(0xFF4A4F55) else Color(0xFFE8E8E8)
    val thumbTop = if (n) Color(0xFFC9CCD1) else Color.White
    val thumbBottom = if (n) Color(0xFFB7BAC0) else Color(0xFFF7F7F7)
    val thumbBorder = if (n) Color(0xFF8A8F95) else Color(0xFFC6C6C6)
    Box(
        Modifier
            .width(52.dp)
            .height(24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (n) Night.Sheet else Color.White)
            .drawBehind {
                /* 内阴影（CSS inset 0 4px 12px rgba(0,0,0,.10)）+ 0.5dp 描边 */
                drawRect(
                    Brush.verticalGradient(0f to Color(0x1A000000), 0.55f to Color(0x00000000)),
                )
                val w = 0.5.dp.toPx()
                drawRoundRect(
                    color = trackBorder,
                    topLeft = Offset(w / 2f, w / 2f),
                    size = Size(size.width - w, size.height - w),
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    style = Stroke(w),
                )
            }
            .clickable { onChange(!checked) },
    ) {
        Box(
            Modifier
                .offset(x = dotX, y = 7.2.dp)
                .size(9.6.dp)
                .clip(CircleShape)
                .background(
                    if (checked) Brush.verticalGradient(0f to Color(0xFF9CBCFF), 1f to Color(0xFF7DA7FF))
                    else Brush.verticalGradient(0f to trackOff, 1f to trackOff)
                )
                .drawBehind {
                    val w = 0.5.dp.toPx()
                    drawCircle(
                        color = if (checked) Color(0xFF769DFE) else dotBorderOff,
                        radius = size.minDimension / 2f - w / 2f,
                        style = Stroke(w),
                    )
                }
        )
        Box(
            Modifier
                .offset(x = thumbX, y = (-0.4).dp)
                .size(24.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(Brush.verticalGradient(0f to thumbTop, 1f to thumbBottom))
                .drawBehind {
                    val w = 0.5.dp.toPx()
                    drawCircle(
                        color = thumbBorder,
                        radius = size.minDimension / 2f - w / 2f,
                        style = Stroke(w),
                    )
                }
        )
    }
}

/** 关于页的分隔细线（左右各缩进 18dp）。 */
@Composable
private fun Hairline() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .height(0.8.dp)
            .background(SheetHair)
    )
}

private val SheetTop14 = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)

private fun formatClock(ms: Long): String {
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = ms }
    return "%02d:%02d".format(cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))
}

/**
 * 定时关闭面板，对应 demo 的 .sheet--timer：
 * 48dp 头部（× / 标题 / 对勾）+ 时分秒三列滚轮 + 提示 + 「取消定时」。
 */
@Composable
fun TimerSheet(
    timerEndAt: Long,
    onConfirm: (Int, Int, Int) -> Unit,
    onCancelTimer: () -> Unit,
    onDismiss: () -> Unit,
) {
    val now = System.currentTimeMillis()
    val active = timerEndAt > now
    val left = if (active) ((timerEndAt - now) / 1000L).toInt().coerceAtLeast(0) else 0
    val initH = if (active) left / 3600 else 0
    val initM = if (active) (left % 3600) / 60 else 30
    val initS = if (active) left % 60 else 0
    val rowH = 38.dp
    val n = LocalNight.current
    val headerLine = if (n) Night.Hair else Color(0xFFECECEC)
    val wellTop = if (n) Color(0xFF23262B) else Color(0xFFEDEDED)
    val wellMid = if (n) Color(0xFF282B30) else Color(0xFFF1F1F1)
    val footLine = if (n) Night.Hair else Color(0xFFF2F2F2)
    var hours by remember { mutableIntStateOf(initH) }
    var minutes by remember { mutableIntStateOf(initM) }
    var seconds by remember { mutableIntStateOf(initS) }
    /* 底部小字要显示"预计结束时刻"，所以面板开着时每秒刷新一次当前时间，
       用户拨动滚轮时这一行会立刻跟着变。 */
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .shadow(16.dp, SheetTop14, clip = false, ambientColor = Color(0x5C000000), spotColor = Color(0x5C000000))
            .clip(SheetTop14)
            .background(SheetBody)
    ) {
        /* 头部：56 / 1fr / 56，底边 inset 0 -.8 #ececec */
        Row(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(SheetHeader)
                .drawBehind {
                    val h = 0.8.dp.toPx()
                    drawRect(headerLine, topLeft = Offset(0f, size.height - h), size = Size(size.width, h))
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(56.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.size(32.dp).clip(RoundedCornerShape(6.dp)).clickable { onDismiss() },
                    contentAlignment = Alignment.Center,
                ) {
                    RadioIcon(IconKind.CloseThin, SheetIcon, Modifier.size(20.dp), strokeScale = 1.1f)
                }
            }
            Text(
                stringResource(R.string.timer_title),
                Modifier.weight(1f),
                color = SheetTitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp,
                textAlign = TextAlign.Center,
            )
            Box(Modifier.width(56.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.size(32.dp).clip(RoundedCornerShape(6.dp)).clickable { onConfirm(hours, minutes, seconds) },
                    contentAlignment = Alignment.Center,
                ) {
                    RadioIcon(IconKind.Check, Color(0xFF6190FF), Modifier.size(20.dp), strokeScale = 1.1f)
                }
            }
        }

        /* 主体：浅灰渐变底 */
        Column(
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(0f to wellTop, 0.5f to wellMid, 1f to wellTop)
                )
                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 6.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
            ) {
                listOf(stringResource(R.string.unit_h), stringResource(R.string.unit_m), stringResource(R.string.unit_s)).forEach { label ->
                    Text(
                        label,
                        Modifier.weight(1f),
                        color = SheetSub,
                        fontSize = 11.sp,
                        letterSpacing = 0.9.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            PickerWell(
                rowH = rowH,
                hours = hours,
                minutes = minutes,
                seconds = seconds,
                onHours = { hours = it },
                onMinutes = { minutes = it },
                onSeconds = { seconds = it },
            )
            val totalSec = hours * 3600 + minutes * 60 + seconds
            Text(
                text = if (totalSec > 0) stringResource(R.string.timer_ends_at, formatClock(nowMs + totalSec * 1000L))
                else stringResource(R.string.toast_pick_duration),
                Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                color = SheetSub,
                fontSize = 11.5.sp,
                textAlign = TextAlign.Center,
            )
        }

        /* 底部「取消定时」 */
        Column(
            Modifier
                .fillMaxWidth()
                .background(SheetBody)
                .navigationBarsPadding()
                .padding(vertical = 2.dp)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .then(if (active) Modifier.clickable { onCancelTimer() } else Modifier)
                    .drawBehind {
                        val h = 0.8.dp.toPx()
                        drawRect(footLine, topLeft = Offset(0f, size.height - h), size = Size(size.width, h))
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(R.string.timer_cancel),
                    color = if (active) Color(0xFFE5645A) else Color(0x73E5645A),
                    fontSize = 14.sp,
                )
            }
        }
    }
}

@Composable
private fun PickerWell(
    rowH: Dp,
    hours: Int,
    minutes: Int,
    seconds: Int,
    onHours: (Int) -> Unit,
    onMinutes: (Int) -> Unit,
    onSeconds: (Int) -> Unit,
) {
    val wellH = rowH * 5
    val n = LocalNight.current
    Box(
        Modifier
            .fillMaxWidth()
            .height(wellH)
            .clip(RoundedCornerShape(6.dp))
            .background(if (n) Night.Cell else Color(0xFFEDEDED))
    ) {
        /* 底色 + inset 0 4px 12px rgba(0,0,0,.18) 内阴影（画在数字之下） */
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        Brush.verticalGradient(
                            0f to Color(0x2E000000),
                            1f to Color(0x00000000),
                            endY = 13.dp.toPx(),
                        )
                    )
                    drawRect(
                        Brush.verticalGradient(
                            0f to Color(0x00000000),
                            1f to Color(0x14000000),
                            startY = size.height - 5.dp.toPx(),
                        )
                    )
                }
        )
        /* 选中带：必须画在滚轮文字下方，否则半透明白会糊掉选中的数字 */
        Box(
            Modifier
                .fillMaxWidth()
                .height(rowH)
                .align(Alignment.Center)
                .background(if (n) Color(0x14FFFFFF) else Color(0xA8FFFFFF))
                .drawBehind {
                    drawLine(if (n) Color(0x663A3E44) else Color(0xD9C6C6C8), Offset(0f, 0.4f), Offset(size.width, 0.4f), 0.8f)
                    drawLine(if (n) Color(0x663A3E44) else Color(0xD9C6C6C8), Offset(0f, size.height - 0.4f), Offset(size.width, size.height - 0.4f), 0.8f)
                }
        )
        /* 列分隔线 */
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    val w = size.width / 3f
                    drawLine(if (n) Color(0x663A3E44) else Color(0x66CECECE), Offset(w, 0f), Offset(w, size.height), 1f)
                    drawLine(if (n) Color(0x663A3E44) else Color(0x66CECECE), Offset(w * 2f, 0f), Offset(w * 2f, size.height), 1f)
                }
        )
        Row(Modifier.fillMaxSize()) {
            WheelColumn(24, hours, rowH, { it.toString().padStart(2, '0') }, onHours, Modifier.weight(1f))
            WheelColumn(60, minutes, rowH, { it.toString().padStart(2, '0') }, onMinutes, Modifier.weight(1f))
            WheelColumn(60, seconds, rowH, { it.toString().padStart(2, '0') }, onSeconds, Modifier.weight(1f))
        }
        /* 内阴影 + 外描边 */
        Box(
            Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    drawRoundRect(
                        color = if (n) Night.Hair else Color(0xFFC6C6C8),
                        topLeft = Offset(0.5f, 0.5f),
                        size = Size(size.width - 1f, size.height - 1f),
                        cornerRadius = CornerRadius(6.dp.toPx()),
                        style = Stroke(1.dp.toPx()),
                    )
                }
        )
    }
}

@Composable
private fun WheelColumn(
    count: Int,
    initial: Int,
    rowH: Dp,
    formatter: (Int) -> String,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberLazyListState(initialFirstVisibleItemIndex = initial)
    val fling = rememberSnapFlingBehavior(lazyListState = state)
    val rowPx = with(LocalDensity.current) { rowH.toPx() }
    val center = remember {
        derivedStateOf {
            val extra = if (state.firstVisibleItemScrollOffset > rowPx / 2f) 1 else 0
            (state.firstVisibleItemIndex + extra).coerceIn(0, count - 1)
        }
    }
    val selected = center.value
    LaunchedEffect(state) {
        snapshotFlow { center.value }.collect { onSelected(it) }
    }
    LazyColumn(
        state = state,
        flingBehavior = fling,
        contentPadding = PaddingValues(vertical = rowH * 2),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxHeight()
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.26f to Color.Black,
                        0.74f to Color.Black,
                        1f to Color.Transparent,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            },
    ) {
        items(count) { index ->
            val distance = kotlin.math.abs(index - selected)
            Box(Modifier.fillMaxWidth().height(rowH), contentAlignment = Alignment.Center) {
                Text(
                    formatter(index),
                    color = when {
                        distance == 0 -> if (LocalNight.current) Night.Ink else Color(0xFF55585C)
                        distance >= 2 -> if (LocalNight.current) Night.Faint else Color(0xFFC4C4C6)
                        else -> if (LocalNight.current) Night.Sub else Color(0xFFB3B3B5)
                    },
                    fontSize = if (distance == 0) 19.sp else 16.sp,
                    fontWeight = if (distance == 0) FontWeight.Medium else FontWeight.Normal,
                )
            }
        }
    }
}

/** 关于面板，对应 demo 的 .sheet--about：图标头 + 开放源代码许可 + 「知道了」。 */
@Composable
fun AboutSheet(onDismiss: () -> Unit) {
    val uri = LocalUriHandler.current
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(24.dp, SheetTop14, clip = false, ambientColor = Color(0x61000000), spotColor = Color(0x61000000))
            .clip(SheetTop14)
            .background(SheetBody)
    ) {
        Box(Modifier.fillMaxWidth().height(48.dp)) {
            Text(
                stringResource(R.string.about_title),
                Modifier.align(Alignment.Center).padding(bottom = 1.dp),
                color = SheetTitle,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.4.sp,
            )
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 14.dp)
                    .size(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center,
            ) {
                RadioIcon(IconKind.CloseThin, SheetIcon, Modifier.size(20.dp), strokeScale = 1.1f)
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .background(SheetBody)
                .padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.app_icon_about),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .shadow(
                        elevation = 9.dp,
                        shape = RoundedCornerShape(15.dp),
                        clip = false,
                        ambientColor = Color(0x334A3C25),
                        spotColor = Color(0x334A3C25),
                    )
                    .clip(RoundedCornerShape(15.dp)),
            )
            Spacer(Modifier.width(14.dp))
            Column {
                Text("T Radio", color = SheetInk, fontSize = 17.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.68.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "v" + BuildConfig.VERSION_NAME + " • Blooming298K",
                    color = SheetSub,
                    fontSize = 12.sp,
                )
            }
        }
        Text(
            stringResource(R.string.about_licenses),
            Modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 7.dp),
            color = SheetSub,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.5.sp,
        )
        val line = if (LocalNight.current) Night.Hair else Color(0xFFEDEDED)
        val line2 = if (LocalNight.current) Night.Hair else Color(0xFFF2F2F2)
        Column(
            Modifier
                .fillMaxWidth()
                .background(SheetBody)
                .drawBehind {
                    val h = 0.8.dp.toPx()
                    drawRect(line, size = Size(size.width, h))
                    drawRect(line2, topLeft = Offset(0f, size.height - h), size = Size(size.width, h))
                }
        ) {
            LicenseRow(
                name = "Smartisan UI Skill",
                url = "https://github.com/lemonteaau/smartisan-ui-skill",
                onClick = { uri.openUri("https://github.com/lemonteaau/smartisan-ui-skill") },
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(0.8.dp)
                    .background(SheetCell)
            )
            LicenseRow(
                name = "Digital Numbers Font",
                url = "https://github.com/s-a/digital-numbers-font",
                onClick = { uri.openUri("https://github.com/s-a/digital-numbers-font") },
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(0.8.dp)
                    .background(SheetCell)
            )
            LicenseRow(
                name = "Terrarum Sans Bitmap",
                url = "https://github.com/curioustorvald/Terrarum-sans-bitmap",
                onClick = { uri.openUri("https://github.com/curioustorvald/Terrarum-sans-bitmap") },
            )
        }
        Spacer(Modifier.navigationBarsPadding().height(12.dp))
    }
}

@Composable
private fun LicenseRow(name: String, url: String, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(start = 18.dp, end = 18.dp, top = 11.dp, bottom = 12.dp)
    ) {
        Text(name, color = SheetInk, fontSize = 14.sp, lineHeight = 19.sp, letterSpacing = 0.14.sp)
        Spacer(Modifier.height(2.dp))
        Text(url, color = SheetSub, fontSize = 11.sp, lineHeight = 15.sp)
    }
}


/** 2.0.2(23)：界面主题 dialog —— skill .s-dialog（12dp 圆角、48dp 灰头、18sp/700 居中标题）
 *  + .s-radio-item（48dp 行、22dp  radio、0.8dp 分隔）+ skill Dialog Action 单主操作「确定」（手动确定）。 */
@Composable
fun ThemeDialog(current: Int, onConfirm: (Int) -> Unit) {
    var sel by remember(current) { mutableStateOf(current) }
    /* m16567：配色在 dialog 入场时冻结——退场淡出期间不随全局亮暗切换换色，消除暗→亮闪白 */
    val nightNow = LocalNight.current
    val n = remember { nightNow }
    val body = if (n) Night.Sheet else Color.White
    val header = if (n) Night.Header else Color(0xFFFAFAFA)
    val hair = if (n) Night.Hair else Color(0xFFEDEDED)
    val title = if (n) Night.Title else Color(0xFF636363)
    val ink = if (n) Night.Ink else Color(0xFF333333)
    /* m16645：skill Dialog Action Button 配色（253:1049） */
    val actionBg = if (n) Night.Cell else Color(0xFFF7F7F7)
    val actionPressed = if (n) Night.Hair else Color(0xFFDFDFDF)
    val actionHair = if (n) Night.Hair else Color(0xFFE8E8E8)
    val actionHairPressed = if (n) Color(0xFF4A4E55) else Color(0xFFD5D5D5)
    val actionText = if (n) Color(0xFF95AFE5) else Color(0xFF5E80D0)
    val radioBase = if (n) Night.Cell else Color(0xFFECECEC)
    val radioRing = if (n) Night.Hair else Color(0xFFECECEC)
    Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        /* m16645：Action 组 drop-shadow 0 4px 2.1px rgba(0,0,0,.07) 自绘（软件渲染下 elevation 影不绘制） */
        Box(Modifier.matchParentSize().drawBehind {
            drawRoundRect(Color(0x0F000000), topLeft = Offset(0f, 5.dp.toPx()), size = Size(size.width, size.height), cornerRadius = CornerRadius(13.dp.toPx()))
            drawRoundRect(Color(0x12000000), topLeft = Offset(0f, 4.dp.toPx()), size = Size(size.width, size.height), cornerRadius = CornerRadius(12.dp.toPx()))
        })
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(body)
        ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(header)
                .drawBehind {
                    drawLine(hair, Offset(0f, size.height), Offset(size.width, size.height), 0.8.dp.toPx())
                },
            contentAlignment = Alignment.Center,
        ) {
            Text(stringResource(R.string.menu_theme), color = title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        listOf(stringResource(R.string.theme_system), stringResource(R.string.theme_light), stringResource(R.string.theme_dark)).forEachIndexed { i, label ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clickable { sel = i }
                    .padding(horizontal = 16.dp)
                    .drawBehind {
                        if (i > 0) drawLine(hair, Offset(0f, 0f), Offset(size.width, 0f), 0.8.dp.toPx())
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(radioBase)
                        .border(0.4.dp, Color(0x14000000), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                if (sel == i) Brush.verticalGradient(listOf(Color(0xFF95AFE5), Color(0xFF6889DA)))
                                else Brush.verticalGradient(listOf(Color(0xFFFBFBFB), Color(0xFFF1F1F1)))
                            )
                            .border(0.4.dp, if (sel == i) Color(0xFF5671C9) else radioRing, CircleShape)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(label, color = ink, fontSize = 14.sp, modifier = Modifier.weight(1f))
            }
        }
        /* m16645：skill Dialog Action Group 单主操作——高 54、底 #f7f7f7、顶线 0.8 #e8e8e8、
           14sp/700 #5e80d0；下圆角随卡片 12；pressed 底 #dfdfdf、顶线 #d5d5d5 */
        val interaction = remember { MutableInteractionSource() }
        val pressed by interaction.collectIsPressedAsState()
        Box(
            Modifier
                .fillMaxWidth()
                .height(54.dp)
                .background(if (pressed) actionPressed else actionBg)
                .drawBehind {
                    drawLine(if (pressed) actionHairPressed else actionHair, Offset(0f, 0f), Offset(size.width, 0f), 0.8.dp.toPx())
                }
                .clickable(interactionSource = interaction, indication = null) { onConfirm(sel) },
            contentAlignment = Alignment.Center,
        ) {
            Text(stringResource(R.string.confirm), color = actionText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        }
    }
}


