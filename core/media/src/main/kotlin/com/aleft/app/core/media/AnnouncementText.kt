package com.aleft.app.core.media

/** 播报类型。 */
enum class AnnouncementType { BOARDING, TAKEOFF, CRUISE, REMAINING_TIME, APPROACHING, LANDING }

/**
 * 语音播报文案（纯 Kotlin，可测）。由 TextToSpeech 朗读。
 */
object AnnouncementText {

    fun boarding(flightNumber: String, destination: String): String =
        "欢迎乘坐 ALeft 航班 $flightNumber，本次航班飞往$destination，请系好安全带。"

    fun takeoff(destination: String): String =
        "女士们先生们，飞机即将起飞，请确认您的电子设备已调至专注模式，祝您旅途愉快，飞往$destination。"

    fun cruise(): String =
        "飞机已进入巡航高度，当前飞行平稳，您可以安心专注。"

    fun remainingTime(minutes: Int): String =
        "温馨提醒，距离降落还有 $minutes 分钟。"

    fun approaching(destination: String): String =
        "我们即将抵达$destination，请做好准备，本次专注旅程即将结束。"

    fun landing(): String =
        "飞机正在降落，感谢您的专注，本次航班圆满结束。"
}
