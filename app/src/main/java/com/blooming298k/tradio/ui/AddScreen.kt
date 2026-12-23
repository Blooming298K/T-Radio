package com.blooming298k.tradio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blooming298k.tradio.data.Station

/* 加台 / 编辑页：照 radio-demo 的「纸面白卡片 + 描边输入井 + 底部蓝色主按钮」复刻 */

private val PageBg: Color @Composable get() = if (LocalNight.current) Night.Page else Color(0xFFF0F0F0)
private val AddCard: Color @Composable get() = if (LocalNight.current) Night.Header else Color.White
private val AddIcon: Color @Composable get() = if (LocalNight.current) Night.Sub else Color(0xFF8C8C8C)
private val AddTitle: Color @Composable get() = if (LocalNight.current) Night.Title else Color(0xFF636363)
private val CardBorder: Color @Composable get() = if (LocalNight.current) Night.Hair else Color(0xFFE0E0E0)
private val LabelInk: Color @Composable get() = if (LocalNight.current) Night.Sub else Color(0xFF7F7F7F)
private val SmallInk: Color @Composable get() = if (LocalNight.current) Night.Faint else Color(0xFF9D9D9D)
private val WellBorder: Color @Composable get() = if (LocalNight.current) Color(0xFF4A4F55) else Color(0xFFDEDEDE)
private val WellBorderFocus = Color(0xFF3F68E2)
private val WellRing = Color(0x1F3F68E2)
private val InputInk: Color @Composable get() = if (LocalNight.current) Night.Ink else Color(0xFF333333)
private val PlaceholderInk: Color @Composable get() = if (LocalNight.current) Night.Faint else Color(0xFFBCBCBC)
private val UnitInk: Color @Composable get() = if (LocalNight.current) Night.Sub else Color(0xFF9D9D9D)
private val UrlInk: Color @Composable get() = if (LocalNight.current) Night.Title else Color(0xFF5C5C5C)
private val Hair: Color @Composable get() = if (LocalNight.current) Night.Hair else Color(0xFFD8D8D8)
private val SaveTop = Color(0xFF5B87EB)
private val SaveMid = Color(0xFF5883EB)
private val SaveEnd = Color(0xFF4F79E3) // .s-btn 只用两档渐变，保留备用
private val SaveInkShadow = Color(0x61233882)
private val SaveBorder = Color(0xFF3F68E2)
private val ErrorBorder: Color @Composable get() = if (LocalNight.current) Color(0xFF6E4A44) else Color(0xFFF0C3BC)
private val ErrorBg: Color @Composable get() = if (LocalNight.current) Color(0xFF3A2A28) else Color(0xFFFDF0EE)
private val ErrorInk: Color @Composable get() = if (LocalNight.current) Color(0xFFE08A80) else Color(0xFFC9483B)

