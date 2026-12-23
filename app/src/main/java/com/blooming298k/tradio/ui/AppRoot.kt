package com.blooming298k.tradio.ui

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.blooming298k.tradio.R
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.blooming298k.tradio.AppScreen
import com.blooming298k.tradio.RadioViewModel
import com.blooming298k.tradio.Sheet
import com.blooming298k.tradio.ToastMsg
import com.blooming298k.tradio.UiState

/** skill 的升降动效：二级页/弹层从底部升起 300ms、落下 250ms，下层页面保持不动。 */
private const val PAGE_ENTER_MS = 300
private const val PAGE_EXIT_MS = 250
private const val SHEET_ENTER_MS = 300
private const val SHEET_EXIT_MS = 250
private val PageRise = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
private val PageFall = CubicBezierEasing(0.32f, 0f, 0.67f, 0f)
private val SheetRise = CubicBezierEasing(0.5f, 1f, 0.89f, 1f)
private val SheetFall = CubicBezierEasing(0.11f, 0f, 0.5f, 0f)

@Composable
fun AppRoot(state: UiState, vm: RadioViewModel) {
    // 系统返回键：先关弹层，再加台/列表退回上一级
    androidx.activity.compose.BackHandler(enabled = state.sheet != null || state.screen != AppScreen.Home) {
        when {
            state.sheet != null -> vm.dismissSheet()
            state.screen == AppScreen.Add -> vm.closeAdd()
            else -> vm.backHome()
        }
    }

    // 沉浸式状态栏 / 导航栏：主页是深蓝机身 → 浅色图标；列表/加台是白纸 → 深色图标
    val night = LocalNight.current
    val darkIcons = !night && state.screen != AppScreen.Home && state.sheet == null
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = darkIcons
            isAppearanceLightNavigationBars = darkIcons
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to Palette.BodyHi,
                    0.4f to Palette.Body,
                    1f to Palette.BottomLo,
                )
            )
    ) {
        /* 分层：主页常驻底层；列表/加台各自从底部升起，落下时收回底部，主页全程不动。 */
        Box(Modifier.fillMaxSize()) {
            HomeScreen(
                state = state,
                onPlayPause = vm::togglePlayback,
                onNext = vm::nextStation,
                onPrev = vm::previousStation,
                onFavorite = vm::toggleFavorite,
                onTimer = { vm.showSheet(Sheet.Timer) },
                onOpenMenu = { vm.showSheet(Sheet.Menu) },
                onVolume = vm::setVolume,
            )
            AnimatedVisibility(
                visible = state.screen == AppScreen.List,
                enter = slideInVertically(tween(PAGE_ENTER_MS, easing = PageRise)) { it },
                exit = slideOutVertically(tween(PAGE_EXIT_MS, easing = PageFall)) { it },
            ) {
                ListScreen(
                    state = state,
                    onBack = vm::backHome,
                    onAdd = { vm.openAdd() },
                    onSelect = vm::selectStation,
                    onFavorite = { vm.toggleFavorite(it.id) },
                    onEdit = { vm.openAdd(it) },
                    onDelete = { vm.deleteStation(it) },
                    onDeleteMany = { vm.deleteStations(it) },
                )
            }
            AnimatedVisibility(
                visible = state.screen == AppScreen.Add,
                enter = slideInVertically(tween(PAGE_ENTER_MS, easing = PageRise)) { it },
                exit = slideOutVertically(tween(PAGE_EXIT_MS, easing = PageFall)) { it },
            ) {
                AddScreen(
                    editing = state.editing,
                    onBack = vm::closeAdd,
                    onSave = { name, freq, url ->
                        val value = freq.trim().toDoubleOrNull()
                        if (value == null) {
                            vm.toastRes(R.string.toast_bad_freq)
                        } else {
                            vm.saveStation(state.editing, name, value, url)
                        }
                    },
                )
            }
        }

        SheetLayer(state = state, vm = vm)
        ToastHost(state.toast)
    }
}

