package com.blooming298k.tradio

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.blooming298k.tradio.ui.AppRoot
import com.blooming298k.tradio.ui.TRadioTheme

class MainActivity : ComponentActivity() {

    private val vm: RadioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        // Android 13+ 通知授权：前台播放通知需要
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
        }
        setContent {
            TRadioTheme {
                val state by vm.ui.collectAsStateWithLifecycle()
                /* 2.0.2(23)：界面主题三选（跟随系统/亮/暗）覆盖 LocalNight */
                val night = when (state.themeMode) {
                    1 -> false
                    2 -> true
                    else -> androidx.compose.foundation.isSystemInDarkTheme()
                }
                androidx.compose.runtime.CompositionLocalProvider(
                    com.blooming298k.tradio.ui.LocalNight provides night,
                ) {
                    AppRoot(state = state, vm = vm)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            RadioEngineHolder.releaseIfFinishing()
        }
    }
}

internal object RadioEngineHolder {
    fun releaseIfFinishing() {
        // 播放器由前台服务托管，退出时不做强制释放，避免返回键后中断。
    }
}
