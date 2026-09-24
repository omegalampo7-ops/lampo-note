package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class ListIconOption(val key: String, val label: String, val icon: ImageVector)

object ListIconHelper {
    val availableIcons = listOf(
        ListIconOption("AutoStories", "Stories", Icons.Default.AutoStories),
        ListIconOption("Work", "Work", Icons.Default.Work),
        ListIconOption("Lightbulb", "Ideas", Icons.Default.Lightbulb),
        ListIconOption("Waves", "Ocean", Icons.Default.Waves),
        ListIconOption("Star", "Cosmic", Icons.Default.Star),
        ListIconOption("RocketLaunch", "Future", Icons.Default.RocketLaunch),
        ListIconOption("Psychology", "Thoughts", Icons.Default.Psychology),
        ListIconOption("Favorite", "Personal", Icons.Default.Favorite),
        ListIconOption("Diamond", "Treasures", Icons.Default.Diamond),
        ListIconOption("Palette", "Creative", Icons.Default.Palette)
    )

    val availableColors = listOf(
        "#00F2FE", // Cyan
        "#9D4EDD", // Violet
        "#FFD166", // Gold
        "#4CC9F0", // Azure
        "#FF758F", // Coral
        "#06D6A0"  // Emerald
    )

    fun getIcon(key: String): ImageVector {
        return availableIcons.find { it.key == key }?.icon ?: Icons.Default.Star
    }

    fun parseColor(hex: String): Color {
        return try {
            Color(android.graphics.Color.parseColor(hex))
        } catch (e: Exception) {
            Color(0xFF00F2FE)
        }
    }
}
