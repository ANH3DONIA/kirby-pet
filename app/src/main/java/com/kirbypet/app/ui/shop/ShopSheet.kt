package com.kirbypet.app.ui.shop

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kirbypet.app.model.FoodItem
import com.kirbypet.app.model.KirbyHat
import com.kirbypet.app.model.KirbyUiState
import com.kirbypet.app.ui.foodEmoji

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopSheet(
    uiState: KirbyUiState,
    onDismiss: () -> Unit,
    onBuyFood: (FoodItem) -> Unit,
    onBuyOrEquipHat: (KirbyHat) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Comida", "Sombreros")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            // Header with title and coins balance
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tienda de Dream Land",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFFFF3C4),
                    border = BorderStroke(1.dp, Color(0xFFFFCA28)),
                ) {
                    Text(
                        text = "★ ${uiState.coins}",
                        color = Color(0xFF7A4F01),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            PrimaryTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = FontWeight.SemiBold) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(FoodItem.entries, key = { it.id }) { food ->
                        val owned = uiState.foodInventory[food] ?: 0
                        FoodShopRow(
                            food = food,
                            ownedCount = owned,
                            canAfford = uiState.coins >= food.price,
                            onBuy = { onBuyFood(food) },
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(KirbyHat.entries, key = { it.id }) { hat ->
                        val isUnlocked = hat in uiState.unlockedHats
                        val isEquipped = uiState.equippedHat == hat
                        HatShopRow(
                            hat = hat,
                            isUnlocked = isUnlocked,
                            isEquipped = isEquipped,
                            canAfford = uiState.coins >= hat.price,
                            onAction = { onBuyOrEquipHat(hat) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodShopRow(
    food: FoodItem,
    ownedCount: Int,
    canAfford: Boolean,
    onBuy: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = foodEmoji(food),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${food.label} (x$ownedCount)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "+${food.hungerGain} Hambre  +${food.happinessGain} Feliz  +${food.energyGain} Energía",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Button(
                onClick = onBuy,
                enabled = canAfford,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "★${food.price}",
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun HatShopRow(
    hat: KirbyHat,
    isUnlocked: Boolean,
    isEquipped: Boolean,
    canAfford: Boolean,
    onAction: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = hatEmoji(hat),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = hat.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (hat.price == 0) "Incluido" else "Precio: ★${hat.price}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            when {
                isEquipped -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "Equipado",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
                isUnlocked -> {
                    FilledTonalButton(
                        onClick = onAction,
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Equipar", fontWeight = FontWeight.SemiBold)
                    }
                }
                else -> {
                    Button(
                        onClick = onAction,
                        enabled = canAfford,
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Comprar ★${hat.price}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun hatEmoji(hat: KirbyHat): String = when (hat) {
    KirbyHat.NONE -> "🌸"
    KirbyHat.SWORD -> "⚔️"
    KirbyHat.FIRE -> "🔥"
    KirbyHat.CHEF -> "👨‍🍳"
    KirbyHat.SLEEP -> "🌙"
    KirbyHat.CROWN -> "👑"
}
