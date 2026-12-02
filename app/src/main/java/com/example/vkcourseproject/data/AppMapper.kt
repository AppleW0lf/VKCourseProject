package com.example.vkcourseproject.data

import com.example.vkcourseproject.data.network.dto.AppDetailsResponseDto
import com.example.vkcourseproject.data.network.dto.CatalogResponseDto
import com.example.vkcourseproject.domain.AppItem

fun CatalogResponseDto.toDomain(): AppItem {
    return AppItem(
        id = this.id,
        name = this.name,
        description = this.description ?: "Без описания",
        category = this.category ?: "Без категории",
        icon = this.icon ?: "📱",
        developer = this.developer ?: "Неизвестен",
        ageRestriction = this.ageRestriction ?: "0+",
        size = this.size ?: "Неизвестно",
        fullDescription = this.fullDescription ?: "",
        rating = this.rating
    )
}
fun AppDetailsResponseDto.toDomain(): AppItem {
    return AppItem(
        id = this.id,
        name = this.name,
        // В AppItem у вас нет отдельного longDesc,
        // поэтому description кладем и туда, и туда.
        description = this.description ?: "Без описания",
        fullDescription = this.description ?: "Подробное описание отсутствует.",
        category = this.category ?: "Без категории",
        icon = this.iconUrl ?: "📱", // Используем iconUrl
        developer = this.developer ?: "Неизвестен",
        ageRestriction = "${this.ageRating ?: 0}+", // Конвертируем Int в String (например, "3+")
        size = "${this.size ?: 0.0} MB", // Конвертируем Double в String (например, "8.2 MB")
        rating = null // Сервер не прислал рейтинг, ставим null
    )
}