package com.aleft.app.core.media

import androidx.annotation.RawRes

/**
 * 环境音（白噪音）。
 * 音频资源为程序化合成的原创 WAV（无第三方版权），见 docs/MAP_SERVICE 同类说明。
 */
enum class AmbientSound(
    val displayName: String,
    val iconKey: String,
    @RawRes val rawResId: Int,
) {
    RAIN("雨声", "rain", R.raw.rain),
    THUNDER("雷声", "bolt", R.raw.thunder),
    CABIN("客舱环境", "cabin", R.raw.cabin),
    WIND("风声", "air", R.raw.wind),
    OCEAN("海浪", "noise", R.raw.ocean),
    FOREST("森林", "explore", R.raw.forest),
}
