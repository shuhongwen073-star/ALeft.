package com.aleft.app

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.aleft.app.core.common.flight.FlightEngine
import com.aleft.app.core.common.flight.FlightPhase
import com.aleft.app.core.common.flight.FlightSession
import com.aleft.app.core.data.repository.FocusAssistRepository
import com.aleft.app.core.data.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 专注辅助协调器：应用切后台（用户离开）时自动记录中断 + 可选提醒。
 * 只依赖本应用自身生命周期，不监控、不强制关闭其他应用。
 */
@Singleton
class FocusAssistCoordinator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val engine: FlightEngine,
    private val repository: FocusAssistRepository,
    private val settingsRepository: SettingsRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var interruptionStartRealtime: Long? = null
    private var interruptionFlightNumber: String? = null

    fun onAppBackground() {
        scope.launch {
            val session = engine.session.value ?: return@launch
            if (session.phase != FlightPhase.FLYING) return@launch
            interruptionStartRealtime = SystemClock.elapsedRealtime()
            interruptionFlightNumber = session.flightNumber
            val settings = settingsRepository.settings.first()
            if (settings.focusReminderEnabled && settings.notificationsEnabled) {
                showReminder(session)
            }
        }
    }

    fun onAppForeground() {
        scope.launch {
            val start = interruptionStartRealtime ?: return@launch
            val flightNo = interruptionFlightNumber ?: return@launch
            interruptionStartRealtime = null
            interruptionFlightNumber = null
            val durationSeconds = (SystemClock.elapsedRealtime() - start) / 1000
            if (durationSeconds > 0) {
                repository.recordInterruption(flightNo, System.currentTimeMillis(), durationSeconds)
            }
        }
    }

    private fun showReminder(session: FlightSession) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return // 未授权通知则静默跳过
        }
        val channelId = "focus_reminder"
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel(channelId, "专注提醒", NotificationManager.IMPORTANCE_DEFAULT))

        val pi = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_flight)
            .setContentTitle("回到专注")
            .setContentText("飞行 ${session.flightNumber} 仍在继续，别忘记你的专注目标。")
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(REMINDER_NOTIFICATION_ID, notification)
    }

    companion object {
        const val REMINDER_NOTIFICATION_ID = 1002
    }
}
