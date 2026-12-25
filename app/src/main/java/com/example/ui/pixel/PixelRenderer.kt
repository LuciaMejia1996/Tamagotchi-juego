package com.example.ui.pixel

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.model.FoodItem
import com.example.model.PetMood
import com.example.model.PetSpecies
import com.example.model.StarGameState
import com.example.ui.theme.LcdInkDark
import com.example.ui.theme.LcdInkMid
import com.example.ui.theme.LcdInkSoft
import com.example.ui.theme.LcdNightBottom
import com.example.ui.theme.LcdNightInk
import com.example.ui.theme.LcdNightSoft
import com.example.ui.theme.LcdNightTop
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sin

fun DrawScope.drawPixelMatrix(
    matrix: List<String>,
    palette: SpritePalette,
    topLeft: Offset,
    pixelSize: Float,
    flipX: Boolean = false,
    silhouetteColor: Color? = null,
    tintAlpha: Float = 1f,
    isBlinking: Boolean = false
) {
    val rows = matrix.size
    if (rows == 0) return
    val cols = matrix[0].length
    for (r in 0 until rows) {
        val row = matrix[r]
        for (c in row.indices) {
            val ch = row[c]
            if (ch == '.' || ch == ' ') continue
            val drawCol = if (flipX) (cols - 1 - c) else c
            val color = if (silhouetteColor != null) {
                silhouetteColor.copy(alpha = tintAlpha)
            } else {
                val base = when (ch) {
                    'K' -> palette.outline
                    'B' -> palette.body
                    'L' -> palette.light
                    'D' -> palette.dark
                    'A' -> palette.accent
                    'G' -> palette.gold
                    'C' -> palette.cheek
                    'W' -> palette.white
                    'E' -> if (isBlinking) palette.body else palette.eye
                    else -> continue
                }
                base.copy(alpha = tintAlpha)
            }
            val x = floor(topLeft.x + drawCol * pixelSize)
            val y = floor(topLeft.y + r * pixelSize)
            val s = ceil(pixelSize) + 0.5f
            drawRect(color = color, topLeft = Offset(x, y), size = Size(s, s))
        }
    }
}

@Composable
fun PixelSpeciesIcon(
    species: PetSpecies,
    modifier: Modifier = Modifier,
    frame: Int = 0,
    silhouette: Boolean = false,
    silhouetteColor: Color = LcdInkDark.copy(alpha = 0.65f)
) {
    Canvas(modifier = modifier) {
        val frameSet = PixelSprites.getFrameSet(species)
        val matrix = if (frame % 2 == 0) frameSet.frame0 else frameSet.frame1
        val grid = matrix.size.toFloat()
        val px = minOf(size.width, size.height) / grid
        val startX = (size.width - grid * px) / 2f
        val startY = (size.height - grid * px) / 2f
        drawPixelMatrix(
            matrix = matrix,
            palette = frameSet.palette,
            topLeft = Offset(startX, startY),
            pixelSize = px,
            silhouetteColor = if (silhouette) silhouetteColor else null
        )
    }
}

@Composable
fun PixelPropIcon(
    matrix: List<String>,
    modifier: Modifier = Modifier,
    palette: SpritePalette = DefaultPropPalette
) {
    Canvas(modifier = modifier) {
        val rows = matrix.size.toFloat()
        val cols = matrix.first().length.toFloat()
        val px = minOf(size.width / cols, size.height / rows)
        val startX = (size.width - cols * px) / 2f
        val startY = (size.height - rows * px) / 2f
        drawPixelMatrix(
            matrix = matrix,
            palette = palette,
            topLeft = Offset(startX, startY),
            pixelSize = px
        )
    }
}

val DefaultPropPalette = SpritePalette(
    outline = Color(0xFF262B22),
    body = Color(0xFF9C6D3F),
    light = Color(0xFFFFD885),
    dark = Color(0xFF6B4828),
    accent = Color(0xFF4CA85D),
    gold = Color(0xFFF5C43D),
    cheek = Color(0xFFE75A5A),
    white = Color(0xFFFAF6EB),
    eye = Color(0xFF1F261F)
)

