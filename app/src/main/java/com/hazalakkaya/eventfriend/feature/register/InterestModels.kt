package com.hazalakkaya.eventfriend.feature.register

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.SportsFootball
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.SportsVolleyball
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Interest category for grouping interests
 */
enum class InterestCategory {
    SPORTIVE,
    SOCIAL
}

/**
 * Interest item model with icon
 */
data class InterestItem(
    val id: String,
    val title: String,
    val category: InterestCategory,
    val icon: ImageVector
)

/**
 * Provider for available interests - used by ViewModel
 */
object InterestProvider {

    val allInterests: List<InterestItem> = listOf(
        // Sportive
        InterestItem("football", "Futbol", InterestCategory.SPORTIVE, Icons.Default.SportsFootball),
        InterestItem("basketball", "Basketbol", InterestCategory.SPORTIVE, Icons.Default.SportsBasketball),
        InterestItem("tennis", "Tenis", InterestCategory.SPORTIVE, Icons.Default.SportsTennis),
        InterestItem("volleyball", "Voleybol", InterestCategory.SPORTIVE, Icons.Default.SportsVolleyball),
        InterestItem("swimming", "Yüzme", InterestCategory.SPORTIVE, Icons.Default.Pool),
        InterestItem("running", "Koşu", InterestCategory.SPORTIVE, Icons.Default.DirectionsRun),
        InterestItem("cycling", "Bisiklet", InterestCategory.SPORTIVE, Icons.Default.DirectionsBike),
        InterestItem("yoga", "Yoga", InterestCategory.SPORTIVE, Icons.Default.SelfImprovement),
        InterestItem("gym", "Fitness", InterestCategory.SPORTIVE, Icons.Default.FitnessCenter),
        InterestItem("hiking", "Doğa Yürüyüşü", InterestCategory.SPORTIVE, Icons.Default.Terrain),

        // Social
        InterestItem("music", "Müzik", InterestCategory.SOCIAL, Icons.Default.MusicNote),
        InterestItem("dance", "Dans", InterestCategory.SOCIAL, Icons.Default.TheaterComedy),
        InterestItem("photography", "Fotoğrafçılık", InterestCategory.SOCIAL, Icons.Default.CameraAlt),
        InterestItem("cinema", "Sinema", InterestCategory.SOCIAL, Icons.Default.Movie),
        InterestItem("coffee", "Kahve", InterestCategory.SOCIAL, Icons.Default.LocalCafe),
        InterestItem("food", "Yemek", InterestCategory.SOCIAL, Icons.Default.Restaurant),
        InterestItem("travel", "Seyahat", InterestCategory.SOCIAL, Icons.Default.Flight),
        InterestItem("books", "Kitap", InterestCategory.SOCIAL, Icons.Default.Book),
        InterestItem("gaming", "Oyun", InterestCategory.SOCIAL, Icons.Default.VideogameAsset),
        InterestItem("art", "Sanat", InterestCategory.SOCIAL, Icons.Default.Palette)
    )

    fun getByCategory(category: InterestCategory): List<InterestItem> =
        allInterests.filter { it.category == category }
}