@Composable
fun AddScreen(
    editing: Station?,
    onBack: () -> Unit,
    onSave: (String, String, String) -> Unit,
) {
    var name by remember(editing?.id) { mutableStateOf(editing?.name ?: "") }
    var freq by remember(editing?.id) {
        mutableStateOf(editing?.frequency?.let { Station.formatFrequency(it) } ?: "")
    }
    var url by remember(editing?.id) { mutableStateOf(editing?.url ?: "") }
    var error by remember(editing?.id) { mutableStateOf<String?>(null) }

    val nameFocus = remember { FocusRequester() }
    val freqFocus = remember { FocusRequester() }
    val urlFocus = remember { FocusRequester() }

    val errName = stringResource(R.string.err_name)
    val errFreq = stringResource(R.string.err_freq)
    val errUrl = stringResource(R.string.err_url)
    val errScheme = stringResource(R.string.err_url_scheme)

    fun submit() {
        val trimmedName = name.trim()
        val value = freq.trim().toDoubleOrNull()
        val trimmedUrl = url.trim()
        when {
            trimmedName.isEmpty() -> {
                error = errName
                runCatching { nameFocus.requestFocus() }
            }
            value == null || value < Station.MIN_FREQ || value > Station.MAX_FREQ -> {
                error = errFreq
                runCatching { freqFocus.requestFocus() }
            }
            trimmedUrl.isEmpty() -> {
                error = errUrl
                runCatching { urlFocus.requestFocus() }
            }
            !trimmedUrl.startsWith("http://") && !trimmedUrl.startsWith("https://") -> {
                error = errScheme
                runCatching { urlFocus.requestFocus() }
            }
            else -> {
                error = null
                onSave(trimmedName.take(30), Station.formatFrequency(value), trimmedUrl)
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(PageBg)
    ) {
        AddAppBar(title = if (editing == null) stringResource(R.string.add_title) else stringResource(R.string.edit_title), onBack = onBack)
        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 16.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 3.dp,
                        shape = RoundedCornerShape(12.dp),
                        clip = false,
                        ambientColor = Color(0x0D000000),
                        spotColor = Color(0x0D000000),
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .background(AddCard)
                    .border(0.8.dp, CardBorder, RoundedCornerShape(12.dp))
                    .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 20.dp)
            ) {
                WellField(
                    label = stringResource(R.string.field_name),
                    value = name,
                    onValueChange = { name = it.take(30) },
                    placeholder = stringResource(R.string.ph_name),
                    focusRequester = nameFocus,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                    fontSize = 15.sp,
                    topMargin = 0,
                )
                WellField(
                    label = stringResource(R.string.field_freq),
                    small = "87 – 108 MHz",
                    value = freq,
                    onValueChange = { input ->
                        freq = input.filter { it.isDigit() || it == '.' }.take(5)
                    },
                    placeholder = "98.6",
                    focusRequester = freqFocus,
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next,
                    fontSize = 16.sp,
                    trailingUnit = "MHz",
                )
                WellField(
                    label = stringResource(R.string.field_url),
                    value = url,
                    onValueChange = { url = it },
                    placeholder = "https://example.com/live.m3u8",
                    focusRequester = urlFocus,
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Done,
                    fontSize = 15.sp,
                )
                error?.let { message ->
                    Text(
                        text = message,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ErrorBg)
                            .border(0.8.dp, ErrorBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 11.dp, vertical = 9.dp),
                        color = ErrorInk,
                        fontSize = 11.sp,
                        lineHeight = 16.5.sp,
                    )
                }
            }
        }
        val cardLine = CardBorder
        Column(
            Modifier
                .fillMaxWidth()
                .background(PageBg)
                .drawBehind {
                    val w = 0.8.dp.toPx()
                    drawLine(
                        color = cardLine,
                        start = Offset(0f, w / 2f),
                        end = Offset(size.width, w / 2f),
                        strokeWidth = w,
                    )
                }
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 14.dp),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.verticalGradient(0f to SaveTop, 1f to SaveMid))
                        .border(0.8.dp, SaveBorder, RoundedCornerShape(10.dp))
                        .clickable { submit() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.save),
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun AddAppBar(title: String, onBack: () -> Unit) {
    val hair = Hair
    Box(
        Modifier
            .fillMaxWidth()
            .background(PageBg)
            .statusBarsPadding()
            .height(48.dp)
            .drawBehind {
                drawLine(hair, Offset(0f, size.height - 0.4f), Offset(size.width, size.height - 0.4f), 0.8.dp.toPx())
            }
            .padding(horizontal = 14.dp)
    ) {
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .size(32.dp)
                .clip(RoundedCornerShape(6.dp))
                .clickable { onBack() },
            contentAlignment = Alignment.Center,
        ) {
            RadioIcon(IconKind.Back, AddIcon, Modifier.size(20.dp), strokeScale = 1.1f)
        }
        Text(
            text = title,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 1.dp),
            color = AddTitle,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun WellField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    focusRequester: FocusRequester,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    fontSize: TextUnit,
    small: String? = null,
    textColor: Color = InputInk,
    mono: Boolean = false,
    trailingUnit: String? = null,
    topMargin: Int = 17,
) {
    var focused by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxWidth().padding(top = topMargin.dp)) {
        Row(
            Modifier.padding(start = 2.dp, end = 2.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                label,
                color = LabelInk,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.46.sp,
            )
            if (small != null) {
                Spacer(Modifier.width(4.dp))
                Text(
                    small,
                    color = SmallInk,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 0.46.sp,
                )
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(46.dp)
                .drawBehind {
                    if (focused) {
                        val pad = 2.dp.toPx()
                        drawRoundRect(
                            color = WellRing,
                            topLeft = Offset(-pad, -pad),
                            size = Size(size.width + pad * 2f, size.height + pad * 2f),
                            cornerRadius = CornerRadius(10.dp.toPx()),
                        )
                    }
                }
                .clip(RoundedCornerShape(8.dp))
                .background(AddCard)
                .border(0.8.dp, if (focused) WellBorderFocus else WellBorder, RoundedCornerShape(8.dp))
        ) {
            Row(
                Modifier
                    .fillMaxSize()
                    .padding(start = 14.dp, end = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            color = PlaceholderInk,
                            fontSize = fontSize,
                            fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
                            letterSpacing = if (mono) (-0.11).sp else 0.sp,
                            maxLines = 1,
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = textColor,
                            fontSize = fontSize,
                            fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
                            letterSpacing = if (mono) (-0.11).sp else 0.sp,
                        ),
                        cursorBrush = SolidColor(WellBorderFocus),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = keyboardType,
                            imeAction = imeAction,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .onFocusChanged { focused = it.isFocused },
                    )
                }
                if (trailingUnit != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        trailingUnit,
                        color = UnitInk,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.72.sp,
                    )
                }
            }
            // 井顶内阴影：demo .field-well 的 inset 0 1px 2px rgba(0,0,0,.035)
            Box(
                Modifier
                    .matchParentSize()
                    .drawBehind {
                        drawRect(
                            Brush.verticalGradient(
                                0f to Color(0x12000000),
                                1f to Color(0x00000000),
                                endY = 3.dp.toPx(),
                            )
                        )
                    }
            )
        }
    }
}
