package com.blooming298k.tradio.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * 一个网络电台。
 *
 * @param frequency 87.0f ~ 108.0f 之间的调频读数，用于驱动指针与刻度。
 * @param url       m3u8 / mp3 等可直接播放的流地址。
 */
data class Station(
    val id: String,
    val name: String,
    val frequency: Double,
    val url: String,
    val favorite: Boolean = false,
) {
    val freqText: String get() = formatFrequency(frequency)

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("frequency", frequency)
        put("url", url)
        put("favorite", favorite)
    }

    companion object {
        const val MIN_FREQ = 87.0
        const val MAX_FREQ = 108.0

        fun formatFrequency(value: Double): String =
            String.format(Locale.US, "%.1f", value.coerceIn(MIN_FREQ, MAX_FREQ))

        fun fromJson(json: JSONObject): Station = Station(
            id = json.optString("id"),
            name = json.optString("name"),
            frequency = json.optDouble("frequency", 98.6),
            url = json.optString("url"),
            favorite = json.optBoolean("favorite", false),
        )

        fun listFromJson(json: String?): List<Station>? {
            if (json.isNullOrBlank()) return null
            return runCatching {
                val array = JSONArray(json)
                buildList {
                    for (i in 0 until array.length()) {
                        add(fromJson(array.getJSONObject(i)))
                    }
                }
            }.getOrNull()
        }

        fun listToJson(stations: List<Station>): String =
            JSONArray().apply { stations.forEach { put(it.toJson()) } }.toString()
    }
}

val DefaultStations: List<Station> = listOf(
    Station(
        id = "fm-889",
        name = "中国之声",
        frequency = 88.9,
        url = "https://ngcdn001.cnr.cn/live/zgzs/index.m3u8",
        favorite = true,
    ),
    Station(
        id = "fm-929",
        name = "香港電台 第一台",
        frequency = 92.6,
        url = "https://rthkradio1-live.akamaized.net/hls/live/2035313/radio1/index_64_a.m3u8",
    ),
    /* 1.0.6（m14288）：肇庆综合广播加回初始预置（名称/频率/链接保持原样），
       用独立 id，迁移时只「补缺」不改动用户已有条目 */
    Station(
        id = "fm-zq929",
        name = "肇庆综合广播",
        frequency = 92.9,
        url = "https://zqvlivestream.xjrb.com/zqLiveSlow/211.m3u8",
    ),
    /* 1.0.6(12)（m14420）：新增 12 台预置（保留原有电台），迁移只补缺、不碰用户条目 */
    Station(id = "fm-sd901", name = "顺德广播", frequency = 90.1, url = "https://radiopull.radiofoshan.com.cn/live/1400820947_BSID_44_audio.m3u8"),
    Station(id = "fm-gdxw914", name = "广东新闻广播", frequency = 91.4, url = "https://trlizhi.gdtv.cn/audio/fm914.m3u8"),
    Station(id = "fm-nh924", name = "南海广播", frequency = 92.4, url = "https://radiopull.radiofoshan.com.cn/live/1400820947_BSID_42_audio.m3u8"),
    Station(id = "fm-fszh946", name = "佛山综合广播", frequency = 94.6, url = "https://radiopull.radiofoshan.com.cn/live/1400820947_BSID_46_audio.m3u8"),
    Station(id = "fm-gzxw962", name = "广州新闻广播", frequency = 96.2, url = "https://live.ximalaya.com/radio-first-page-app/live/256/64.m3u8?transcode=ts"),
    Station(id = "fm-zjjj974", name = "珠江经济台", frequency = 97.4, url = "https://trlizhi.gdtv.cn/audio/fm974.m3u8"),
    Station(id = "fm-hj988", name = "怀集音乐之声", frequency = 98.8, url = "http://lhttp.qingting.fm/live/4804/64k.mp3"),
    Station(id = "fm-gdyy993", name = "广东音乐之声", frequency = 99.3, url = "https://trlizhi.gdtv.cn/audio/fm993.m3u8"),
    Station(id = "fm-xccj1040", name = "新城财经台", frequency = 104.0, url = "https://1716664847.rsc.cdn77.org/1716664847/index.m3u8"),
    Station(id = "fm-gdjt1052", name = "广东交通广播", frequency = 105.2, url = "https://trlizhi.gdtv.cn/audio/fm1052.m3u8"),
    Station(id = "fm-gy1059", name = "高要综合广播", frequency = 105.9, url = "https://live.ximalaya.com/radio-first-page-app/live/2870/64.m3u8?transcode=ts"),
    Station(id = "fm-gzjt1061", name = "广州交通广播", frequency = 106.1, url = "https://live.ximalaya.com/radio-first-page-app/live/258/64.m3u8?transcode=ts"),
    Station(id = "fm-dycj909", name = "第一财经广播", frequency = 90.9, url = "https://a1live.livecdn.yicai.com/live/yicai_radio.m3u8"),
    Station(id = "fm-szxw898", name = "深圳新闻广播", frequency = 89.8, url = "https://live.ximalaya.com/radio-first-page-app/live/262/64.m3u8?transcode=ts"),
    Station(id = "fm-yyzs900", name = "中国音乐之声", frequency = 90.0, url = "https://ngcdn001.cnr.cn/live/yyzs/index.m3u8"),
    Station(id = "fm-hqzx905", name = "环球资讯广播", frequency = 90.5, url = "https://sk.cri.cn/905.m3u8"),
    Station(id = "fm-cgtn915", name = "CGTN Radio", frequency = 91.5, url = "https://sk.cri.cn/am846.m3u8"),
    Station(id = "fm-rthk2948", name = "香港電台 第二台", frequency = 94.8, url = "https://rthkradio2-live.akamaized.net/hls/live/2040078/radio2/index_64_a.m3u8"),
    Station(id = "fm-szyy971", name = "深圳音乐广播", frequency = 97.1, url = "https://live.ximalaya.com/radio-first-page-app/live/263/64.m3u8?transcode=ts"),
    Station(id = "fm-rthk3979", name = "香港電台 第三台", frequency = 97.9, url = "https://rthkradio3-live.akamaized.net/hls/live/2040079/radio3/index_64_a.m3u8"),
    Station(id = "fm-zgjt996", name = "中国交通广播", frequency = 99.6, url = "https://ngcdn001.cnr.cn/live/gsgljtgb/index.m3u8"),
    Station(id = "fm-xczx997", name = "新城知訊台", frequency = 99.7, url = "https://1603884249.rsc.cdn77.org/1603884249/index.m3u8"),
    Station(id = "fm-dwq1012", name = "大湾区之声", frequency = 101.2, url = "https://ngcdn001.cnr.cn/live/hxzs/index.m3u8"),
    Station(id = "fm-szjt1062", name = "深圳交通广播", frequency = 106.2, url = "https://live.ximalaya.com/radio-first-page-app/live/264/64.m3u8?transcode=ts"),
    Station(id = "fm-jjzs1066", name = "经济之声", frequency = 106.6, url = "https://ngcdn001.cnr.cn/live/jjzs/index.m3u8"),
    Station(id = "fm-tzs1023", name = "台海之声", frequency = 102.3, url = "https://ngcdn001.cnr.cn/live/zhzs/index.m3u8"),
    Station(id = "fm-gzjq1027", name = "广州金曲音乐广播", frequency = 102.7, url = "https://live.ximalaya.com/radio-first-page-app/live/257/64.m3u8?transcode=ts"),
    Station(id = "fm-zjzs1057", name = "珠江之声", frequency = 105.7, url = "https://trlizhi.gdtv.cn/audio/fm1057.m3u8"),
)
