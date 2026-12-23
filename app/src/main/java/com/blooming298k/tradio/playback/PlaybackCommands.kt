package com.blooming298k.tradio.playback

/**
 * 通知按钮 → 界面的单向通道。
 *
 * 通知运行在 [PlaybackService] 里，切台逻辑（换 currentId、更新列表选中行、写
 * SharedPreferences）都在 RadioViewModel，两边没有直接引用。ViewModel 创建时把
 * 自己的 next/previous 挂到这里，服务里的 MediaSession 回调（以及通知上的
 * 上一台 / 下一台按钮）就能复用同一套切台逻辑。
 */
object PlaybackCommands {
    var onNext: (() -> Unit)? = null
    var onPrevious: (() -> Unit)? = null
}
