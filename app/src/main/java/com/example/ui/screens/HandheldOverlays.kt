package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CareLogEntity
import com.example.game.PetSimulationEngine
import com.example.model.EvolutionMilestoneInfo
import com.example.model.FoodItem
import com.example.model.GuessGameState
import com.example.model.MemoryGameState
import com.example.model.MiniGameType
import com.example.model.PetSnapshot
import com.example.model.PetSpecies
import com.example.ui.components.RetroStatBar
import com.example.ui.pixel.PixelPropIcon
import com.example.ui.pixel.PixelSpeciesIcon
import com.example.ui.pixel.PixelSprites
import com.example.ui.theme.LocalHandheldPalette
import com.example.ui.theme.PixelAmber
import com.example.ui.theme.PixelCoral
import com.example.ui.theme.PixelMint
import com.example.ui.theme.PixelSky
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FoodPickerDialog(
    onSelectFood: (FoodItem) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalHandheldPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = palette.accent)
                Spacer(Modifier.width(8.dp))
                Text("Menú de comida (8)", style = MaterialTheme.typography.titleLarge, color = palette.ink)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FoodItem.entries.forEach { food ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.accentSoft.copy(alpha = 0.45f))
                            .border(1.dp, palette.cardBorder, RoundedCornerShape(12.dp))
                            .clickable { onSelectFood(food) }
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                            .testTag("food_${food.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.lcdDayTop)
                                .border(1.dp, palette.bezelOuter, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelPropIcon(
                                matrix = PixelSprites.foodSprite(food),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(food.label, style = MaterialTheme.typography.titleMedium, color = palette.ink)
                            Text(food.note, style = MaterialTheme.typography.labelSmall, color = palette.inkMuted)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", style = MaterialTheme.typography.labelLarge, color = palette.accent)
            }
        }
    )
}

