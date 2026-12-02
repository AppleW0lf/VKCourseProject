package com.example.vkcourseproject.data.network

import com.example.vkcourseproject.data.network.dto.AppDetailsResponseDto
import com.example.vkcourseproject.data.network.dto.CatalogResponseDto
import kotlinx.coroutines.delay
import retrofit2.http.GET
import retrofit2.http.Path

interface AppApi {
    @GET("catalog")
    suspend fun getCatalog(): List<CatalogResponseDto>

    @GET("catalog/{id}")
    suspend fun getAppDetails(@Path("id") id: String): AppDetailsResponseDto

    suspend fun getRating(id: String): Float {
        delay(3500)
        return (30..50).random() / 10f
    }
}