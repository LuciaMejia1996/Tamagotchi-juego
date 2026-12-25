package com.example.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.PixoPetDatabase
import com.example.data.SettingsRepository
import com.example.game.PetSimulationEngine
import com.example.model.CareSpeed

class PetReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val settings = SettingsRepository(applicationContext).settings.value
        if (!settings.notificationsEnabled) return Result.success()

        val dao = PixoPetDatabase.getInstance(applicationContext).petDao()
        val pet = dao.getActivePetOnce()
        val fallbackTitle = inputData.getString(KEY_TITLE) ?: "¡PixoPet te necesita!"
        val fallbackMsg = inputData.getString(KEY_MESSAGE) ?: "Ven a revisar cómo está tu mascota virtual."

        if (pet == null) {
            PetNotificationHelper.showCareNotification(applicationContext, fallbackTitle, fallbackMsg)
            return Result.success()
        }

        val speed = CareSpeed.fromId(settings.careSpeedId)
        val elapsedSec = ((System.currentTimeMillis() - pet.lastUpdatedTimestamp) / 1000f).coerceAtLeast(0f)
        val simulated = PetSimulationEngine.step(
            current = pet,
            elapsedSeconds = elapsedSec,
            speed = speed,
            nowMillis = System.currentTimeMillis()
        )
        val updated = simulated.pet

        val (title, body) = when {
            !updated.isAlive -> "${updated.name} partió a las estrellas" to "Guarda sus recuerdos en el álbum y cuida un nuevo huevo."
            updated.isSick -> "¡${updated.name} está enfermo!" to "Necesita medicina pronto para recuperarse."
            updated.health < 30f -> "¡Alerta de salud!" to "${updated.name} está muy débil. ¡Atiéndelo ahora!"
            updated.hunger < 30f -> "${updated.name} tiene hambre" to "Dale un onigiri o ramen antes de que baje su salud."
            updated.poopCount >= 2 -> "${updated.name} necesita limpieza" to "Limpia la pantalla LCD para evitar que enferme."
            updated.happiness < 35f -> "${updated.name} quiere jugar" to "¡Echa una partida de estrellas para animarlo!"
            else -> fallbackTitle to fallbackMsg
        }

        PetNotificationHelper.showCareNotification(applicationContext, title, body)
        return Result.success()
    }

    companion object {
        const val KEY_TITLE = "notif_title"
        const val KEY_MESSAGE = "notif_message"
    }
}
