package com.example.varsitylegae.data

import android.content.Context
import android.net.Uri
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.varsitylegae.network.PropertyApiService
import com.example.varsitylegae.work.SyncWorker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import com.example.varsitylegae.utils.ImageUtils
import java.io.File
import java.io.FileOutputStream

class PropertyRepository(
    private val propertyDao: PropertyDao,
    private val propertyApiService: PropertyApiService,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val context: Context,
    private val workManager: WorkManager = WorkManager.getInstance(context)
) {

    val allProperties: Flow<List<Property>> = propertyDao.getAllProperties()
    val savedProperties: Flow<List<Property>> = propertyDao.getSavedProperties()
    val unsyncedCount: Flow<Int> = propertyDao.getUnsyncedCount()

    fun getPropertyStream(id: Int): Flow<Property?> = propertyDao.getPropertyStream(id)

    fun getPropertiesByOwner(ownerId: String): Flow<List<Property>> = propertyDao.getPropertiesByOwner(ownerId)

    suspend fun insert(property: Property) {
        // First save locally as unsynced
        var localProperty = property.copy(isSynced = false)
        propertyDao.insertProperty(localProperty)
        
        scheduleSync()

        try {
            val token = userPreferencesRepository.userPreferencesFlow.first().authToken
            if (token != null) {
                // If there's local images, upload them first
                val uploadedUrls = localProperty.imageUrls.map { uri ->
                    if (uri.startsWith("content://")) {
                        uploadImage(uri, token) ?: uri
                    } else {
                        uri
                    }
                }
                
                localProperty = localProperty.copy(
                    imageUrls = uploadedUrls,
                    imageUrl = uploadedUrls.firstOrNull()
                )
                
                val remoteProperty = propertyApiService.addProperty("Bearer $token", localProperty)
                // Update local with remote data and set synced = true
                propertyDao.insertProperty(remoteProperty.copy(isSynced = true))
            }
        } catch (e: Exception) {
            // Leave as isSynced = false for later retry
        }
    }

    suspend fun update(property: Property) {
        var updatedProperty = property.copy(isSynced = false)
        propertyDao.updateProperty(updatedProperty)
        
        scheduleSync()

        try {
            val token = userPreferencesRepository.userPreferencesFlow.first().authToken
            if (token != null) {
                // If there's new local images, upload them
                val uploadedUrls = updatedProperty.imageUrls.map { uri ->
                    if (uri.startsWith("content://")) {
                        uploadImage(uri, token) ?: uri
                    } else {
                        uri
                    }
                }

                updatedProperty = updatedProperty.copy(
                    imageUrls = uploadedUrls,
                    imageUrl = uploadedUrls.firstOrNull()
                )

                propertyApiService.updateProperty("Bearer $token", updatedProperty.id, updatedProperty)
                propertyDao.updateProperty(updatedProperty.copy(isSynced = true))
            }
        } catch (e: Exception) {
            // Keep unsynced
        }
    }

    suspend fun delete(property: Property) {
        propertyDao.deleteProperty(property)
        try {
            val token = userPreferencesRepository.userPreferencesFlow.first().authToken
            if (token != null) {
                propertyApiService.deleteProperty("Bearer $token", property.id)
            }
        } catch (e: Exception) {
            // Handle error
        }
    }

    suspend fun refreshProperties() {
        try {
            val token = userPreferencesRepository.userPreferencesFlow.first().authToken
            if (token != null) {
                // First try to sync any pending local changes
                syncPendingChanges()
                
                val remoteProperties = propertyApiService.getProperties("Bearer $token")
                remoteProperties.forEach { property ->
                    propertyDao.insertProperty(property.copy(isSynced = true))
                }
            }
        } catch (e: Exception) {
            // Handle error (e.g., log it or surface to UI)
        }
    }

    suspend fun syncPendingChanges() {
        try {
            val token = userPreferencesRepository.userPreferencesFlow.first().authToken ?: return
            val unsynced = propertyDao.getUnsyncedProperties()
            
            unsynced.forEach { property ->
                try {
                    var propertyToSync = property
                    // Upload images if needed
                    val uploadedUrls = propertyToSync.imageUrls.map { uri ->
                        if (uri.startsWith("content://")) {
                            uploadImage(uri, token) ?: uri
                        } else {
                            uri
                        }
                    }

                    propertyToSync = propertyToSync.copy(
                        imageUrls = uploadedUrls,
                        imageUrl = uploadedUrls.firstOrNull()
                    )

                    // For simplification, we'll use addProperty for sync. 
                    // In a more robust app, you'd check if it exists on remote first.
                    propertyApiService.addProperty("Bearer $token", propertyToSync)
                    propertyDao.updateProperty(propertyToSync.copy(isSynced = true))
                } catch (e: Exception) {
                    // Ignore and try next time
                }
            }
        } catch (e: Exception) {
            // Fail silently
        }
    }

    private fun scheduleSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniqueWork(
            SyncWorker.WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            syncRequest
        )
    }

    private suspend fun uploadImage(uriString: String, token: String): String? {
        return try {
            val uri = Uri.parse(uriString)
            val file = ImageUtils.compressImage(context, uri) ?: return null
            val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("image", file.name, requestFile)
            
            val response = propertyApiService.uploadPropertyImage("Bearer $token", body)
            // Delete temp compressed file after upload
            file.delete()
            response.imageUrl
        } catch (e: Exception) {
            null
        }
    }

    private fun getFileFromUri(uri: Uri): File? {
        val contentResolver = context.contentResolver
        val fileName = "upload_${System.currentTimeMillis()}.jpg"
        val tempFile = File(context.cacheDir, fileName)
        
        return try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(tempFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            tempFile
        } catch (e: Exception) {
            null
        }
    }

    suspend fun clearLocalData() {
        propertyDao.deleteAllProperties()
    }
}
