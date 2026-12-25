package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.example.model.AppSettings
import com.example.model.CareSpeed
import com.example.ui.components.RetroCard
import com.example.ui.theme.LocalHandheldPalette
import com.example.ui.theme.ShellStyle
import com.example.ui.theme.paletteForShell

@Composable
fun SettingsScreen(
    settings: AppSettings,
    hasNotifPermission: Boolean,
    onRequestNotifPermission: () -> Unit,
    onSelectShell: (ShellStyle) -> Unit,
    onSelectSpeed: (CareSpeed) -> Unit,
    onToggleNotifs: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onTestSound: () -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onTestNotification: () -> Unit,
    onNewEgg: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHandheldPalette.current
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            RetroCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = palette.accent)
                        Spacer(Modifier.width(8.dp))
                        Text("Carcasa retro", style = MaterialTheme.typography.titleLarge, color = palette.ink)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShellStyle.entries.forEach { shell ->
                            val swatch = paletteForShell(shell)
                            val selected = settings.shellStyleId == shell.id
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) palette.accentSoft else Color.Transparent)
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) palette.accent else palette.cardBorder,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectShell(shell) }
                                    .padding(vertical = 10.dp, horizontal = 4.dp)
                                    .testTag("shell_${shell.id}"),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(swatch.shellTop)
                                        .border(3.dp, swatch.buttonPrimary, CircleShape)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = shell.displayName.substringBefore(" "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.ink
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            RetroCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Speed, contentDescription = null, tint = palette.accent)
                        Spacer(Modifier.width(8.dp))
                        Text("Ritmo de vida", style = MaterialTheme.typography.titleLarge, color = palette.ink)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Controla qué tan rápido baja el hambre y evoluciona tu mascota.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkMuted
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CareSpeed.entries.forEach { speed ->
                            val selected = settings.careSpeedId == speed.id
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) palette.accent else palette.accentSoft.copy(alpha = 0.45f))
                                    .clickable { onSelectSpeed(speed) }
                                    .padding(vertical = 12.dp, horizontal = 6.dp)
                                    .testTag("speed_${speed.id}"),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = speed.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else palette.ink
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = speed.description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.White.copy(alpha = 0.9f) else palette.inkMuted,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            RetroCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = palette.accent)
                        Spacer(Modifier.width(8.dp))
                        Text("Recordatorios", style = MaterialTheme.typography.titleLarge, color = palette.ink)
                    }

                    SettingToggleRow(
                        title = "Notificaciones de cuidado",
                        subtitle = if (hasNotifPermission) "Avisos activos en segundo plano" else "Permiso pendiente",
                        checked = settings.notificationsEnabled,
                        onCheckedChange = onToggleNotifs,
                        testTag = "toggle_notifs"
                    )

                    if (!hasNotifPermission) {
                        Button(
                            onClick = onRequestNotifPermission,
                            modifier = Modifier.fillMaxWidth().testTag("request_notif_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                        ) {
                            Text("Conceder permiso de avisos", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    OutlinedButton(
                        onClick = onTestNotification,
                        modifier = Modifier.fillMaxWidth().testTag("test_notif_btn")
                    ) {
                        Text("Probar notificación ahora", style = MaterialTheme.typography.labelLarge, color = palette.ink)
                    }
                }
            }
        }

        item {
            RetroCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = palette.accent)
                        Spacer(Modifier.width(8.dp))
                        Text("Audio y sensación", style = MaterialTheme.typography.titleLarge, color = palette.ink)
                    }
                    SettingToggleRow(
                        title = "Efectos 8-bit retro",
                        subtitle = "Melodías y pitidos chiptune clásicos",
                        checked = settings.soundEnabled,
                        onCheckedChange = onToggleSound,
                        testTag = "toggle_sound"
                    )
                    OutlinedButton(
                        onClick = onTestSound,
                        modifier = Modifier.fillMaxWidth().testTag("test_sound_btn")
                    ) {
                        Text("Probar sonido retro", style = MaterialTheme.typography.labelLarge, color = palette.ink)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Vibration, contentDescription = null, tint = palette.inkMuted, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Vibración de botones", style = MaterialTheme.typography.titleSmall, color = palette.ink)
                                Text("Respuesta táctil A / B / C", style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
                            }
                        }
                        Switch(
                            checked = settings.vibrationEnabled,
                            onCheckedChange = onToggleVibration,
                            modifier = Modifier.testTag("toggle_vibration")
                        )
                    }
                }
            }
        }

        item {
            RetroCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = palette.accent)
                        Spacer(Modifier.width(8.dp))
                        Text("Ciclo de mascota", style = MaterialTheme.typography.titleLarge, color = palette.ink)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Tu mascota actual se guardará en el álbum de recuerdos si inicias un nuevo huevo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkMuted
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag("settings_new_egg_btn")
                    ) {
                        Text("Incubar un nuevo huevo", style = MaterialTheme.typography.labelLarge, color = palette.accent)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("¿Nuevo huevo?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Se archivará tu mascota actual en el álbum de recuerdos y comenzará un nuevo huevo desde cero.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onNewEgg()
                    },
                    modifier = Modifier.testTag("confirm_new_egg_btn")
                ) {
                    Text("Iniciar nuevo", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancelar", style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val palette = LocalHandheldPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = palette.ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.inkMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
