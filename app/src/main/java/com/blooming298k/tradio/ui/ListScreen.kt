package com.blooming298k.tradio.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import com.blooming298k.tradio.R
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blooming298k.tradio.UiState
import com.blooming298k.tradio.data.Station
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/* ---- 与网页 demo 的列表页逐项对齐的色值 ---- */
private val BandBg: Color @Composable get() = if (LocalNight.current) Night.Cell else Color(0xFFF0F0F0)
private val BandLine: Color @Composable get() = if (LocalNight.current) Night.Hair else Color(0xFFE0E0E0)
private val BandInk: Color @Composable get() = if (LocalNight.current) Night.Sub else Color(0xFF7F7F7F)
private val BandCountInk: Color @Composable get() = if (LocalNight.current) Night.Faint else Color(0xFF9D9D9D)
private val RowHair: Color @Composable get() = if (LocalNight.current) Night.Hair else Color(0xFFF0F0F0)
private val FreqInk: Color @Composable get() = if (LocalNight.current) Night.Ink else Color(0xFF333333)
private val NameInk: Color @Composable get() = if (LocalNight.current) Night.Sub else Color(0xFF7F7F7F)
private val NameInkCurrent: Color @Composable get() = if (LocalNight.current) Night.Title else Color(0xFF5C5C5C)
private val EditInk: Color @Composable get() = if (LocalNight.current) Night.Faint else Color(0xFFB2B2B2)
private val FavIdle: Color @Composable get() = if (LocalNight.current) Color(0xFF5A6068) else Color(0xFFC9CDD4)
private val CurrentBg: Color @Composable get() = if (LocalNight.current) Color(0xFF2F3A4E) else Color(0xFFE7EDFD)
private val AccentRed = Color(0xFFE56258)
private val SwipeTop = Color(0xFFD85A4D)
private val SwipeBottom = Color(0xFFBC3C33)
private val SelectBg: Color @Composable get() = if (LocalNight.current) Color(0xFF2C3A52) else Color(0xFFE5EEFF)
private val ListBody: Color @Composable get() = if (LocalNight.current) Night.Page else Color.White
private val ListIcon: Color @Composable get() = if (LocalNight.current) Night.Sub else Color(0xFF8C8C8C)
private val ListTitle: Color @Composable get() = if (LocalNight.current) Night.Title else Color(0xFF636363)
private val ListFaint: Color @Composable get() = if (LocalNight.current) Night.Faint else Color(0xFFC4C4C4)

@Composable
fun ListScreen(
    state: UiState,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onSelect: (Station) -> Unit,
    onFavorite: (Station) -> Unit = {},
    onEdit: (Station) -> Unit = {},
    onDelete: (Station) -> Unit = {},
    onDeleteMany: (Set<String>) -> Unit = {},
) {
    val favorites = state.stations.filter { it.favorite }
    val others = state.stations.filterNot { it.favorite }
    val navInset = with(LocalDensity.current) {
        WindowInsets.navigationBars.getBottom(this).toDp()
    }
    /* 多选删除：长按任意行进入编辑态；顶栏换成 close / 垃圾桶（skill 图七）。 */
    var selecting by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(setOf<String>()) }
    /* 右滑托盘同一时刻只允许打开一个 */
    var openId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(state.stations) {
        val ids = state.stations.map { it.id }.toSet()
        selected = selected.filter { it in ids }.toSet()
        if (openId != null && openId !in ids) openId = null
        if (selected.isEmpty() && selecting) selecting = false
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(ListBody)
            .statusBarsPadding()
    ) {
        ListAppBar(
            title = if (selecting) stringResource(R.string.selected_n, selected.size) else stringResource(R.string.list_title),
            selecting = selecting,
            canDelete = selected.isNotEmpty(),
            onBack = onBack,
            onAdd = onAdd,
            onCloseSelect = { selecting = false; selected = emptySet(); openId = null },
            onDeleteSelected = {
                onDeleteMany(selected)
                selecting = false
                selected = emptySet()
            },
        )
        LazyColumn(Modifier.fillMaxSize()) {
            item { SectionBand(stringResource(R.string.band_fav), favorites.size) }
            items(favorites, key = { it.id }) { station ->
                StationRow(
                    station = station,
                    current = station.id == state.currentId,
                    selecting = selecting,
                    checked = station.id in selected,
                    open = openId == station.id,
                    onOpenChange = { isOpen -> openId = if (isOpen) station.id else null },
                    onSelect = { onSelect(station) },
                    onFavorite = { onFavorite(station) },
                    onEdit = { onEdit(station) },
                    onDelete = { onDelete(station) },
                    onToggleCheck = {
                        selected = if (station.id in selected) selected - station.id else selected + station.id
                    },
                    onLongPress = {
                        selecting = true
                        openId = null
                        selected = selected + station.id
                    },
                )
            }
            if (favorites.isEmpty()) {
                item { EmptyRow(stringResource(R.string.empty_fav)) }
            }
            item { SectionBand(stringResource(R.string.band_all), others.size) }
            items(others, key = { it.id }) { station ->
                StationRow(
                    station = station,
                    current = station.id == state.currentId,
                    selecting = selecting,
                    checked = station.id in selected,
                    open = openId == station.id,
                    onOpenChange = { isOpen -> openId = if (isOpen) station.id else null },
                    onSelect = { onSelect(station) },
                    onFavorite = { onFavorite(station) },
                    onEdit = { onEdit(station) },
                    onDelete = { onDelete(station) },
                    onToggleCheck = {
                        selected = if (station.id in selected) selected - station.id else selected + station.id
                    },
                    onLongPress = {
                        selecting = true
                        openId = null
                        selected = selected + station.id
                    },
                )
            }
            item { Spacer(Modifier.height(28.dp + navInset)) }
        }
    }
}

