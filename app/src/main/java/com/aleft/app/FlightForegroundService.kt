package com.aleft.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import com.aleft.app.core.common.flight.FlightEngine
import com.aleft.app.core.common.flight.FlightPhase
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * 飞行前台服务：保持进程存活、展示常驻通知、定时自动完成。
 * 计时由 FlightEngine 的时间戳推导，服务不「计数」，仅周期性刷新通知。
 */
@AndroidEntryPoint
class FlightForegroundService : Service() {

    @Inject
    lateinit var engine: FlightEngine

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundCompat(buildNotification("准备飞行", "正在准备"))
        scope.launch {
            engine.init()
            while (isActive) {
                val s = engine.session.value
                if (s == null || s.phase == FlightPhase.COMPLETED || s.phase == FlightPhase.CANCELLED) {
                    stopSelf()
                    break
                }
                engine.tick()
                val now = SystemClock.elapsedRealtime()
                val title = when (s.phase) {
                    FlightPhase.FLYING -> "飞行中 ${s.departure.code} → ${s.arrival.code}"
                    FlightPhase.PAUSED -> "飞行已暂停"
                    FlightPhase.TAKEOFF -> "起飞中"
                    FlightPhase.LANDING -> "降落中"
                    else -> "ALeft. 飞行"
                }
                val text = "${formatMillis(s.elapsedMillis(now))} / ${formatMillis(s.remainingMillis(now))}"
                updateNotification(title, text)
                delay(1_000)
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun startForegroundCompat(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(title: String, text: String): Notification {
        val pi = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_flight)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(pi)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }

    private fun updateNotification(title: String, text: String) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildNotification(title, text))
    }

    private fun createChannel() {
        val channel = NotificationChannel(CHANNEL_ID, "飞行", NotificationManager.IMPORTANCE_LOW)
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(channel)
    }

    private fun formatMillis(ms: Long): String {
        val total = ms / 1000
        val h = total / 3600
        val m = (total % 3600) / 60
        val s = total % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
    }

    companion object {
        const val CHANNEL_ID = "flight"
        const val NOTIFICATION_ID = 1001
    }
}
