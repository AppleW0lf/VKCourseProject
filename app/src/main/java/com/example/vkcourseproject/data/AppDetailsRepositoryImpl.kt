package com.example.vkcourseproject.data

import android.util.Log
import com.example.vkcourseproject.data.local.AppDetailsDao
import com.example.vkcourseproject.domain.AppDetailsRepository
import com.example.vkcourseproject.data.local.toDomain
import com.example.vkcourseproject.data.local.toEntity
import com.example.vkcourseproject.data.network.AppApi
import com.example.vkcourseproject.domain.AppItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AppDetailsRepositoryImpl @Inject constructor(
    private val api: AppApi,
    private val dao: AppDetailsDao
) : AppDetailsRepository {

    override fun observeAppDetails(id: String): Flow<AppItem?> {
        return dao.getAppDetails(id).map { entity ->
            entity?.toDomain()
        }
    }

    override suspend fun toggleWishlist(id: String) {
        val current = dao.getAppDetails(id).first()
        current?.let {
            dao.updateWishlistStatus(id, !it.isInWishlist)
        }
    }

    override suspend fun fetchAndSaveAppDetails(id: String) {
        try {
            Log.d("AppDetailsRepo", "Fetching details for id=$id")
            val networkDto = api.getAppDetails(id)
            Log.d("AppDetailsRepo", "Network response: $networkDto")
            val domainItem = networkDto.toDomain()
            val existing = dao.getAppDetails(id).first()
            val entity = domainItem.toEntity().copy(
                isInWishlist = existing?.isInWishlist ?: false
            )
            dao.insertAll(listOf(entity))
            Log.d("AppDetailsRepo", "Saved to DB: $entity")
        } catch (e: Exception) {
            Log.e("AppDetailsRepo", "Error fetching details for $id", e)
        }
    }
}