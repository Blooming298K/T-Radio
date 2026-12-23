package com.blooming298k.tradio.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.blooming298k.tradio.R

/** 与网页 demo 一一对应的色板。 */
object Palette {
    val Body = Color(0xFF3C4D9D)
    val BodyHi = Color(0xFF4657A7)
    val BodyLo = Color(0xFF34438F)
    val Deep = Color(0xFF263A87)
    val Abyss = Color(0xFF1B2B68)

    val BottomHi = Color(0xFF354495)
    val BottomLo = Color(0xFF2E3D84)

    val Paper = Color(0xFFDBD3BD)
    val PaperHi = Color(0xFFE3DCC7)
    val PaperLo = Color(0xFFCFC5AE)

    val Ink = Color(0xFF484236)
    val InkSoft = Color(0xFF6D6554)
    val InkFaint = Color(0xFF8D8470)
    val LedInk = Color(0xFF453C29)

    val Needle = Color(0xFFCE705D)
    val NeedleHi = Color(0xFFE68B73)

    val Orange = Color(0xFFF06E47)
    val OrangeLo = Color(0xFFDE4F2E)
    val Green = Color(0xFF8FC43F)
    val GreenLo = Color(0xFF6FA827)
    val Red = Color(0xFFE95138)

    val Cream = Color(0xFFE1DAC6)
    val White = Color(0xFFFBFAF7)
    val KnobFace = Color(0xFFFFFDFB)

    val FrameTop = Color(0xFF3A4787)
    val FrameMid = Color(0xFF121C48)
    val FrameBottom = Color(0xFF0C1638)

    val SlatTop = Color(0xFF151D59)
    val SlatMid = Color(0xFF222C78)
    val SlatBottom = Color(0xFF2E3A8C)
    val SlatMesh = Color(0xFF202A74)
}

/** 暗色（参考 Smartisan Music Revived 的 night 资源取样）：页面 #25282D、面板 #292C31、单元格 #34373C。 */
object Night {
    val Page = Color(0xFF25282D)
    val Sheet = Color(0xFF292C31)
    val Header = Color(0xFF2E3136)
    val Cell = Color(0xFF34373C)
    val Hair = Color(0xFF3A3E44)
    val Ink = Color(0xFFE8E8E8)
    val Title = Color(0xFFD6D6D6)
    val Sub = Color(0xFF9AA0A6)
    val Faint = Color(0xFF6E747B)
}

/** 系统暗色开关：主页拟物蓝不变，只影响列表/加台/弹层。 */
val LocalNight = compositionLocalOf { false }

val DigitalNumbers = FontFamily(Font(R.font.digital_numbers, FontWeight.Normal))

/** 调谐屏的电台名用像素点阵字体（Terrarum Sans Bitmap，SIL OFL）。 */
val TerrarumBitmap = FontFamily(Font(R.font.terrarum_sans_bitmap, FontWeight.Normal))

private val AppTypography = Typography(
    bodyLarge = TextStyle(fontSize = 16.sp),
)

@Composable
fun TRadioTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNight provides isSystemInDarkTheme()) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Palette.Body,
            onPrimary = Color.White,
            background = Palette.Body,
            onBackground = Color.White,
            surface = Color.White,
            onSurface = Palette.Ink,
        ),
        typography = AppTypography,
        content = content,
    )
    }
}
