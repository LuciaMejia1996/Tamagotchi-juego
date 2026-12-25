package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.PetSimulationEngine
import com.example.model.CareSpeed
import com.example.model.FoodItem
import com.example.model.LcdOverlay
import com.example.model.LifeStage
import com.example.model.MiniGameType
import com.example.model.PetAction
import com.example.model.PetMood
import com.example.ui.components.RetroStatBar
import com.example.ui.components.TactileRoundButton
import com.example.ui.pixel.RetroLcdStage
import com.example.ui.theme.LcdInkDark
import com.example.ui.theme.LcdNightInk
import com.example.ui.theme.LocalHandheldPalette
import com.example.ui.theme.PixelAmber
import com.example.ui.theme.PixelCoral
import com.example.ui.theme.PixelDanger
import com.example.ui.theme.PixelMint
import com.example.viewmodel.PixoPetUiState

@Composable
fun HandheldPetScreen(
    state: PixoPetUiState,
    showNotifPrompt: Boolean,
    onGrantNotifPermission: () -> Unit,
    onDismissNotifPrompt: () -> Unit,
    onTapScreen: () -> Unit,
    onMoveStarLane: (Int) -> Unit,
    onSelectAction: (PetAction) -> Unit,
    onButtonA: () -> Unit,
    onButtonB: () -> Unit,
    onButtonC: () -> Unit,
    onFeed: (FoodItem) -> Unit,
    onStartMiniGame: (MiniGameType) -> Unit,
    onGuessDirection: (Int) -> Unit,
    onDismissOverlay: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenRename: () -> Unit,
    onRenameConfirm: (String) -> Unit,
    onNewEgg: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHandheldPalette.current
    val pet = state.pet ?: return
    val effectiveMood = state.tempMood ?: pet.mood
    val lcdDesc = stringResource(R.string.cd_pet_screen)

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Optional polite Android 13+ notification prompt
            AnimatedVisibility(visible = showNotifPrompt) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.cardSurface)
                        .border(1.5.dp, palette.accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Activa recordatorios para cuidar a ${pet.name}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.ink,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onDismissNotifPrompt) {
                        Text("No", style = MaterialTheme.typography.labelSmall, color = palette.inkMuted)
                    }
                    Button(
                        onClick = onGrantNotifPermission,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                        modifier = Modifier.testTag("prompt_allow_notif_btn")
                    ) {
                        Text("Sí", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // Transient in-app status/evolution/summary banner
            AnimatedVisibility(
                visible = state.banner != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                state.banner?.let { b ->
                    val bg = when {
                        b.isUrgent -> PixelDanger
                        b.isEvolution -> PixelAmber
                        else -> palette.bezelOuter
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(bg)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when {
                                b.isUrgent -> Icons.Rounded.WarningAmber
                                b.isEvolution -> Icons.Rounded.AutoAwesome
                                else -> Icons.Rounded.FavoriteIconPlaceholder
                            },
                            contentDescription = null,
                            tint = if (b.isEvolution) Color(0xFF2B200B) else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = b.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (b.isEvolution) Color(0xFF2B200B) else Color.White
                            )
                            Text(
                                text = b.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (b.isEvolution) Color(0xFF3E2E10) else Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }

            // ═══ RETRO HANDHELD DEVICE BODY ═══
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(38.dp),
                        ambientColor = palette.shellShadow,
                        spotColor = palette.shellShadow
                    )
                    .clip(RoundedCornerShape(38.dp))
                    .background(Brush.verticalGradient(listOf(palette.shellTop, palette.shellBottom)))
                    .border(3.dp, palette.shellHighlight, RoundedCornerShape(38.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Molded top header strip (screw dots + brand + quick mute)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            ScrewDot(palette.shellShadow)
                            Text(
                                text = "PIXOPET",
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.ink,
                                letterSpacing = 1.6.sp
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(palette.accent.copy(alpha = 0.18f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = CareSpeed.fromId(state.settings.careSpeedId).label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accent,
                                    fontSize = 9.sp
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onToggleSound,
                                modifier = Modifier.testTag("sound_toggle_btn")
                            ) {
                                Icon(
                                    imageVector = if (state.settings.soundEnabled) {
                                        Icons.AutoMirrored.Rounded.VolumeUp
                                    } else {
                                        Icons.AutoMirrored.Rounded.VolumeOff
                                    },
                                    contentDescription = stringResource(R.string.cd_sound_toggle),
                                    tint = palette.ink,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            ScrewDot(palette.shellShadow)
                        }
                    }

                    // Recessed LCD Bezel Frame
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(palette.bezelOuter)
                            .border(3.dp, palette.bezelInner, RoundedCornerShape(22.dp))
                            .padding(10.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Top micro-LCD pet identity header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable(onClick = onOpenRename)
                                        .padding(end = 6.dp)
                                ) {
                                    Text(
                                        text = pet.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFFF3F6EC),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = pet.species.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PixelAmber
                                    )
                                }
                                Text(
                                    text = "${pet.stage.label} • ${PetSimulationEngine.formatDuration(pet.ageSeconds)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFCDE0C4)
                                )
                            }

                            Spacer(Modifier.height(6.dp))

                            // Interactive Backlit LCD Meadow Screen
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.24f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(2.5.dp, palette.bezelInner, RoundedCornerShape(14.dp))
                                    .semantics { contentDescription = lcdDesc }
                                    .testTag("lcd_pet_screen")
                                    .pointerInput(state.starGame != null) {
                                        detectTapGestures { offset ->
                                            if (state.starGame != null && !state.starGame.finished) {
                                                val lane = ((offset.x / size.width) * 5f).toInt().coerceIn(0, 4)
                                                onMoveStarLane(lane)
                                            } else {
                                                onTapScreen()
                                            }
                                        }
                                    }
                            ) {
                                RetroLcdStage(
                                    species = pet.species,
                                    mood = effectiveMood,
                                    isSleeping = pet.isSleeping,
                                    isAlive = pet.isAlive,
                                    isSick = pet.isSick,
                                    poopCount = pet.poopCount,
                                    animTick = state.animTick,
                                    petOffsetFraction = state.petOffsetFraction,
                                    facingRight = state.facingRight,
                                    activeFood = state.activeFood,
                                    eatingStep = state.eatingStep,
                                    cleaningProgress = state.cleaningProgress,
                                    evolutionFlash = state.evolutionFlash,
                                    starGame = state.starGame,
                                    dayTop = palette.lcdDayTop,
                                    dayBottom = palette.lcdDayBottom,
                                    modifier = Modifier.fillMaxSize()
                                )

                                // Tiny top-left LCD status badge
                                val lcdInk = if (pet.isSleeping) LcdNightInk else LcdInkDark
                                if (state.starGame != null) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "PTS: ${state.starGame.score}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = lcdInk
                                        )
                                        Text(
                                            text = "${state.starGame.timeLeftSeconds.toInt()}s",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = lcdInk
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val moodText = when {
                                            !pet.isAlive -> "Descansa en paz"
                                            pet.stage == LifeStage.EGG -> "Toca para dar calor"
                                            pet.isSleeping -> "Zzz... descansando"
                                            pet.isSick -> "¡Enfermo! Dale cura"
                                            pet.poopCount > 0 -> "Necesita limpieza"
                                            effectiveMood == PetMood.HUNGRY -> "¡Tengo hambre!"
                                            effectiveMood == PetMood.SAD -> "Quiero jugar"
                                            effectiveMood == PetMood.CRITICAL -> "¡Urgente!"
                                            effectiveMood == PetMood.HAPPY -> "¡Muy feliz!"
                                            else -> "Tranquilo"
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    if (pet.isUrgent) PixelDanger.copy(alpha = 0.88f)
                                                    else lcdInk.copy(alpha = 0.14f)
                                                )
                                                .padding(horizontal = 7.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = moodText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (pet.isUrgent) Color.White else lcdInk
                                            )
                                        }

                                        if (pet.isAlive && pet.stage != LifeStage.EGG) {
                                            Text(
                                                text = "♥ ${pet.bond.toInt()}%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = lcdInk,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // Deceased action button overlay directly in LCD
                                if (!pet.isAlive) {
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = pet.passingCause ?: "Partió a las estrellas",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LcdInkDark
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Button(
                                            onClick = onNewEgg,
                                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                                            modifier = Modifier.testTag("deceased_new_egg_btn")
                                        ) {
                                            Text(stringResource(R.string.btn_new_egg), style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }

                                // Star Catcher finished overlay
                                state.starGame?.takeIf { it.finished }?.let { sg ->
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(palette.cardSurface.copy(alpha = 0.96f))
                                            .border(2.dp, palette.accent, RoundedCornerShape(14.dp))
                                            .padding(16.dp)
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("¡Fin del juego!", style = MaterialTheme.typography.titleLarge, color = palette.ink)
                                            Spacer(Modifier.height(4.dp))
                                            Text("Estrellas: ${sg.score}", style = MaterialTheme.typography.titleSmall, color = palette.accent)
                                            Spacer(Modifier.height(10.dp))
                                            Button(
                                                onClick = onDismissOverlay,
                                                colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                                                modifier = Modifier.testTag("star_finish_btn")
                                            ) {
                                                Text("Listo", style = MaterialTheme.typography.labelLarge)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Live Guess Game inline controls when active
                    if (state.guessGame != null) {
                        GuessGameControls(
                            guess = state.guessGame,
                            onGuessLeft = { onGuessDirection(-1) },
                            onGuessRight = { onGuessDirection(1) },
                            onFinish = onDismissOverlay
                        )
                        Spacer(Modifier.height(10.dp))
                    } else if (state.starGame != null) {
                        Text(
                            text = "Toca la pantalla o usa A / C para moverte",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.ink
                        )
                        Spacer(Modifier.height(10.dp))
                    } else {
                        // Core 3 Stats Row (Hambre, Felicidad, Salud)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.cardSurface.copy(alpha = 0.92f))
                                .border(1.5.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                RetroStatBar("Hambre", pet.hunger, Icons.Rounded.Restaurant, PixelCoral, Modifier.weight(1f), compact = true)
                                RetroStatBar("Felicidad", pet.happiness, Icons.Rounded.SentimentVerySatisfied, PixelAmber, Modifier.weight(1f), compact = true)
                                RetroStatBar("Salud", pet.health, Icons.Rounded.HealthAndSafety, PixelMint, Modifier.weight(1f), compact = true)
                            }
                            state.milestone?.let { m ->
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (m.isMaxStage) "Evolución máxima" else "Evolución: ${m.predictedPathLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.ink,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = m.remainingLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.accent
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { m.progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = palette.accent,
                                    trackColor = palette.cardBorder.copy(alpha = 0.45f)
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // 6-Action Tactile Care Grid
                        val actions = listOf(
                            ActionMeta(PetAction.FEED, stringResource(R.string.action_feed), Icons.Rounded.Restaurant, pet.hunger < 35f),
                            ActionMeta(PetAction.PLAY, stringResource(R.string.action_play), Icons.Rounded.SportsEsports, pet.happiness < 35f),
                            ActionMeta(PetAction.CLEAN, stringResource(R.string.action_clean), Icons.Rounded.CleaningServices, pet.poopCount > 0),
                            ActionMeta(PetAction.MEDICINE, stringResource(R.string.action_medicine), Icons.Rounded.Medication, pet.isSick),
                            ActionMeta(
                                PetAction.SLEEP,
                                if (pet.isSleeping) stringResource(R.string.action_wake) else stringResource(R.string.action_sleep),
                                if (pet.isSleeping) Icons.Rounded.LightMode else Icons.Rounded.Bedtime,
                                pet.energy < 25f && !pet.isSleeping
                            ),
                            ActionMeta(PetAction.STATS, stringResource(R.string.action_stats), Icons.Rounded.Assessment, false)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                actions.take(3).forEach { meta ->
                                    CareActionTile(
                                        meta = meta,
                                        selected = state.selectedActionIndex == meta.action.ordinal,
                                        onClick = { onSelectAction(meta.action) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                actions.drop(3).forEach { meta ->
                                    CareActionTile(
                                        meta = meta,
                                        selected = state.selectedActionIndex == meta.action.ordinal,
                                        onClick = { onSelectAction(meta.action) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Classic Molded A / B / C Physical Buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TactileRoundButton(
                            label = "A",
                            contentDesc = stringResource(R.string.cd_btn_a),
                            fillColor = palette.buttonSecondary,
                            shadowColor = palette.buttonSecondaryShadow,
                            onClick = onButtonA,
                            vibrate = state.settings.vibrationEnabled,
                            testTag = "physical_btn_a",
                            size = 54.dp,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                        TactileRoundButton(
                            label = "B",
                            contentDesc = stringResource(R.string.cd_btn_b),
                            fillColor = palette.buttonPrimary,
                            shadowColor = palette.buttonPrimaryShadow,
                            onClick = onButtonB,
                            vibrate = state.settings.vibrationEnabled,
                            testTag = "physical_btn_b",
                            size = 64.dp
                        )
                        TactileRoundButton(
                            label = "C",
                            contentDesc = stringResource(R.string.cd_btn_c),
                            fillColor = palette.buttonSecondary,
                            shadowColor = palette.buttonSecondaryShadow,
                            onClick = onButtonC,
                            vibrate = state.settings.vibrationEnabled,
                            testTag = "physical_btn_c",
                            size = 54.dp,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    // Subtle speaker grille dots
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        repeat(5) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(palette.shellShadow.copy(alpha = 0.55f))
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }

    // Active modal dialogs driven by LcdOverlay state
    when (state.activeOverlay) {
        LcdOverlay.FOOD_MENU -> FoodPickerDialog(onSelectFood = onFeed, onDismiss = onDismissOverlay)
        LcdOverlay.PLAY_MENU -> PlayPickerDialog(onSelectGame = onStartMiniGame, onDismiss = onDismissOverlay)
        LcdOverlay.STATS_SHEET -> StatsDetailDialog(
            pet = pet,
            milestone = state.milestone,
            logs = state.recentLogs,
            onRename = onOpenRename,
            onDismiss = onDismissOverlay
        )
        LcdOverlay.EVOLUTION_SPLASH -> {
            val from = state.lastEvolutionFrom
            val to = state.lastEvolutionTo
            if (from != null && to != null) {
                EvolutionSplashDialog(
                    fromSpecies = from,
                    toSpecies = to,
                    petName = pet.name,
                    animTick = state.animTick,
                    onContinue = onDismissOverlay
                )
            }
        }
        LcdOverlay.NAME_PET -> RenamePetDialog(
            currentName = pet.name,
            onConfirm = onRenameConfirm,
            onDismiss = onDismissOverlay
        )
        else -> Unit
    }
}

private val Icons.Rounded.FavoriteIconPlaceholder: ImageVector
    get() = Icons.Rounded.AutoAwesome

private data class ActionMeta(
    val action: PetAction,
    val label: String,
    val icon: ImageVector,
    val needsAlert: Boolean
)

@Composable
private fun CareActionTile(
    meta: ActionMeta,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHandheldPalette.current
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) palette.accent else palette.cardSurface.copy(alpha = 0.92f))
            .border(
                width = if (selected) 2.dp else 1.5.dp,
                color = if (selected) palette.buttonPrimaryShadow else palette.cardBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .testTag("action_${meta.action.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            Icon(
                imageVector = meta.icon,
                contentDescription = meta.label,
                tint = if (selected) Color.White else palette.ink,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = meta.label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else palette.ink,
                maxLines = 1
            )
        }
        if (meta.needsAlert) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(PixelDanger)
                    .border(1.dp, Color.White, CircleShape)
            )
        }
    }
}

@Composable
private fun ScrewDot(color: Color) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.45f))
            .border(1.dp, color.copy(alpha = 0.7f), CircleShape)
    )
}
