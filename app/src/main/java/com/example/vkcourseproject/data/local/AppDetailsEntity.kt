package com.example.vkcourseproject.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.vkcourseproject.domain.AppItem


@Entity(tableName = "app_details")
data class AppDetailsEntity(
    @PrimaryKey val id: String,
    val appName: String,
    val shortDesc: String,
    val cat: String,
    val iconEmoji: String,
    val dev: String,
    val age: String,
    val fileSize: String,
    val longDesc: String,
    val rating: Float?,
    val isInWishlist: Boolean = false
)

fun AppDetailsEntity.toDomain(): AppItem = AppItem(
    id = id,
    name = appName,
    description = shortDesc,
    category = cat,
    icon = iconEmoji,
    developer = dev,
    ageRestriction = age,
    size = fileSize,
    fullDescription = longDesc,
    rating = rating,
    isInWishlist = isInWishlist
)

fun AppItem.toEntity(): AppDetailsEntity = AppDetailsEntity(
    id = id,
    appName = name,
    shortDesc = description,
    cat = category,
    iconEmoji = icon,
    dev = developer,
    age = ageRestriction,
    fileSize = size,
    longDesc = fullDescription,
    rating = rating,
    isInWishlist = isInWishlist
)