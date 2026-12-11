package com.example.vkcourseproject.domain

import kotlinx.coroutines.flow.Flow

interface AppDetailsRepository {
    fun observeAppDetails(id: String): Flow<AppItem?>
    suspend fun toggleWishlist(id: String)
    suspend fun fetchAndSaveAppDetails(id: String)
}