package com.blooming298k.tradio.data

import android.content.Context

/** 极简本地持久化：SharedPreferences 里放一份 JSON，够用且不引额外依赖。 */
class StationStore(context: Context) {

    private val prefs = context.getSharedPreferences("tradio", Context.MODE_PRIVATE)

    /**
     * 读取电台表。
     *
     * 迁移原则：**只补/改名内置台，绝不动用户自己加的台**。
     * 早期版本升级时是直接清库重建（老装机上的自定义电台会被一起抹掉），
     * 3 → 4 起改成按 id 就地改名，用户数据原样保留。
     */
    fun loadStations(): List<Station> {
        val saved = Station.listFromJson(prefs.getString(KEY_STATIONS, null))
        if (saved.isNullOrEmpty()) {
            prefs.edit().putInt(KEY_VERSION, STORE_VERSION).apply()
            return DefaultStations
        }
        val version = prefs.getInt(KEY_VERSION, 1)
        if (version >= STORE_VERSION) return saved

        val migrated = saved.map { station ->
            val builtin = DefaultStations.firstOrNull { it.id == station.id } ?: return@map station
            val legacyNames = LEGACY_BUILTIN_NAMES[station.id]
            /* 只有「名字还是出厂旧名」的内置台才跟随更新；用户改过名的不碰。
               4 → 5 连频率/网址一起换（肇庆综合广播 → 香港電台 第一台）。 */
            if (legacyNames != null && station.name in legacyNames) {
                station.copy(name = builtin.name, frequency = builtin.frequency, url = builtin.url)
            } else {
                station
            }
        }
        /* 5 → 6：初始预置加回「肇庆综合广播」（独立 id）。只把缺失的内置台补进去，
           用户已有条目（含自建、改过名的）一律不碰。
           10 → 11：预置新增「第一财经广播 90.9」，同样只补缺、不碰用户条目。 */
        val withDefaults = migrated + DefaultStations.filter { d -> migrated.none { it.id == d.id } }
        if (withDefaults != saved) saveStations(withDefaults)
        prefs.edit().putInt(KEY_VERSION, STORE_VERSION).apply()
        return withDefaults
    }

    fun saveStations(stations: List<Station>) {
        prefs.edit().putString(KEY_STATIONS, Station.listToJson(stations)).apply()
    }

    var currentId: String?
        get() = prefs.getString(KEY_CURRENT, null)
        set(value) {
            prefs.edit().putString(KEY_CURRENT, value).apply()
        }

    var volume: Int
        get() = prefs.getInt(KEY_VOLUME, 50)
        set(value) {
            prefs.edit().putInt(KEY_VOLUME, value).apply()
        }

    var timerEndAt: Long
        get() = prefs.getLong(KEY_TIMER, 0L)
        set(value) {
            prefs.edit().putLong(KEY_TIMER, value).apply()
        }

    /** 冷启动自动播放：进入软件时直接开播当前电台。 */
    var autoPlay: Boolean
        get() = prefs.getBoolean(KEY_AUTO_PLAY, false)
        set(value) {
            prefs.edit().putBoolean(KEY_AUTO_PLAY, value).apply()
        }

    /** 界面主题：0 跟随系统 / 1 亮色 / 2 暗色（dialog 手动确定后持久化）。 */
    var themeMode: Int
        get() = prefs.getInt(KEY_THEME, 0)
        set(value) {
            prefs.edit().putInt(KEY_THEME, value).apply()
        }

    private companion object {
        const val KEY_STATIONS = "stations"
        const val KEY_THEME = "themeMode"
        const val KEY_CURRENT = "current"
        const val KEY_VOLUME = "volume"
        const val KEY_TIMER = "timer"
        const val KEY_AUTO_PLAY = "autoPlay"
        const val KEY_VERSION = "storeVersion"
        /* 2 → 3：内置台「中国之声」换成正版 m3u8 地址
           3 → 4：内置台「肇庆电台」更名为「肇庆综合广播」（按 id 就地改名，不清库）
           4 → 5：「肇庆综合广播」换成「香港電台 第一台」92.6 + 新 m3u8（名/频/址整套换）
           5 → 6：初始预置加回「肇庆综合广播」92.9（独立 id fm-zq929，只补缺、不改用户条目）
           9 → 10：内置台 97.9「香港電台 第二台」更名「香港電台 第三台」（按 id 就地改名，不清库） */
        const val STORE_VERSION = 11

        /** 出厂旧名列表 → 迁移到 DefaultStations 里的新名/频/址；只用于识别"用户没改过名"的内置台。 */
        private val LEGACY_BUILTIN_NAMES = mapOf(
            "fm-889" to listOf("中国之声"),
            "fm-929" to listOf("肇庆电台", "肇庆综合广播"),
            "fm-rthk3979" to listOf("香港電台 第二台"),
        )
    }
}
