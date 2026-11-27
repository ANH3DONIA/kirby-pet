package com.kirbypet.app.model

import kotlinx.serialization.Serializable

enum class RoomType(val label: String) {
    KITCHEN("Cocina"),
    PLAYROOM("Juegos"),
    BATHROOM("Baño"),
    BEDROOM("Dormir"),
}

enum class KirbyHat(
    val id: String,
    val label: String,
    val price: Int,
) {
    NONE("none", "Clásico", 0),
    SWORD("sword", "Espada", 40),
    FIRE("fire", "Fuego", 60),
    CHEF("chef", "Chef", 50),
    SLEEP("sleep", "Dormir", 30),
    CROWN("crown", "Corona", 100),
}

enum class FoodItem(
    val id: String,
    val label: String,
    val price: Int,
    val hungerGain: Int,
    val happinessGain: Int,
    val energyGain: Int,
) {
    STRAWBERRY("strawberry", "Fresa", 8, 18, 8, 2),
    SHORTCAKE("shortcake", "Pastel", 18, 30, 20, 5),
    MAXIM_TOMATO("maxim_tomato", "Maxim Tomato", 35, 65, 25, 25),
    PEP_BREW("pep_brew", "Pep Brew", 22, 15, 10, 40),
    STAR_CANDY("star_candy", "Caramelo ★", 15, 12, 30, 10),
}

enum class KirbyAction {
    IDLE,
    EATING,
    HAPPY,
    BATHING,
    SLEEPING,
    SAD,
}

@Serializable
data class KirbySaveState(
    val hunger: Int = 82,
    val happiness: Int = 85,
    val energy: Int = 80,
    val cleanliness: Int = 88,
    val coins: Int = 50,
    val level: Int = 1,
    val xp: Int = 0,
    val isLampOff: Boolean = false,
    val equippedHatId: String = KirbyHat.NONE.id,
    val unlockedHatIds: Set<String> = setOf(KirbyHat.NONE.id),
    val foodInventory: Map<String, Int> = mapOf(
        FoodItem.STRAWBERRY.id to 3,
        FoodItem.SHORTCAKE.id to 1,
        FoodItem.MAXIM_TOMATO.id to 1,
    ),
    val lastUpdatedAtMs: Long = 0L,
)

data class KirbyUiState(
    val hunger: Int = 82,
    val happiness: Int = 85,
    val energy: Int = 80,
    val cleanliness: Int = 88,
    val coins: Int = 50,
    val level: Int = 1,
    val xp: Int = 0,
    val xpToNextLevel: Int = 100,
    val currentRoom: RoomType = RoomType.KITCHEN,
    val currentAction: KirbyAction = KirbyAction.IDLE,
    val isLampOff: Boolean = false,
    val soapBubbles: Int = 0,
    val equippedHat: KirbyHat = KirbyHat.NONE,
    val unlockedHats: Set<KirbyHat> = setOf(KirbyHat.NONE),
    val foodInventory: Map<FoodItem, Int> = emptyMap(),
    val statusBanner: String? = null,
)
