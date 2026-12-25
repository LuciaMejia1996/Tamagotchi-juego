package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.FurnitureItem
import com.example.model.PetSnapshot
import com.example.model.RoomTheme
import com.example.ui.components.RetroCard
import com.example.ui.pixel.PixelPropIcon
import com.example.ui.pixel.PixelSprites
import com.example.ui.theme.LocalHandheldPalette
import com.example.ui.theme.PixelAmber
import com.example.ui.theme.PixelMint

@Composable
fun ShopScreen(
    pet: PetSnapshot,
    onBuyOrToggleFurniture: (FurnitureItem) -> Unit,
    onBuyOrSelectTheme: (RoomTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHandheldPalette.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            RetroCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = palette.accent)
                            Spacer(Modifier.width(8.dp))
                            Text("Tienda y Cuarto", style = MaterialTheme.typography.headlineSmall, color = palette.ink)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Decora la habitación de ${pet.name}. ¡Gana monedas jugando!",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkMuted
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(PixelAmber.copy(alpha = 0.25f))
                            .border(1.5.dp, PixelAmber, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PixelPropIcon(PixelSprites.COIN_SPRITE, Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "${pet.coins}",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.ink,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Muebles para tu cuarto",
                style = MaterialTheme.typography.titleMedium,
                color = palette.ink,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }

        items(FurnitureItem.entries, key = { it.id }) { item ->
            val owned = item.id in pet.ownedFurniture
            val equipped = item.id in pet.equippedFurniture
            val canAfford = pet.coins >= item.price

            RetroCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.lcdDayTop)
                            .border(
                                width = if (equipped) 2.5.dp else 1.5.dp,
                                color = if (equipped) PixelMint else palette.bezelOuter,
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        PixelPropIcon(
                            matrix = PixelSprites.furnitureSprite(item),
                            modifier = Modifier.size(44.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.displayName, style = MaterialTheme.typography.titleMedium, color = palette.ink)
                        Text(item.bonusLabel, style = MaterialTheme.typography.labelSmall, color = palette.accent, fontWeight = FontWeight.Bold)
                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
                    }
                    Spacer(Modifier.width(8.dp))
                    if (owned) {
                        if (equipped) {
                            OutlinedButton(
                                onClick = { onBuyOrToggleFurniture(item) },
                                modifier = Modifier.testTag("furniture_${item.id}")
                            ) {
                                Text("Quitar", style = MaterialTheme.typography.labelSmall, color = palette.ink)
                            }
                        } else {
                            Button(
                                onClick = { onBuyOrToggleFurniture(item) },
                                colors = ButtonDefaults.buttonColors(containerColor = PixelMint),
                                modifier = Modifier.testTag("furniture_${item.id}")
                            ) {
                                Text("Poner", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    } else {
                        Button(
                            onClick = { onBuyOrToggleFurniture(item) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (canAfford) palette.accent else palette.inkMuted.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.testTag("furniture_${item.id}")
                        ) {
                            PixelPropIcon(PixelSprites.COIN_SPRITE, Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${item.price}", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 4.dp, top = 8.dp)
            ) {
                Icon(Icons.Rounded.Wallpaper, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Fondos del cuarto", style = MaterialTheme.typography.titleMedium, color = palette.ink)
            }
        }

        items(RoomTheme.entries, key = { it.id }) { theme ->
            val owned = theme.id in pet.ownedRoomThemes
            val active = pet.roomTheme == theme
            val canAfford = pet.coins >= theme.price
            val (cTop, cBot) = when (theme) {
                RoomTheme.MEADOW -> palette.lcdDayTop to palette.lcdDayBottom
                RoomTheme.PASTEL_ROOM -> Color(0xFFFFF0DC) to Color(0xFFF2D8B8)
                RoomTheme.SUNSET -> Color(0xFFFAD0B4) to Color(0xFFEB9F86)
                RoomTheme.COSMOS -> Color(0xFF2B2D52) to Color(0xFF1B1D3B)
            }

            RetroCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.verticalGradient(listOf(cTop, cBot)))
                            .border(
                                width = if (active) 2.5.dp else 1.5.dp,
                                color = if (active) palette.accent else palette.bezelOuter,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (active) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Activo", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(theme.displayName, style = MaterialTheme.typography.titleMedium, color = palette.ink)
                        Text(theme.description, style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
                    }
                    Spacer(Modifier.width(8.dp))
                    when {
                        active -> {
                            Text(
                                text = "ACTIVO",
                                style = MaterialTheme.typography.labelSmall,
                                color = PixelMint,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        owned -> {
                            OutlinedButton(
                                onClick = { onBuyOrSelectTheme(theme) },
                                modifier = Modifier.testTag("theme_${theme.id}")
                            ) {
                                Text("Usar", style = MaterialTheme.typography.labelSmall, color = palette.ink)
                            }
                        }
                        else -> {
                            Button(
                                onClick = { onBuyOrSelectTheme(theme) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (canAfford) palette.accent else palette.inkMuted.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier.testTag("theme_${theme.id}")
                            ) {
                                PixelPropIcon(PixelSprites.COIN_SPRITE, Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${theme.price}", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}
