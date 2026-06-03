package com.example.varsitylegae.network

import com.example.varsitylegae.data.Property
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Path
import retrofit2.http.Part

data class ImageResponse(val imageUrl: String)

interface PropertyApiService {
    @GET("properties")
    suspend fun getProperties(@Header("Authorization") token: String): List<Property>

    @POST("properties")
    suspend fun addProperty(
        @Header("Authorization") token: String,
        @Body property: Property
    ): Property

    @Multipart
    @POST("properties/upload")
    suspend fun uploadPropertyImage(
        @Header("Authorization") token: String,
        @Part image: MultipartBody.Part
    ): ImageResponse

    @PUT("properties/{id}")
    suspend fun updateProperty(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body property: Property
    ): Property

    @DELETE("properties/{id}")
    suspend fun deleteProperty(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    )
}