@Composable
private fun ListAppBar(
    title: String,
    selecting: Boolean,
    canDelete: Boolean,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onCloseSelect: () -> Unit,
    onDeleteSelected: () -> Unit,
) {
    val hair = if (LocalNight.current) Night.Hair else Color(0xFFD8D8D8)
    Box(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(ListBody)
            .drawBehind {
                drawLine(
                    hair,
                    Offset(0f, size.height - 0.7f),
                    Offset(size.width, size.height - 0.7f),
                    1.3f,
                )
            }
            .padding(horizontal = 14.dp)
    ) {
        if (selecting) {
            ListBadge(IconKind.Close, Modifier.align(Alignment.CenterStart), onCloseSelect)
        } else {
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .size(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onBack() },
                contentAlignment = Alignment.Center,
            ) {
                RadioIcon(IconKind.Back, ListIcon, Modifier.size(20.dp), strokeScale = 1.1f)
            }
        }
        Text(
            text = title,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 1.dp),
            color = ListTitle,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )
        if (selecting) {
            ListBadge(
                IconKind.Trash,
                Modifier.align(Alignment.CenterEnd),
                onDeleteSelected,
                enabled = canDelete,
            )
        } else {
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .size(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onAdd() },
                contentAlignment = Alignment.Center,
            ) {
                RadioIcon(IconKind.Plus, ListIcon, Modifier.size(20.dp), strokeScale = 1.2f)
            }
        }
    }
}

/** 2.0.2(22)：编辑态顶栏图标与频道列表顶栏同质感——20dp 描边、无圆底。 */
@Composable
private fun ListBadge(
    kind: IconKind,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    Box(
        modifier
            .size(32.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        RadioIcon(
            kind,
            if (enabled) ListIcon else ListFaint,
            Modifier.size(20.dp),
            strokeScale = 1.1f,
        )
    }
}

/** skill .s-check：22dp 圆，选中蓝底白勾、未选白底灰环。 */
@Composable
private fun SelectCheck(checked: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(
                if (checked) Brush.verticalGradient(listOf(Color(0xFF6B97FF), Color(0xFF5A87F5)))
                else Brush.verticalGradient(listOf(if (LocalNight.current) Night.Cell else Color.White, if (LocalNight.current) Night.Cell else Color.White))
            )
            .border(1.2.dp, if (checked) Color(0xFF4F7FF0) else if (LocalNight.current) Color(0xFF5A6068) else Color(0xFFC9C9C9), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) RadioIcon(IconKind.Check, Color.White, Modifier.size(12.dp), strokeScale = 1.6f)
    }
}
@Composable
private fun SectionBand(title: String, count: Int) {
    val bandLine = BandLine
    Row(
        Modifier
            .fillMaxWidth()
            .height(34.dp)
            .background(BandBg)
            .drawBehind {
                val h = 0.8.dp.toPx()
                drawRect(bandLine, size = Size(size.width, h))
                drawRect(bandLine, topLeft = Offset(0f, size.height - h), size = Size(size.width, h))
            }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            title,
            color = BandInk,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.6.sp,
        )
        Text(count.toString(), color = BandCountInk, fontSize = 11.5.sp)
    }
}