@Composable
fun PlayPickerDialog(
    onSelectGame: (MiniGameType) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalHandheldPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = palette.accent)
                Spacer(Modifier.width(8.dp))
                Text("Arcade Retro (4)", style = MaterialTheme.typography.titleLarge, color = palette.ink)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniGameType.entries.forEach { game ->
                    val sprite = when (game) {
                        MiniGameType.GUESS_DIRECTION -> PixelSprites.HEART_SPRITE
                        MiniGameType.STAR_CATCHER -> PixelSprites.STAR_SPRITE
                        MiniGameType.MEMORY_PIXEL -> PixelSprites.BOLT_SPRITE
                        MiniGameType.JUMP_RUNNER -> PixelSprites.COIN_SPRITE
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.accentSoft.copy(alpha = 0.55f))
                            .border(1.5.dp, palette.cardBorder, RoundedCornerShape(14.dp))
                            .clickable { onSelectGame(game) }
                            .padding(12.dp)
                            .testTag("game_${game.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.lcdDayTop)
                                .border(1.dp, palette.bezelOuter, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelPropIcon(sprite, Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(game.label, style = MaterialTheme.typography.titleMedium, color = palette.ink)
                            Text(game.subtitle, style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
                            Text(game.rewardHint, style = MaterialTheme.typography.labelSmall, color = palette.accent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Volver", style = MaterialTheme.typography.labelLarge, color = palette.accent)
            }
        }
    )
}

@Composable
fun GuessGameControls(
    guess: GuessGameState,
    onGuessLeft: () -> Unit,
    onGuessRight: () -> Unit,
    onFinish: () -> Unit
) {
    val palette = LocalHandheldPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.cardSurface)
            .border(1.5.dp, palette.cardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (guess.finished) "¡Resultado: ${guess.wins}/${guess.totalRounds} aciertos!"
            else "Ronda ${guess.round}/${guess.totalRounds} • Aciertos: ${guess.wins}",
            style = MaterialTheme.typography.titleSmall,
            color = palette.ink
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = when {
                guess.finished -> if (guess.wins >= 3) "¡Tu mascota saltó de alegría!" else "¡Qué divertido fue jugar!"
                guess.lastGuessCorrect == true -> "¡Acertaste! +Felicidad"
                guess.lastGuessCorrect == false -> "¡Casi! Sigue intentando"
                else -> "¿Hacia dónde saltará?"
            },
            style = MaterialTheme.typography.bodySmall,
            color = palette.accent
        )
        Spacer(Modifier.height(10.dp))
        if (guess.finished) {
            Button(
                onClick = onFinish,
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                modifier = Modifier.fillMaxWidth().testTag("guess_finish_btn")
            ) {
                Text("Terminar", style = MaterialTheme.typography.labelLarge)
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onGuessLeft,
                    enabled = guess.petDirection == 0,
                    modifier = Modifier.weight(1f).height(50.dp).testTag("guess_left_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.buttonSecondary)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Izquierda", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Izquierda", style = MaterialTheme.typography.labelLarge, color = palette.ink)
                }
                Button(
                    onClick = onGuessRight,
                    enabled = guess.petDirection == 0,
                    modifier = Modifier.weight(1f).height(50.dp).testTag("guess_right_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                ) {
                    Text("Derecha", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Derecha", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun MemoryGameControls(
    memory: MemoryGameState,
    onTapTile: (Int) -> Unit,
    onFinish: () -> Unit
) {
    val palette = LocalHandheldPalette.current
    val tiles = listOf(
        Triple(0, "Estrella", PixelSprites.STAR_SPRITE) to PixelAmber,
        Triple(1, "Corazón", PixelSprites.HEART_SPRITE) to PixelCoral,
        Triple(2, "Manzana", PixelSprites.APPLE_SPRITE) to PixelMint,
        Triple(3, "Rayo", PixelSprites.BOLT_SPRITE) to PixelSky
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.cardSurface)
            .border(1.5.dp, palette.cardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Memoria Pixel • Ronda ${memory.round}/${memory.maxRounds}",
            style = MaterialTheme.typography.titleSmall,
            color = palette.ink
        )
        Spacer(Modifier.height(4.dp))
        Text(memory.statusText, style = MaterialTheme.typography.bodySmall, color = palette.accent)
        Spacer(Modifier.height(10.dp))

        if (memory.finished) {
            Button(
                onClick = onFinish,
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                modifier = Modifier.fillMaxWidth().testTag("memory_finish_btn")
            ) {
                Text("Terminar", style = MaterialTheme.typography.labelLarge)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    tiles.take(2).forEach { (meta, color) ->
                        val active = memory.showingIndex == meta.first
                        MemoryTileButton(
                            label = meta.second,
                            sprite = meta.third,
                            baseColor = color,
                            highlighted = active,
                            enabled = !memory.isShowingSequence,
                            onClick = { onTapTile(meta.first) },
                            modifier = Modifier.weight(1f).testTag("memory_tile_${meta.first}")
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    tiles.drop(2).forEach { (meta, color) ->
                        val active = memory.showingIndex == meta.first
                        MemoryTileButton(
                            label = meta.second,
                            sprite = meta.third,
                            baseColor = color,
                            highlighted = active,
                            enabled = !memory.isShowingSequence,
                            onClick = { onTapTile(meta.first) },
                            modifier = Modifier.weight(1f).testTag("memory_tile_${meta.first}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryTileButton(
    label: String,
    sprite: List<String>,
    baseColor: Color,
    highlighted: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (highlighted) baseColor else baseColor.copy(alpha = 0.25f))
            .border(
                width = if (highlighted) 3.dp else 1.5.dp,
                color = if (highlighted) Color.White else baseColor,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        PixelPropIcon(sprite, Modifier.size(26.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (highlighted) Color.White else LocalHandheldPalette.current.ink
        )
    }
}

@Composable
fun StatsDetailDialog(
    pet: PetSnapshot,
    milestone: EvolutionMilestoneInfo?,
    logs: List<CareLogEntity>,
    onRename: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalHandheldPalette.current
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale("es", "ES")) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("${pet.name} • ${pet.species.displayName}", style = MaterialTheme.typography.titleLarge, color = palette.ink)
                    Text("${pet.stage.label} • Edad ${PetSimulationEngine.formatDuration(pet.ageSeconds)}", style = MaterialTheme.typography.labelSmall, color = palette.accent)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = palette.inkMuted)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RetroStatBar("Hambre", pet.hunger, Icons.Rounded.Restaurant, PixelCoral)
                RetroStatBar("Felicidad", pet.happiness, Icons.Rounded.SentimentVerySatisfied, PixelAmber)
                RetroStatBar("Salud", pet.health, Icons.Rounded.HealthAndSafety, PixelMint)
                RetroStatBar("Energía", pet.energy, Icons.Rounded.Bolt, PixelSky)
                RetroStatBar("Limpieza", pet.cleanliness, Icons.Rounded.CleaningServices, Color(0xFF5FB0BA))
                RetroStatBar("Vínculo", pet.bond, Icons.Rounded.Favorite, Color(0xFFD64B7A))

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.accentSoft.copy(alpha = 0.5f))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MiniStat("Monedas", "${pet.coins}")
                    MiniStat("Calidad", "${pet.careScoreAvg.toInt()}%")
                    MiniStat("Juegos", "${pet.gamesWon}/${pet.gamesPlayed}")
                    MiniStat("Muebles", "${pet.equippedFurniture.size}")
                }

                if (milestone != null && !milestone.isMaxStage) {
                    Text(
                        text = "Próximo hito: ${milestone.predictedPathLabel} (${milestone.remainingLabel})",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accent,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (logs.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.History, contentDescription = null, tint = palette.inkMuted, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Historial reciente", style = MaterialTheme.typography.titleSmall, color = palette.ink)
                    }
                    logs.take(5).forEach { log ->
                        Text(
                            text = "${timeFormat.format(Date(log.timestamp))} • ${log.message}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkMuted
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onRename, modifier = Modifier.testTag("stats_rename_btn")) {
                Text("Cambiar nombre", style = MaterialTheme.typography.labelLarge, color = palette.accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Listo", style = MaterialTheme.typography.labelLarge, color = palette.ink)
            }
        }
    )
}

@Composable
private fun MiniStat(label: String, value: String) {
    val palette = LocalHandheldPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.labelLarge, color = palette.ink)
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.inkMuted)
    }
}

@Composable
fun EvolutionSplashDialog(
    fromSpecies: PetSpecies,
    toSpecies: PetSpecies,
    petName: String,
    animTick: Int,
    onContinue: () -> Unit
) {
    val palette = LocalHandheldPalette.current
    AlertDialog(
        onDismissRequest = onContinue,
        containerColor = palette.cardSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PixelAmber)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (fromSpecies == PetSpecies.EGG) "¡Ha nacido!" else "¡Evolución!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PixelSpeciesIcon(fromSpecies, Modifier.size(48.dp), frame = 0)
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = palette.accent)
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.lcdDayTop)
                            .border(2.dp, palette.accent, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        PixelSpeciesIcon(toSpecies, Modifier.size(64.dp), frame = animTick)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "$petName ahora es ${toSpecies.displayName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = toSpecies.carePathLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.accent
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = toSpecies.bio,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkMuted
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onContinue,
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                modifier = Modifier.fillMaxWidth().testTag("evo_continue_btn")
            ) {
                Text("¡Genial!", style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}

@Composable
fun RenamePetDialog(
    currentName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember(currentName) { mutableStateOf(currentName) }
    val palette = LocalHandheldPalette.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        title = { Text("Nombre de tu mascota", style = MaterialTheme.typography.titleLarge, color = palette.ink) },
        text = {
            OutlinedTextField(
                value = draft,
                onValueChange = { if (it.length <= 12) draft = it },
                singleLine = true,
                label = { Text("Nombre (máx. 12 letras)") },
                modifier = Modifier.fillMaxWidth().testTag("rename_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(draft) },
                enabled = draft.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                modifier = Modifier.testTag("rename_confirm_btn")
            ) {
                Text("Guardar", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}
