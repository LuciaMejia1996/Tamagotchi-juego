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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LifeStage
import com.example.model.PetSpecies
import com.example.ui.components.RetroCard
import com.example.ui.pixel.PixelSpeciesIcon
import com.example.ui.theme.LocalHandheldPalette
import com.example.ui.theme.PixelAmber
import com.example.ui.theme.PixelMint
import com.example.viewmodel.PixoPetUiState

@Composable
fun EvolutionDexScreen(
    state: PixoPetUiState,
    modifier: Modifier = Modifier
) {
    val palette = LocalHandheldPalette.current
    val discoveredCount = state.discoveredSpecies.size
    val totalCount = PetSpecies.entries.size
    val groupedStages = listOf(
        LifeStage.EGG to "Etapa Inicial",
        LifeStage.BABY to "Etapa Bebé",
        LifeStage.CHILD to "Etapa Infante",
        LifeStage.ADULT to "Formas Adultas",
        LifeStage.ELDER to "Etapa Anciano"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            RetroCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Enciclopedia de Evolución",
                                style = MaterialTheme.typography.headlineSmall,
                                color = palette.ink
                            )
                            Text(
                                text = "Tus cuidados definen cada forma",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.accentSoft)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "$discoveredCount/$totalCount",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.accent
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { discoveredCount.toFloat() / totalCount.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = PixelMint,
                        trackColor = palette.cardBorder.copy(alpha = 0.45f)
                    )
                }
            }
        }

        // Live prediction banner for active pet
        val pet = state.pet
        val milestone = state.milestone
        if (pet != null && milestone != null && pet.isAlive) {
            item {
                RetroCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.lcdDayTop)
                                .border(1.5.dp, palette.bezelOuter, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelSpeciesIcon(
                                species = milestone.nextSpecies ?: pet.species,
                                frame = state.animTick,
                                silhouette = !milestone.isMaxStage && milestone.nextSpecies?.id !in state.discoveredSpecies,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.TrendingUp,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (milestone.isMaxStage) "¡Etapa máxima alcanzada!" else "Próxima evolución: ${milestone.predictedPathLabel}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.ink
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (milestone.isMaxStage) {
                                    "${pet.name} (${pet.species.displayName}) • Calidad ${pet.careScoreAvg.toInt()}%"
                                } else {
                                    "Tiempo restante: ${milestone.remainingLabel} • Calidad ${pet.careScoreAvg.toInt()}%"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted
                            )
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { milestone.progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = palette.accent,
                                trackColor = palette.cardBorder.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }
        }

        groupedStages.forEach { (stage, header) ->
            val speciesList = PetSpecies.entries.filter { it.stage == stage }
            item {
                Text(
                    text = header,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink,
                    modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                )
            }
            items(speciesList, key = { it.id }) { species ->
                val disc = state.discoveredSpecies[species.id]
                val isDiscovered = disc != null
                val isCurrent = state.pet?.species == species
                RetroCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isCurrent) PixelAmber.copy(alpha = 0.25f) else palette.lcdDayTop
                                )
                                .border(
                                    width = if (isCurrent) 2.5.dp else 1.5.dp,
                                    color = if (isCurrent) palette.accent else palette.bezelOuter,
                                    shape = RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelSpeciesIcon(
                                species = species,
                                frame = if (isDiscovered) state.animTick else 0,
                                silhouette = !isDiscovered,
                                silhouetteColor = palette.bezelOuter.copy(alpha = 0.55f),
                                modifier = Modifier.size(48.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isDiscovered) species.displayName else "???",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.ink
                                )
                                if (isCurrent) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(palette.accent)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "ACTUAL",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Text(
                                text = species.carePathLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accent,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = if (isDiscovered) species.bio else species.hint,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkMuted
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = when {
                                isCurrent -> Icons.Rounded.AutoAwesome
                                isDiscovered -> Icons.Rounded.CheckCircle
                                else -> Icons.Rounded.Lock
                            },
                            contentDescription = if (isDiscovered) "Descubierto" else "Bloqueado",
                            tint = when {
                                isCurrent -> PixelAmber
                                isDiscovered -> PixelMint
                                else -> palette.inkMuted.copy(alpha = 0.6f)
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}
