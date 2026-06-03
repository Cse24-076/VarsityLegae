package com.example.varsitylegae.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.ListenableWorker.Result
import com.example.varsitylegae.VarsityLegaeApplication
import com.example.varsitylegae.utils.NotificationHelper
import kotlinx.coroutines.flow.first

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val application = applicationContext as VarsityLegaeApplication
        val repository = application.repository
        val userPrefsRepo = application.userPreferencesRepository
        
        return try {
            val oldProperties = repository.allProperties.first().toSet()
            repository.syncPendingChanges()
            repository.refreshProperties()
            val newProperties = repository.allProperties.first()
            
            // Check for new properties matching user preferences
            val prefs = userPrefsRepo.userPreferencesFlow.first()
            val matches = newProperties.filter { p ->
                !oldProperties.contains(p) && 
                p.price >= prefs.alertMinPrice && 
                p.price <= prefs.alertMaxPrice &&
                (prefs.alertPropertyType == null || p.propertyType == prefs.alertPropertyType)
            }
            
            matches.forEach { match ->
                NotificationHelper.showPropertyAlert(
                    applicationContext,
                    match.name,
                    match.price
                )
            }

            NotificationHelper.showSyncNotification(
                applicationContext,
                "Sync Complete",
                "Your property data has been successfully synchronized."
            )
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                NotificationHelper.showSyncNotification(
                    applicationContext,
                    "Sync Failed",
                    "There was an issue syncing your data. We'll try again later."
                )
                Result.failure()
            }
        }
    }

    companion object {
        const val WORK_NAME = "com.example.varsitylegae.work.SyncWorker"
    }
}