@Composable
private fun EmptyRow(text: String) {
    val rowHair = RowHair
    Box(
        Modifier
            .fillMaxWidth()
            .background(ListBody)
            .drawBehind {
                drawLine(
                    rowHair,
                    Offset(0f, size.height - 0.4f),
                    Offset(size.width, size.height - 0.4f),
                    0.8f,
                )
            }
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        Text(text, color = BandCountInk, fontSize = 11.5.sp, letterSpacing = 0.35.sp)
    }
}

/**
 * 列表行：左侧星标（编辑态换成 check 圆）、中间「频率 / 电台名」、右侧铅笔；
 * 行可以向右滑出 92dp 的红色删除面，但同一时刻只允许一行滑开。
 */
@Composable
private fun StationRow(
    station: Station,
    current: Boolean,
    selecting: Boolean,
    checked: Boolean,
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    onSelect: () -> Unit,
    onFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleCheck: () -> Unit,
    onLongPress: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val rowHair = RowHair
    val offset = remember(station.id) { Animatable(0f) }
    val maxSwipe = with(LocalDensity.current) { 92.dp.toPx() }
    /* 别的行滑开时，这一行自动收回 */
    LaunchedEffect(open) {
        if (!open) offset.animateTo(0f, tween(200))
    }

    Box(
        Modifier
            .fillMaxWidth()
            .height(74.dp)
    ) {
        // 背后的删除面
        Column(
            Modifier
                .fillMaxHeight()
                .width(92.dp)
                .background(Brush.verticalGradient(listOf(SwipeTop, SwipeBottom)))
                .clickable(enabled = !selecting) { onDelete() },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            RadioIcon(IconKind.Trash, Color(0xFFF7E6E1), Modifier.size(18.dp), strokeScale = 1.05f)
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.swipe_delete), color = Color(0xFFF7E6E1), fontSize = 10.5.sp, letterSpacing = 0.85.sp)
        }

        Row(
            Modifier
                .fillMaxSize()
                .offset { IntOffset(offset.value.roundToInt(), 0) }
                .background(
                    when {
                        checked -> SelectBg
                        current -> CurrentBg
                        else -> ListBody
                    }
                )
                .drawBehind {
                    drawLine(
                        rowHair,
                        Offset(0f, size.height - 0.4f),
                        Offset(size.width, size.height - 0.4f),
                        0.8f,
                    )
                    if (current && !checked) {
                        drawRect(AccentRed, size = Size(3.dp.toPx(), size.height))
                    }
                }
                .pointerInput(station.id, selecting) {
                    if (selecting) return@pointerInput
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, drag ->
                            change.consume()
                            scope.launch {
                                offset.snapTo((offset.value + drag).coerceIn(0f, maxSwipe))
                            }
                        },
                        onDragEnd = {
                            scope.launch {
                                val isOpen = offset.value > maxSwipe * 0.5f
                                offset.animateTo(if (isOpen) maxSwipe else 0f, tween(200))
                                onOpenChange(isOpen)
                            }
                        },
                        onDragCancel = {
                            scope.launch { offset.animateTo(0f, tween(200)) }
                            onOpenChange(false)
                        },
                    )
                }
                .combinedClickable(
                    onLongClick = onLongPress,
                    onClick = {
                        when {
                            selecting -> onToggleCheck()
                            open -> onOpenChange(false)
                            else -> onSelect()
                        }
                    },
                )
                .padding(start = 17.dp, end = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .width(33.dp)
                    .height(38.dp)
                    .clickable(enabled = !selecting) { onFavorite() },
                contentAlignment = Alignment.CenterStart,
            ) {
                if (selecting) {
                    SelectCheck(checked = checked, modifier = Modifier.size(22.dp))
                } else {
                    ListStar(
                        filled = station.favorite,
                        tint = if (station.favorite) AccentRed else FavIdle,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = station.freqText,
                    color = FreqInk,
                    fontSize = 21.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.25.sp,
                    maxLines = 1,
                )
                Text(
                    text = station.name,
                    color = if (current) NameInkCurrent else NameInk,
                    fontSize = 11.5.sp,
                    lineHeight = 13.sp,
                    letterSpacing = 0.23.sp,
                    modifier = Modifier.padding(top = 1.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!selecting) {
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .width(28.dp)
                        .height(38.dp)
                        .clickable { onEdit() },
                    contentAlignment = Alignment.Center,
                ) {
                    RadioIcon(IconKind.Pencil, EditInk, Modifier.size(19.dp), strokeScale = 1.05f)
                }
            }
        }
    }
}
