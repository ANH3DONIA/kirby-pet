package com.kirbypet.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Shower
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kirbypet.app.model.FoodItem
import com.kirbypet.app.model.KirbyUiState
import com.kirbypet.app.model.RoomType
import com.kirbypet.app.ui.canvas.KirbyCanvas
import com.kirbypet.app.ui.canvas.RoomBackground
import com.kirbypet.app.ui.minigame.StarCatchMinigame
import com.kirbypet.app.ui.shop.ShopSheet
import com.kirbypet.app.viewmodel.KirbyViewModel
import kotlinx.coroutines.delay

@Composable
fun KirbyPetApp(
    viewModel: KirbyViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showShop by rememberSaveable { mutableStateOf(false) }
    var isPlayingMinigame by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.statusBanner) {
        if (uiState.statusBanner != null) {
            delay(2200L)
            viewModel.clearBanner()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed Dream Land room background
        RoomBackground(
            room = uiState.currentRoom,
            isLampOff = uiState.isLampOff,
            modifier = Modifier.fillMaxSize(),
        )

        // Main HUD + Center Kirby + Room Action Tray + Bottom NavigationBar
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            TopHud(
                uiState = uiState,
                onOpenShop = { showShop = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )

            // Center Stage with Kirby & Status Banner Toast
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                KirbyCanvas(
                    action = uiState.currentAction,
                    equippedHat = uiState.equippedHat,
                    cleanliness = uiState.cleanliness,
                    soapBubbles = uiState.soapBubbles,
                    isSleepy = uiState.energy < 30,
                    onTapKirby = { viewModel.petKirby() },
                    modifier = Modifier.size(260.dp),
                )

                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.statusBanner != null,
                    enter = fadeIn(tween(200)) + slideInVertically(tween(220)) { -it / 2 },
                    exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { -it / 2 },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp, start = 20.dp, end = 20.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.9f),
                        shadowElevation = 6.dp,
                    ) {
                        Text(
                            text = uiState.statusBanner.orEmpty(),
                            color = MaterialTheme.colorScheme.inverseOnSurface,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                        )
                    }
                }
            }

            // Room-specific action tray
            RoomActionTray(
                uiState = uiState,
                onFeed = { food ->
                    val owned = uiState.foodInventory[food] ?: 0
                    if (owned > 0) {
                        viewModel.feed(food)
                    } else {
                        showShop = true
                    }
                },
                onPet = { viewModel.petKirby() },
                onStartMinigame = { isPlayingMinigame = true },
                onApplySoap = { viewModel.applySoap() },
                onRinse = { viewModel.rinseKirby() },
                onToggleLamp = { viewModel.toggleLamp() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )

            // Bottom NavigationBar
            RoomNavigationBar(
                currentRoom = uiState.currentRoom,
                onSelectRoom = { viewModel.selectRoom(it) },
            )
        }

        // Shop Modal Bottom Sheet
        if (showShop) {
            ShopSheet(
                uiState = uiState,
                onDismiss = { showShop = false },
                onBuyFood = { viewModel.buyFood(it) },
                onBuyOrEquipHat = { viewModel.buyOrEquipHat(it) },
            )
        }

        // Full-screen Star Catch Minigame Overlay
        if (isPlayingMinigame) {
            StarCatchMinigame(
                onExit = { isPlayingMinigame = false },
                onFinished = { score, starsEarned ->
                    viewModel.onMinigameFinished(score, starsEarned)
                    isPlayingMinigame = false
                },
            )
        }
    }
}

