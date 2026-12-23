# Media3 / ExoPlayer 反射相关
-dontwarn androidx.media3.**
-keep class androidx.media3.** { *; }

# MediaSession compat：PlaybackService 用 MediaSessionCompat + MediaStyle 通知
-dontwarn androidx.media.**
-keep class androidx.media.** { *; }

# 前台服务与数据模型（反射 / 序列化 / Service 生命周期）
-keep class com.blooming298k.tradio.playback.** { *; }
-keep class com.blooming298k.tradio.data.** { *; }
