package com.kirbypet.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kirbypet.app.data.KirbyRepository
import com.kirbypet.app.model.FoodItem
import com.kirbypet.app.model.KirbyAction
import com.kirbypet.app.model.KirbyHat
import com.kirbypet.app.model.KirbySaveState
import com.kirbypet.app.model.KirbyUiState
import com.kirbypet.app.model.RoomType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class KirbyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = KirbyRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(
        KirbyUiState(
            foodInventory = defaultFoodInventory(),
        )
    )
    val uiState: StateFlow<KirbyUiState> = _uiState.asStateFlow()

    private var transientActionJob: Job? = null
    private var tickCount = 0

    init {
        viewModelScope.launch {
            val loaded = repository.loadState()
            val updated = applyOfflineDecay(loaded, System.currentTimeMillis())
            _uiState.value = updated.toUiState()
            persistCurrentState()
            startRealtimeLoop()
        }
    }

    fun selectRoom(room: RoomType) {
        _uiState.update { state ->
            val sleeping = room == RoomType.BEDROOM && state.isLampOff
            val nextAction = when {
                sleeping -> KirbyAction.SLEEPING
                state.currentAction == KirbyAction.SLEEPING -> baseActionFor(state)
                else -> state.currentAction
            }
            state.copy(
                currentRoom = room,
                currentAction = nextAction,
            )
        }
    }

    fun feed(food: FoodItem) {
        val current = _uiState.value
        val count = current.foodInventory[food] ?: 0
        if (count <= 0) {
            setBanner("No tienes ${food.label}. ¡Compra en la tienda!")
            return
        }
        val nextInventory = current.foodInventory.toMutableMap().apply {
            val remaining = count - 1
            if (remaining > 0) put(food, remaining) else remove(food)
        }
        _uiState.update { state ->
            val withStats = state.copy(
                hunger = (state.hunger + food.hungerGain).coerceIn(0, 100),
                happiness = (state.happiness + food.happinessGain).coerceIn(0, 100),
                energy = (state.energy + food.energyGain).coerceIn(0, 100),
                foodInventory = nextInventory,
                currentAction = KirbyAction.EATING,
                statusBanner = "¡Poyo! Kirby comió ${food.label}",
            )
            addXp(withStats, 12)
        }
        scheduleActionReset(1800L)
        persistAsync()
    }

    fun petKirby() {
        val current = _uiState.value
        if (current.currentRoom == RoomType.BEDROOM && current.isLampOff) {
            setBanner("Shhh... Kirby está durmiendo")
            return
        }
        _uiState.update { state ->
            val withStats = state.copy(
                happiness = (state.happiness + 8).coerceIn(0, 100),
                currentAction = KirbyAction.HAPPY,
                statusBanner = "¡Poyo! ♥",
            )
            addXp(withStats, 5)
        }
        scheduleActionReset(1400L)
        persistAsync()
    }

    fun applySoap() {
        _uiState.update { state ->
            val bubbles = (state.soapBubbles + 1).coerceAtMost(6)
            state.copy(
                soapBubbles = bubbles,
                cleanliness = (state.cleanliness + 4).coerceIn(0, 100),
                currentAction = KirbyAction.BATHING,
                statusBanner = "¡Espuma lista! (${bubbles}/6)",
            )
        }
        scheduleActionReset(1200L)
        persistAsync()
    }

    fun rinseKirby() {
        val current = _uiState.value
        val bubbleBonus = current.soapBubbles * 12
        val cleanlinessGain = if (bubbleBonus > 0) bubbleBonus else 15
        val xpGain = if (current.soapBubbles > 0) 14 else 6
        _uiState.update { state ->
            val withStats = state.copy(
                soapBubbles = 0,
                cleanliness = (state.cleanliness + cleanlinessGain).coerceIn(0, 100),
                happiness = (state.happiness + 6).coerceIn(0, 100),
                currentAction = KirbyAction.HAPPY,
                statusBanner = "¡Kirby quedó reluciente!",
            )
            addXp(withStats, xpGain)
        }
        scheduleActionReset(1600L)
        persistAsync()
    }

    fun toggleLamp() {
        _uiState.update { state ->
            val nextLampOff = !state.isLampOff
            val isSleeping = state.currentRoom == RoomType.BEDROOM && nextLampOff
            state.copy(
                isLampOff = nextLampOff,
                currentAction = if (isSleeping) KirbyAction.SLEEPING else baseActionFor(state),
                statusBanner = if (nextLampOff) "Buenas noches, Kirby..." else "¡Buenos días, Kirby!",
            )
        }
        persistAsync()
    }

    fun buyFood(food: FoodItem) {
        val current = _uiState.value
        if (current.coins < food.price) {
            setBanner("Necesitas ${food.price} ★ para ${food.label}")
            return
        }
        val nextInventory = current.foodInventory.toMutableMap().apply {
            put(food, (get(food) ?: 0) + 1)
        }
        _uiState.update { state ->
            state.copy(
                coins = state.coins - food.price,
                foodInventory = nextInventory,
                statusBanner = "Compraste ${food.label}",
            )
        }
        persistAsync()
    }

    fun buyOrEquipHat(hat: KirbyHat) {
        val current = _uiState.value
        if (hat in current.unlockedHats) {
            _uiState.update { state ->
                state.copy(
                    equippedHat = hat,
                    currentAction = KirbyAction.HAPPY,
                    statusBanner = "Sombrero equipado: ${hat.label}",
                )
            }
            scheduleActionReset(1200L)
            persistAsync()
            return
        }
        if (current.coins < hat.price) {
            setBanner("Necesitas ${hat.price} ★ para ${hat.label}")
            return
        }
        _uiState.update { state ->
            val withHat = state.copy(
                coins = state.coins - hat.price,
                unlockedHats = state.unlockedHats + hat,
                equippedHat = hat,
                currentAction = KirbyAction.HAPPY,
                statusBanner = "¡Desbloqueaste ${hat.label}!",
            )
            addXp(withHat, 20)
        }
        scheduleActionReset(1600L)
        persistAsync()
    }

    fun onMinigameFinished(score: Int, starsEarned: Int) {
        val safeStars = starsEarned.coerceAtLeast(0)
        val safeScore = score.coerceAtLeast(0)
        _uiState.update { state ->
            val withRewards = state.copy(
                coins = state.coins + safeStars,
                happiness = (state.happiness + 15).coerceIn(0, 100),
                energy = (state.energy - 8).coerceIn(0, 100),
                hunger = (state.hunger - 5).coerceIn(0, 100),
                currentAction = KirbyAction.HAPPY,
                statusBanner = "¡Puntos: $safeScore! +$safeStars ★",
            )
            addXp(withRewards, (safeScore / 2).coerceIn(10, 45))
        }
        scheduleActionReset(2000L)
        persistAsync()
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    private fun startRealtimeLoop() {
        viewModelScope.launch {
            while (isActive) {
                delay(5_000L)
                tickCount++
                _uiState.update { state ->
                    val isSleeping = state.currentRoom == RoomType.BEDROOM && state.isLampOff
                    if (isSleeping) {
                        val nextEnergy = (state.energy + 4).coerceIn(0, 100)
                        val nextHunger = if (tickCount % 3 == 0) (state.hunger - 1).coerceIn(0, 100) else state.hunger
                        state.copy(
                            energy = nextEnergy,
                            hunger = nextHunger,
                            currentAction = KirbyAction.SLEEPING,
                        )
                    } else {
                        val nextHunger = if (tickCount % 2 == 0) (state.hunger - 1).coerceIn(0, 100) else state.hunger
                        val nextEnergy = if (tickCount % 3 == 0) (state.energy - 1).coerceIn(0, 100) else state.energy
                        val nextCleanliness = if (tickCount % 4 == 0) (state.cleanliness - 1).coerceIn(0, 100) else state.cleanliness
                        val happinessDrop = if (nextHunger < 25 || nextCleanliness < 25) 2 else if (tickCount % 3 == 0) 1 else 0
                        val nextHappiness = (state.happiness - happinessDrop).coerceIn(0, 100)
                        val updated = state.copy(
                            hunger = nextHunger,
                            energy = nextEnergy,
                            cleanliness = nextCleanliness,
                            happiness = nextHappiness,
                        )
                        if (updated.currentAction == KirbyAction.IDLE || updated.currentAction == KirbyAction.SAD) {
                            updated.copy(currentAction = baseActionFor(updated))
                        } else {
                            updated
                        }
                    }
                }
                persistCurrentState()
            }
        }
    }

    private fun scheduleActionReset(delayMs: Long) {
        transientActionJob?.cancel()
        transientActionJob = viewModelScope.launch {
            delay(delayMs)
            _uiState.update { state ->
                val isSleeping = state.currentRoom == RoomType.BEDROOM && state.isLampOff
                state.copy(
                    currentAction = if (isSleeping) KirbyAction.SLEEPING else baseActionFor(state),
                )
            }
        }
    }

    private fun setBanner(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
    }

    private fun baseActionFor(state: KirbyUiState): KirbyAction {
        return if (state.hunger < 25 || state.happiness < 25 || state.energy < 20 || state.cleanliness < 25) {
            KirbyAction.SAD
        } else {
            KirbyAction.IDLE
        }
    }

    private fun addXp(state: KirbyUiState, amount: Int): KirbyUiState {
        var level = state.level
        var xp = state.xp + amount
        var xpNeeded = xpRequiredForLevel(level)
        var bonusCoins = 0
        var leveledUp = false

        while (xp >= xpNeeded) {
            xp -= xpNeeded
            level++
            bonusCoins += 20
            xpNeeded = xpRequiredForLevel(level)
            leveledUp = true
        }

        return state.copy(
            level = level,
            xp = xp,
            xpToNextLevel = xpNeeded,
            coins = state.coins + bonusCoins,
            statusBanner = if (leveledUp) "¡Subiste al nivel $level! +$bonusCoins ★" else state.statusBanner,
        )
    }

    private fun xpRequiredForLevel(level: Int): Int = 100 + (level - 1) * 40

    private fun applyOfflineDecay(saved: KirbySaveState, nowMs: Long): KirbySaveState {
        if (saved.lastUpdatedAtMs <= 0L || nowMs <= saved.lastUpdatedAtMs) {
            return saved.copy(lastUpdatedAtMs = nowMs)
        }
        val elapsedMinutes = ((nowMs - saved.lastUpdatedAtMs) / 60_000L).toInt().coerceIn(0, 720)
        if (elapsedMinutes == 0) {
            return saved.copy(lastUpdatedAtMs = nowMs)
        }
        val hungerDrop = (elapsedMinutes / 6).coerceAtMost(55)
        val cleanlinessDrop = (elapsedMinutes / 10).coerceAtMost(45)
        val happinessDrop = (elapsedMinutes / 8).coerceAtMost(50)
        val energyDelta = if (saved.isLampOff) {
            (elapsedMinutes / 2).coerceAtMost(100)
        } else {
            -(elapsedMinutes / 8).coerceAtMost(50)
        }

        return saved.copy(
            hunger = (saved.hunger - hungerDrop).coerceIn(10, 100),
            happiness = (saved.happiness - happinessDrop).coerceIn(10, 100),
            energy = (saved.energy + energyDelta).coerceIn(10, 100),
            cleanliness = (saved.cleanliness - cleanlinessDrop).coerceIn(15, 100),
            lastUpdatedAtMs = nowMs,
        )
    }

    private fun KirbySaveState.toUiState(): KirbyUiState {
        val equipped = KirbyHat.entries.firstOrNull { it.id == equippedHatId } ?: KirbyHat.NONE
        val unlocked = unlockedHatIds
            .mapNotNull { id -> KirbyHat.entries.firstOrNull { it.id == id } }
            .toSet() + KirbyHat.NONE
        val inventory = foodInventory.mapNotNull { (id, qty) ->
            val item = FoodItem.entries.firstOrNull { it.id == id }
            if (item != null && qty > 0) item to qty else null
        }.toMap()

        val base = KirbyUiState(
            hunger = hunger.coerceIn(0, 100),
            happiness = happiness.coerceIn(0, 100),
            energy = energy.coerceIn(0, 100),
            cleanliness = cleanliness.coerceIn(0, 100),
            coins = coins.coerceAtLeast(0),
            level = level.coerceAtLeast(1),
            xp = xp.coerceAtLeast(0),
            xpToNextLevel = xpRequiredForLevel(level.coerceAtLeast(1)),
            currentRoom = if (isLampOff) RoomType.BEDROOM else RoomType.KITCHEN,
            isLampOff = isLampOff,
            equippedHat = if (equipped in unlocked) equipped else KirbyHat.NONE,
            unlockedHats = unlocked,
            foodInventory = inventory,
        )
        return base.copy(
            currentAction = if (base.currentRoom == RoomType.BEDROOM && base.isLampOff) {
                KirbyAction.SLEEPING
            } else {
                baseActionFor(base)
            },
        )
    }

    private fun KirbyUiState.toSaveState(nowMs: Long): KirbySaveState {
        return KirbySaveState(
            hunger = hunger,
            happiness = happiness,
            energy = energy,
            cleanliness = cleanliness,
            coins = coins,
            level = level,
            xp = xp,
            isLampOff = isLampOff,
            equippedHatId = equippedHat.id,
            unlockedHatIds = unlockedHats.map { it.id }.toSet(),
            foodInventory = foodInventory.entries
                .filter { it.value > 0 }
                .associate { it.key.id to it.value },
            lastUpdatedAtMs = nowMs,
        )
    }

    private fun persistAsync() {
        viewModelScope.launch {
            persistCurrentState()
        }
    }

    private suspend fun persistCurrentState() {
        repository.saveState(_uiState.value.toSaveState(System.currentTimeMillis()))
    }

    private fun defaultFoodInventory(): Map<FoodItem, Int> = mapOf(
        FoodItem.STRAWBERRY to 3,
        FoodItem.SHORTCAKE to 1,
        FoodItem.MAXIM_TOMATO to 1,
    )
}