@Composable
private fun TopHud(
    uiState: KirbyUiState,
    onOpenShop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        tonalElevation = 4.dp,
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Row 1: Level + XP bar, Coins pill, Shop button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Level badge + XP mini bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Text(
                            text = "Nv. ${uiState.level}",
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Column(modifier = Modifier.width(74.dp)) {
                        val xpProgress by animateFloatAsState(
                            targetValue = (uiState.xp.toFloat() / uiState.xpToNextLevel.coerceAtLeast(1).toFloat())
                                .coerceIn(0f, 1f),
                            animationSpec = tween(350),
                            label = "xpProgress",
                        )
                        LinearProgressIndicator(
                            progress = { xpProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Color(0xFFFFB300),
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round,
                        )
                        Text(
                            text = "${uiState.xp}/${uiState.xpToNextLevel} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }

                // Coins pill + Shop button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFFFF3C4),
                        border = BorderStroke(1.dp, Color(0xFFFFCA28)),
                    ) {
                        Text(
                            text = "★ ${uiState.coins}",
                            color = Color(0xFF7A4F01),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }

                    IconButton(
                        onClick = onOpenShop,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                        modifier = Modifier.size(38.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = "Tienda",
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Row 2: 4 compact color-coded need indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NeedBar(
                    label = "Hambre",
                    value = uiState.hunger,
                    color = Color(0xFFFF7043),
                    modifier = Modifier.weight(1f),
                )
                NeedBar(
                    label = "Felicidad",
                    value = uiState.happiness,
                    color = Color(0xFFEC407A),
                    modifier = Modifier.weight(1f),
                )
                NeedBar(
                    label = "Energía",
                    value = uiState.energy,
                    color = Color(0xFFFFB300),
                    modifier = Modifier.weight(1f),
                )
                NeedBar(
                    label = "Limpieza",
                    value = uiState.cleanliness,
                    color = Color(0xFF26C6DA),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun NeedBar(
    label: String,
    value: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (value / 100f).coerceIn(0f, 1f),
        animationSpec = tween(400),
        label = label,
    )
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "$value",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (value < 25) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
        }
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50)),
            color = if (value < 25) MaterialTheme.colorScheme.error else color,
            trackColor = color.copy(alpha = 0.2f),
            strokeCap = StrokeCap.Round,
        )
    }
}

@Composable
private fun RoomActionTray(
    uiState: KirbyUiState,
    onFeed: (FoodItem) -> Unit,
    onPet: () -> Unit,
    onStartMinigame: () -> Unit,
    onApplySoap: () -> Unit,
    onRinse: () -> Unit,
    onToggleLamp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        tonalElevation = 4.dp,
        shadowElevation = 4.dp,
    ) {
        when (uiState.currentRoom) {
            RoomType.KITCHEN -> {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(FoodItem.entries, key = { it.id }) { food ->
                        val owned = uiState.foodInventory[food] ?: 0
                        FoodQuickCard(
                            food = food,
                            ownedCount = owned,
                            onClick = { onFeed(food) },
                        )
                    }
                }
            }

            RoomType.PLAYROOM -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilledTonalButton(
                        onClick = onPet,
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Acariciar", fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onStartMinigame,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFB300),
                            contentColor = Color(0xFF3E2723),
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Jugar: Atrapa Estrellas ★",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            RoomType.BATHROOM -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilledTonalButton(
                        onClick = onApplySoap,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CleaningServices,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Enjabonar", fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onRinse,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF26C6DA),
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(vertical = 12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shower,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Duchar", fontWeight = FontWeight.Bold)
                    }
                }
            }

            RoomType.BEDROOM -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (uiState.isLampOff) "Kirby está descansando…" else "Hora de dormir",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Descansa para recuperar energía",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = onToggleLamp,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.isLampOff) Color(0xFFFFCA28) else Color(0xFF5C6BC0),
                            contentColor = if (uiState.isLampOff) Color(0xFF3E2723) else Color.White,
                        ),
                    ) {
                        Icon(
                            imageVector = if (uiState.isLampOff) Icons.Rounded.Lightbulb else Icons.Rounded.Nightlight,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.isLampOff) "Encender luz" else "Apagar luz",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodQuickCard(
    food: FoodItem,
    ownedCount: Int,
    onClick: () -> Unit,
) {
    val isAvailable = ownedCount > 0
    Surface(
        modifier = Modifier
            .width(92.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (isAvailable) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isAvailable) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else Color.Transparent,
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = foodEmoji(food),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = food.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Box(
                modifier = Modifier
                    .background(
                        color = if (isAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        shape = CircleShape,
                    )
                    .padding(horizontal = 8.dp, vertical = 1.dp),
            ) {
                Text(
                    text = if (isAvailable) "x$ownedCount" else "Tienda",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun RoomNavigationBar(
    currentRoom: RoomType,
    onSelectRoom: (RoomType) -> Unit,
) {
    NavigationBar(
        modifier = Modifier.navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
    ) {
        RoomType.entries.forEach { room ->
            NavigationBarItem(
                selected = room == currentRoom,
                onClick = { onSelectRoom(room) },
                icon = {
                    Icon(
                        imageVector = roomIcon(room),
                        contentDescription = room.label,
                    )
                },
                label = {
                    Text(
                        text = room.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
    }
}

private fun roomIcon(room: RoomType): ImageVector = when (room) {
    RoomType.KITCHEN -> Icons.Rounded.Restaurant
    RoomType.PLAYROOM -> Icons.Rounded.SportsEsports
    RoomType.BATHROOM -> Icons.Rounded.WaterDrop
    RoomType.BEDROOM -> Icons.Rounded.Bedtime
}

internal fun foodEmoji(food: FoodItem): String = when (food) {
    FoodItem.STRAWBERRY -> "🍓"
    FoodItem.SHORTCAKE -> "🍰"
    FoodItem.MAXIM_TOMATO -> "🍅"
    FoodItem.PEP_BREW -> "🧃"
    FoodItem.STAR_CANDY -> "🍬"
}
