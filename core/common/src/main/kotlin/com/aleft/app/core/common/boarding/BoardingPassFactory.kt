package com.aleft.app.core.common.boarding

import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.common.model.BoardingPass
import com.aleft.app.core.common.model.BoardingPassTheme
import com.aleft.app.core.common.util.haversineKm
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.random.Random

/**
 * 登机牌生成器（纯 Kotlin，可测）。
 * 航班编号、记录编号、登机时间、预计抵达、距离均由真实输入（起降机场 + 专注时长 + 时间）计算。
 */
object BoardingPassFactory {

    private val DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val TIME_FMT = DateTimeFormatter.ofPattern("HH:mm")
    private val MONTH_DAY_FMT = DateTimeFormatter.ofPattern("MMdd")

    fun create(
        departure: Airport,
        arrival: Airport,
        focusMinutes: Int,
        now: LocalDateTime = LocalDateTime.now(),
        sequence: Int = Random.nextInt(0, 100),
        random: Random = Random.Default,
    ): BoardingPass {
        val distanceKm = haversineKm(departure.lat, departure.lng, arrival.lat, arrival.lng)
        val boarding = now
        val arrivalTime = boarding.plusMinutes(focusMinutes.toLong())

        val flightNumber = "AL" + boarding.format(MONTH_DAY_FMT) + "-" + "%02d".format(sequence)
        val recordNumber = buildString {
            append("AL")
            repeat(6) { append(random.nextInt(0, 36).toString(36).uppercase()) }
        }
        val gate = "${('A' + random.nextInt(0, 8))}${random.nextInt(1, 30)}"
        val seat = "${random.nextInt(1, 40)}${('A' + random.nextInt(0, 6))}"

        return BoardingPass(
            flightNumber = flightNumber,
            recordNumber = recordNumber,
            departure = departure,
            arrival = arrival,
            date = boarding.format(DATE_FMT),
            boardingTime = boarding.format(TIME_FMT),
            estimatedArrival = arrivalTime.format(TIME_FMT),
            distanceKm = distanceKm,
            focusMinutes = focusMinutes,
            theme = BoardingPassTheme.STANDARD,
            gate = gate,
            seat = seat,
        )
    }
}
