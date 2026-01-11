package com.hazalakkaya.eventfriend.feature.register

/**
 * Interest category for grouping interests
 */
enum class InterestCategory {
    SPORTIVE,
    SOCIAL
}

/**
 * Interest item model
 */
data class InterestItem(
    val id: String,
    val title: String,
    val category: InterestCategory
)

/**
 * Provider for available interests - used by ViewModel
 */
object InterestProvider {

    val allInterests: List<InterestItem> = listOf(
        // Sportive
        InterestItem("football", "Futbol", InterestCategory.SPORTIVE),
        InterestItem("basketball", "Basketbol", InterestCategory.SPORTIVE),
        InterestItem("tennis", "Tenis", InterestCategory.SPORTIVE),
        InterestItem("volleyball", "Voleybol", InterestCategory.SPORTIVE),
        InterestItem("swimming", "Yüzme", InterestCategory.SPORTIVE),
        InterestItem("running", "Koşu", InterestCategory.SPORTIVE),
        InterestItem("cycling", "Bisiklet", InterestCategory.SPORTIVE),
        InterestItem("yoga", "Yoga", InterestCategory.SPORTIVE),
        InterestItem("gym", "Fitness", InterestCategory.SPORTIVE),
        InterestItem("hiking", "Doğa Yürüyüşü", InterestCategory.SPORTIVE),

        // Social
        InterestItem("music", "Müzik", InterestCategory.SOCIAL),
        InterestItem("dance", "Dans", InterestCategory.SOCIAL),
        InterestItem("photography", "Fotoğrafçılık", InterestCategory.SOCIAL),
        InterestItem("cinema", "Sinema", InterestCategory.SOCIAL),
        InterestItem("coffee", "Kahve", InterestCategory.SOCIAL),
        InterestItem("food", "Yemek", InterestCategory.SOCIAL),
        InterestItem("travel", "Seyahat", InterestCategory.SOCIAL),
        InterestItem("books", "Kitap", InterestCategory.SOCIAL),
        InterestItem("gaming", "Oyun", InterestCategory.SOCIAL),
        InterestItem("art", "Sanat", InterestCategory.SOCIAL)
    )

    fun getByCategory(category: InterestCategory): List<InterestItem> =
        allInterests.filter { it.category == category }
}