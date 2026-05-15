package com.example.nammavastra

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.*

@Composable
fun AppNavigation() {

    var currentScreen by remember { mutableStateOf("home") }

    Column {

        TopNavBar(
            current = currentScreen,
            onHome = { currentScreen = "home" },
            onTrends = { currentScreen = "trend" },
            onGallery = { currentScreen = "gallery" },
            onCalculator = { currentScreen = "material" },
            onStory = { currentScreen = "story" },
            onWeaver = { currentScreen = "weaverProfile" }
        )

        when (currentScreen) {

            "home" -> HomeScreen(
                onTrendClick = { currentScreen = "trend" },
                onGalleryClick = { currentScreen = "gallery" },
                onMaterialClick = { currentScreen = "material" },
                onStoryClick = { currentScreen = "story" }
            )

            "trend" -> TrendBoardScreen(
                onBack = { currentScreen = "home" }
            )

            "gallery" -> LoomGalleryScreen(
                onBack = { currentScreen = "home" }
            )

            "material" -> MaterialCostScreen(
                onBack = { currentScreen = "home" }
            )

            "story" -> WeaverStoryScreen(
                onBack = { currentScreen = "home" }
            )

            "weaverProfile" -> WeaverProfileScreen(
                onBack = { currentScreen = "home" }
            )
        }
    }
}