/** skill .s-toast：12/16 内边距、14sp/700 棕字 #AD8A67、奶油渐变底、0.4dp #D2B89C 边、6dp 圆角、距底 78dp、200ms 淡入。 */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.ToastHost(msg: ToastMsg?) {
    var last by remember { mutableStateOf<ToastMsg?>(null) }
    if (msg != null) last = msg
    val alpha by animateFloatAsState(
        targetValue = if (msg != null) 1f else 0f,
        animationSpec = tween(200),
        label = "toast-fade",
    )
    val m = last ?: return
    if (msg == null && alpha <= 0.01f) return
    Box(
        Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(bottom = 78.dp)
            .graphicsLayer { this.alpha = alpha }
    ) {
        Text(
            m.text,
            Modifier
                .background(
                    Brush.verticalGradient(listOf(Color(0xFFFCF6E6), Color(0xFFFCF3DC))),
                    RoundedCornerShape(6.dp),
                )
                .border(0.4.dp, Color(0xFFD2B89C), RoundedCornerShape(6.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            color = Color(0xFFAD8A67),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** 弹层：遮罩淡入 + 面板从底部滑入。
 *  2.0.2(23)：更多→关于 / 更多→主题 dialog 时，更多面板保持不动（下层页面不动），
 *  关于自底部升起 300ms、落下 250ms；主题 dialog 走 skill s-dialog-in（120ms scale .88→1）。 */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.SheetLayer(state: UiState, vm: RadioViewModel) {
    val sheet = state.sheet
    val visible = sheet != null

    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.fillMaxSize(),
        enter = fadeIn(tween(SHEET_ENTER_MS)),
        exit = fadeOut(tween(SHEET_EXIT_MS)),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color(0x9903060F))
                .pointerInput(Unit) {
                    detectTapGestures { vm.dismissSheet() }
                }
        )
    }

    val sheetSlideEnter = slideInVertically(tween(SHEET_ENTER_MS, easing = SheetRise)) { it }
    val sheetSlideExit = slideOutVertically(tween(SHEET_EXIT_MS, easing = SheetFall)) { it }

    /* 更多面板：关于叠在它上面时保持可见；主题 dialog 弹出时收起，避免叠底 */
    AnimatedVisibility(
        visible = sheet == Sheet.Menu || sheet == Sheet.About,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = sheetSlideEnter,
        exit = sheetSlideExit,
    ) {
        MenuSheet(
            stationCount = state.stations.size,
            autoPlay = state.autoPlay,
            onAutoPlay = vm::setAutoPlay,
            onList = vm::openList,
            onAdd = { vm.openAdd() },
            onTheme = { vm.showSheet(Sheet.Theme) },
            onAbout = { vm.showSheet(Sheet.About) },
            onCancel = vm::dismissSheet,
        )
    }

    AnimatedVisibility(
        visible = sheet == Sheet.Timer,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = sheetSlideEnter,
        exit = sheetSlideExit,
    ) {
        TimerSheet(
            timerEndAt = state.timerEndAt,
            onConfirm = { hour, minute, second ->
                val total = hour * 3600 + minute * 60 + second
                if (total <= 0) {
                    vm.toastRes(R.string.toast_pick_duration)
                } else {
                    vm.setTimer(total)
                    vm.dismissSheet()
                }
            },
            onCancelTimer = {
                vm.cancelTimer()
                vm.dismissSheet()
            },
            onDismiss = vm::dismissSheet,
        )
    }

    AnimatedVisibility(
        visible = sheet == Sheet.About,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = sheetSlideEnter,
        exit = sheetSlideExit,
    ) {
        AboutSheet(onDismiss = vm::dismissSheet)
    }

    AnimatedVisibility(
        visible = sheet == Sheet.Theme,
        modifier = Modifier.align(Alignment.Center),
        enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.88f, animationSpec = tween(120)),
        exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.92f, animationSpec = tween(160)),
    ) {
        ThemeDialog(current = state.themeMode, onConfirm = vm::setThemeMode)
    }
}
