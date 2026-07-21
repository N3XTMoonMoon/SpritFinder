package com.iu.spritfinder.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.iu.spritfinder.favorites.FavoriteManager
import com.iu.spritfinder.notification.NotificationHelper
import com.iu.spritfinder.repository.StationRepository
import java.util.concurrent.TimeUnit
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.ExistingPeriodicWorkPolicy

/**
 * Prueft ca. 1x pro Stunde live per API, ob der Dieselpreis der favorisierten
 * Tankstelle gesunken ist, und loest ggf. eine lokale Benachrichtigung aus.
 */
class PriceCheckWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val repository = StationRepository()
    private val favoriteManager = FavoriteManager(applicationContext)

    override suspend fun doWork(): Result {
        val favoriteId = favoriteManager.getFavoriteId() ?: return Result.success()
        val favoriteName = favoriteManager.getFavoriteName() ?: "Favorit"

        return try {
            val detail = repository.getStationDetail(favoriteId) ?: return Result.success()
            val newPrice = detail.diesel ?: return Result.success()
            val oldPrice = favoriteManager.getLastKnownPrice()

            if (oldPrice != null && newPrice < oldPrice) {
                NotificationHelper.showPriceDropNotification(
                    context = applicationContext,
                    stationName = favoriteName,
                    newPrice = newPrice,
                    oldPrice = oldPrice
                )
            }

            favoriteManager.setLastKnownPrice(newPrice)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "price_check_worker"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<PriceCheckWorker>(1, TimeUnit.HOURS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