@Composable
fun RetroLcdStage(
    species: PetSpecies,
    mood: PetMood,
    isSleeping: Boolean,
    isAlive: Boolean,
    isSick: Boolean,
    poopCount: Int,
    animTick: Int,
    petOffsetFraction: Float, // -1f..1f
    facingRight: Boolean,
    activeFood: FoodItem?,
    eatingStep: Int, // 0..3
    cleaningProgress: Float, // 0f no clean, >0..1 sweeping
    evolutionFlash: Float, // 0f..1f
    starGame: StarGameState?,
    dayTop: Color,
    dayBottom: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Backlit LCD background gradient
        val topBg = if (isSleeping) LcdNightTop else dayTop
        val botBg = if (isSleeping) LcdNightBottom else dayBottom
        drawRect(
            brush = Brush.verticalGradient(listOf(topBg, botBg)),
            size = size
        )

        val fgInk = if (isSleeping) LcdNightInk else LcdInkDark
        val midInk = if (isSleeping) LcdNightSoft else LcdInkMid
        val softInk = if (isSleeping) LcdNightSoft.copy(alpha = 0.45f) else LcdInkSoft

        // 2. Subtle dot-matrix retro pixel grid overlay
        val gridStep = (w / 38f).coerceAtLeast(6f)
        val dotColor = if (isSleeping) Color(0x168FD48A) else Color(0x12263826)
        var gx = 0f
        while (gx < w) {
            drawLine(
                color = dotColor,
                start = Offset(gx, 0f),
                end = Offset(gx, h),
                strokeWidth = 1f
            )
            gx += gridStep
        }
        var gy = 0f
        while (gy < h) {
            drawLine(
                color = dotColor,
                start = Offset(0f, gy),
                end = Offset(w, gy),
                strokeWidth = 1f
            )
            gy += gridStep
        }

        // 3. Pixel sky props (sun / moon / drifting clouds)
        val cloudDrift = ((animTick * 4) % (w.toInt() + 120)) - 60f
        if (isSleeping) {
            // Crescent moon + twinkling pixel stars
            drawCircle(
                color = LcdNightInk.copy(alpha = 0.85f),
                radius = w * 0.048f,
                center = Offset(w * 0.82f, h * 0.22f)
            )
            drawCircle(
                color = LcdNightTop,
                radius = w * 0.042f,
                center = Offset(w * 0.845f, h * 0.195f)
            )
            val starOffsets = listOf(0.16f to 0.18f, 0.34f to 0.26f, 0.57f to 0.14f, 0.70f to 0.30f)
            starOffsets.forEachIndexed { idx, (sx, sy) ->
                val twinkle = if ((animTick + idx) % 3 == 0) 0.9f else 0.35f
                drawRect(
                    color = LcdNightInk.copy(alpha = twinkle),
                    topLeft = Offset(w * sx, h * sy),
                    size = Size(5f, 5f)
                )
            }
        } else {
            // Sunburst pixels
            val sunX = w * 0.84f
            val sunY = h * 0.20f
            drawRect(
                color = Color(0x55F7CA44),
                topLeft = Offset(sunX - 18f, sunY - 18f),
                size = Size(36f, 36f)
            )
            drawRect(
                color = Color(0x99FFE680),
                topLeft = Offset(sunX - 10f, sunY - 10f),
                size = Size(20f, 20f)
            )
            // Retro pixel cloud
            drawPixelCloud(Offset(cloudDrift, h * 0.18f), softInk.copy(alpha = 0.45f))
            drawPixelCloud(Offset((cloudDrift + w * 0.55f) % (w + 80f) - 40f, h * 0.29f), softInk.copy(alpha = 0.32f))
        }

        // 4. Rolling pixel meadow ground
        val horizonY = h * 0.78f
        drawRect(
            color = softInk.copy(alpha = if (isSleeping) 0.28f else 0.32f),
            topLeft = Offset(0f, horizonY),
            size = Size(w, h - horizonY)
        )
        drawLine(
            color = midInk.copy(alpha = 0.55f),
            start = Offset(0f, horizonY),
            end = Offset(w, horizonY),
            strokeWidth = 3f
        )
        // Little grass blades
        val grassCount = 9
        for (i in 0 until grassCount) {
            val gxPos = (w / grassCount) * i + 14f
            drawRect(
                color = midInk.copy(alpha = 0.4f),
                topLeft = Offset(gxPos, horizonY + 8f + (i % 2) * 8f),
                size = Size(8f, 4f)
            )
        }

        // 5. Star Catcher mini-game mode
        if (starGame != null) {
            val laneCount = 5
            val laneWidth = w / laneCount
            // Draw falling stars & rocks
            starGame.items.forEach { item ->
                val cx = item.lane * laneWidth + laneWidth / 2f
                val cy = h * (0.12f + item.y * 0.68f)
                val sprite = if (item.isStar) PixelSprites.STAR_SPRITE else PixelSprites.ROCK_SPRITE
                val px = (w * 0.085f) / 8f
                drawPixelMatrix(
                    matrix = sprite,
                    palette = DefaultPropPalette,
                    topLeft = Offset(cx - px * 4f, cy - px * 4f),
                    pixelSize = px
                )
            }
            // Draw player pet in active lane
            val petSet = PixelSprites.getFrameSet(species)
            val petMatrix = if (animTick % 2 == 0) petSet.frame0 else petSet.frame1
            val px = (minOf(w, h) * 0.34f) / 16f
            val petCenterX = starGame.petLane * laneWidth + laneWidth / 2f
            val petTopY = horizonY - px * 15f
            drawOval(
                color = fgInk.copy(alpha = 0.22f),
                topLeft = Offset(petCenterX - px * 5.5f, horizonY - 4f),
                size = Size(px * 11f, 9f)
            )
            drawPixelMatrix(
                matrix = petMatrix,
                palette = petSet.palette,
                topLeft = Offset(petCenterX - px * 8f, petTopY),
                pixelSize = px,
                flipX = false
            )
            // Flash feedback
            if (starGame.lastCatchFlash != 0) {
                val flashColor = if (starGame.lastCatchFlash > 0) {
                    Color(0x38FFE066)
                } else {
                    Color(0x38D94343)
                }
                drawRect(color = flashColor, size = size)
            }
            return@Canvas
        }

        // 6. Deceased memorial scene (tombstone + ascending angel!)
        val frameSizePx = minOf(w, h) * 0.46f
        val spritePixel = frameSizePx / 16f
        if (!isAlive) {
            val tombTop = Offset((w - spritePixel * 16f) / 2f, horizonY - spritePixel * 14f)
            drawPixelMatrix(
                matrix = PixelSprites.TOMBSTONE_SPRITE,
                palette = SpritePalette(
                    outline = Color(0xFF28302A),
                    body = Color(0xFF9AA39C),
                    light = Color(0xFFD5DDD6),
                    dark = Color(0xFF6B736C),
                    accent = Color(0xFFE76F51),
                    gold = Color(0xFFF4B942),
                    cheek = Color(0xFFED8E77),
                    white = Color(0xFFF0F4F0),
                    eye = Color(0xFF28302A)
                ),
                topLeft = tombTop,
                pixelSize = spritePixel
            )
            val floatY = sin(animTick * 0.45f) * 8f
            val angelTop = Offset((w - spritePixel * 12f) / 2f, h * 0.14f + floatY)
            drawPixelMatrix(
                matrix = PixelSprites.ANGEL_MEMORIAL,
                palette = SpritePalette(
                    outline = Color(0xFF334237),
                    body = Color(0xFFEBF5ED),
                    light = Color(0xFFFFFFFF),
                    dark = Color(0xFFC5D6C7),
                    accent = Color(0xFFF5D061),
                    gold = Color(0xFFF5C43D),
                    cheek = Color(0xFFED9E9E),
                    white = Color(0xFFFFFFFF),
                    eye = Color(0xFF2A362C)
                ),
                topLeft = angelTop,
                pixelSize = spritePixel * 0.75f,
                tintAlpha = 0.88f
            )
            return@Canvas
        }

        // 7. Poops scattered on meadow floor
        val poopPx = (minOf(w, h) * 0.13f) / 8f
        val poopSlots = listOf(0.11f, 0.82f, 0.22f, 0.71f)
        for (i in 0 until poopCount.coerceAtMost(4)) {
            val pxPos = w * poopSlots[i]
            val wobble = if ((animTick + i) % 2 == 0) 0f else -2f
            drawPixelMatrix(
                matrix = PixelSprites.POOP_SPRITE,
                palette = DefaultPropPalette,
                topLeft = Offset(pxPos, horizonY - poopPx * 6.5f + wobble),
                pixelSize = poopPx
            )
        }

        // 8. Pet Sprite with expressive fluid animations
        val frameSet = PixelSprites.getFrameSet(species)
        val spriteMatrix = if (animTick % 2 == 0) frameSet.frame0 else frameSet.frame1
        val isBlinking = !isSleeping && (animTick % 9 == 4)
        val baseBounceY = when {
            isSleeping -> sin(animTick * 0.35f) * 2f
            mood == PetMood.PLAYING || mood == PetMood.HAPPY -> -kotlin.math.abs(sin(animTick * 0.9f)) * 18f
            mood == PetMood.SICK || mood == PetMood.CRITICAL -> sin(animTick * 2.2f) * 3f
            mood == PetMood.EATING -> -kotlin.math.abs(sin(animTick * 1.4f)) * 8f
            else -> if (animTick % 2 == 0) 0f else -5f
        }
        val horizontalShake = if (mood == PetMood.SICK || mood == PetMood.CRITICAL) {
            if (animTick % 2 == 0) -3f else 3f
        } else 0f

        val petCenterX = w * 0.5f + petOffsetFraction * (w * 0.22f) + horizontalShake
        val petTopY = horizonY - spritePixel * 14.5f + baseBounceY

        // Soft grounded shadow under pet
        val shadowScale = (1f + baseBounceY / 60f).coerceIn(0.65f, 1.05f)
        val shadowW = spritePixel * 10.5f * shadowScale
        drawOval(
            color = fgInk.copy(alpha = 0.22f),
            topLeft = Offset(petCenterX - shadowW / 2f, horizonY - 4f),
            size = Size(shadowW, 10f)
        )

        drawPixelMatrix(
            matrix = spriteMatrix,
            palette = frameSet.palette,
            topLeft = Offset(petCenterX - spritePixel * 8f, petTopY),
            pixelSize = spritePixel,
            flipX = !facingRight,
            tintAlpha = if (evolutionFlash > 0.4f) 0.4f else 1f,
            isBlinking = isBlinking || isSleeping
        )

        // 9. Mood / Status floating icons
        if (isSleeping) {
            val zOff = (animTick % 4) * 7f
            drawPixelZ(Offset(petCenterX + spritePixel * 6.5f, petTopY + 12f - zOff), LcdNightInk, 4f)
            drawPixelZ(Offset(petCenterX + spritePixel * 9.0f, petTopY - 6f - zOff * 0.8f), LcdNightInk.copy(alpha = 0.7f), 5.5f)
        } else if (isSick) {
            val skullPx = (minOf(w, h) * 0.14f) / 8f
            val pulseY = sin(animTick * 1.1f) * 5f
            drawPixelMatrix(
                matrix = PixelSprites.SKULL_SPRITE,
                palette = DefaultPropPalette,
                topLeft = Offset(petCenterX + spritePixel * 6.2f, petTopY + pulseY),
                pixelSize = skullPx
            )
        } else if (mood == PetMood.PLAYING || mood == PetMood.HAPPY) {
            if (animTick % 3 != 1) {
                val hPx = (minOf(w, h) * 0.11f) / 8f
                val rise = (animTick % 3) * 8f
                drawPixelMatrix(
                    matrix = PixelSprites.HEART_SPRITE,
                    palette = DefaultPropPalette,
                    topLeft = Offset(petCenterX + spritePixel * 5.8f, petTopY - 8f - rise),
                    pixelSize = hPx
                )
            }
        } else if (mood == PetMood.HEALING) {
            val mPx = (minOf(w, h) * 0.13f) / 8f
            drawPixelMatrix(
                matrix = PixelSprites.MEDICINE_SPRITE,
                palette = DefaultPropPalette,
                topLeft = Offset(petCenterX - spritePixel * 10f, petTopY - 6f),
                pixelSize = mPx
            )
        }

        // 10. Eating Food Animation
        if (activeFood != null && eatingStep < 3) {
            val foodMatrix = PixelSprites.foodSprite(activeFood)
            val fPx = (minOf(w, h) * 0.18f) / 8f
            val biteScale = when (eatingStep) {
                0 -> 1.0f
                1 -> 0.82f
                else -> 0.62f
            }
            val drawPx = fPx * biteScale
            val fx = petCenterX - spritePixel * 10.5f + eatingStep * 10f
            val fy = horizonY - drawPx * 8f - sin(eatingStep * 1.4f) * 14f
            drawPixelMatrix(
                matrix = foodMatrix,
                palette = DefaultPropPalette,
                topLeft = Offset(fx, fy),
                pixelSize = drawPx
            )
        }

        // 11. Cleaning soap bubble sweep wave
        if (cleaningProgress > 0f) {
            val waveX = w * cleaningProgress
            drawRect(
                color = Color(0x99E0F7FF),
                topLeft = Offset(waveX - 28f, 0f),
                size = Size(56f, h)
            )
            for (b in 0..5) {
                val by = h * (0.18f + b * 0.13f)
                val bx = waveX + sin(cleaningProgress * 12f + b) * 20f
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = 7f + (b % 3) * 4f,
                    center = Offset(bx, by)
                )
            }
        }

        // 12. Evolution dramatic flash starburst
        if (evolutionFlash > 0f) {
            drawRect(color = Color.White.copy(alpha = evolutionFlash * 0.85f), size = size)
            val cx = w / 2f
            val cy = h * 0.48f
            for (i in 0 until 8) {
                val angle = (i * 45.0) * Math.PI / 180.0
                val dist = (1f - evolutionFlash) * w * 0.42f + 16f
                val sx = cx + (kotlin.math.cos(angle) * dist).toFloat()
                val sy = cy + (sin(angle) * dist).toFloat()
                drawRect(
                    color = Color(0xFFF7CA44).copy(alpha = evolutionFlash),
                    topLeft = Offset(sx - 6f, sy - 6f),
                    size = Size(12f, 12f)
                )
            }
        }
    }
}

private fun DrawScope.drawPixelCloud(topLeft: Offset, color: Color) {
    drawRect(color = color, topLeft = topLeft, size = Size(28f, 10f))
    drawRect(color = color, topLeft = Offset(topLeft.x + 8f, topLeft.y - 7f), size = Size(14f, 8f))
    drawRect(color = color, topLeft = Offset(topLeft.x + 22f, topLeft.y + 3f), size = Size(12f, 7f))
}

private fun DrawScope.drawPixelZ(topLeft: Offset, color: Color, u: Float) {
    drawRect(color = color, topLeft = topLeft, size = Size(u * 3f, u))
    drawRect(color = color, topLeft = Offset(topLeft.x + u * 2f, topLeft.y + u), size = Size(u, u))
    drawRect(color = color, topLeft = Offset(topLeft.x + u, topLeft.y + u * 2f), size = Size(u, u))
    drawRect(color = color, topLeft = Offset(topLeft.x, topLeft.y + u * 3f), size = Size(u * 3f, u))
}
