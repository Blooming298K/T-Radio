package com.blooming298k.tradio.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * 1.0.5：按钮互动的 X 轴线性马达震动反馈。
 * 用系统预定义的 EFFECT_CLICK / EFFECT_TICK（API 29+，minSdk 30 满足），
 * 由马达 HAL 自己波形驱动，比 createOneShot 的方波更 crisp、更接近实体按键。
 */
object Haptics {

    private fun vibrator(context: Context): Vibrator? =
        if (Build.VERSION.SDK_INT >= 31) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    /** 播放/暂停、上下曲、收藏、定时等按键：短促清脆的 click。 */
    fun click(context: Context) {
        val v = vibrator(context) ?: return
        if (!v.hasVibrator()) return
        v.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
    }

    /** 音量旋钮每格刻度：更轻的 tick。 */
    fun tick(context: Context) {
        val v = vibrator(context) ?: return
        if (!v.hasVibrator()) return
        v.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
    }
}
