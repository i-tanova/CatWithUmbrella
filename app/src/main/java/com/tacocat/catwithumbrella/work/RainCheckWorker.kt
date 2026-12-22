package com.tacocat.catwithumbrella.work

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.tacocat.catwithumbrella.R
import com.tacocat.catwithumbrella.domain.usecase.CheckRainTomorrowUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.IOException
import timber.log.Timber

@HiltWorker
class RainCheckWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val checkRainTomorrow: CheckRainTomorrowUseCase,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            if (checkRainTomorrow()) {
                Timber.d("Tomorrow will rain")
                showWillRainNotification()
            }
            Result.success()
        } catch (e: IOException) {
            Timber.w("Rain check failed: %s", e.javaClass.simpleName)
            Result.retry()
        }
    }

    @SuppressLint("MissingPermission")
    private fun showWillRainNotification() {
        val context = applicationContext
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, context.getString(R.string.rain_channel), NotificationManager.IMPORTANCE_DEFAULT)
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.rainy_weather)
            .setContentTitle(context.getString(R.string.rain_title))
            .setContentText(context.getString(R.string.rain_text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    companion object {
        private const val CHANNEL_ID = "Rain"
        private const val NOTIFICATION_ID = 1
    }
}
