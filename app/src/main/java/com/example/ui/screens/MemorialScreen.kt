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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.MemorialEntity
import com.example.game.PetSimulationEngine
import com.example.model.PetSpecies
import com.example.ui.components.RetroCard
import com.example.ui.pixel.PixelPropIcon
import com.example.ui.pixel.PixelSpeciesIcon
import com.example.ui.pixel.PixelSprites
import com.example.ui.theme.LocalHandheldPalette
import com.example.ui.theme.PixelAmber
import com.example.ui.theme.PixelCoral
import com.example.ui.theme.PixelSky
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MemorialScreen(
    memorials: List<MemorialEntity>,
    animTick: Int,
    onDeleteMemorial: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHandheldPalette.current
    var pendingDelete by remember { mutableStateOf<MemorialEntity?>(null) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale("es", "ES")) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            RetroCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = PixelAmber,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Álbum de Recuerdos",
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.ink
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Homenaje a las mascotas que crecieron a tu lado.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkMuted
                    )
                }
            }
        }

        if (memorials.isEmpty()) {
            item {
                RetroCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.lcdDayTop)
                                .border(2.dp, palette.bezelOuter, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelPropIcon(
                                matrix = PixelSprites.ANGEL_MEMORIAL,
                                modifier = Modifier.size(58.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Aún no hay recuerdos",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.ink
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Cuida bien a tu mascota actual. Cuando su ciclo termine, su historia quedará guardada aquí para siempre.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkMuted
                        )
                    }
                }
            }
        } else {
            items(memorials, key = { it.id }) { item ->
                val species = PetSpecies.fromId(item.speciesId)
                RetroCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.lcdDayTop)
                                    .border(1.5.dp, palette.bezelOuter, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                PixelSpeciesIcon(
                                    species = species,
                                    frame = animTick,
                                    modifier = Modifier.size(46.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = palette.ink
                                )
                                Text(
                                    text = "${species.displayName} • ${dateFormat.format(Date(item.passedTimestamp))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accent
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.passingCause,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.inkMuted
                                )
                            }
                            IconButton(
                                onClick = { pendingDelete = item },
                                modifier = Modifier.testTag("delete_memorial_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Eliminar recuerdo",
                                    tint = palette.inkMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MemorialChip(Icons.Rounded.Timer, PetSimulationEngine.formatDuration(item.ageSeconds), PixelSky, Modifier.weight(1f))
                            MemorialChip(Icons.Rounded.Favorite, "${item.careScoreAvg}% cuidado", PixelCoral, Modifier.weight(1f))
                            MemorialChip(Icons.Rounded.SportsEsports, "${item.gamesWon} vic.", PixelAmber, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }

    pendingDelete?.let { mem ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("¿Borrar recuerdo?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Se eliminará el registro de ${mem.name} del álbum de recuerdos.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteMemorial(mem.id)
                        pendingDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_memorial")
                ) {
                    Text("Eliminar", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancelar", style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }
}

@Composable
private fun MemorialChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalHandheldPalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(palette.accentSoft.copy(alpha = 0.55f))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = palette.ink)
    }
}
